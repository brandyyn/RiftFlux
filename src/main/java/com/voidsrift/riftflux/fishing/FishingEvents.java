package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.net.MsgFishingRetract;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/** Common-side hooks for charge casting, shadow maintenance, and hook tracking. */
public final class FishingEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void captureRodInteraction(PlayerInteractEvent event) {
        if (!ModConfig.enableFishingModule || event == null || event.entityPlayer == null
                || event.entityPlayer.worldObj == null
                || (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR
                && event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK)) {
            return;
        }

        // Backhand can post the event while its selected offhand stack is
        // temporarily exposed through getHeldItem(). Capture that choice
        // before Backhand restores the main hand; LOWEST then uses it for both
        // the charge start and the later server release packet.
        ItemStack offhand = com.voidsrift.riftflux.compat.BackhandCompat.getOffhandItem(event.entityPlayer);
        boolean offhandAction = com.voidsrift.riftflux.compat.BackhandCompat.isUsingOffhand(event.entityPlayer)
                || com.voidsrift.riftflux.compat.BackhandCompat.isOffhandItemInUse(event.entityPlayer)
                || com.voidsrift.riftflux.compat.BackhandCompat.isExecutingOffhandAction();
        if (offhandAction && FishingRodCompatibility.isSupported(offhand)) {
            FishingServerController.rememberCastRod(event.entityPlayer, offhand);
            return;
        }
        ItemStack current = event.entityPlayer.getHeldItem();
        if (FishingRodCompatibility.isSupported(current)) {
            FishingServerController.rememberCastRod(event.entityPlayer, current);
            return;
        }
        if (FishingRodCompatibility.isSupported(offhand)) {
            FishingServerController.rememberCastRod(event.entityPlayer, offhand);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!ModConfig.enableFishingModule || event == null || event.entityPlayer == null
                || event.entityPlayer.worldObj == null
                || (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR
                && event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK)) {
            return;
        }

        // Run last.  This event is evaluated before Minecraft calls the item,
        // so the final cancellation must happen after Backhand/other mods have
        // had their say; otherwise a later handler can uncancel it and invoke
        // ItemFishingRod's native one-hook implementation.
        // Backhand temporarily swaps the offhand item into getHeldItem() only
        // for part of the interaction. Resolve all supported hands here so a
        // Jellybean Lace in the offhand cannot fall through to that path.
        // The HIGHEST handler captured the selected stack before Backhand could
        // restore the main hand. Choosing a post-swap main-hand rod here would
        // silently create the vanilla rod's one-hook cast.
        ItemStack held = FishingServerController.getActiveRodStack(
                event.entityPlayer,
                FishingServerController.getPendingCastRod(event.entityPlayer)
        );
        if (!FishingRodCompatibility.isSupported(held)) {
            return;
        }

        boolean activeHooks = event.entityPlayer.worldObj.isRemote
                ? riftflux.proxy != null && riftflux.proxy.isFishingHookActive(event.entityPlayer, held)
                : FishingServerController.hasActiveHooks(event.entityPlayer, held);
        // Let vanilla/other mods handle block activation first when no custom
        // hook needs reeling. This keeps chests and Hellforges accessible while
        // a rod is held. The client charge fallback still starts a cast when
        // a targeted block does not consume the interaction.
        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK && !activeHooks) {
            return;
        }
        // Preserve usable tile-entity blocks while a hook is live too. Non-
        // container targets, including water, continue into reel/pull logic.
        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
                && event.entityPlayer.worldObj.getBlock(event.x, event.y, event.z)
                .hasTileEntity(event.entityPlayer.worldObj.getBlockMetadata(event.x, event.y, event.z))) {
            return;
        }
        if (activeHooks) {
            // One rod can own several bobbers.  Vanilla only retracts the single
            // player.fishEntity reference, so handle the whole RiftFlux cast here.
            if (event.entityPlayer.worldObj.isRemote) {
                if (riftflux.proxy != null && riftflux.proxy.beginFishingRodCharge(held)) {
                    // Attached hooks use the same hold-to-charge input as casting;
                    // release sends their pull strength to the server.
                    event.setCanceled(true);
                    return;
                }
                if (RFNetwork.CH != null) {
                    RFNetwork.CH.sendToServer(new MsgFishingRetract(false));
                }
            } else if (FishingServerController.hasAttachedHook(event.entityPlayer)) {
                // Wait for the client's charged pull packet.  A normal right-click
                // must not retract an attached hook before its strength is chosen.
            } else {
                FishingServerController.retractAll(event.entityPlayer);
            }
            event.setCanceled(true);
            return;
        }

        if (event.entityPlayer.worldObj.isRemote) {
            if (riftflux.proxy != null && riftflux.proxy.beginFishingRodCharge(held)) {
                event.setCanceled(true);
            }
        } else {
            FishingServerController.rememberCastRod(event.entityPlayer, held);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!ModConfig.enableFishingModule || event == null || event.phase != TickEvent.Phase.END || event.player == null
                || event.player.worldObj == null || event.player.worldObj.isRemote) {
            return;
        }

        ItemStack held = FishingServerController.getActiveRodStack(event.player);
        if (FishingRodCompatibility.isPotentialRod(held)) {
            FishingServerController.tick(event.player);
        } else {
            // Keep the one-time unequip transition, but do not enter the fishing tick
            // controller for players who are not holding a rod.
            FishingServerController.deactivate(event.player);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (!ModConfig.enableFishingModule || event == null || event.phase != TickEvent.Phase.START) {
            return;
        }
        // SimpleNetworkWrapper invokes 1.7.10 message handlers on Netty's
        // channel thread.  Drain fishing input on the server thread before
        // player/world ticks touch sessions, hooks, or inventories.
        FishingServerController.processPendingActions();
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (!ModConfig.enableFishingModule || event == null || event.phase != TickEvent.Phase.END
                || event.world == null || event.world.isRemote) {
            return;
        }
        // The RiftFlux hook mixin has completed bobber movement by this point;
        // this pass only checks shadow interception and rewards.
        FishingServerController.tickHooks(event.world);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
        if (event != null && event.player != null) {
            FishingServerController.clear(event.player);
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {
        if (event != null && event.entity instanceof EntityPlayer) {
            FishingServerController.clear((EntityPlayer) event.entity);
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (event != null) {
            FishingServerController.clear(event.original);
            FishingServerController.clear(event.entityPlayer);
        }
    }
}

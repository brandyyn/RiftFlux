package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/** Common-side hooks for charge casting, shadow maintenance, and hook tracking. */
public final class FishingEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!ModConfig.enableFishingModule || event == null || event.entityPlayer == null
                || event.entityPlayer.worldObj == null
                || (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR
                && event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK)) {
            return;
        }

        ItemStack held = event.entityPlayer.getHeldItem();
        if (held == null || held.getItem() != Items.fishing_rod
                || (event.entityPlayer.fishEntity != null && !event.entityPlayer.fishEntity.isDead)) {
            return;
        }

        if (event.entityPlayer.worldObj.isRemote) {
            if (riftflux.proxy != null && riftflux.proxy.beginFishingRodCharge()) {
                event.setCanceled(true);
            }
        } else {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event == null || event.phase != TickEvent.Phase.END || event.player == null
                || event.player.worldObj == null || event.player.worldObj.isRemote) {
            return;
        }
        FishingServerController.tick(event.player);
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

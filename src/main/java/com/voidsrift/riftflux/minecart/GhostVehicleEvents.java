package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.minecart.entity.EntityRailRoller;
import com.voidsrift.riftflux.mixinhooks.IGhostCart;
import com.voidsrift.riftflux.net.MsgSyncGhostPet;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.pets.GhostPetTransformationItems;
import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Carts and Rail Rollers turn ghostly like ghost pets: magic powder makes one a ghost, a glint rune then colours its
 * glow (a blank rune restores the default), and the ghost pets' transformation items turn it back. A click on a roller
 * lands on its cart and counts for the roller. Runs on both sides so the client does not also climb in.
 */
public final class GhostVehicleEvents {
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onInteract(EntityInteractEvent event) {
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held == null) {
            return;
        }
        Entity target = event.target;
        EntityRailRoller roller = target instanceof EntityRailRoller ? (EntityRailRoller) target
                : target != null && target.ridingEntity instanceof EntityRailRoller ? (EntityRailRoller) target.ridingEntity : null;
        IGhostCart cart = roller == null && target instanceof IGhostCart ? (IGhostCart) target : null;
        if (roller == null && cart == null) {
            return;
        }
        boolean ghost = roller != null ? roller.isGhost() : cart.riftflux$isGhost();
        int change = change(held, ghost);
        if (change == NO_CHANGE) {
            return;
        }
        event.setCanceled(true);
        EntityPlayer player = event.entityPlayer;
        player.swingItem();
        if (player.worldObj.isRemote) {
            return;
        }
        boolean nowGhost = change != UNGHOST;
        int color = change == UNGHOST ? -1 : change;
        if (roller != null) {
            roller.setGhost(nowGhost, color);
        } else {
            cart.riftflux$setGhost(nowGhost, color);
        }
        player.worldObj.playSoundAtEntity(roller != null ? roller : target, "random.fizz", 0.7F, 1.2F);
        if (!player.capabilities.isCreativeMode) {
            --held.stackSize;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
    }

    /** Players starting to see a ghost cart learn its look (rollers carry theirs in their spawn data). */
    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.target instanceof IGhostCart && event.entityPlayer instanceof EntityPlayerMP) {
            IGhostCart cart = (IGhostCart) event.target;
            if (cart.riftflux$isGhost()) {
                RFNetwork.CH.sendTo(new MsgSyncGhostPet(event.target.getEntityId(), true, cart.riftflux$getGhostColor()),
                        (EntityPlayerMP) event.entityPlayer);
            }
        }
    }

    private static final int NO_CHANGE = -3;
    private static final int UNGHOST = -2;

    /** What the held item does: NO_CHANGE, UNGHOST, or the ghost colour to set (-1 default, 0-15 rune). */
    private static int change(ItemStack held, boolean ghost) {
        if (!ghost) {
            return MagicPowderBlockHelper.isMagicPowder(held) ? -1 : NO_CHANGE;
        }
        if (ModItems.glintRune != null && held.getItem() == ModItems.glintRune) {
            int metadata = held.getItemDamage();
            return metadata == GlintRuneColors.BLANK_RUNE_METADATA ? -1 : metadata;
        }
        return GhostPetTransformationItems.matches(held) ? UNGHOST : NO_CHANGE;
    }
}

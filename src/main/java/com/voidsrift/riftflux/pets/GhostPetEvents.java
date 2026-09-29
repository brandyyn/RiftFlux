package com.voidsrift.riftflux.pets;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import com.voidsrift.riftflux.vortex.item.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class GhostPetEvents {
    private static final int BLANK_RUNE_METADATA = 16;

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.entityPlayer instanceof EntityPlayerMP && event.target instanceof EntityLivingBase) {
            // Sending false too prevents a recycled entity ID retaining an earlier pet's ghost rendering.
            GhostPetState.syncTo((EntityLivingBase) event.target, (EntityPlayerMP) event.entityPlayer);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) {
            GhostPetState.clearClientTracking();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onEntityInteract(EntityInteractEvent event) {
        net.minecraft.entity.Entity target = com.voidsrift.riftflux.entity.EntityParts.resolve(event.target);
        if (!(target instanceof EntityLivingBase)) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getCurrentEquippedItem();
        EntityLivingBase pet = (EntityLivingBase)target;
        if (held == null || !GhostPetState.isGhost(pet)) {
            return;
        }

        boolean glowRune = held.getItem() == ModItems.glintRune;
        boolean transformationItem = GhostPetTransformationItems.matches(held);
        if (!glowRune && !transformationItem) {
            return;
        }

        event.setCanceled(true);
        if (player.worldObj.isRemote) {
            return;
        }

        if (transformationItem) {
            GhostPetState.removeGhost(pet);
            player.worldObj.playSoundAtEntity(pet, "random.fizz", 0.7F, 1.2F);
        } else {
            int runeMetadata = held.getItemDamage();
            GhostPetState.setGlowColor(pet, runeMetadata == BLANK_RUNE_METADATA ? -1 : runeMetadata);
        }
        GhostPetState.syncAround(pet);
        if (!player.capabilities.isCreativeMode) {
            --held.stackSize;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            player.inventory.markDirty();
        }
        player.swingItem();
    }

    public static boolean ownsInteraction(EntityLivingBase entity, ItemStack held) {
        return GhostPetState.isGhost(entity)
                && held != null
                && (held.getItem() == ModItems.glintRune || GhostPetTransformationItems.matches(held));
    }
}

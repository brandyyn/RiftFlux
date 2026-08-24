package com.voidsrift.riftflux.wolfarmor;

import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.attributestudios.wolfarmor.item.ItemWolfArmor;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.ferrets.EntityFerret;
import com.voidsrift.riftflux.ferrets.ItemFerret;
import com.voidsrift.riftflux.pets.ItemPetOcarina;
import com.voidsrift.riftflux.pets.PetKnockdown;
import com.voidsrift.riftflux.pets.GhostPetEvents;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.mixin.accessor.wolfarmor.EntityTameableAccessor;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class WolfArmourStorageEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityInteract(EntityInteractEvent event) {
        if (!(event.target instanceof EntityWolf) || !(event.target instanceof WolfArmorCarrier)) {
            return;
        }

        EntityWolf wolf = (EntityWolf) event.target;
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        if (wolf instanceof EntityFerret
                && ItemFerret.isPickupInteraction((EntityFerret) wolf, player)) {
            // Ferret empty-hand pickup owns interaction before wolf armour/storage.
            return;
        }
        if (GhostPetEvents.ownsInteraction(wolf, held)) {
            // Cancel here too: this handler shares HIGHEST priority with GhostPetEvents,
            // so registration order must never allow Wolf Armour GUI to win.
            event.setCanceled(true);
            return;
        }
        if (!wolf.isTamed() || !wolf.func_152114_e(player) || wolf.isChild()) {
            return;
        }

        if (PetKnockdown.isKnockedDown(wolf)) {
            if (!player.isSneaking()) {
                return;
            }

            event.setCanceled(true);
            if (!wolf.worldObj.isRemote) {
                openInventory(player, wolf);
            }
            return;
        }

        if (ModConfig.enablePetRosterSystem
                && (held != null && held.getItem() instanceof ItemPetOcarina
                || held == null && player.isSneaking())) {
            return;
        }
        if (player.isSneaking()) {
            event.setCanceled(true);
            if (!wolf.worldObj.isRemote) {
                boolean sitting = !wolf.isSitting();
                ((EntityTameableAccessor) wolf).riftflux$getAiSit().setSitting(sitting);
                wolf.setSitting(sitting);
                wolf.setJumping(false);
                wolf.getNavigator().clearPathEntity();
                wolf.setAttackTarget(null);
            }
            return;
        }

        WolfArmorCarrier carrier = (WolfArmorCarrier) wolf;
        event.setCanceled(true);
        if (wolf.worldObj.isRemote) {
            return;
        }

        if (held != null
                && held.getItem() instanceof ItemWolfArmor
                && carrier.wolfarmor$getArmor() == null) {
            ItemStack equipped = held.copy();
            equipped.stackSize = 1;
            if (!carrier.wolfarmor$equipArmor(equipped)) {
                return;
            }
            wolf.playSound(
                    "mob.chickenplop",
                    1.0F,
                    (wolf.getRNG().nextFloat() - wolf.getRNG().nextFloat()) * 0.2F + 1.0F
            );
            if (!player.capabilities.isCreativeMode && --held.stackSize == 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            return;
        }

        openInventory(player, wolf);
    }

    private static void openInventory(EntityPlayer player, EntityWolf wolf) {
        player.openGui(
                riftflux.instance,
                WolfArmourStorageContent.GUI_ID,
                wolf.worldObj,
                wolf.getEntityId(),
                0,
                0
        );
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
                || event.world.getBlock(event.x, event.y, event.z) != Blocks.cauldron
                || event.world.isRemote) {
            return;
        }

        ItemStack stack = event.entityPlayer.getHeldItem();
        if (stack == null || !(stack.getItem() instanceof ItemWolfArmor)) {
            return;
        }

        ItemWolfArmor armor = (ItemWolfArmor) stack.getItem();
        int fillLevel = event.world.getBlockMetadata(event.x, event.y, event.z);
        if (fillLevel <= 0 || !armor.getMaterial().getIsDyeable()) {
            return;
        }

        armor.removeColor(stack);
        event.world.setBlockMetadataWithNotify(event.x, event.y, event.z, fillLevel - 1, 2);
        event.world.notifyBlocksOfNeighborChange(event.x, event.y, event.z, Blocks.cauldron);
        event.setResult(Event.Result.ALLOW);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (!(event.entityLiving instanceof EntityWolf)
                || !(event.entityLiving instanceof WolfArmorCarrier)
                || event.entityLiving.worldObj.isRemote) {
            return;
        }

        WolfArmorCarrier carrier = (WolfArmorCarrier) event.entityLiving;
        int slots = carrier.wolfarmor$getInventory().getSizeInventory();
        for (int slot = 0; slot < slots; ++slot) {
            ItemStack stack = carrier.wolfarmor$getInventory().getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            event.drops.add(new EntityItem(
                    event.entityLiving.worldObj,
                    event.entityLiving.posX,
                    event.entityLiving.posY,
                    event.entityLiving.posZ,
                    stack.copy()
            ));
            carrier.wolfarmor$getInventory().setInventorySlotContents(slot, null);
        }
    }
}

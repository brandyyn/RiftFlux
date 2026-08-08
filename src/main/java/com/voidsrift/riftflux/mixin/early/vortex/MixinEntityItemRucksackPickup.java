package com.voidsrift.riftflux.mixin.early.vortex;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.container.ContainerRucksack;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;
import makamys.satchels.inventory.ContainerSatchels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public abstract class MixinEntityItemRucksackPickup {

    @Inject(
            method = "onCollideWithPlayer(Lnet/minecraft/entity/player/EntityPlayer;)V",
            at = @At("RETURN")
    )
    private void rf$storeInRucksack(EntityPlayer player, CallbackInfo ci) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        ItemStack equipped = com.voidsrift.riftflux.vortex.item.ItemRucksack.getEquippedRucksack(player);
        if (equipped == null || equipped.getItem() != ModItems.rucksack) return;

        EntityItem self = (EntityItem) (Object) this;
        if (self.isDead || self.delayBeforeCanPickup > 0) return;
        ItemStack stack = self.getEntityItem();
        if (stack == null || stack.stackSize <= 0) return;

        InventoryRucksack rucksack;
        if (player.openContainer instanceof ContainerRucksack) {
            rucksack = ((ContainerRucksack) player.openContainer).inventoryRucksack;
        } else if (player.openContainer instanceof ContainerSatchels) {
            rucksack = ((ContainerSatchels) player.openContainer).inventoryRucksack;
            if (rucksack == null) {
                rucksack = ContainerHelper.getRucksackInventory(equipped);
            }
        } else {
            rucksack = ContainerHelper.getRucksackInventory(equipped);
        }
        if (rucksack == null) return;

        int before = stack.stackSize;
        boolean moved = mergeIntoRucksack(rucksack, stack);
        if (moved) {
            player.inventory.markDirty();
            if (player instanceof EntityPlayerMP) {
                EntityPlayerMP mp = (EntityPlayerMP) player;
                mp.inventoryContainer.detectAndSendChanges();
                mp.openContainer.detectAndSendChanges();
            }
            int taken = before - stack.stackSize;
            if (taken > 0) {
                player.onItemPickup(self, taken);
            }
            if (stack.stackSize <= 0) {
                self.setDead();
            }
        }
    }

    private static boolean mergeIntoRucksack(InventoryRucksack rucksack, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return false;
        boolean moved = false;
        int size = rucksack.getSizeInventory();
        int invLimit = rucksack.getInventoryStackLimit();

        if (stack.isStackable()) {
            for (int i = 0; i < size && stack.stackSize > 0; ++i) {
                ItemStack slot = rucksack.getStackInSlot(i);
                if (slot == null) continue;
                if (slot.getItem() != stack.getItem()) continue;
                if (slot.getItemDamage() != stack.getItemDamage()) continue;
                if (!tagsEqualIgnoringMarkers(slot, stack)) continue;

                int max = Math.min(stack.getMaxStackSize(), invLimit);
                if (slot.stackSize < max) {
                    int can = Math.min(max - slot.stackSize, stack.stackSize);
                    slot.stackSize += can;
                    stack.stackSize -= can;
                    moved = true;
                }
            }
        }

        for (int i = 0; i < size && stack.stackSize > 0; ++i) {
            if (rucksack.getStackInSlot(i) != null) continue;
            if (!rucksack.isItemValidForSlot(i, stack)) continue;

            int max = Math.min(stack.getMaxStackSize(), invLimit);
            int count = Math.min(max, stack.stackSize);
            ItemStack copy = stack.copy();
            copy.stackSize = count;
            rucksack.setInventorySlotContents(i, copy);
            stack.stackSize -= count;
            moved = true;
        }

        if (moved) {
            rucksack.markDirty();
        }
        return moved;
    }

    private static boolean tagsEqualIgnoringMarkers(ItemStack a, ItemStack b) {
        if (ItemStack.areItemStackTagsEqual(a, b)) return true;
        NBTTagCompound ta = a != null ? a.getTagCompound() : null;
        NBTTagCompound tb = b != null ? b.getTagCompound() : null;
        if (ta == null && tb == null) return true;
        if (ta == null || tb == null) return false;

        NBTTagCompound ca = (NBTTagCompound) ta.copy();
        NBTTagCompound cb = (NBTTagCompound) tb.copy();
        ca.removeTag("riftflux_new");
        ca.removeTag("riftflux_seen");
        cb.removeTag("riftflux_new");
        cb.removeTag("riftflux_seen");
        if (ca.hasNoTags()) ca = null;
        if (cb.hasNoTags()) cb = null;
        if (ca == null && cb == null) return true;
        if (ca == null || cb == null) return false;
        return ca.equals(cb);
    }
}

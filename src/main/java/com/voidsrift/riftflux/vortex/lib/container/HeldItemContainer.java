package com.voidsrift.riftflux.vortex.lib.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Keeps an item-backed GUI bound to the original held item, not a movable copy. */
abstract class HeldItemContainer extends Container {
   private final EntityPlayer owner;
   private final ItemStack backingItem;
   private final int backingSlot;

   protected HeldItemContainer(EntityPlayer player) {
      this.owner = player;
      this.backingItem = player.getHeldItem();
      this.backingSlot = player.inventory.currentItem;
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return player == this.owner && !player.isDead && this.backingItem != null
            && this.backingItem.stackSize > 0 && player.inventory.currentItem == this.backingSlot
            && player.getHeldItem() == this.backingItem;
   }

   protected Slot playerSlot(EntityPlayer player, final int index, int x, int y) {
      return new Slot(player.inventory, index, x, y) {
         @Override
         public boolean canTakeStack(EntityPlayer player) {
            return index != backingSlot;
         }

         @Override
         public boolean isItemValid(ItemStack stack) {
            return index != backingSlot;
         }
      };
   }

   @Override
   public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
      // Number-key swaps target a hotbar slot even when a different slot was clicked.
      if (!this.canInteractWith(player) || slot >= this.inventorySlots.size()
            || (mode == 2 && button == this.backingSlot)) return null;
      if (slot >= 0) {
         Slot clicked = this.getSlot(slot);
         if (clicked.inventory == player.inventory && clicked.getSlotIndex() == this.backingSlot) return null;
      }
      return super.slotClick(slot, button, mode, player);
   }

   @Override
   protected boolean mergeItemStack(ItemStack stack, int start, int end, boolean backwards) {
      boolean changed = false;
      int step = backwards ? -1 : 1;
      if (stack.isStackable()) {
         for (int i = backwards ? end - 1 : start; i >= start && i < end && stack.stackSize > 0; i += step) {
            Slot slot = this.getSlot(i);
            ItemStack target = slot.getStack();
            if (target == null || target == stack || !slot.isItemValid(stack)
                  || target.getItem() != stack.getItem()
                  || (stack.getHasSubtypes() && target.getItemDamage() != stack.getItemDamage())
                  || !ItemStack.areItemStackTagsEqual(stack, target)) continue;
            int moved = Math.min(stack.stackSize,
                  Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize()) - target.stackSize);
            if (moved <= 0) continue;
            stack.stackSize -= moved;
            target.stackSize += moved;
            slot.onSlotChanged();
            changed = true;
         }
      }
      for (int i = backwards ? end - 1 : start; i >= start && i < end && stack.stackSize > 0; i += step) {
         Slot slot = this.getSlot(i);
         if (slot.getHasStack() || !slot.isItemValid(stack)) continue;
         int moved = Math.min(stack.stackSize, Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize()));
         if (moved <= 0) continue;
         // splitStack preserves every NBT field and removes the items before publishing them.
         slot.putStack(stack.splitStack(moved));
         changed = true;
      }
      return changed;
   }
}

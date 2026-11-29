package com.voidsrift.riftflux.vortex.lib.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public class ContainerGluttonyCharm extends HeldItemContainer {
   private final InventoryGluttonyCharm inventoryGluttonyCharm;
   private static final int invStart = 1;
   private static final int invEnd = 27;
   private static final int hotbarStart = 28;
   private static final int hotbarEnd = 36;

   public ContainerGluttonyCharm(EntityPlayer player) {
      super(player);
      this.inventoryGluttonyCharm = new InventoryGluttonyCharm(player.getHeldItem());
      int xoff = 81;

      int i;
      for(i = 0; i < 1; ++i) {
         this.addSlotToContainer(new Slot(this.inventoryGluttonyCharm, i, xoff + i * 18 - 1, 18) {
            public boolean isItemValid(ItemStack stack) {
               return stack.getItem() instanceof ItemFood;
            }
         });
      }

      for(i = 0; i < 3; ++i) {
         for(int j = 0; j < 9; ++j) {
            this.addSlotToContainer(this.playerSlot(player, j + i * 9 + 9, 8 + j * 18, 49 + i * 18));
         }
      }

      for(i = 0; i < 9; ++i) {
         this.addSlotToContainer(this.playerSlot(player, i, 8 + i * 18, 107));
      }

   }

   public ItemStack transferStackInSlot(EntityPlayer par1EntityPlayer, int index) {
      if (!this.canInteractWith(par1EntityPlayer) || index < 0 || index >= this.inventorySlots.size()
            || !this.getSlot(index).canTakeStack(par1EntityPlayer)) return null;
      ItemStack itemstack = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (slot != null && slot.getHasStack()) {
         ItemStack itemstack1 = slot.getStack();
         itemstack = itemstack1.copy();
         if (index < 1) {
            if (!this.mergeItemStack(itemstack1, 1, 37, true)) {
               return null;
            }

            slot.onSlotChange(itemstack1, itemstack);
         } else if (index >= 1 && !this.mergeItemStack(itemstack1, 0, 1, false)) {
            return null;
         }

         if (itemstack1.stackSize == 0) {
            slot.putStack((ItemStack)null);
         } else {
            slot.onSlotChanged();
         }

         if (itemstack1.stackSize == itemstack.stackSize) {
            return null;
         }

         slot.onPickupFromSlot(par1EntityPlayer, itemstack1);
      }

      return itemstack;
   }


   public InventoryGluttonyCharm getGluttonyCharm() {
      return this.inventoryGluttonyCharm;
   }
}

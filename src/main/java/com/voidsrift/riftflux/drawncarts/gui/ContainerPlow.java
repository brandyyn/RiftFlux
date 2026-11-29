package com.voidsrift.riftflux.drawncarts.gui;

import com.voidsrift.riftflux.drawncarts.entity.EntityPlow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** The plow's three tool slots and the player inventory. Port of AstikorCarts' {@code PlowContainer}. */
public final class ContainerPlow extends Container {
    private final EntityPlow plow;

    public ContainerPlow(InventoryPlayer playerInv, EntityPlow plow) {
        this.plow = plow;
        addSlotToContainer(new Slot(plow, 0, 57, 24));
        addSlotToContainer(new Slot(plow, 1, 80, 17));
        addSlotToContainer(new Slot(plow, 2, 103, 24));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    public EntityPlow getPlow() {
        return this.plow;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.plow.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        int cartSlots = this.plow.getSizeInventory();
        if (index < cartSlots) {
            if (!mergeItemStack(stack, cartSlots, this.inventorySlots.size(), true)) {
                return null;
            }
        } else if (!mergeItemStack(stack, 0, cartSlots, false)) {
            return null;
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return original;
    }
}

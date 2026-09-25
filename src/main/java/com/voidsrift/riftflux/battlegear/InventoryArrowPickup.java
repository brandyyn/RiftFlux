package com.voidsrift.riftflux.battlegear;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

/** Main-inventory-only pickup path for special arrows. */
public final class InventoryArrowPickup {
    private InventoryArrowPickup() {
    }

    public static boolean addToMainInventory(InventoryPlayer inventory, ItemStack stack) {
        if (inventory == null || inventory.mainInventory == null || stack == null
                || stack.getItem() == null || stack.stackSize <= 0) {
            return false;
        }
        // Battlegear replaces InventoryPlayer methods at runtime. Calling
        // addItemStackToInventory here can therefore route a pickup into its
        // private weapon/quiver slots. Special-arrow pickup must use only the
        // visible 36-slot array, like vanilla pickup.
        final int visibleSlots = Math.min(36, inventory.mainInventory.length);
        final int stackLimit = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit());

        for (int slot = 0; slot < visibleSlots && stack.stackSize > 0; slot++) {
            ItemStack existing = inventory.mainInventory[slot];
            if (existing == null
                    || existing.getItem() != stack.getItem()
                    || existing.getItemDamage() != stack.getItemDamage()
                    || !ItemStack.areItemStackTagsEqual(existing, stack)) {
                continue;
            }
            int room = Math.min(stackLimit, existing.getMaxStackSize()) - existing.stackSize;
            if (room <= 0) {
                continue;
            }
            int moved = Math.min(room, stack.stackSize);
            existing.stackSize += moved;
            stack.stackSize -= moved;
        }

        for (int slot = 0; slot < visibleSlots && stack.stackSize > 0; slot++) {
            if (inventory.mainInventory[slot] != null) {
                continue;
            }
            inventory.mainInventory[slot] = stack.copy();
            stack.stackSize = 0;
        }

        if (stack.stackSize <= 0) {
            inventory.markDirty();
            return true;
        }
        return false;
    }
}

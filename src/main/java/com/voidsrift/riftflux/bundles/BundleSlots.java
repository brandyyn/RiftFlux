package com.voidsrift.riftflux.bundles;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Later-version slot helpers used by bundle clicks: partial inserts and ranged takes. */
final class BundleSlots {
    private BundleSlots() {
    }

    /** Inserts as much of {@code stack} as the slot accepts; returns the remainder, or null when all of it went in. */
    static ItemStack insert(Slot slot, ItemStack stack) {
        if (stack != null && slot.isItemValid(stack)) {
            ItemStack inSlot = slot.getStack();
            int present = inSlot != null ? inSlot.stackSize : 0;
            int amount = Math.min(stack.stackSize, Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize()) - present);
            if (inSlot == null) {
                slot.putStack(stack.splitStack(amount));
            } else if (inSlot.getItem() == stack.getItem() && inSlot.getItemDamage() == stack.getItemDamage()
                    && ItemStack.areItemStackTagsEqual(inSlot, stack)) {
                stack.stackSize -= amount;
                inSlot.stackSize += amount;
                slot.putStack(inSlot);
            }
        }
        return stack == null || stack.stackSize == 0 ? null : stack;
    }

    /** Takes between nothing and {@code min(min, max)} items out of the slot, as a player pickup. */
    static ItemStack takeRange(Slot slot, int min, int max, EntityPlayer player) {
        if (!slot.canTakeStack(player) || (!canTakePartial(slot, player) && max < slot.getStack().stackSize)) {
            return null;
        }
        ItemStack taken = slot.decrStackSize(Math.min(min, max));
        if (taken == null) {
            return null;
        }
        if (slot.getStack() == null) {
            slot.putStack(null);
        }
        slot.onPickupFromSlot(player, taken);
        return taken;
    }

    static boolean canTakePartial(Slot slot, EntityPlayer player) {
        return slot.canTakeStack(player) && slot.isItemValid(slot.getStack());
    }
}

package com.voidsrift.riftflux.dualhotbar;

import net.minecraft.item.ItemStack;

public interface PickupInventory {
    /** Marks the stack whose empty-slot search skips the hotbar; returns the previous mark. */
    ItemStack riftflux$swapPickup(ItemStack stack);

    boolean riftflux$hasEmptyHotbarSlot();
}

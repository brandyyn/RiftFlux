package com.voidsrift.riftflux.battlegear;

import mods.battlegear2.gui.WeaponSlot;
import net.minecraft.inventory.Slot;

/** Shared identification helpers for real and Creative Battlegear slots. */
public final class BattlegearSlotHelper {
    private BattlegearSlotHelper() {
    }

    public static boolean isBattlegearSlot(Slot slot) {
        return slot instanceof WeaponSlot
                && slot.inventory != null
                && BattlegearInventoryBridge.isBattlegearIndex(slot.getSlotIndex());
    }

    public static int getOrder(Slot slot) {
        return isBattlegearSlot(slot)
                ? BattlegearInventoryBridge.getOrderForInventoryIndex(slot.getSlotIndex())
                : -1;
    }
}

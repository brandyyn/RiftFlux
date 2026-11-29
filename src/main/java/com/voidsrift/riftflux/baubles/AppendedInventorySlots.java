package com.voidsrift.riftflux.baubles;

import java.util.List;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;

import cpw.mods.fml.common.Loader;
import net.minecraft.inventory.Container;

/**
 * Vanilla locates the hotbar as the last nine slots of a container ({@code size() - 9}).
 * RiftFlux appends Baubles and Battlegear slots after the hotbar, so those call sites subtract
 * exactly the slots RiftFlux appended. Returning a relative correction, rather than a fixed
 * vanilla size, keeps other mods' corrections to the same expression (Backhand subtracts its
 * offhand slot) composing correctly.
 */
public final class AppendedInventorySlots {
    // Battlegear slots are only appended when its integration is enabled and the mod is present.
    // Resolved once; the WeaponSlot type is only touched when this is true.
    private static final boolean COUNT_BATTLEGEAR =
            ModConfig.battlegearSlotsInInventoryEnabled && Loader.isModLoaded("battlegear2");

    private AppendedInventorySlots() {
    }

    /**
     * Counts slots RiftFlux appended after the hotbar. Runs only on creative clicks and creative
     * pick-block, never per tick or per frame; the slot list is a few dozen entries.
     */
    public static int count(Container container) {
        List slots = container.inventorySlots;
        int count = 0;
        for (int i = 0, size = slots.size(); i < size; i++) {
            Object slot = slots.get(i);
            if (slot instanceof RiftFluxBaubleSlot
                    || COUNT_BATTLEGEAR && BattlegearInventoryBridge.isWeaponSlot(slot)) {
                count++;
            }
        }
        return count;
    }
}

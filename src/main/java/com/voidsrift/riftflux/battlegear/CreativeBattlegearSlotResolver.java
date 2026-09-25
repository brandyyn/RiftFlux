package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.mixin.accessor.GuiContainerCreativeSlotAccessor;
import mods.battlegear2.gui.WeaponSlot;
import net.minecraft.inventory.Slot;

/** Resolves Creative's visual wrapper to the canonical Battlegear slot. */
public final class CreativeBattlegearSlotResolver {
    private CreativeBattlegearSlotResolver() {
    }

    public static WeaponSlot resolve(Slot displayed) {
        if (displayed instanceof WeaponSlot
                && BattlegearSlotHelper.isBattlegearSlot(displayed)) {
            return (WeaponSlot) displayed;
        }
        if (!(displayed instanceof GuiContainerCreativeSlotAccessor)) {
            return null;
        }
        Slot source = ((GuiContainerCreativeSlotAccessor) displayed).getSourceSlot();
        return source instanceof WeaponSlot && BattlegearSlotHelper.isBattlegearSlot(source)
                ? (WeaponSlot) source
                : null;
    }
}

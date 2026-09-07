package com.voidsrift.riftflux.baubles;

import com.voidsrift.riftflux.mixin.accessor.GuiContainerCreativeSlotAccessor;
import net.minecraft.inventory.Slot;

/** Resolves a Creative visual slot to the canonical Rift Flux Baubles slot. */
public final class CreativeBaubleSlotResolver {
    private CreativeBaubleSlotResolver() {
    }

    public static RiftFluxBaubleSlot resolve(Slot displayed) {
        if (displayed instanceof RiftFluxBaubleSlot) {
            return (RiftFluxBaubleSlot) displayed;
        }
        if (!(displayed instanceof GuiContainerCreativeSlotAccessor)) {
            return null;
        }
        Slot source = ((GuiContainerCreativeSlotAccessor) displayed).getSourceSlot();
        return source instanceof RiftFluxBaubleSlot
                ? (RiftFluxBaubleSlot) source
                : null;
    }
}

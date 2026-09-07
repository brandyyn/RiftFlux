package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the real source slot behind Creative's visual wrapper. */
@Mixin(targets = "net.minecraft.client.gui.inventory.GuiContainerCreative$CreativeSlot")
public interface GuiContainerCreativeSlotAccessor {
    @Accessor("field_148332_b")
    Slot getSourceSlot();
}

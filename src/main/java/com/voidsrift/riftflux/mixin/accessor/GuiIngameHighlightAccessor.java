package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.client.gui.GuiIngame;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Accesses vanilla held-item highlight state without reflective hot-path writes. */
@Mixin(GuiIngame.class)
public interface GuiIngameHighlightAccessor {
    @Accessor("highlightingItemStack")
    void riftflux$setHighlightingItemStack(ItemStack stack);

    @Accessor("remainingHighlightTicks")
    int riftflux$getRemainingHighlightTicks();

    @Accessor("remainingHighlightTicks")
    void riftflux$setRemainingHighlightTicks(int ticks);
}

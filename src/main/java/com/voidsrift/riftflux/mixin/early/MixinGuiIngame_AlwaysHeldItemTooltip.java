package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public abstract class MixinGuiIngame_AlwaysHeldItemTooltip {
    @Shadow private Minecraft mc;
    @Shadow private int remainingHighlightTicks;
    @Shadow private ItemStack highlightingItemStack;

    @Inject(method = "updateTick", at = @At("RETURN"), require = 1)
    private void riftflux$keepHeldItemTooltip(CallbackInfo ci) {
        if (mc.thePlayer != null && mc.gameSettings.heldItemTooltips) {
            highlightingItemStack = mc.thePlayer.getHeldItem();
            remainingHighlightTicks = highlightingItemStack == null ? 0 : 10;
        }
    }
}

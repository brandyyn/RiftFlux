package com.voidsrift.riftflux.mixin.early.nei;

import codechicken.nei.drawable.DrawableResource;
import codechicken.nei.recipe.GuiRecipe;
import com.voidsrift.riftflux.nei.HellforgeNeiTheme;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiRecipe.class, remap = false)
public abstract class MixinGuiRecipe_HellforgeTheme {
    @Inject(method = "drawGuiContainerBackgroundLayer", at = @At("HEAD"), remap = false)
    private void riftflux$startHellforgeTint(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        if (HellforgeNeiTheme.isHellforgeScreenActive()) {
            HellforgeNeiTheme.applyColor();
        }
    }

    @Inject(
            method = "drawGuiContainerBackgroundLayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/drawable/DrawableResource;draw(IIIIIIII)V",
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void riftflux$finishHellforgeFrameTint(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        if (HellforgeNeiTheme.isHellforgeScreenActive()) {
            HellforgeNeiTheme.resetColor();
        }
    }
}

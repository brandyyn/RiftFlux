package com.voidsrift.riftflux.mixin.early.nei;

import codechicken.nei.recipe.GuiRecipeCatalyst;
import com.voidsrift.riftflux.nei.HellforgeNeiTheme;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiRecipeCatalyst.class, remap = false)
public abstract class MixinGuiRecipeCatalyst_HellforgeTheme {
    @Inject(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void riftflux$startHellforgeCatalystTint(int mouseX, int mouseY, CallbackInfo ci) {
        if (HellforgeNeiTheme.isHellforgeScreenActive()) {
            HellforgeNeiTheme.applyColor();
        }
    }

    @Inject(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/drawable/DrawableResource;draw(IIIIIIII)V",
                    ordinal = 1,
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void riftflux$finishHellforgeCatalystTint(int mouseX, int mouseY, CallbackInfo ci) {
        if (HellforgeNeiTheme.isHellforgeScreenActive()) {
            HellforgeNeiTheme.resetColor();
        }
    }
}

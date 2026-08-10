package com.voidsrift.riftflux.mixin.early.nei;

import codechicken.nei.recipe.GuiRecipeTab;
import codechicken.nei.recipe.IRecipeHandler;
import com.voidsrift.riftflux.nei.HellforgeNeiTheme;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiRecipeTab.class, remap = false)
public abstract class MixinGuiRecipeTab_HellforgeTheme {
    @Shadow
    @Final
    protected IRecipeHandler handler;

    @Inject(
            method = "drawBackground",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void riftflux$startHellforgeTabTint(int mouseX, int mouseY, CallbackInfo ci) {
        if (HellforgeNeiTheme.isHellforgeHandler(this.handler)) {
            HellforgeNeiTheme.applyColor();
        }
    }

    @Inject(method = "drawBackground", at = @At("RETURN"), remap = false)
    private void riftflux$finishHellforgeTabTint(int mouseX, int mouseY, CallbackInfo ci) {
        if (HellforgeNeiTheme.isHellforgeHandler(this.handler)) {
            HellforgeNeiTheme.resetColor();
        }
    }
}

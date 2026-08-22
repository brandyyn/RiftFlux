package com.voidsrift.riftflux.mixin.early.nei;

import codechicken.nei.drawable.DrawableResource;
import codechicken.nei.recipe.GuiRecipe;
import com.voidsrift.riftflux.nei.HellforgeNeiTheme;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GuiRecipe.class, remap = false)
public abstract class MixinGuiRecipe_HellforgeTheme {
    @Redirect(
            method = "drawGuiContainerBackgroundLayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/drawable/DrawableResource;draw(IIIIIIII)V"
            ),
            remap = false
    )
    private void riftflux$drawTintedHellforgeFrame(
            DrawableResource background,
            int x,
            int y,
            int width,
            int height,
            int sliceLeft,
            int sliceRight,
            int sliceTop,
        int sliceBottom
    ) {
        GuiRecipe<?> recipeGui = (GuiRecipe<?>) (Object) this;
        boolean hellforge = HellforgeNeiTheme.isHellforgeHandler(recipeGui.getHandler());
        if (hellforge) {
            HellforgeNeiTheme.applyColor();
        }
        background.draw(x, y, width, height, sliceLeft, sliceRight, sliceTop, sliceBottom);
        if (hellforge) {
            HellforgeNeiTheme.resetColor();
        }
    }
}

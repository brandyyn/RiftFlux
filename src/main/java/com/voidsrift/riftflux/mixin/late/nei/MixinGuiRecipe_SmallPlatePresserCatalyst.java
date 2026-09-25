package com.voidsrift.riftflux.mixin.late.nei;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.RecipeCatalysts;
import com.voidsrift.riftflux.nei.SmallPlatePresserNeiCatalystState;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Tags the real catalyst stacks belonging to the small plate presser handler. */
@Mixin(value = GuiRecipe.class, remap = false)
public abstract class MixinGuiRecipe_SmallPlatePresserCatalyst {
    @Redirect(
            method = "refreshContainer",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/recipe/RecipeCatalysts;getRecipeCatalysts(Lcodechicken/nei/recipe/IRecipeHandler;)Ljava/util/List;"),
            remap = false)
    private List<PositionedStack> riftflux$trackPresserCatalyst(IRecipeHandler handler) {
        List<PositionedStack> catalysts = RecipeCatalysts.getRecipeCatalysts(handler);
        SmallPlatePresserNeiCatalystState.track(handler, catalysts);
        return catalysts;
    }
}

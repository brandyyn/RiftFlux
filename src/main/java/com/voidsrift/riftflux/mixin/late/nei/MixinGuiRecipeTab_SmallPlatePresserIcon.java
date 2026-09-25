package com.voidsrift.riftflux.mixin.late.nei;

import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.recipe.GuiRecipeTab;
import codechicken.nei.recipe.IRecipeHandler;
import com.voidsrift.riftflux.nei.SmallPlatePresserRecipeHandler;
import com.voidsrift.riftflux.nei.SmallPlatePresserNeiRenderHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keeps the presser tab on NEI's real-item icon path while facing its piston downward. */
@Mixin(value = GuiRecipeTab.class, remap = false)
public abstract class MixinGuiRecipeTab_SmallPlatePresserIcon {
    @Shadow(remap = false)
    protected IRecipeHandler handler;

    @Redirect(
            method = "drawForeground",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/guihook/GuiContainerManager;drawItem(IILnet/minecraft/item/ItemStack;)V"),
            remap = false)
    private void riftflux$drawCenteredDownwardPiston(int x, int y, ItemStack stack) {
        if (!(handler instanceof SmallPlatePresserRecipeHandler)) {
            GuiContainerManager.drawItem(x, y, stack);
            return;
        }
        SmallPlatePresserNeiRenderHelper.drawDownwardPiston(x, y, 100.0F);
    }
}

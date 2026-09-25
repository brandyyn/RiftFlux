package com.voidsrift.riftflux.mixin.late.nei;

import codechicken.nei.PositionedStack;
import codechicken.nei.guihook.GuiContainerManager;
import com.voidsrift.riftflux.nei.SmallPlatePresserNeiCatalystState;
import com.voidsrift.riftflux.nei.SmallPlatePresserNeiRenderHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Gives the presser's left-side catalyst the same downward piston render as its recipe row. */
@Mixin(targets = "codechicken.nei.recipe.GuiRecipeCatalyst$ItemStackWidget", remap = false)
public abstract class MixinGuiRecipeCatalystItemStackWidget_SmallPlatePresserPiston {
    @Shadow(remap = false)
    private PositionedStack pStack;

    @Redirect(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/guihook/GuiContainerManager;drawItem(IILnet/minecraft/item/ItemStack;)V"),
            remap = false)
    private void riftflux$drawPresserCatalyst(int x, int y, ItemStack stack) {
        if (SmallPlatePresserNeiCatalystState.isPresserCatalyst(pStack)) {
            SmallPlatePresserNeiRenderHelper.drawDownwardPiston(x, y, 0.0F);
            return;
        }
        GuiContainerManager.drawItem(x, y, stack);
    }
}

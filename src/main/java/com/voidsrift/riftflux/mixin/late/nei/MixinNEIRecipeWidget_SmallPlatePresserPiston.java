package com.voidsrift.riftflux.mixin.late.nei;

import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.recipe.NEIRecipeWidget;
import codechicken.nei.recipe.RecipeHandlerRef;
import com.voidsrift.riftflux.nei.SmallPlatePresserNeiRenderHelper;
import com.voidsrift.riftflux.nei.SmallPlatePresserRecipeHandler;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Uses the real presser piston stack for NEI hit testing while keeping its head downward. */
@Mixin(value = NEIRecipeWidget.class, remap = false)
public abstract class MixinNEIRecipeWidget_SmallPlatePresserPiston {
    @Shadow(remap = false)
    protected RecipeHandlerRef handlerRef;

    @Redirect(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/guihook/GuiContainerManager;drawItem(IILnet/minecraft/item/ItemStack;)V"),
            remap = false)
    private void riftflux$drawPresserPiston(int x, int y, ItemStack stack) {
        if (handlerRef != null
                && handlerRef.handler instanceof SmallPlatePresserRecipeHandler
                && stack != null
                && stack.getItem() == Item.getItemFromBlock(Blocks.piston)) {
            SmallPlatePresserNeiRenderHelper.drawDownwardPiston(x, y, 0.0F);
            return;
        }
        GuiContainerManager.drawItem(x, y, stack);
    }
}

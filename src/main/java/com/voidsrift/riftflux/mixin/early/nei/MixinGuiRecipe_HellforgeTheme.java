package com.voidsrift.riftflux.mixin.early.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.recipe.GuiRecipe;
import com.voidsrift.riftflux.nei.HellforgeNeiTheme;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(value = GuiRecipe.class, remap = false)
public abstract class MixinGuiRecipe_HellforgeTheme {
    @Inject(method = "drawGuiContainerBackgroundLayer", at = @At("TAIL"), remap = false)
    private void riftflux$drawHellforgeRecipePage(
            float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        GuiRecipe<?> recipeGui = (GuiRecipe<?>) (Object) this;
        if (!HellforgeNeiTheme.isHellforgeHandler(recipeGui.getHandler())) {
            return;
        }
        // GuiRecipe's scroll container starts 32px below guiTop and ends 5px
        // above the frame bottom. Paint exactly that viewport, never the outer
        // frame/header or anything below the NEI window.
        int color = 0xFF000000 | ModConfig.rpgInventoryHellforgeGuiColor;
        GuiContainerAccessor geometry = (GuiContainerAccessor) (Object) this;
        GuiDraw.drawRect(geometry.getGuiLeft() + 3, geometry.getGuiTop() + 32,
                geometry.getXSize() - 6, geometry.getYSize() - 37, color);
    }
}

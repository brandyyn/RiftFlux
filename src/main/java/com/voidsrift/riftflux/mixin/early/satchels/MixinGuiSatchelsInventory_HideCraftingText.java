package com.voidsrift.riftflux.mixin.early.satchels;

import com.voidsrift.riftflux.ModConfig;
import makamys.satchels.gui.GuiSatchelsInventory;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Applies the normal inventory crafting-label setting to Satchels' replacement inventory. */
@Mixin(GuiSatchelsInventory.class)
public abstract class MixinGuiSatchelsInventory_HideCraftingText {
    @Redirect(
            method = "drawGuiContainerForegroundLayer(II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"
            )
    )
    private int rf$hideSatchelsCraftingText(
            FontRenderer fontRenderer, String text, int x, int y, int color
    ) {
        if (ModConfig.hideNormalInventoryCraftingText
                && text.equals(I18n.format("container.crafting", new Object[0]))) {
            return x + fontRenderer.getStringWidth(text);
        }
        return fontRenderer.drawString(text, x, y, color);
    }
}

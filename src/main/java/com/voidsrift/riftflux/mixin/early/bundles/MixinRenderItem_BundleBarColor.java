package com.voidsrift.riftflux.mixin.early.bundles;

import com.llamalad7.mixinextras.sugar.Local;
import com.voidsrift.riftflux.bundles.ItemBundle;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Bundles show their fill level as a blue bar instead of the green-to-red durability colours. */
@Mixin(RenderItem.class)
public abstract class MixinRenderItem_BundleBarColor {
    @ModifyArg(method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderQuad(Lnet/minecraft/client/renderer/Tessellator;IIIII)V", ordinal = 2),
            index = 5)
    private int riftflux$bundleBarColor(int color, @Local(argsOnly = true) ItemStack stack) {
        return stack.getItem() instanceof ItemBundle ? ItemBundle.BAR_COLOR : color;
    }
}

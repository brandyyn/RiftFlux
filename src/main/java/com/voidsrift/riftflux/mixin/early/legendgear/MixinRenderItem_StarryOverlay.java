package com.voidsrift.riftflux.mixin.early.legendgear;

import com.voidsrift.riftflux.legendgear.client.StarryOverlayRenderer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItem.class)
public abstract class MixinRenderItem_StarryOverlay {
    @Redirect(
            method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V",
                    remap = true
            ),
            remap = false
    )
    private void riftflux$renderInventoryBlockOverlayDirectly(
            RenderBlocks renderer,
            Block block,
            int metadata,
            float brightness
    ) {
        renderer.renderBlockAsItem(block, metadata, brightness);
        StarryOverlayRenderer.renderInventoryBlockOverlay(renderer, block, metadata);
    }

    @Inject(
            method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V",
            at = @At("HEAD"),
            remap = false
    )
    private void riftflux$beginStarryInventoryBlock(
            FontRenderer fontRenderer,
            TextureManager textureManager,
            ItemStack stack,
            int x,
            int y,
            boolean renderEffect,
            CallbackInfo ci
    ) {
        StarryOverlayRenderer.beginInventoryBlock(stack);
    }

    @Inject(
            method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V",
            at = @At("RETURN"),
            remap = false
    )
    private void riftflux$renderStarryInventoryOverlay(
            FontRenderer fontRenderer,
            TextureManager textureManager,
            ItemStack stack,
            int x,
            int y,
            boolean renderEffect,
            CallbackInfo ci
    ) {
        StarryOverlayRenderer.renderInventoryOverlay(
                (RenderItem) (Object) this,
                textureManager,
                stack,
                x,
                y
        );
        StarryOverlayRenderer.endInventoryBlock();
    }
}

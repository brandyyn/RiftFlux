package com.voidsrift.riftflux.mixin.early.legendgear;

import com.voidsrift.riftflux.legendgear.client.StarryOverlayRenderer;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class MixinItemRenderer_StarryOverlay {
    @Inject(
            method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void riftflux$beginHeldOverlay(EntityLivingBase entity, ItemStack stack, int pass,
            ItemRenderType type, CallbackInfo ci) {
        StarryOverlayRenderer.beginInventoryBlock(stack);
    }

    @Redirect(
            method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V",
                    remap = true
            ),
            remap = false
    )
    private void riftflux$renderHeldBlockOverlay(RenderBlocks renderer, Block block,
            int metadata, float brightness) {
        renderer.renderBlockAsItem(block, metadata, brightness);
        StarryOverlayRenderer.renderInventoryBlockOverlay(renderer, block, metadata);
    }

    @Inject(
            method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void riftflux$endHeldOverlay(EntityLivingBase entity, ItemStack stack, int pass,
            ItemRenderType type, CallbackInfo ci) {
        StarryOverlayRenderer.endInventoryBlock();
    }
}

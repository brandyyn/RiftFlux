package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.entity.item.EntityItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Skips the frame (normal and map variants) of invisible item frames; the displayed item still renders. */
@Mixin(RenderItemFrame.class)
public abstract class MixinRenderItemFrame_InvisibleFrame {
    @Shadow
    private void renderFrameItemAsBlock(EntityItemFrame frame) {
    }

    @Shadow
    private void func_147915_b(EntityItemFrame frame) {
    }

    @Redirect(method = "doRender(Lnet/minecraft/entity/item/EntityItemFrame;DDDFF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/tileentity/RenderItemFrame;renderFrameItemAsBlock(Lnet/minecraft/entity/item/EntityItemFrame;)V"))
    private void riftflux$skipFrame(RenderItemFrame self, EntityItemFrame frame) {
        if (!frame.isInvisible()) {
            renderFrameItemAsBlock(frame);
        }
    }

    @Redirect(method = "doRender(Lnet/minecraft/entity/item/EntityItemFrame;DDDFF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/tileentity/RenderItemFrame;func_147915_b(Lnet/minecraft/entity/item/EntityItemFrame;)V"))
    private void riftflux$skipMapFrame(RenderItemFrame self, EntityItemFrame frame) {
        if (!frame.isInvisible()) {
            func_147915_b(frame);
        }
    }
}

package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Capture entity coverage before tile entities enter the same render pass. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_EntityBloom {
    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void riftflux$beforeEntities(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        PostProcessRenderer.beginEntityBloomCapture();
    }

    @Inject(method = "renderEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderHelper;enableStandardItemLighting()V"))
    private void riftflux$afterEntities(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        PostProcessRenderer.endEntityBloomCapture();
    }
}

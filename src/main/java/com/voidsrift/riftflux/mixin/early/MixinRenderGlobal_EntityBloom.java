package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Capture entity coverage before tile entities enter the same render pass. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_EntityBloom {
    @Unique private boolean riftflux$hasStaticBloomEntities;

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void riftflux$beforeEntities(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        PostProcessRenderer.prepareEntityBloomCapture();
    }

    @Inject(method = "renderEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RenderManager;renderEntitySimple(Lnet/minecraft/entity/Entity;F)Z"))
    private void riftflux$beforeEntityDraw(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        PostProcessRenderer.beginEntityBloomCapture();
    }

    @Inject(method = "renderEntities", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", remap = false))
    private void riftflux$beforeStaticEntities(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        if (riftflux$hasStaticBloomEntities) PostProcessRenderer.beginEntityBloomCapture();
    }

    @Inject(method = "rebuildDisplayListEntities", at = @At("HEAD"))
    private void riftflux$resetStaticEntityCoverage(CallbackInfo ci) {
        riftflux$hasStaticBloomEntities = false;
    }

    @Inject(method = "rebuildDisplayListEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RenderManager;renderEntityStatic(Lnet/minecraft/entity/Entity;FZ)Z"))
    private void riftflux$trackStaticEntityCoverage(CallbackInfo ci) {
        // Rebuild is the notification for display-list content changes. No recurring entity scan.
        riftflux$hasStaticBloomEntities = true;
    }

    @Inject(method = "renderEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderHelper;enableStandardItemLighting()V"))
    private void riftflux$afterEntities(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        PostProcessRenderer.endEntityBloomCapture();
    }

    @Inject(method = "renderEntities", at = @At("RETURN"))
    private void riftflux$releaseEntityCaptureScope(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        PostProcessRenderer.cancelEntityBloomCapture();
    }
}

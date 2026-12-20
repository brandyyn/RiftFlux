package com.voidsrift.riftflux.mixin.early.chromaticraft;

import com.voidsrift.riftflux.client.ChromaticraftLightningBoundary;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_LightningBoundary {
    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void riftflux$beginLightningSubmissions(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        ChromaticraftLightningBoundary.begin();
    }

    @Inject(method = "renderEntities", at = @At("RETURN"))
    private void riftflux$endLightningSubmissions(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        ChromaticraftLightningBoundary.clear();
    }

    @Inject(method = "renderEntities", at = @At(value = "INVOKE_STRING",
            target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
            args = "ldc=blockentities", shift = At.Shift.AFTER))
    private void riftflux$afterEntityBatchFlush(CallbackInfo ci) {
        ChromaticraftLightningBoundary.finish();
    }
}

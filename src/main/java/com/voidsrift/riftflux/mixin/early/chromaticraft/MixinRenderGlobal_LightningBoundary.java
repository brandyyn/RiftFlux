package com.voidsrift.riftflux.mixin.early.chromaticraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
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
    @WrapMethod(method = "renderEntities")
    private void riftflux$ownLightningSubmissions(EntityLivingBase view, ICamera camera, float partialTicks,
            Operation<Void> original) {
        ChromaticraftLightningBoundary.begin();
        try {
            original.call(view, camera, partialTicks);
        } finally {
            ChromaticraftLightningBoundary.clear();
        }
    }

    @Inject(method = "renderEntities", at = @At(value = "INVOKE_STRING",
            target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
            args = "ldc=blockentities", shift = At.Shift.AFTER))
    private void riftflux$afterEntityBatchFlush(CallbackInfo ci) {
        ChromaticraftLightningBoundary.finish();
    }
}

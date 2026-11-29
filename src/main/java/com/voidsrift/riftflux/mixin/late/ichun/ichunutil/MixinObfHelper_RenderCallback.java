package com.voidsrift.riftflux.mixin.late.ichun.ichunutil;

import com.voidsrift.riftflux.mixin.accessor.RendererLivingEntityCallbackInvoker;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "ichun.common.core.util.ObfHelper", remap = false)
public abstract class MixinObfHelper_RenderCallback {
    @Inject(method = "invokePreRenderCallback", at = @At("HEAD"), cancellable = true)
    private static void riftflux$invokeMappedCallback(Render renderer, Class<?> searchedClass,
            Entity entity, float partialTicks, CallbackInfo ci) {
        // iChun's existing boundary accepts only living renderers and entities.
        if (renderer instanceof RendererLivingEntity && entity instanceof EntityLivingBase) {
            ((RendererLivingEntityCallbackInvoker) renderer).riftflux$invokePreRenderCallback(
                    (EntityLivingBase) entity, partialTicks);
        }
        ci.cancel();
    }
}

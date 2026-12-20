package com.voidsrift.riftflux.mixin.late.gadomancy;

import java.util.Queue;
import net.minecraft.client.renderer.Tessellator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skips Gadomancy FXFlowBase's per-frame glGetBoolean(GL_LIGHTING) and GL state churn when empty. */
@Pseudo
@Mixin(targets = "makeo.gadomancy.client.effect.fx.FXFlow$FXFlowBase", remap = false)
public abstract class MixinGadomancyFXFlow_SkipEmpty {
    @Shadow
    private static Queue<?> fxQueue;

    @Inject(
            method = "sheduleRender(Lnet/minecraft/client/renderer/Tessellator;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private static void riftflux$skipEmptyFxFlows(Tessellator tessellator, CallbackInfo ci) {
        if (fxQueue == null || fxQueue.isEmpty()) {
            ci.cancel();
        }
    }
}

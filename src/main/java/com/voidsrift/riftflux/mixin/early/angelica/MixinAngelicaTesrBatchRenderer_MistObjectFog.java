package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mist.MistRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies RiftFlux's Mist uniform object fog around Angelica's batched TESR flushes during active
 * Mist world rendering.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.tesr.TesrBatchRenderer", remap = false)
public abstract class MixinAngelicaTesrBatchRenderer_MistObjectFog {
    @Unique
    private boolean riftflux$mistAppliedFlush;
    @Unique
    private boolean riftflux$mistAppliedDeferred;

    @Inject(method = "flush()V", at = @At("HEAD"), require = 0)
    private void riftflux$beginMistTesrFlush(CallbackInfo ci) {
        if (MistRenderer.isWorldRenderPass() && !MistRenderer.usesUniformObjectFog()) {
            this.riftflux$mistAppliedFlush = MistRenderer.applyObjectFog(0.0F, 0.0D, 0.0D, 0.0D);
        } else {
            this.riftflux$mistAppliedFlush = false;
        }
    }

    @Inject(method = "flush()V", at = @At("RETURN"), require = 0)
    private void riftflux$endMistTesrFlush(CallbackInfo ci) {
        if (this.riftflux$mistAppliedFlush) {
            this.riftflux$mistAppliedFlush = false;
            MistRenderer.clearObjectFog();
        }
    }

    @Inject(method = "flushAfterDeferred()V", at = @At("HEAD"), require = 0)
    private void riftflux$beginMistTesrDeferredFlush(CallbackInfo ci) {
        if (MistRenderer.isWorldRenderPass() && !MistRenderer.usesUniformObjectFog()) {
            this.riftflux$mistAppliedDeferred = MistRenderer.applyObjectFog(0.0F, 0.0D, 0.0D, 0.0D);
        } else {
            this.riftflux$mistAppliedDeferred = false;
        }
    }

    @Inject(method = "flushAfterDeferred()V", at = @At("RETURN"), require = 0)
    private void riftflux$endMistTesrDeferredFlush(CallbackInfo ci) {
        if (this.riftflux$mistAppliedDeferred) {
            this.riftflux$mistAppliedDeferred = false;
            MistRenderer.clearObjectFog();
        }
    }
}

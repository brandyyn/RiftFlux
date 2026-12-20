package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mist.MistRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies Mist's uniform object fog around Angelica ModelPartBatcher flushes when flushing during
 * a world render pass outside an active entity/TESR render. The per-part live-path gate for
 * special Mist object fog is consolidated in {@link MixinAngelicaModelPartBatcher_PartDrawGate}.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher", remap = false)
public abstract class MixinAngelicaModelPartBatcher_MistObjectFog {
    @Unique
    private boolean riftflux$mistAppliedFlushNow;
    @Unique
    private boolean riftflux$mistAppliedDeferred;

    @Inject(method = "flushNow(Z)V", at = @At("HEAD"), require = 0)
    private void riftflux$beginMistFlushNow(boolean allowDefer, CallbackInfo ci) {
        if (MistRenderer.isWorldRenderPass() && !MistRenderer.usesUniformObjectFog()) {
            this.riftflux$mistAppliedFlushNow = MistRenderer.applyObjectFog(0.0F, 0.0D, 0.0D, 0.0D);
        } else {
            this.riftflux$mistAppliedFlushNow = false;
        }
    }

    @Inject(method = "flushNow(Z)V", at = @At("RETURN"), require = 0)
    private void riftflux$endMistFlushNow(boolean allowDefer, CallbackInfo ci) {
        if (this.riftflux$mistAppliedFlushNow) {
            this.riftflux$mistAppliedFlushNow = false;
            MistRenderer.clearObjectFog();
        }
    }

    @Inject(method = "flushEntitiesAfterDeferred()V", at = @At("HEAD"), require = 0)
    private void riftflux$beginMistDeferredFlush(CallbackInfo ci) {
        if (MistRenderer.isWorldRenderPass() && !MistRenderer.usesUniformObjectFog()) {
            this.riftflux$mistAppliedDeferred = MistRenderer.applyObjectFog(0.0F, 0.0D, 0.0D, 0.0D);
        } else {
            this.riftflux$mistAppliedDeferred = false;
        }
    }

    @Inject(method = "flushEntitiesAfterDeferred()V", at = @At("RETURN"), require = 0)
    private void riftflux$endMistDeferredFlush(CallbackInfo ci) {
        if (this.riftflux$mistAppliedDeferred) {
            this.riftflux$mistAppliedDeferred = false;
            MistRenderer.clearObjectFog();
        }
    }
}

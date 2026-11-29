package com.voidsrift.riftflux.mixin.early.mcpatcherforge;

import com.voidsrift.riftflux.client.sky.BetaStarsRenderHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.prupe.mcpatcher.sky.SkyRenderer$Layer", remap = false)
public abstract class MixinSkyRendererLayer_BetaStars {
    @Unique private boolean riftflux$starLayer;
    @Unique private int riftflux$classificationGeneration;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$classifyStarLayer(CallbackInfo cir) {
        riftflux$starLayer = BetaStarsRenderHelper.classifyBetterSkiesStarLayer(this);
        riftflux$classificationGeneration = com.voidsrift.riftflux.client.RenderClassificationResources.generation();
    }

    @Inject(
            method = "render()Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void riftflux$suppressBetterSkiesStarLayer(CallbackInfoReturnable<Boolean> cir) {
        if (!com.voidsrift.riftflux.ModConfig.betaStarsEnabled || !com.voidsrift.riftflux.ModConfig.betaStarsDisableBetterSkiesStars) return;
        int generation = com.voidsrift.riftflux.client.RenderClassificationResources.generation();
        if (riftflux$classificationGeneration != generation) {
            riftflux$starLayer = BetaStarsRenderHelper.classifyBetterSkiesStarLayer(this);
            riftflux$classificationGeneration = generation;
        }
        if (!riftflux$starLayer) {
            return;
        }
        cir.setReturnValue(false);
    }
}

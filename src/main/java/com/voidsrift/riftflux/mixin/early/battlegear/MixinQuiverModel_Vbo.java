package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.client.QuiverVboRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces only QuiverModel's static box rendering; the original class and arrow behavior remain available. */
@Mixin(targets = "mods.battlegear2.client.model.QuiverModel", remap = false)
public abstract class MixinQuiverModel_Vbo {

    @Shadow
    @Final
    private float[][] arrowPos;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderCachedQuiver(int arrowCount, float scale, CallbackInfo ci) {
        if (QuiverVboRenderer.render(arrowCount, scale, arrowPos)) {
            ci.cancel();
        }
    }
}

package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Angelica 2.2.13+ section traversal classifies each render region against a cylindrical render
 * distance around the camera and the perspective frustum before testing individual sections.
 * Both cut the orthographic photo-mode square: the distance check removes its corners and the
 * frustum check removes regions the isometric projection still shows. Result 0 is "fully
 * visible", which also skips the per-section distance and frustum tests.
 */
@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.chunk.occlusion.RegionCullCache", remap = false)
public abstract class MixinEmbeddiumRegionCullCache_PhotoMode {

    @Inject(method = "classify", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$keepRegionsVisibleInPhotoMode(int regionId, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        if (IsometricPhotoModeController.instance().isActive()) {
            cir.setReturnValue(0);
        }
    }
}

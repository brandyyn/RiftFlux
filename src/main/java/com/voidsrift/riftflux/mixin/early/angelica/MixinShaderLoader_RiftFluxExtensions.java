package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.AngelicaShaderExtensions;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Runs before the loader's existing import, constant and backend preprocessing. */
@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.shader.ShaderLoader", remap = false)
public abstract class MixinShaderLoader_RiftFluxExtensions {
    @Inject(method = "getShaderSource", at = @At("RETURN"), cancellable = true)
    private static void riftflux$extendRendererSource(String name, CallbackInfoReturnable<String> cir) {
        if ("angelica:cloud.frag".equals(name)) {
            cir.setReturnValue(AngelicaShaderExtensions.cloudFragment(cir.getReturnValue()));
        } else if (ModConfig.enableIsometricPhotoMode && IsometricPhotoModeController.instance().isActive()) {
            // Photo-mode transitions reload renderers. Normal gameplay retains the unmodified terrain program.
            if ("sodium:blocks/block_layer_opaque.vsh".equals(name)) {
                cir.setReturnValue(AngelicaShaderExtensions.terrainVertex(cir.getReturnValue()));
            } else if ("sodium:blocks/block_layer_opaque.fsh".equals(name)) {
                cir.setReturnValue(AngelicaShaderExtensions.terrainFragment(cir.getReturnValue()));
            }
        }
    }
}

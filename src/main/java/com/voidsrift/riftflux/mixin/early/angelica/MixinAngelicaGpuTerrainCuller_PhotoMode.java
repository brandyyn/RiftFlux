package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Angelica's compute-shader terrain culler re-tests every section against planes extracted from
 * the perspective projection. Photo mode renders an orthographic view that those planes do not
 * describe, so it uses the shader's existing frustum bypass (normally for shadow passes). Face
 * masks are built on the CPU from useBlockFaceCulling, which photo mode already disables.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.culling.GpuTerrainCuller", remap = false)
public abstract class MixinAngelicaGpuTerrainCuller_PhotoMode {

    @ModifyArg(
            method = "prepareFrustumUbo",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/gtnewhorizons/angelica/rendering/culling/FrustumExtractor;patchBypassFrustum(ZLjava/nio/ByteBuffer;)V"
            ),
            index = 0,
            require = 1
    )
    private boolean riftflux$bypassGpuFrustumInPhotoMode(boolean bypass) {
        return bypass || IsometricPhotoModeController.instance().isActive();
    }
}

package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * With GPU culling, setupTerrain prepares every terrain pass up front and passes the face-culling
 * flag straight from IrisShaderProviderHolder instead of AngelicaChunkRenderer#useBlockFaceCulling.
 * Photo mode views faces the perspective camera position would cull, so the prepared passes must
 * keep all facings as well.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.celeritas.CeleritasWorldRenderer", remap = false)
public abstract class MixinAngelicaCeleritasWorldRenderer_GpuCullingPhotoMode {

    @Redirect(
            method = "setupTerrain",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/gtnewhorizons/angelica/rendering/celeritas/api/IrisShaderProviderHolder;shouldUseFaceCulling()Z"
            ),
            require = 1
    )
    private boolean riftflux$disablePreparedFaceCullingInPhotoMode() {
        return !IsometricPhotoModeController.instance().isActive()
                && com.gtnewhorizons.angelica.rendering.celeritas.api.IrisShaderProviderHolder.shouldUseFaceCulling();
    }
}

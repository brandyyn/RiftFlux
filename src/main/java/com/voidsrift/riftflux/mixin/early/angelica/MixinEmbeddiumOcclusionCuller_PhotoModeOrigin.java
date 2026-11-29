package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.photomode.AngelicaPhotoModeRenderGrid;
import org.embeddedt.embeddium.impl.render.viewport.Viewport;
import org.joml.Vector3ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The lattice-based section search (Angelica 2.2.13+) roots at the camera section and only steps
 * outward from it, regardless of occlusion culling. Photo mode roots it inside its render grid
 * instead; see {@link AngelicaPhotoModeRenderGrid#graphOrigin}. Only the search origin changes:
 * rendering, sorting and the camera transform still use the real camera.
 */
@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.chunk.occlusion.OcclusionCuller", remap = false)
public abstract class MixinEmbeddiumOcclusionCuller_PhotoModeOrigin {

    @Redirect(
            method = {"init", "initWithinWorld", "initOutsideWorldHeight", "process"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/embeddedt/embeddium/impl/render/viewport/Viewport;getChunkCoord()Lorg/joml/Vector3ic;"
            ),
            require = 4
    )
    private Vector3ic riftflux$photoModeSearchOrigin(Viewport viewport) {
        return AngelicaPhotoModeRenderGrid.graphOrigin(viewport.getChunkCoord());
    }
}

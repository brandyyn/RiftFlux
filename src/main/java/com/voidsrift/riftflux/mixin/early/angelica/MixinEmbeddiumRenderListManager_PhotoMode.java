package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.photomode.AngelicaPhotoModeRenderGrid;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import org.embeddedt.embeddium.impl.render.viewport.Viewport;
import org.joml.Vector3ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Angelica's section lattice only installs sections inside a window of the search distance around
 * the camera chunk; traversal never reaches anything outside it. Photo mode renders every loaded
 * section, whose extent follows the server's view distance and can sit off-centre from the photo
 * camera, so the window must also cover the whole photo render grid. The lattice only grows; the
 * renderer reload on photo-mode exit replaces it with a normally sized one.
 */
@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.chunk.lists.RenderListManager", remap = false)
public abstract class MixinEmbeddiumRenderListManager_PhotoMode {

    /** Centre the window on the same origin the section search starts from. */
    @Redirect(
            method = "startGraphUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/embeddedt/embeddium/impl/render/viewport/Viewport;getChunkCoord()Lorg/joml/Vector3ic;"
            ),
            require = 1
    )
    private Vector3ic riftflux$photoModeWindowCentre(Viewport viewport) {
        return AngelicaPhotoModeRenderGrid.graphOrigin(viewport.getChunkCoord());
    }

    @ModifyArg(
            method = "startGraphUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/embeddedt/embeddium/impl/render/chunk/occlusion/SectionLattice;ensureWindowCovers(Lorg/joml/Vector3ic;F)V"
            ),
            index = 1,
            require = 1
    )
    private float riftflux$coverPhotoRenderGrid(Vector3ic center, float searchDistance) {
        if (!IsometricPhotoModeController.instance().isActive()) {
            return searchDistance;
        }
        AngelicaPhotoModeRenderGrid.Bounds bounds = AngelicaPhotoModeRenderGrid.get();
        if (bounds == null) {
            return searchDistance;
        }

        int reachX = Math.max(Math.abs(bounds.minChunkX - center.x()), Math.abs(bounds.maxChunkX - center.x()));
        int reachZ = Math.max(Math.abs(bounds.minChunkZ - center.z()), Math.abs(bounds.maxChunkZ - center.z()));
        float required = (Math.max(reachX, reachZ) + 1) * 16.0F;
        return Math.max(searchDistance, required);
    }
}

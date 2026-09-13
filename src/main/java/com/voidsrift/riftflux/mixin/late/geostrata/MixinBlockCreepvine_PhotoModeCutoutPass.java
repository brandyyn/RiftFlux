package com.voidsrift.riftflux.mixin.late.geostrata;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * GeoStrata's creepvine is a cutout plant, but its block reports that it can
 * render in both vanilla terrain passes.  Vanilla therefore draws the same
 * quads once in the cutout pass and again in the translucent water pass.  The
 * Celeritas renderers classify the sprite and route it through cutout
 * material; vanilla does not, which makes submerged vines blend/darken
 * incorrectly in photo mode.  Keep original behavior everywhere else and
 * omit only duplicate translucent pass in affected renderer.
 */
@Mixin(targets = "Reika.GeoStrata.Blocks.BlockCreepvine", remap = false)
public abstract class MixinBlockCreepvine_PhotoModeCutoutPass {

    @Unique
    private static final boolean RIFTFLUX_HAS_CELERITAS_STACK =
            riftflux$hasClass("com.gtnewhorizons.angelica.rendering.celeritas.AngelicaRenderSectionManager")
                    || riftflux$hasClass("com.ventooth.beddium.modules.TerrainRendering.CeleritasWorldRenderer")
                    || riftflux$hasClass("org.embeddedt.embeddium.impl.render.chunk.RenderSectionManager");

    @Inject(method = "canRenderInPass", at = @At("RETURN"), cancellable = true, remap = false)
    private void riftflux$omitDuplicateTranslucentPass(int pass, CallbackInfoReturnable<Boolean> cir) {
        if (pass == 1
                && IsometricPhotoModeController.instance().isActive()
                && !RIFTFLUX_HAS_CELERITAS_STACK) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private static boolean riftflux$hasClass(String className) {
        try {
            ClassLoader loader = MixinBlockCreepvine_PhotoModeCutoutPass.class.getClassLoader();
            return loader.getResource(className.replace('.', '/') + ".class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}

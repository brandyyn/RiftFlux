package com.voidsrift.riftflux.mixin.late.geostrata;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps GeoStrata's binary-alpha creepvine in the vanilla cutout pass.
 *
 * BlockCreepvine advertises both vanilla terrain passes because it is
 * submergeable, but its stem, root, top, and seed sprites contain only fully
 * opaque or fully transparent pixels. Vanilla therefore renders the same
 * crossed quads again through the translucent pass, where the water blend
 * makes the plant appear nearly black. Celeritas/Angelica classifies that
 * sprite as cutout itself, so leave that renderer's native path untouched.
 */
@Mixin(targets = "Reika.GeoStrata.Blocks.BlockCreepvine", remap = false)
public abstract class MixinBlockCreepvine_VanillaCutoutPass {

    @Unique
    private static final boolean RIFTFLUX_HAS_ACCELERATED_TERRAIN =
            riftflux$hasClass("com.gtnewhorizons.angelica.AngelicaMod")
                    || riftflux$hasClass("com.gtnewhorizons.angelica.rendering.celeritas.AngelicaRenderSectionManager")
                    || riftflux$hasClass("com.gtnewhorizons.angelica.rendering.celeritas.CeleritasWorldRenderer")
                    || riftflux$hasClass("com.ventooth.beddium.modules.TerrainRendering.ArchaicRenderSectionManager")
                    || riftflux$hasClass("com.ventooth.beddium.modules.TerrainRendering.CeleritasWorldRenderer")
                    || riftflux$hasClass("org.embeddedt.embeddium.impl.render.chunk.RenderSectionManager");

    @Inject(method = "canRenderInPass", at = @At("RETURN"), cancellable = true, remap = false)
    private void riftflux$keepBinaryAlphaInCutoutPass(int pass, CallbackInfoReturnable<Boolean> cir) {
        if (!RIFTFLUX_HAS_ACCELERATED_TERRAIN) {
            cir.setReturnValue(pass == 0);
        }
    }

    @Unique
    private static boolean riftflux$hasClass(String className) {
        try {
            ClassLoader loader = MixinBlockCreepvine_VanillaCutoutPass.class.getClassLoader();
            return loader.getResource(className.replace('.', '/') + ".class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}

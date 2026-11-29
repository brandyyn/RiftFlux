package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mist.MistRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps Angelica's vertex permutation keyed to the uniform object fog distance. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.VertexKey", remap = false)
public abstract class MixinAngelicaVertexKey_ObjectFogMode {
    private static final int FOG_DISTANCE_MODE_SHIFT = 8;
    private static final long FOG_DISTANCE_MODE_MASK = 0x3L << FOG_DISTANCE_MODE_SHIFT;
    // Angelica 2.2.34/35 uses bits 0..45; bit 62 extends our shader permutation
    // without altering its native distance/instancing fields.
    private static final long ADDITIVE_MIST_KEY = 1L << 62;
    private static final long PRESERVE_ALPHA_MIST_KEY = 1L << 61;

    @ModifyReturnValue(method = {"packFromState(ZZZZI)J",
            "packFromState(ZZZZILcom/gtnewhorizons/angelica/glsm/GLContextState;)J"},
            at = @At("RETURN"), require = 1)
    private static long riftflux$forceUniformObjectFogMode(long packed) {
        if (!MistRenderer.usesUniformObjectFog()) {
            return packed;
        }
        packed = (packed & ~FOG_DISTANCE_MODE_MASK) | (3L << FOG_DISTANCE_MODE_SHIFT);
        if (MistRenderer.usesAdditiveObjectFog()) packed |= ADDITIVE_MIST_KEY;
        if (MistRenderer.preservesObjectFogAlpha()) packed |= PRESERVE_ALPHA_MIST_KEY;
        return packed;
    }
}

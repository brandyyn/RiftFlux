package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mist.MistRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps Angelica's vertex permutation keyed to the uniform object fog distance. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.VertexKey", remap = false)
public abstract class MixinAngelicaVertexKey_ObjectFogMode {
    private static final int FOG_DISTANCE_MODE_SHIFT = 8;
    private static final long FOG_DISTANCE_MODE_MASK = 0x3L << FOG_DISTANCE_MODE_SHIFT;

    @Inject(method = "packFromState(ZZZZI)J", at = @At("RETURN"), cancellable = true, require = 0)
    private static void riftflux$forceUniformObjectFogMode(
            boolean hasColor,
            boolean hasNormal,
            boolean hasTexCoord,
            boolean hasLightmap,
            int fragUnitMask,
            CallbackInfoReturnable<Long> cir
    ) {
        if (!MistRenderer.usesUniformObjectFog()) {
            return;
        }
        long packed = cir.getReturnValue().longValue();
        packed = (packed & ~FOG_DISTANCE_MODE_MASK) | (3L << FOG_DISTANCE_MODE_SHIFT);
        cir.setReturnValue(Long.valueOf(packed));
    }
}

package com.voidsrift.riftflux.mixin.early.angelica;

import com.gtnewhorizons.angelica.glsm.ffp.VertexKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Supplies fog inputs so Angelica can evaluate radial and per-object Mist fog. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.VertexShaderGenerator", remap = false)
public abstract class MixinAngelicaVertexShaderGenerator_FogInterpolation {
    @Inject(method = "generate", at = @At("RETURN"), cancellable = true, require = 0)
    private static void riftflux$addEyePositionFogInput(
            VertexKey key,
            CallbackInfoReturnable<String> cir
    ) {
        String source = cir.getReturnValue();
        if (source == null || source.indexOf("v_FogCoord") < 0) {
            return;
        }
        // The vertex key is the stable source of truth. Shader generation can be
        // deferred until after the object draw that created the key, so consulting
        // MistRenderer's live draw flag here would assign a different mode to a
        // perfectly valid cached mode-3 program.
        // Read the stored permutation, never the live eye-pass flag: batching can
        // compile this shader after that pass has already ended.
        final int distanceMode = (key.pack() & (1L << 62)) != 0 ? 4
                : (key.pack() & (1L << 61)) != 0 ? 5 : key.fogDistanceMode();

        // VertexKey knows the distance mode, while FragmentKey does not. Pass that mode as
        // a flat value so the shared fragment shader can preserve plane fog, use exact
        // per-fragment eye distance for Mist fog, or apply the object alpha-fade path.
        final boolean wideLine = source.indexOf("v_FogCoord_gs") >= 0;
        final String eyePositionName = wideLine ? "v_FogEyePos_gs" : "v_FogEyePos";
        final String distanceModeName = wideLine ? "v_FogDistanceMode_gs" : "v_FogDistanceMode";
        String adjusted;
        if (wideLine) {
            adjusted = source.replace(
                    "out float v_FogCoord_gs;\n",
                    "out float v_FogCoord_gs;\nout vec3 v_FogEyePos_gs;\nflat out int v_FogDistanceMode_gs;\n"
            );
        } else {
            adjusted = source.replace(
                    "out float v_FogCoord;\n",
                    "out float v_FogCoord;\nout vec3 v_FogEyePos;\nflat out int v_FogDistanceMode;\n"
            );
        }
        adjusted = adjusted.replace(
                "  // Fog distance\n",
                "  " + eyePositionName + " = eyePos.xyz;\n"
                        + "  " + distanceModeName + " = " + distanceMode + ";\n"
                        + "  // Fog distance\n"
        );
        cir.setReturnValue(adjusted);
    }
}

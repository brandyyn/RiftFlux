package com.voidsrift.riftflux.mixin.early.angelica;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Passes eye-space position through Angelica's optional wide-line geometry stage. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.GeometryShaderGenerator", remap = false)
public abstract class MixinAngelicaGeometryShaderGenerator_FogInterpolation {
    @Inject(method = "generate", at = @At("RETURN"), cancellable = true, require = 0)
    private static void riftflux$passEyePositionFogInput(
            CallbackInfoReturnable<String> cir
    ) {
        String source = cir.getReturnValue();
        if (source == null || source.indexOf("v_FogCoord") < 0) {
            return;
        }
        String adjusted = source.replace(
                "in float v_FogCoord_gs[];\n",
                "in float v_FogCoord_gs[];\nin vec3 v_FogEyePos_gs[];\nflat in int v_FogDistanceMode_gs[];\n"
        ).replace(
                "out float v_FogCoord;\n",
                "out float v_FogCoord;\nout vec3 v_FogEyePos;\nflat out int v_FogDistanceMode;\n"
        );
        // New Angelica clips and interpolates line endpoints before emitting each corner.
        // Reuse its exact interpolation for eye position instead of assuming an endpoint assignment.
        final String marker = "    v_FogCoord = ";
        int start = adjusted.indexOf(marker);
        while (start >= 0) {
            int end = adjusted.indexOf('\n', start);
            if (end < 0) {
                throw new IllegalArgumentException("Unsupported line shader: unterminated fog assignment");
            }
            String assignment = adjusted.substring(start, end + 1);
            String inputs = assignment.replace("v_FogCoord", "v_FogEyePos")
                    + "    v_FogDistanceMode = v_FogDistanceMode_gs[0];\n";
            adjusted = adjusted.substring(0, end + 1) + inputs + adjusted.substring(end + 1);
            start = adjusted.indexOf(marker, end + 1 + inputs.length());
        }
        cir.setReturnValue(adjusted);
    }
}

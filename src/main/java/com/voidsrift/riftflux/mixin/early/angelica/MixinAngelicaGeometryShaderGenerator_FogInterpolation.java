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
        for (int endpoint = 0; endpoint < 2; endpoint++) {
            String oldAssignment = "    v_FogCoord = v_FogCoord_gs[" + endpoint + "];\n";
            String newAssignment = oldAssignment
                    + "    v_FogEyePos = v_FogEyePos_gs[" + endpoint + "];\n"
                    + "    v_FogDistanceMode = v_FogDistanceMode_gs[" + endpoint + "];\n";
            adjusted = adjusted.replace(oldAssignment, newAssignment);
        }
        cir.setReturnValue(adjusted);
    }
}

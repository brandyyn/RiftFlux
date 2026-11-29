package com.voidsrift.riftflux.mixin.early.angelica;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Evaluates radial fog from the interpolated eye-space position at every fragment. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.FragmentShaderGenerator", remap = false)
public abstract class MixinAngelicaFragmentShaderGenerator_FogInterpolation {
    @Inject(method = "generate", at = @At("RETURN"), cancellable = true, require = 0)
    private static void riftflux$usePerFragmentFogDistance(
            CallbackInfoReturnable<String> cir
    ) {
        String source = cir.getReturnValue();
        if (source == null || source.indexOf("in float v_FogCoord;") < 0) {
            return;
        }
        String adjusted = source.replace(
                "in float v_FogCoord;\n",
                "in float v_FogCoord;\nin vec3 v_FogEyePos;\nflat in int v_FogDistanceMode;\n"
        );
        final String mainMarker = "void main() {\n";
        final int mainStart = adjusted.indexOf(mainMarker);
        if (mainStart < 0) {
            return;
        }
        final int bodyStart = mainStart + mainMarker.length();
        String body = adjusted.substring(bodyStart).replace("v_FogCoord", "riftfluxFogCoord");
        final String fogFactorExpression;
        if (body.indexOf("riftfluxFogCoord * u_FogParams.x") >= 0) {
            fogFactorExpression = "  float riftfluxFogFactor = riftfluxFogCoord * u_FogParams.x + u_FogParams.y;\n";
        } else if (body.indexOf("riftfluxFogCoord * u_FogParams.w") >= 0) {
            fogFactorExpression = "  float riftfluxFogTmp = riftfluxFogCoord * u_FogParams.w;\n"
                    + "  float riftfluxFogFactor = exp2(-(riftfluxFogTmp * riftfluxFogTmp));\n";
        } else {
            fogFactorExpression = "  float riftfluxFogFactor = exp2(-(riftfluxFogCoord * u_FogParams.z));\n";
        }
        final String fogFactorClamp = "  riftfluxFogFactor = clamp(riftfluxFogFactor, 0.0, 1.0);\n";
        final String alphaFade = "  if (v_FogDistanceMode == 3 && u_FogColor.a >= 0.75) color.a *= riftfluxFogFactor;\n";
        // Hats use the same radial RGB fog coverage, but never modify their own alpha.
        // Their texture alpha is already responsible for the Hat cutout; multiplying it
        // by fog makes the Hat become transparent before the fog actually covers it.
        // Keep the texture alpha that came out of the fixed-function texture
        // combine.  The generated shader uses straight-alpha blending, so
        // mixing a transparent texel's RGB toward the (white) mist colour
        // creates a bright fringe even after its alpha has been faded away.
        // Opaque texels retain the normal fog mix; translucent edge texels retain
        // their own RGB and alpha so their texture cutout stays stable.
        // Hats sets GL_ALPHA_TEST to 0.001 for its model, while normal living
        // renderers use vanilla's 0.1 threshold.  Using u_AlphaRef here therefore
        // left Hats visible long after the mob wearing them had vanished.  Keep the
        // fog cutoff at the vanilla mob threshold and leave Hat texture alpha alone.
        final String hatCutoff = "  if (v_FogDistanceMode == 3 && u_FogColor.a < 0.75 && riftfluxFogFactor < 0.1) discard;\n";
        final String colorDeclaration = "  vec4 color = ";
        final int colorDeclarationStart = body.indexOf(colorDeclaration);
        boolean hasSourceAlpha = false;
        if (colorDeclarationStart >= 0) {
            final int colorDeclarationEnd = body.indexOf('\n', colorDeclarationStart);
            if (colorDeclarationEnd >= 0) {
                body = body.substring(0, colorDeclarationEnd + 1)
                        + "  float riftfluxSourceAlpha = clamp(color.a, 0.0, 1.0);\n"
                        + body.substring(colorDeclarationEnd + 1);
                hasSourceAlpha = true;
            }
        }
        final String alphaTestMarker = "  // Alpha test\n";
        final boolean hasAlphaTest = body.indexOf(alphaTestMarker) >= 0;
        if (hasAlphaTest) {
            // Keep the original fade ordering for the normal entity/TESR path.
            body = body.replace(alphaTestMarker, alphaFade + alphaTestMarker + hatCutoff);
        } else {
            // A Hat model can be rendered without an alpha-test shader variant;
            // apply the same fog cutoff before its RGB fog mix in that case too.
            body = body.replace(
                    "  // Fog\n",
                    hatCutoff + "  // Fog\n"
            );
        }
        // Fixed-function fog mixes RGB toward the fog colour but leaves alpha
        // untouched. That creates a bright white fringe on translucent entity and
        // tile-entity pixels as they fade, especially near the screen edges where
        // their texture silhouettes are most exposed. Object mode must fade the
        // contribution itself; terrain keeps vanilla alpha semantics.
        if (hasSourceAlpha) {
            body = body.replace(
                    "  color.rgb = mix(u_FogColor.rgb, color.rgb, f);\n",
                    "  if (v_FogDistanceMode == 3 && u_FogColor.a < 0.75) {\n"
                            + "    color.rgb = mix(u_FogColor.rgb, color.rgb, f);\n"
                            + "  } else if (v_FogDistanceMode == 3) {\n"
                            + "    float riftfluxObjectFogFactor = 1.0 - (1.0 - f) * riftfluxSourceAlpha;\n"
                            + "    color.rgb = mix(u_FogColor.rgb, color.rgb, riftfluxObjectFogFactor);\n"
                            + "  } else {\n"
                            + "    color.rgb = mix(u_FogColor.rgb, color.rgb, f);\n"
                            + "  }\n"
                            + (hasAlphaTest ? "" : "  if (v_FogDistanceMode == 3 && u_FogColor.a >= 0.75) color.a *= f;\n")
            );
        } else if (!hasAlphaTest) {
            body = body.replace(
                    "  color.rgb = mix(u_FogColor.rgb, color.rgb, f);\n",
                    "  color.rgb = mix(u_FogColor.rgb, color.rgb, f);\n"
                            + "  if (v_FogDistanceMode == 3 && u_FogColor.a >= 0.75) color.a *= f;\n"
            );
        }
        // Both Mist terrain and object draws use the true radial distance at the
        // fragment. Object mode remains a separate flat variant only so its alpha
        // can fade with the same factor; it must not use a screen-space z or a
        // per-draw endpoint value.
        // Mode 4 preserves the complete object RGB/alpha calculation, with black
        // additive fog encoded per draw instead of mutating global u_FogColor.
        // Mode 5 carries Hats' alpha-preservation marker without altering the
        // batch-wide fog uniform. Keep its cutoff and RGB calculation unchanged.
        body = body.replace("v_FogDistanceMode == 3", "(v_FogDistanceMode == 3 || v_FogDistanceMode == 4 || v_FogDistanceMode == 5)")
                .replace("u_FogColor.a", "(v_FogDistanceMode == 5 ? 0.5 : u_FogColor.a)")
                .replace("u_FogColor.rgb", "(v_FogDistanceMode == 4 ? vec3(0.0) : u_FogColor.rgb)");
        String prelude = "  float riftfluxFogCoord = (v_FogDistanceMode == 0 || v_FogDistanceMode == 3 || v_FogDistanceMode == 4 || v_FogDistanceMode == 5) ? length(v_FogEyePos) : v_FogCoord;\n";
        prelude += fogFactorExpression + fogFactorClamp;
        adjusted = adjusted.substring(0, bodyStart) + prelude + body;
        cir.setReturnValue(adjusted);
    }
}

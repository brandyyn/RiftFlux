package com.voidsrift.riftflux.client;

/** Compiles immutable grading inputs into a compact composition program, once per settings change. */
final class PostProcessGradeConstants {
    private PostProcessGradeConstants() {}

    static String specialize(String source, PostProcessDimensionSettings settings) {
        source = constant(source, "vec4", "uGradeAffine", settings.gradeGain, settings.gradeBias,
                settings.gradeExponent, settings.gradeDeltaLn2);
        source = constant(source, "vec3", "uGradeLinear", settings.gradeLinearScale,
                settings.gradeLinearLuma, settings.gradeLinearBias);
        source = constant(source, "vec2", "uGradeShadow", settings.gradeShadowEdge, settings.gradeShadowInverseRange);
        source = constant(source, "vec4", "uGradeShadowLuma", settings.gradeShadowLumaRed,
                settings.gradeShadowLumaGreen, settings.gradeShadowLumaBlue, settings.gradeShadowLumaOffset);
        source = constant(source, "vec3", "uGammaPolynomial", settings.gammaPolynomialX,
                settings.gammaPolynomialY, settings.gammaPolynomialZ);
        source = constant(source, "float", "uBloomLogStrength", settings.bloomLogStrength);
        source = constant(source, "float", "uSaturation", settings.uploadSaturation);
        source = constant(source, "float", "uVibrancy", settings.uploadVibrancy);
        source = constant(source, "float", "uLuminosity", settings.uploadLuminosity);
        source = constant(source, "float", "uRedMultiplier", settings.uploadRedMultiplier);
        source = constant(source, "float", "uGreenMultiplier", settings.uploadGreenMultiplier);
        source = constant(source, "float", "uBlueMultiplier", settings.uploadBlueMultiplier);
        return constant(source, "float", "uColorGradeShadowProtection", settings.uploadColorGradeShadowProtection);
    }

    private static String constant(String source, String type, String name, float... values) {
        String declaration = "uniform " + type + " " + name + ";";
        if (!source.contains(declaration)) return source;
        StringBuilder expression = new StringBuilder("const ").append(type).append(' ').append(name).append(" = ");
        if (values.length > 1) expression.append(type).append('(');
        for (int i = 0; i < values.length; ++i) {
            // GLSL literals cannot represent IEEE exceptional values. Retain the original
            // uniform at this boundary rather than changing its upload semantics.
            if (Float.isNaN(values[i]) || Float.isInfinite(values[i])) return source;
            if (i != 0) expression.append(',');
            expression.append(Float.toString(values[i]));
        }
        if (values.length > 1) expression.append(')');
        return source.replace(declaration, expression.append(';').toString());
    }
}

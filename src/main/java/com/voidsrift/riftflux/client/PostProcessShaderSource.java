package com.voidsrift.riftflux.client;

/** Pure shader generation; flags are bounded render-pass choices, never world or player data. */
final class PostProcessShaderSource {
    static final int GRADE = 1, BLOOM = 2, CELESTIAL = 4, CACHED = 8, EXTRACT = 16,
            ENTITY_MASK = 32, FIVE_TAP = 64, PIXEL_CENTER = 128, ATMOSPHERE = 256,
            FOG_MASK = 512, CLOUD_STARS = 1024, TRIANGLE = 2048;
    static final int ENTITY_0 = 4096, ENTITY_1 = 8192, COMPACT_DEPTH = 16384;
    static final int MASKS_DISABLED = 32768;
    static final int FILTER_ONLY = 65536, PREFILTERED = 131072;
    static final int COMPACT_GRADE = 262144;
    static final int FAST_GAMMA = 524288;
    static final int LINEAR_GRADE = 1048576;
    static final int OPTIMIZED_TRANSFERS = 2097152, CUBIC_GAMMA = 4194304;
    static final int ADDITIVE = 8388608;
    static final int EMPTY_CELESTIAL = 16777216;
    static final int PRUNED_RESOURCES = 33554432;
    static final int NO_MIST = 67108864;
    static final int DISCARD_NEUTRAL = 134217728;
    static final int FUSION = 268435456;
    static final int FOG_REPAIR = 536870912, DIFFUSE_SKY = 1073741824;
    static final int ZERO_BLOOM_THRESHOLD = Integer.MIN_VALUE;

    private PostProcessShaderSource() {}

    /** Removes flags in unreachable branches so equivalent passes share one linked program. */
    static int canonicalKey(int key) {
        if ((key & EXTRACT) == 0) key &= ~ZERO_BLOOM_THRESHOLD;
        if ((key & FOG_REPAIR) != 0) return key & (FOG_REPAIR | TRIANGLE);
        if ((key & (CELESTIAL | EXTRACT | ATMOSPHERE | FOG_MASK)) != (CELESTIAL | EXTRACT | ATMOSPHERE | FOG_MASK)
                && (key & (CELESTIAL | EXTRACT | MASKS_DISABLED | ENTITY_MASK | FILTER_ONLY)) != EXTRACT) key &= ~DIFFUSE_SKY;
        if ((key & FUSION) != 0) return FUSION | TRIANGLE;
        if ((key & EMPTY_CELESTIAL) != 0) return key & (TRIANGLE | EMPTY_CELESTIAL);
        if ((key & (PRUNED_RESOURCES | EXTRACT)) != (PRUNED_RESOURCES | EXTRACT)
                || (key & (CELESTIAL | ENTITY_MASK | ATMOSPHERE)) != 0) key &= ~NO_MIST;
        if ((key & (BLOOM | CACHED)) != (BLOOM | CACHED)
                || (key & (GRADE | EXTRACT | FILTER_ONLY | ENTITY_MASK)) != 0) key &= ~ADDITIVE;
        if ((key & GRADE) == 0 || (key & (EXTRACT | FILTER_ONLY | ENTITY_MASK)) != 0) key &= ~LINEAR_GRADE;
        if ((key & (GRADE | BLOOM)) != (GRADE | BLOOM)) key &= ~COMPACT_GRADE;
        // Compact composition clamps its input; experimental grade-only passes are
        // selected by the renderer only for an owned, normalized RGB8 scene.
        boolean boundedGradeOnly = (key & GRADE) != 0 && (key & (BLOOM | EXTRACT | FILTER_ONLY)) == 0;
        if ((key & COMPACT_GRADE) == 0 && !boundedGradeOnly || (key & EXTRACT) != 0) key &= ~FAST_GAMMA;
        int transferPass = COMPACT_GRADE | PREFILTERED | CACHED;
        if ((key & transferPass) != transferPass
                || (key & (EXTRACT | FILTER_ONLY | ENTITY_MASK | CELESTIAL | ATMOSPHERE)) != 0) {
            key &= ~OPTIMIZED_TRANSFERS;
        }
        if ((key & (OPTIMIZED_TRANSFERS | FAST_GAMMA)) != (OPTIMIZED_TRANSFERS | FAST_GAMMA)) key &= ~CUBIC_GAMMA;
        if ((key & FILTER_ONLY) != 0) return key & (TRIANGLE | FIVE_TAP | FILTER_ONLY | CELESTIAL | PRUNED_RESOURCES) | BLOOM | CACHED;
        if ((key & MASKS_DISABLED) != 0) {
            key &= ~(ATMOSPHERE | FOG_MASK | CLOUD_STARS | ENTITY_0 | ENTITY_1 | COMPACT_DEPTH);
        }
        if ((key & ENTITY_MASK) != 0) return key & (ENTITY_MASK | TRIANGLE);
        if ((key & EXTRACT) == 0 && (key & BLOOM) == 0) return key & (GRADE | TRIANGLE | LINEAR_GRADE | PRUNED_RESOURCES | FAST_GAMMA);
        if ((key & EXTRACT) != 0) {
            key &= ~(GRADE | BLOOM | CACHED | FIVE_TAP);
        } else {
            key &= ~PIXEL_CENTER;
            if ((key & CACHED) != 0) {
                key &= ~(CLOUD_STARS | ENTITY_0 | ENTITY_1 | COMPACT_DEPTH | MASKS_DISABLED);
            }
        }
        if ((key & CELESTIAL) != 0) key &= ~(ENTITY_0 | ENTITY_1 | COMPACT_DEPTH);
        if ((key & ATMOSPHERE) == 0) key &= ~(FOG_MASK | CLOUD_STARS);
        if ((key & (ENTITY_0 | ENTITY_1)) == 0) key &= ~COMPACT_DEPTH;
        int discardPass = CELESTIAL | BLOOM | CACHED | ADDITIVE | ATMOSPHERE;
        if ((key & discardPass) != discardPass || (key & (GRADE | EXTRACT | FILTER_ONLY)) != 0) {
            key &= ~DISCARD_NEUTRAL;
        }
        return key;
    }

    static String vertex(boolean triangle) {
        if (triangle) {
            return "#version 330 core\nout vec2 vTexCoord;\nvoid main() {\n"
                    + "vec2 uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n"
                    + "vTexCoord = uv; gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);\n}\n";
        }
        // The compatibility quad already supplies positions and UVs in [0,1]. No matrix is needed.
        return "#version 120\nvarying vec2 vTexCoord;\nvoid main() {\n"
                + "vTexCoord = gl_MultiTexCoord0.xy; gl_Position = vec4(gl_Vertex.xy * 2.0 - 1.0, 0.0, 1.0);\n}\n";
    }

    static String fragment(int key) {
        key = canonicalKey(key);
        if ((key & FOG_REPAIR) != 0) return PostProcessAtmosphereShader.fragment((key & TRIANGLE) != 0);
        if ((key & FUSION) != 0) return PostProcessPassFusion.fragment();
        if ((key & EMPTY_CELESTIAL) != 0) {
            // Retain the ordinary additive pass's alpha replacement without sampling zero emission.
            return (key & TRIANGLE) != 0
                    ? "#version 330 core\nout vec4 rf_FragColor;\nvoid main(){rf_FragColor=vec4(0.0,0.0,0.0,1.0);}\n"
                    : "#version 120\nvoid main(){gl_FragColor=vec4(0.0,0.0,0.0,1.0);}\n";
        }
        String source = generalFragment();
        if ((key & DIFFUSE_SKY) != 0) {
            source = source.replace("uniform vec3 uCelestialBackground;",
                    "uniform vec3 uCelestialBackground;\nuniform sampler2D uDiffuseSky;");
            source = source.replace("    vec3 raw = sceneSample.rgb;",
                    "    vec3 raw = sceneSample.rgb;\n    vec3 diffuseSky = texture2D(uDiffuseSky, uv).rgb;");
            // Preserve the accepted reference atmosphere's base emission. Only the custom
            // texture's additional background is removed; it must not masquerade as stars.
            source = source.replace("raw = min(raw, uCelestialBackground);", "raw = min(raw, diffuseSky);");
            source = source.replace("vec3 atmosphere = min(raw, uCelestialBackground);", "vec3 atmosphere = min(raw, diffuseSky);");
            source = source.replace("    float bright = max(max(raw.r, raw.g), raw.b);",
                    "    if (uCelestialOnly > 0.5) raw = max(raw - diffuseSky, vec3(0.0)) + min(diffuseSky, uCelestialBackground);\n"
                    + "    float bright = max(max(raw.r, raw.g), raw.b);");
            // World bloom treats open sky as a source. A pack's screen/add layers lift every
            // channel of that source, so the same additive bloom clips the sky to white. Bloom
            // the accepted reference background in its place, plus only detail brighter than
            // the pack's own diffuse sky (sun, moon, stars). Geometry pixels are unchanged.
            source = source.replace("    vec3 surfaceLight = raw;",
                    "    if (depth >= 1.0) raw = max(raw - diffuseSky, vec3(0.0)) + min(diffuseSky, uCelestialBackground);\n"
                    + "    vec3 surfaceLight = raw;");
        }
        source = constant(source, "uMasksDisabled", key, MASKS_DISABLED);
        source = constant(source, "uApplyColorGrade", key, GRADE);
        source = constant(source, "uFastGamma", key, FAST_GAMMA);
        source = constant(source, "uCubicGamma", key, CUBIC_GAMMA);
        source = constant(source, "uApplyBloom", key, BLOOM);
        source = constant(source, "uCelestialOnly", key, CELESTIAL);
        source = constant(source, "uUseBloomTexture", key, CACHED);
        source = constant(source, "uBloomPass", key, EXTRACT);
        source = constant(source, "uEntityMaskRendering", key, ENTITY_MASK);
        source = constant(source, "uFiveTapBloom", key, FIVE_TAP);
        source = constant(source, "uPixelCenterBloomPass", key, PIXEL_CENTER);
        source = constant(source, "uCelestialAtmosphereOnly", key, ATMOSPHERE);
        source = constant(source, "uCelestialFogMask", key, FOG_MASK);
        // Zero threshold still emits light. Specialize only the threshold arithmetic;
        // retain strength, coverage, filtering and the complete star/surface paths.
        if ((key & ZERO_BLOOM_THRESHOLD) != 0) {
            String threshold = (key & CELESTIAL) != 0 ? "uCelestialBloomThreshold" : "uBloomThreshold";
            source = source.replace("uniform float " + threshold + ";",
                    "const float " + threshold + " = 0.0;");
        }
        source = constant(source, "uCloudStarsVisible", key, CLOUD_STARS);
        source = constant(source, "uEntityDepthCompact", key, COMPACT_DEPTH);
        source = source.replace("uniform vec2 uEntityMaskValid;", "const vec2 uEntityMaskValid = vec2("
                + ((key & ENTITY_0) != 0 ? "1.0" : "0.0") + ","
                + ((key & ENTITY_1) != 0 ? "1.0" : "0.0") + ");");
        if ((key & LINEAR_GRADE) != 0) {
            int start = source.indexOf("    vec3 color = gammaTransform(original)");
            int end = source.indexOf("    return mix(original, color, gradeMask);", start);
            source = source.substring(0, start)
                    + "    vec3 powered = gammaTransform(original);\n"
                    + "    vec3 color = (powered * uGradeLinear.x + vec3(luma(powered) * uGradeLinear.y + uGradeLinear.z))"
                    + " * vec3(uRedMultiplier, uGreenMultiplier, uBlueMultiplier);\n"
                    + source.substring(end);
            source = source.replace("float gradeMask = smoothstep(protect * 0.35, max(protect, 0.001), grey);",
                    "float amount = clamp((grey - uGradeShadow.x) * uGradeShadow.y, 0.0, 1.0);\n"
                    + "    float gradeMask = amount * amount * (3.0 - 2.0 * amount);");
            if ((key & OPTIMIZED_TRANSFERS) != 0) {
                source = source.replace("(grey - uGradeShadow.x) * uGradeShadow.y",
                        "dot(original, uGradeShadowLuma.xyz) + uGradeShadowLuma.w");
            }
        }
        if ((key & FILTER_ONLY) != 0) {
            // Keep the blur in linear light. Decode only after the final interpolation.
            source = source.replace("bloom = pow(max(bloom, vec3(0.0)), vec3(1.0 / 2.2));", "");
            source = source.substring(0, source.indexOf("        vec3 color = graded(uv);"))
                    + "        gl_FragColor = vec4(bloom, 1.0); return;\n}\ngl_FragColor=vec4(0.0);\n}\n";
        } else if ((key & PREFILTERED) != 0) {
            int start = source.indexOf("        float activeBloomRadius");
            int end = source.indexOf("        vec3 color = graded(uv);");
            source = source.substring(0, start)
                    + ((key & OPTIMIZED_TRANSFERS) != 0
                            // Keep log2's argument positive on every driver. The floor is far below
                            // output precision; it does not produce visible bloom from a black input.
                            ? "        vec3 bloom = exp2(log2(max(texture2D(uBloomTexture, clamp(uv, vec2(0.0), vec2(1.0))).rgb, vec3(1e-30))) * (1.0 / 2.2) + vec3(uBloomLogStrength));\n"
                            : "        vec3 bloom = pow(max(texture2D(uBloomTexture, clamp(uv, vec2(0.0), vec2(1.0))).rgb, vec3(0.0)), vec3(1.0 / 2.2));\n")
                    + source.substring(end);
            if ((key & OPTIMIZED_TRANSFERS) != 0) {
                // The canonical transfer pass has ordinary, unmasked world bloom only.
                source = source.replace("color += bloom * uApplyBloom * outputBloomStrength * bloomReceiver;",
                        "color += bloom;");
            }
        }
        if ((key & COMPACT_GRADE) != 0) {
            // Preserve bloom-then-grade ordering without a separate full-resolution intermediate.
            source = source.replace("vec3 graded(vec2 uv) {\n    vec3 original = texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0))).rgb;\n",
                    "vec3 gradedColor(vec3 original) {\n")
                    .replace("vec3 bloomSampleAt(vec2 uv) {", "vec3 graded(vec2 uv) { return gradedColor(texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0))).rgb); }\nvec3 bloomSampleAt(vec2 uv) {")
                    .replace("vec3 color = graded(uv);", "vec3 color = texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0))).rgb;")
                    .replace("        gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);",
                            "        color = gradedColor(clamp(color, 0.0, 1.0));\n        gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);");
            if ((key & LINEAR_GRADE) != 0) {
                // Primary fullscreen UVs are inside [0,1]. Keep clamps on offset filter taps.
                source = source.replace("texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0)))", "texture2D(uScene, uv)")
                        .replace("texture2D(uBloomTexture, clamp(uv, vec2(0.0), vec2(1.0)))", "texture2D(uBloomTexture, uv)");
            }
        }
        if ((key & ADDITIVE) != 0) {
            // The normalized destination already holds the ungraded scene. Fixed-function addition
            // supplies that term with the same final [0,1] clamp, without sampling the attachment.
            source = source.replace("graded(uv)", "vec3(0.0)");
            // Both owned bloom-cache implementations use CLAMP_TO_EDGE. Let the sampler perform
            // the same clamping, including offset taps, instead of repeating vector min/max ALU.
            for (String coordinate : new String[] { "uv", "uv + vec2(step1.x, 0.0)",
                    "uv - vec2(step1.x, 0.0)", "uv + vec2(0.0, step1.y)", "uv - vec2(0.0, step1.y)",
                    "uv + step1", "uv - step1", "uv + vec2(step1.x, -step1.y)",
                    "uv + vec2(-step1.x, step1.y)", "uv + vec2(step2.x, 0.0)",
                    "uv - vec2(step2.x, 0.0)", "uv + vec2(0.0, step2.y)", "uv - vec2(0.0, step2.y)" }) {
                source = source.replace("texture2D(uBloomTexture, clamp(" + coordinate + ", vec2(0.0), vec2(1.0)))",
                        "texture2D(uBloomTexture, " + coordinate + ")");
            }
        }
        if ((key & DISCARD_NEUTRAL) != 0) {
            // The caller proves that the preceding world draw established alpha for exactly
            // this coverage. Only exactly zero RGB contributions are omitted; tiny positive
            // values still run through the original root power, filter and blend.
            String zeroReceiver = "            if (bloomReceiver == 0.0) {\n"
                    + "                gl_FragColor = vec4(clamp(vec3(0.0), 0.0, 1.0), 1.0);\n"
                    + "                return;\n            }";
            if (!source.contains(zeroReceiver)) throw new IllegalStateException("Missing zero receiver branch");
            source = source.replace(zeroReceiver, "            if (bloomReceiver == 0.0) discard;");
            String output = "        gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);";
            if (!source.contains(output)) throw new IllegalStateException("Missing celestial bloom output");
            source = source.replace(output, "        if (all(equal(color, vec3(0.0)))) discard;\n" + output);
        }
        if ((key & PRUNED_RESOURCES) != 0) source = PostProcessShaderPruner.prune(source, key);
        if ((key & TRIANGLE) != 0) {
            // Shader conversion below also applies to the compact composition variant.
            source = source.replace("#version 120", "#version 330 core")
                    .replace("varying vec2 vTexCoord;", "in vec2 vTexCoord;\nout vec4 rf_FragColor;")
                    .replace("texture2D(", "texture(").replace("gl_FragColor", "rf_FragColor");
        }
        return source;
    }

    private static String constant(String source, String name, int key, int flag) {
        return source.replace("uniform float " + name + ";", "const float " + name + " = "
                + ((key & flag) != 0 ? "1.0" : "0.0") + ";");
    }

    static String generalFragment() {
        return "#version 120\n" +
                        "uniform sampler2D uScene;\n" +
                        "uniform sampler2D uCelestialSky;\n" +
                        "uniform vec3 uCelestialBackground;\n" +
                        "uniform sampler2D uCloudBeforeDepth;\n" +
                        "uniform sampler2D uCloudAfterDepth;\n" +
                        "uniform float uCloudStarsVisible;\n" +
                        "uniform sampler2D uBloomTexture;\n" +
                        "uniform sampler2D uDepth;\n" +
                        "uniform float uMasksDisabled;\n" +
                        "uniform float uNearPlane;\n" +
                        "uniform float uFarPlane;\n" +
                        "uniform float uProjectionScaleX;\n" +
                        "uniform float uProjectionScaleY;\n" +
                        "uniform float uProjectionOffsetX;\n" +
                        "uniform float uProjectionOffsetY;\n" +
                        "uniform float uProjectionValid;\n" +
                        "uniform float uFogStart;\n" +
                        "uniform float uFogEnd;\n" +
                        "uniform float uFogValid;\n" +
                        "uniform vec4 uMistFog;\n" +
                        "uniform float uMistFogSquared;\n" +
                        "uniform float uMistBloomHaloFix;\n" +
                        "uniform sampler2D uEntityBefore0;\n" +
                        "uniform sampler2D uEntityAfter0;\n" +
                        "uniform sampler2D uEntityBefore1;\n" +
                        "uniform sampler2D uEntityAfter1;\n" +
                        "uniform vec2 uEntityMaskValid;\n" +
                        "uniform float uEntityDepthCompact;\n" +
                        "uniform float uEntityMaskRendering;\n" +
                        "uniform vec2 uTexelSize;\n" +
                        "uniform vec2 uSceneTexelSize;\n" +
                        "uniform vec4 uGradeAffine;\n" +
                        "uniform vec3 uGradeLinear;\n" +
                        "uniform vec2 uGradeShadow;\n" +
                        "uniform vec4 uGradeShadowLuma;\n" +
                        "uniform vec3 uGammaPolynomial;\n" +
                        "uniform float uBloomLogStrength;\n" +
                        "uniform float uCubicGamma;\n" +
                        "uniform float uFastGamma;\n" +
                        "uniform float uSaturation;\n" +
                        "uniform float uVibrancy;\n" +
                        "uniform float uLuminosity;\n" +
                        "uniform float uRedMultiplier;\n" +
                        "uniform float uGreenMultiplier;\n" +
                        "uniform float uBlueMultiplier;\n" +
                        "uniform float uColorGradeShadowProtection;\n" +
                        "uniform float uBloomStrength;\n" +
                        "uniform float uBloomThreshold;\n" +
                        "uniform float uBloomRadius;\n" +
                        "uniform float uCelestialBloomStrength;\n" +
                        "uniform float uCelestialBloomThreshold;\n" +
                        "uniform float uCelestialBloomRadius;\n" +
                        "uniform float uSkyStarBrightness;\n" +
                        "uniform float uSkyStarOnlyGate;\n" +
                        "uniform float uCelestialAtmosphereOnly;\n" +
                        "uniform float uCelestialFogMask;\n" +
                        "uniform float uApplyColorGrade;\n" +
                        "uniform float uApplyBloom;\n" +
                        "uniform float uCelestialOnly;\n" +
                        "uniform float uUseBloomTexture;\n" +
                        "uniform float uBloomPass;\n" +
                        "uniform float uFiveTapBloom;\n" +
                        "uniform float uPixelCenterBloomPass;\n" +
                        "varying vec2 vTexCoord;\n" +
                        "float luma(vec3 color) {\n" +
                        "    return dot(color, vec3(0.2126, 0.7152, 0.0722));\n" +
                        "}\n" +
                        "float linearViewZ(float depth) {\n" +
                        "    float z = depth * 2.0 - 1.0;\n" +
                        "    return (2.0 * uNearPlane * uFarPlane) / max(uFarPlane + uNearPlane - z * (uFarPlane - uNearPlane), 0.000001);\n" +
                        "}\n" +
                        "float radialDistance(float depth, vec2 uv) {\n" +
                        "    vec2 ndc = uv * 2.0 - 1.0;\n" +
                        "    float x = (ndc.x + uProjectionOffsetX) / max(uProjectionScaleX, 0.001);\n" +
                        "    float y = (ndc.y + uProjectionOffsetY) / max(uProjectionScaleY, 0.001);\n" +
                        "    float rayScale = sqrt(1.0 + x * x + y * y);\n" +
                        "    return linearViewZ(depth) * rayScale;\n" +
                        "}\n" +
                        "float celestialDepthMask(float depth, vec2 uv) {\n" +
                        "    if (uProjectionValid < 0.5) return step(0.999999, depth);\n" +
                        "    return smoothstep(linearViewZ(0.9994), linearViewZ(0.99995), radialDistance(depth, uv));\n" +
                        "}\n" +
                        "float fogAmount(float depth, vec2 uv) {\n" +
                        "    if (uFogValid < 0.5 || uProjectionValid < 0.5) return 0.0;\n" +
                        "    float distance = radialDistance(depth, uv);\n" +
                        "    float amount = clamp((distance - uFogStart) / max(uFogEnd - uFogStart, 0.001), 0.0, 1.0);\n" +
                        "    return amount * amount * (3.0 - 2.0 * amount);\n" +
                        "}\n" +
                        // Valid perspective depth is monotonic and radial distance is at least
                        // view Z. At the upper depth edge both scene and sky masks are already
                        // one, so their fog blend needs no reconstruction. Keep the original
                        // arithmetic below the edge and for unsupported projections.
                        "float fogAwareCelestialMask(float depth, vec2 uv) {\n" +
                        "    if (depth >= 0.99995 && uProjectionValid >= 0.5) return 1.0;\n" +
                        "    float sceneMask = celestialDepthMask(depth, uv);\n" +
                        "    float skyMask = celestialDepthMask(1.0, uv);\n" +
                        "    return mix(sceneMask, skyMask, fogAmount(depth, uv));\n" +
                        "}\n" +
                        "vec3 gammaTransform(vec3 original) {\n" +
                        "    vec3 x = max(original, vec3(0.0));\n" +
                        "    if (uCubicGamma > 0.5) {\n" +
                        "        return x * (uGammaPolynomial.x + x * (uGammaPolynomial.y + x * uGammaPolynomial.z));\n" +
                        "    }\n" +
                        "    if (uFastGamma > 0.5) {\n" +
                        "        vec3 t = log2(max(x, vec3(0.00000001))) * uGradeAffine.w;\n" +
                        "        return x * (vec3(1.0) + t * (vec3(1.0) + 0.5 * t));\n" +
                        "    }\n" +
                        "    return pow(x, vec3(uGradeAffine.z));\n" +
                        "}\n" +
                        "vec3 graded(vec2 uv) {\n" +
                        "    vec3 original = texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0))).rgb;\n" +
                        "    if (uApplyColorGrade <= 0.5) {\n" +
                        "        return original;\n" +
                        "    }\n" +
                        "    float grey = luma(original);\n" +
                        "    float protect = clamp(uColorGradeShadowProtection, 0.0, 1.0);\n" +
                        "    float gradeMask = smoothstep(protect * 0.35, max(protect, 0.001), grey);\n" +
                        // A zero mask returns the ungraded input; avoid the powers and colour transforms entirely.
                        "    if (gradeMask <= 0.0) return original;\n" +
                        "    vec3 color = gammaTransform(original) * uGradeAffine.x + vec3(uGradeAffine.y);\n" +
                        "    if (abs(uSaturation) > 0.00001) {\n" +
                        "        color = mix(vec3(luma(color)), color, 1.0 + uSaturation);\n" +
                        "    }\n" +
                        "    if (abs(uVibrancy) > 0.00001) {\n" +
                        "        float chroma = max(max(color.r, color.g), color.b) - min(min(color.r, color.g), color.b);\n" +
                        "        float vibrancyScale = max(0.0, 1.0 + uVibrancy * (1.0 - clamp(chroma, 0.0, 1.0)));\n" +
                        "        color = mix(vec3(luma(color)), color, vibrancyScale);\n" +
                        "    }\n" +
                        "    if (abs(uLuminosity) > 0.00001) {\n" +
                        "        color = uLuminosity > 0.0 ? mix(color, vec3(1.0), uLuminosity) : mix(color, vec3(0.0), -uLuminosity);\n" +
                        "    }\n" +
                        "    color *= vec3(uRedMultiplier, uGreenMultiplier, uBlueMultiplier);\n" +
                        "    return mix(original, color, gradeMask);\n" +
                        "}\n" +
                        "vec3 bloomSampleAt(vec2 uv) {\n" +
                        "    if (uCelestialAtmosphereOnly > 0.5) uv = clamp(uv, uSceneTexelSize * 0.5, vec2(1.0) - uSceneTexelSize * 0.5);\n" +
                        "    vec4 sceneSample = texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0)));\n" +
                        "    vec3 raw = sceneSample.rgb;\n" +
                        // Keep the atmosphere mask's fog coverage, but exclude celestial point detail
                        // at geometry depth. A fogged solid surface must receive sky background colour,
                        // rather than using the bright star behind that surface as its emission limit.
                        "    if (uCelestialAtmosphereOnly > 0.5) {\n" +
                        "        float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        "        bool cloudSky = uCloudStarsVisible > 0.5 && texture2D(uCloudBeforeDepth, uv).r == 1.0 && texture2D(uCloudAfterDepth, uv).r == depth;\n" +
                        "        if (depth < 1.0 && !cloudSky) raw = min(raw, uCelestialBackground);\n" +
                        "        else if (uCelestialFogMask > 0.5) raw = min(raw, texture2D(uCelestialSky, clamp(uv, vec2(0.0), vec2(1.0))).rgb);\n" +
                        // Keep the ordinary star-free atmospheric source intact.
                        // Only the additional point light restored through clouds
                        // is gated; suppressing the whole source removes cloud fog.
                        "        if (uCelestialFogMask > 0.5 && cloudSky && depth < 1.0) { vec3 sky = texture2D(uCelestialSky, uv).rgb; vec3 atmosphere = min(raw, uCelestialBackground); raw = atmosphere + max(raw - atmosphere, vec3(0.0)) * smoothstep(0.15, 0.5, max(sky.r, max(sky.g, sky.b))); }\n" +
                        "    }\n" +
                        // The configured night background is not a light source.
                        // Extract only emission above it; the scene still retains
                        // the background itself, including its normal colour grading.
                        "    float bright = max(max(raw.r, raw.g), raw.b);\n" +
                        "    if (uCelestialOnly > 0.5) {\n" +
                        "        float blueLead = raw.b - max(raw.r, raw.g);\n" +
                        "        float notBlueSky = 1.0 - smoothstep(0.03, 0.18, blueLead);\n" +
                        "        float warmOrWhite = smoothstep(-0.12, 0.18, raw.r - raw.b) * smoothstep(-0.12, 0.18, raw.g - raw.b);\n" +
                        "        float starVisibility = smoothstep(0.04, 0.22, uSkyStarBrightness) * uSkyStarOnlyGate;\n" +
                        "        float starMask = smoothstep(0.006, 0.09, bright) * mix(warmOrWhite, 1.0, starVisibility) * mix(starVisibility, 1.0, uCelestialBloomThreshold);\n" +
                        "        float broadThreshold = mix(1.05, 0.48, uCelestialBloomThreshold);\n" +
                        "        float broadMask = smoothstep(broadThreshold, 1.0, bright) * mix(notBlueSky, 1.0, uCelestialBloomThreshold) * warmOrWhite;\n" +
                        "        float celestialMask = max(starMask, broadMask * uCelestialBloomThreshold);\n" +
                        // A zero emitter stays zero after coverage and filtering. Avoid the depth/fog
                        // reconstruction for these pixels without changing the atmosphere receiver.
                        "        if (celestialMask <= 0.0) return vec3(0.0);\n" +
                        "        vec3 celestialBloom = clamp(raw * celestialMask * uCelestialBloomStrength, vec3(0.0), vec3(1.0));\n" +
                        "        if (uCelestialAtmosphereOnly > 0.5) {\n" +
                        "            float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        // The blur output takes a 1/2.2 power. Encode coverage in that same domain
                        // so faint mask coverage is not amplified into a bright rim.
                        "            float coverage = mix(1.0, fogAwareCelestialMask(depth, uv), uCelestialFogMask);\n" +
                        "            celestialBloom *= pow(coverage, 2.2);\n" +
                        "        }\n" +
                        "        return celestialBloom;\n" +
                        "    }\n" +
                        "    float depth = 1.0;\n" +
                        "    if (uMasksDisabled < 0.5) depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        "    float closeAmount = 1.0 - smoothstep(0.985, 0.9998, depth);\n" +
                        // Only pixels still occupied by an entity are excluded. A later
                        // tile entity or opaque cloud with different depth keeps its bloom.
                        "    if (uEntityMaskValid.x > 0.5) {\n" +
                        "        float before = uEntityDepthCompact > 0.5 ? 1.0 : texture2D(uEntityBefore0, uv).r;\n" +
                        "        float after = texture2D(uEntityAfter0, uv).r;\n" +
                        "        if (after < before && abs(depth - after) < 0.00000012) return vec3(0.0);\n" +
                        "    }\n" +
                        "    if (uEntityMaskValid.y > 0.5) {\n" +
                        "        float before = uEntityDepthCompact > 0.5 ? 1.0 : texture2D(uEntityBefore1, uv).r;\n" +
                        "        float after = texture2D(uEntityAfter1, uv).r;\n" +
                        "        if (after < before && abs(depth - after) < 0.00000012) return vec3(0.0);\n" +
                        "    }\n" +
                        "    closeAmount = closeAmount * closeAmount * (3.0 - 2.0 * closeAmount);\n" +
                        "    float depthBoost = mix(1.0, 7.0, closeAmount);\n" +
                        "    vec3 surfaceLight = raw;\n" +
                        "    if (uMasksDisabled < 0.5 && uMistFog.a > 0.0 && uProjectionValid > 0.5) {\n" +
                        // Bloom through mist is excess radiance over the atmosphere.
                        // Subtracting only scattered fog leaves ordinary lit surfaces
                        // as bright-pass sources, even when they are darker than the
                        // surrounding daytime mist. The proximity boost then gives
                        // those silhouettes a white halo. Positive contrast retains
                        // lights brighter than the mist without blooming its albedo.
                        "        if (uMistBloomHaloFix > 0.5) {\n" +
                        "            surfaceLight = max(raw - uMistFog.rgb, vec3(0.0));\n" +
                        "        } else {\n" +
                        "            float opticalDepth = radialDistance(depth, uv) * uMistFog.a;\n" +
                        "            float visibility = exp(-mix(opticalDepth, opticalDepth * opticalDepth, uMistFogSquared));\n" +
                        "            surfaceLight = max(raw - uMistFog.rgb * (1.0 - visibility), vec3(0.0));\n" +
                        "        }\n" +
                        "    }\n" +
                        "    float surfaceBright = max(max(surfaceLight.r, surfaceLight.g), surfaceLight.b);\n" +
                        // Neither proximity nor marker scaling can create emission below the threshold.
                        "    if (surfaceBright <= uBloomThreshold) return vec3(0.0);\n" +
                        "    float surfaceGate = smoothstep(uBloomThreshold, 1.0, surfaceBright);\n" +
                        "    vec3 surfaceExcess = max(surfaceLight - vec3(uBloomThreshold), vec3(0.0)) / max(1.0 - uBloomThreshold, 0.001);\n" +
                        "    vec3 normalBloom = surfaceExcess * surfaceExcess * surfaceGate * surfaceGate * depthBoost;\n" +
                        "    vec3 normalLinear = pow(clamp(normalBloom, vec3(0.0), vec3(1.0)), vec3(2.2));\n" +
                        "    float highlightMarker = step(0.015, sceneSample.a) * (1.0 - step(0.125, sceneSample.a));\n" +
                        "    float highlightBloomScale = clamp((sceneSample.a - 0.02) / 0.10, 0.0, 1.0);\n" +
                        "    float sourceBloomScale = mix(1.0, highlightBloomScale, highlightMarker);\n" +
                        "    return clamp(normalLinear * sourceBloomScale, vec3(0.0), vec3(1.0));\n" +
                        "}\n" +
                        // Interpolate bloom after extracting it at matching color/depth pixel centers.
                        // Sampling filtered color against nearest depth mixes fog/sky colour
                        // with foreground depth and amplifies it into bright geometry rims.
                        "vec3 bloomSample(vec2 uv) {\n" +
                        "    vec2 pixel = clamp(uv, vec2(0.0), vec2(1.0)) / uSceneTexelSize - vec2(0.5);\n" +
                        "    vec2 fraction = fract(pixel);\n" +
                        "    vec2 origin = (floor(pixel) + vec2(0.5)) * uSceneTexelSize;\n" +
                        "    vec3 bottom = mix(bloomSampleAt(origin), bloomSampleAt(origin + vec2(uSceneTexelSize.x, 0.0)), fraction.x);\n" +
                        "    vec3 top = mix(bloomSampleAt(origin + vec2(0.0, uSceneTexelSize.y)), bloomSampleAt(origin + uSceneTexelSize), fraction.x);\n" +
                        "    return mix(bottom, top, fraction.y);\n" +
                        "}\n" +
                        "vec3 filterTap(vec2 uv) {\n" +
                        "    return uUseBloomTexture > 0.5 ? texture2D(uBloomTexture, clamp(uv, vec2(0.0), vec2(1.0))).rgb : bloomSample(uv);\n" +
                        "}\n" +
                        "void main() {\n" +
                        "    vec2 uv = vTexCoord;\n" +
                        "    if (uEntityMaskRendering > 0.5) {\n" +
                        "        float before = texture2D(uEntityBefore0, uv).r;\n" +
                        "        float after = texture2D(uDepth, uv).r;\n" +
                        "        gl_FragColor = vec4(after < before ? after : 1.0);\n" +
                        "        return;\n" +
                        "    }\n" +
                        "    if (uBloomPass > 0.5) {\n" +
                        "        if (uPixelCenterBloomPass > 0.5) {\n" +
                        "            gl_FragColor = vec4(bloomSampleAt(gl_FragCoord.xy * uSceneTexelSize), 1.0);\n" +
                        "            return;\n" +
                        "        }\n" +
                        "        gl_FragColor = vec4(bloomSample(uv), 1.0);\n" +
                        "        return;\n" +
                        "    }\n" +
                        "    if (uApplyBloom > 0.5) {\n" +
                        "        float bloomReceiver = 1.0;\n" +
                        "        if (uCelestialAtmosphereOnly > 0.5) {\n" +
                        "            float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        // Evaluate the existing receiver before filtering. A zero receiver discards
                        // every bloom tap; return the same base colour without evaluating those taps.
                        "            bloomReceiver = mix(1.0, fogAwareCelestialMask(depth, uv), uCelestialFogMask);\n" +
                        "            if (bloomReceiver == 0.0) {\n" +
                        "                gl_FragColor = vec4(clamp(graded(uv), 0.0, 1.0), 1.0);\n" +
                        "                return;\n" +
                        "            }\n" +
                        "        }\n" +
                        "        float activeBloomRadius = mix(uBloomRadius, uCelestialBloomRadius, uCelestialOnly);\n" +
                        "        vec2 step1 = uTexelSize * max(activeBloomRadius, 0.25);\n" +
                        "        vec2 step2 = step1 * 2.0;\n" +
                        "        vec3 bloom;\n" +
                        // The original kernel has weight 1 and variance 0.8 * radius^2 per axis.
                        // Four diagonal taps at sqrt(0.8 / 0.88) preserve both, with a different halo footprint.
                        "        if (uFiveTapBloom > 0.5) {\n" +
                        "            vec2 offset = step1 * 0.953462589;\n" +
                        "            bloom = filterTap(uv) * 0.12;\n" +
                        "            bloom += filterTap(uv + offset) * 0.22;\n" +
                        "            bloom += filterTap(uv - offset) * 0.22;\n" +
                        "            bloom += filterTap(uv + vec2(offset.x, -offset.y)) * 0.22;\n" +
                        "            bloom += filterTap(uv + vec2(-offset.x, offset.y)) * 0.22;\n" +
                        "            bloom = pow(max(bloom, vec3(0.0)), vec3(1.0 / 2.2));\n" +
                        "        } else if (uUseBloomTexture > 0.5) {\n" +
                        "            bloom = texture2D(uBloomTexture, clamp(uv, vec2(0.0), vec2(1.0))).rgb * 0.12;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(step1.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(step1.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(0.0, step1.y), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(0.0, step1.y), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + step1, vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - step1, vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(step1.x, -step1.y), vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(-step1.x, step1.y), vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(step2.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(step2.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(0.0, step2.y), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(0.0, step2.y), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom = pow(max(bloom, vec3(0.0)), vec3(1.0 / 2.2));\n" +
                        "        } else {\n" +
                        "            bloom = bloomSample(uv) * 0.12;\n" +
                        "            bloom += bloomSample(uv + vec2(step1.x, 0.0)) * 0.11;\n" +
                        "            bloom += bloomSample(uv - vec2(step1.x, 0.0)) * 0.11;\n" +
                        "            bloom += bloomSample(uv + vec2(0.0, step1.y)) * 0.11;\n" +
                        "            bloom += bloomSample(uv - vec2(0.0, step1.y)) * 0.11;\n" +
                        "            bloom += bloomSample(uv + step1) * 0.075;\n" +
                        "            bloom += bloomSample(uv - step1) * 0.075;\n" +
                        "            bloom += bloomSample(uv + vec2(step1.x, -step1.y)) * 0.075;\n" +
                        "            bloom += bloomSample(uv + vec2(-step1.x, step1.y)) * 0.075;\n" +
                        "            bloom += bloomSample(uv + vec2(step2.x, 0.0)) * 0.035;\n" +
                        "            bloom += bloomSample(uv - vec2(step2.x, 0.0)) * 0.035;\n" +
                        "            bloom += bloomSample(uv + vec2(0.0, step2.y)) * 0.035;\n" +
                        "            bloom += bloomSample(uv - vec2(0.0, step2.y)) * 0.035;\n" +
                        "            bloom = pow(max(bloom, vec3(0.0)), vec3(1.0 / 2.2));\n" +
                        "        }\n" +
                        "        vec3 color = graded(uv);\n" +
                        "        float outputBloomStrength = mix(uBloomStrength * 0.22, 1.15, uCelestialOnly);\n" +
                        "        color += bloom * uApplyBloom * outputBloomStrength * bloomReceiver;\n" +
                        "        gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);\n" +
                        "        return;\n" +
                        "    }\n" +
                        "    gl_FragColor = vec4(clamp(graded(uv), 0.0, 1.0), 1.0);\n" +
                        "}\n";
    }
}

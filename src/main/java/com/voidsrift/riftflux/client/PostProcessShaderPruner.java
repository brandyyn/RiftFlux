package com.voidsrift.riftflux.client;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** One-time specialization of our generated GLSL, independent of driver dead-resource elimination. */
final class PostProcessShaderPruner {
    private static final Pattern FUNCTION = Pattern.compile(
            "(?m)^(?:void|float|vec[234])\\s+(\\w+)\\s*\\([^;{}]*\\)\\s*\\{");
    private static final Pattern UNIFORM = Pattern.compile("(?m)^uniform[ \\t]+\\w+[ \\t]+(\\w+)[ \\t]*;[ \\t]*$");

    private PostProcessShaderPruner() {}

    static String prune(String source, int key) {
        boolean extraction = (key & PostProcessShaderSource.EXTRACT) != 0;
        boolean ordinary = (key & (PostProcessShaderSource.CELESTIAL | PostProcessShaderSource.ATMOSPHERE
                | PostProcessShaderSource.ENTITY_MASK)) == 0;
        // Constant-disabled gamma implementations must not retain numeric uniforms in
        // explicit backends merely because their declarations occur in a live function.
        if ((key & PostProcessShaderSource.CUBIC_GAMMA) == 0) {
            source = removeBlock(source, "if (uCubicGamma > 0.5) {");
        }
        if ((key & PostProcessShaderSource.FAST_GAMMA) == 0) {
            source = removeBlock(source, "if (uFastGamma > 0.5) {");
        }
        if ((key & PostProcessShaderSource.LINEAR_GRADE) != 0) {
            // Linear grading uses uGradeShadow, which already includes this protection.
            source = source.replace("    float protect = clamp(uColorGradeShadowProtection, 0.0, 1.0);\n", "");
        }
        if ((key & (PostProcessShaderSource.BLOOM | PostProcessShaderSource.EXTRACT
                | PostProcessShaderSource.ENTITY_MASK)) == 0) {
            source = replaceMain(source, "void main() {\n    gl_FragColor = vec4(clamp(graded(vTexCoord), 0.0, 1.0), 1.0);\n}\n");
        } else if ((key & PostProcessShaderSource.CELESTIAL) != 0 && extraction) {
            // Celestial emission returns before ordinary surface/entity extraction. A constant
            // return alone does not remove those sampler declarations from Vulkan's interface.
            int start = source.indexOf("vec3 bloomSampleAt(vec2 uv) {");
            int celestial = source.indexOf("    if (uCelestialOnly > 0.5) {", start);
            if (start < 0 || celestial < 0) throw new IllegalStateException("Missing generated celestial extraction");
            String emitter = source.substring(start, celestial)
                    + block(source, "if (uCelestialOnly > 0.5) {") + "}\n";
            if ((key & PostProcessShaderSource.ATMOSPHERE) == 0) {
                emitter = removeBlock(emitter, "if (uCelestialAtmosphereOnly > 0.5) {");
                emitter = emitter.replace("    if (uCelestialAtmosphereOnly > 0.5) uv = clamp(uv, uSceneTexelSize * 0.5, vec2(1.0) - uSceneTexelSize * 0.5);\n", "");
            }
            if ((key & PostProcessShaderSource.CLOUD_STARS) == 0) {
                emitter = emitter.replace("bool cloudSky = uCloudStarsVisible > 0.5 && texture2D(uCloudBeforeDepth, uv).r == 1.0 && texture2D(uCloudAfterDepth, uv).r == depth;",
                        "bool cloudSky = false;");
            }
            if ((key & PostProcessShaderSource.ATMOSPHERE) != 0
                    && (key & PostProcessShaderSource.FOG_MASK) == 0) {
                // Keep geometry/cloud classification, but remove the disabled fog receiver
                // and sky-image dependency from Vulkan's explicit resource interface.
                emitter = emitter.replace("else if (uCelestialFogMask > 0.5) raw = min(raw, texture2D(uCelestialSky, clamp(uv, vec2(0.0), vec2(1.0))).rgb);", "");
                emitter = removeBlock(emitter, "if (uCelestialFogMask > 0.5 && cloudSky && depth < 1.0) {");
                emitter = emitter.replace("        if (uCelestialAtmosphereOnly > 0.5) {\n"
                        + "            float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n"
                        + "            float coverage = mix(1.0, fogAwareCelestialMask(depth, uv), uCelestialFogMask);\n"
                        + "            celestialBloom *= pow(coverage, 2.2);\n"
                        + "        }\n", "");
            }
            source = replaceFunction(source, "vec3 bloomSampleAt(vec2 uv) {", emitter);
            source = replaceMain(source, "void main() {\n    gl_FragColor = vec4("
                    + ((key & PostProcessShaderSource.PIXEL_CENTER) != 0
                        ? "bloomSampleAt(gl_FragCoord.xy * uSceneTexelSize)"
                        : (key & PostProcessShaderSource.SINGLE_CELESTIAL_SAMPLE) != 0
                            ? "bloomSampleAt(vTexCoord)" : "bloomSample(vTexCoord)")
                    + ", 1.0);\n}\n");
        } else if (ordinary && extraction) {
            source = removeBlock(source, "if (uCelestialAtmosphereOnly > 0.5) {");
            source = removeBlock(source, "if (uCelestialOnly > 0.5) {");
            source = source.replace("    if (uCelestialAtmosphereOnly > 0.5) uv = clamp(uv, uSceneTexelSize * 0.5, vec2(1.0) - uSceneTexelSize * 0.5);\n", "");
            if ((key & PostProcessShaderSource.ENTITY_0) == 0) source = removeBlock(source, "if (uEntityMaskValid.x > 0.5) {");
            if ((key & PostProcessShaderSource.ENTITY_1) == 0) source = removeBlock(source, "if (uEntityMaskValid.y > 0.5) {");
            if ((key & PostProcessShaderSource.MASKS_DISABLED) != 0) {
                // Vulkan reflects declarations even under this constant-disabled conditional.
                // An unmasked extraction must not bind or transition the world depth image.
                source = source.replace("    if (uMasksDisabled < 0.5) depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n", "");
                // Owned scene targets use CLAMP_TO_EDGE; omit redundant UV clamp ALU in unmasked extraction.
                source = source.replace("vec4 sceneSample = texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0)));",
                        "vec4 sceneSample = texture2D(uScene, uv);");
                source = source.replace("vec2 pixel = clamp(uv, vec2(0.0), vec2(1.0)) / uSceneTexelSize - vec2(0.5);",
                        "vec2 pixel = uv / uSceneTexelSize - vec2(0.5);");
            }
            if ((key & (PostProcessShaderSource.NO_MIST | PostProcessShaderSource.MASKS_DISABLED)) != 0) {
                source = removeBlock(source, "if (uMasksDisabled < 0.5 && uMistFog.a != 0.0 && uProjectionValid > 0.5) {");
            }
            source = replaceMain(source, "void main() {\n    gl_FragColor = vec4("
                    + ((key & PostProcessShaderSource.PIXEL_CENTER) != 0
                        ? "bloomSampleAt(gl_FragCoord.xy * uSceneTexelSize)" : "bloomSample(vTexCoord)")
                    + ", 1.0);\n}\n");
        } else if (ordinary && (key & (PostProcessShaderSource.GRADE | PostProcessShaderSource.BLOOM
                | PostProcessShaderSource.PREFILTERED)) == (PostProcessShaderSource.GRADE
                | PostProcessShaderSource.BLOOM | PostProcessShaderSource.PREFILTERED)) {
            // Cached combined composition needs only its scene and filtered bloom. Keep the
            // existing grading order and calculations, including compact bloom-then-grade.
            String body = block(source, "if (uApplyBloom > 0.5) {");
            body = removeBlock(body, "if (uCelestialAtmosphereOnly > 0.5) {");
            source = replaceMain(source, "void main() {\n    vec2 uv = vTexCoord;\n" + body + "}\n");
        } else if ((ordinary || (key & PostProcessShaderSource.CELESTIAL) != 0)
                && ((key & (PostProcessShaderSource.ADDITIVE | PostProcessShaderSource.FILTER_ONLY)) != 0
                || (key & (PostProcessShaderSource.BLOOM | PostProcessShaderSource.CACHED | PostProcessShaderSource.GRADE))
                    == (PostProcessShaderSource.BLOOM | PostProcessShaderSource.CACHED))) {
            boolean prefiltered = (key & PostProcessShaderSource.PREFILTERED) != 0;
            boolean filterOnly = (key & PostProcessShaderSource.FILTER_ONLY) != 0;
            boolean additive = (key & PostProcessShaderSource.ADDITIVE) != 0;
            boolean celestial = (key & PostProcessShaderSource.CELESTIAL) != 0;
            String filter;
            if (prefiltered) {
                int start = source.indexOf("        vec3 bloom = ");
                int end = source.indexOf("        vec3 color = ", start);
                if (start < 0 || end < 0) throw new IllegalStateException("Missing generated prefiltered bloom");
                filter = source.substring(start, end);
            } else {
                filter = "    vec3 bloom;\n" + block(source, (key & PostProcessShaderSource.FIVE_TAP) != 0
                        ? "if (uFiveTapBloom > 0.5) {" : "else if (uUseBloomTexture > 0.5) {");
            }
            if ((key & PostProcessShaderSource.FIVE_TAP) != 0) {
                source = replaceFunction(source, "vec3 filterTap(vec2 uv) {",
                        "vec3 filterTap(vec2 uv) { return texture2D(uBloomTexture, clamp(uv, vec2(0.0), vec2(1.0))).rgb; }");
            }
            String tail;
            if (filterOnly) {
                tail = "    gl_FragColor = vec4(bloom, 1.0);\n";
            } else {
                if (!additive) {
                    // Ordinary cached composition reads the ungraded scene as well as bloom.
                    // Remove the unreachable grading implementation and its explicit resources.
                    source = replaceFunction(source, "vec3 graded(vec2 uv) {",
                            "vec3 graded(vec2 uv) { return texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0))).rgb; }");
                }
                int tailStart = source.indexOf(additive
                        ? "        vec3 color = vec3(0.0);" : "        vec3 color = graded(uv);");
                int tailEnd = source.indexOf("        return;", tailStart);
                if (tailStart < 0 || tailEnd < 0) throw new IllegalStateException("Missing generated bloom tail");
                tail = source.substring(tailStart, tailEnd);
            }
            source = replaceMain(source, "void main() {\n    vec2 uv = vTexCoord;\n"
                    + "    float bloomReceiver = 1.0;\n"
                    + ((key & (PostProcessShaderSource.ATMOSPHERE | PostProcessShaderSource.FOG_MASK))
                            == (PostProcessShaderSource.ATMOSPHERE | PostProcessShaderSource.FOG_MASK) && !filterOnly
                        ? "    {\n" + block(source.substring(source.indexOf("void main()")),
                            "if (uCelestialAtmosphereOnly > 0.5) {") + "    }\n" : "")
                    + (prefiltered ? "" : "    float activeBloomRadius = "
                        + (celestial ? "uCelestialBloomRadius" : "uBloomRadius") + ";\n"
                        + "    vec2 step1 = uTexelSize * max(activeBloomRadius, 0.25);\n"
                        + "    vec2 step2 = step1 * 2.0;\n") + filter + tail + "}\n");
        } else {
            // Other paths retain their existing source until their resource dependencies are specialized.
            return source;
        }
        if ((key & PostProcessShaderSource.OPTIMIZED_TRANSFERS) != 0) {
            // This transfer already includes strength in uBloomLogStrength. Leaving the
            // unused local keeps a numeric uniform visible to Vulkan's explicit interface.
            source = source.replace("        float outputBloomStrength = mix(uBloomStrength * 0.22, 1.15, uCelestialOnly);\n", "");
        }
        if (ordinary || (key & PostProcessShaderSource.FILTER_ONLY) != 0) {
            // Every cached bloom texture is owned here and uses CLAMP_TO_EDGE. Let
            // the sampler clamp offset taps instead of repeating it in the fragment ALU.
            source = source.replaceAll("texture2D\\(uBloomTexture, clamp\\(([^\\n]*?), vec2\\(0\\.0\\), vec2\\(1\\.0\\)\\)\\)",
                    "texture2D(uBloomTexture, $1)");
        }
        return removeUnusedUniforms(removeUnreachableFunctions(source));
    }

    private static int closingBrace(String source, int opening) {
        int depth = 1;
        for (int i = opening + 1; i < source.length(); ++i) {
            char c = source.charAt(i);
            if (c == '{') ++depth;
            else if (c == '}' && --depth == 0) return i;
        }
        throw new IllegalStateException("Unbalanced generated shader");
    }

    private static String block(String source, String marker) {
        int start = source.indexOf(marker);
        if (start < 0) throw new IllegalStateException("Missing generated shader block: " + marker);
        int open = source.indexOf('{', start);
        return source.substring(open + 1, closingBrace(source, open));
    }

    private static String removeBlock(String source, String marker) {
        int start;
        while ((start = source.indexOf(marker)) >= 0) {
            int end = closingBrace(source, source.indexOf('{', start));
            source = source.substring(0, start) + source.substring(end + 1);
        }
        return source;
    }

    private static String replaceFunction(String source, String marker, String replacement) {
        int start = source.indexOf(marker);
        if (start < 0) throw new IllegalStateException("Missing generated shader function: " + marker);
        return source.substring(0, start) + replacement
                + source.substring(closingBrace(source, source.indexOf('{', start)) + 1);
    }

    private static String replaceMain(String source, String main) {
        return replaceFunction(source, "void main() {", main);
    }

    private static String removeUnreachableFunctions(String source) {
        List<Function> functions = new ArrayList<Function>();
        Matcher matcher = FUNCTION.matcher(source);
        while (matcher.find()) {
            int end = closingBrace(source, source.indexOf('{', matcher.start())) + 1;
            functions.add(new Function(matcher.group(1), matcher.start(), end, source.substring(matcher.end(), end)));
        }
        boolean changed;
        do {
            changed = false;
            for (Function caller : functions) if (caller.live) {
                for (Function callee : functions) if (!callee.live
                        && Pattern.compile("\\b" + callee.name + "[ \\t]*\\(").matcher(caller.body).find()) {
                    callee.live = true;
                    changed = true;
                }
            }
        } while (changed);
        StringBuilder result = new StringBuilder(source);
        for (int i = functions.size() - 1; i >= 0; --i) {
            Function function = functions.get(i);
            if (!function.live) result.delete(function.start, function.end);
        }
        return result.toString();
    }

    private static String removeUnusedUniforms(String source) {
        Matcher declaration = UNIFORM.matcher(source);
        StringBuffer result = new StringBuffer();
        while (declaration.find()) {
            Matcher uses = Pattern.compile("\\b" + declaration.group(1) + "\\b").matcher(source);
            uses.find();
            if (!uses.find()) declaration.appendReplacement(result, "");
        }
        declaration.appendTail(result);
        return result.toString();
    }

    private static final class Function {
        final String name, body;
        final int start, end;
        boolean live;
        Function(String name, int start, int end, String body) {
            this.name = name; this.start = start; this.end = end; this.body = body;
            live = "main".equals(name);
        }
    }
}

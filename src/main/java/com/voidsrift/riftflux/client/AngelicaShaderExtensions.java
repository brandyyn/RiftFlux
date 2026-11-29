package com.voidsrift.riftflux.client;

/** Adds RiftFlux effects without replacing the renderer's version-specific shader implementation. */
public final class AngelicaShaderExtensions {
    private AngelicaShaderExtensions() {}

    public static String terrainVertex(String source) {
        source = beforeMain(source, "out vec3 v_RiftFluxCameraRelativePosition;\n");
        int end = source.lastIndexOf('}');
        if (end < 0 || source.indexOf("vec3 position =") < 0) {
            throw new IllegalArgumentException("Unsupported terrain vertex shader: missing model-space position");
        }
        // Leave gl_Position and its invariant qualifier untouched. Solid/cutout passes must agree exactly.
        return source.substring(0, end)
                + "    v_RiftFluxCameraRelativePosition = (u_ModelViewMatrix * vec4(position, 1.0)).xyz;\n"
                + source.substring(end);
    }

    public static String terrainFragment(String source) {
        source = beforeMain(source, "in vec3 v_RiftFluxCameraRelativePosition;\nuniform float u_RiftFluxCutawayRadius;\n");
        int body = mainBody(source);
        // A squared comparison avoids a square root on every terrain fragment in photo mode.
        return source.substring(0, body)
                + "\n    if (u_RiftFluxCutawayRadius > 0.0 && dot(v_RiftFluxCameraRelativePosition, "
                + "v_RiftFluxCameraRelativePosition) < u_RiftFluxCutawayRadius * u_RiftFluxCutawayRadius) discard;\n"
                + source.substring(body);
    }

    public static String cloudFragment(String source) {
        if (com.voidsrift.riftflux.ModConfig.enablePostProcessing
                && com.voidsrift.riftflux.ModConfig.enablePostProcessMasks
                && com.voidsrift.riftflux.ModConfig.enablePostProcessCelestialAtmosphereMask) {
            final String fog = "color.rgb = applyCloudFog(color.rgb, v_EyePos);";
            if (!source.contains(fog)) throw new IllegalArgumentException("Unsupported cloud fog expression");
            source = source.replace(fog, "color.rgb = riftfluxDiffuseCloudFog(color.rgb, v_EyePos);");
            source = beforeMain(source,
                    "uniform bool u_RiftFluxDiffuseFog;\n"
                    + "uniform sampler2D u_RiftFluxDiffuseSky;\n"
                    + "uniform vec2 u_RiftFluxDiffuseSize, u_RiftFluxFogTreatment;\n"
                    + "vec3 riftfluxDiffuseCloudFog(vec3 color, vec3 eyePos) {\n"
                    + " if (!u_RiftFluxDiffuseFog) return applyCloudFog(color, eyePos);\n"
                    + " if (!u_FogEnabled) return color;\n"
                    + " float distance = length(eyePos); float visibility;\n"
                    + " if (u_FogParams.w == 0.0) visibility = clamp(distance*u_FogParams.x+u_FogParams.y,0.0,1.0);\n"
                    + " else if (u_FogParams.w == 1.0) visibility = exp(-u_FogParams.z*distance);\n"
                    + " else { float d=u_FogParams.z*distance; visibility=exp(-d*d); }\n"
                    + " vec3 sky=texture(u_RiftFluxDiffuseSky,gl_FragCoord.xy/u_RiftFluxDiffuseSize).rgb;\n"
                    + " vec3 target=mix(sky,vec3(dot(sky,vec3(0.299,0.587,0.114))),u_RiftFluxFogTreatment.x)*(1.0-u_RiftFluxFogTreatment.y);\n"
                    + " return mix(target,color,clamp(visibility,0.0,1.0));\n}\n");
        }
        source = beforeMain(source, "uniform float u_Opacity;\nuniform bool u_KeepStarBrightness;\n"
                + "uniform sampler2D u_CloudScene;\nuniform sampler2D u_CloudDepth;\n"
                + "uniform vec2 u_SceneSize;\nuniform vec3 u_SkyBackground;\n");
        final String output = "fragColor = color;";
        int position = source.indexOf(output);
        if (position < 0 || source.indexOf(output, position + output.length()) >= 0) {
            throw new IllegalArgumentException("Unsupported cloud fragment shader: expected one color output");
        }
        // Keep upstream varyings, untextured depth-pass support and fog implementation intact.
        String background = source.contains("uniform bool u_RiftFluxDiffuseFog;")
                ? "(u_RiftFluxDiffuseFog ? texture(u_RiftFluxDiffuseSky, sceneUV).rgb : u_SkyBackground)"
                : "u_SkyBackground";
        return source.substring(0, position)
                + "color.a *= u_Opacity;\n"
                + "    if (u_KeepStarBrightness) {\n"
                + "        vec2 sceneUV = gl_FragCoord.xy / u_SceneSize;\n"
                + "        if (texture(u_CloudDepth, sceneUV).r == 1.0) {\n"
                + "            vec3 scene = texture(u_CloudScene, sceneUV).rgb;\n"
                + "            vec3 detail = max(scene - " + background + ", vec3(0.0));\n"
                + "            color.rgb += detail * smoothstep(0.03, 0.15, max(detail.r, max(detail.g, detail.b)));\n"
                + "        }\n"
                + "    }\n    " + source.substring(position);
    }

    private static String beforeMain(String source, String declarations) {
        int main = source.indexOf("void main()");
        if (main < 0) {
            throw new IllegalArgumentException("Unsupported renderer shader: missing main function");
        }
        return source.substring(0, main) + declarations + "\n" + source.substring(main);
    }

    private static int mainBody(String source) {
        int body = source.indexOf('{', source.indexOf("void main()"));
        if (body < 0) {
            throw new IllegalArgumentException("Unsupported renderer shader: missing main body");
        }
        return body + 1;
    }
}

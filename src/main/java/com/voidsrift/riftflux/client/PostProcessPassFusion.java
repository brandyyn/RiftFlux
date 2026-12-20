package com.voidsrift.riftflux.client;

import com.gtnewhorizons.angelica.glsm.GLStateManager;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Optional Angelica MRT route; shader addition can differ from hardware blending by a few RGB8 levels. */
final class PostProcessPassFusion {
    static boolean ready;
    public static long fused, reused;
    static final WorldBloomFilterTarget emission = new WorldBloomFilterTarget();
    private static final int[] framebuffers = new int[2], colors = new int[2];
    private static int targetWidth, targetHeight, targetFormat;
    private static boolean unsupported;
    private static final IntBuffer OUTPUTS = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder()).asIntBuffer();
    static { OUTPUTS.put(36064).put(36065).flip(); }

    /** These full-coverage requirements let the reconstructed scene feed the whole emission target. */
    static boolean supportsCallerState() {
        if (net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse()) return false;
        com.gtnewhorizons.angelica.glsm.states.ColorMask mask = GLStateManager.getColorMask();
        if (!mask.red || !mask.green || !mask.blue || !mask.alpha
                || GLStateManager.getScissorTest().isEnabled()
                || GLStateManager.getColorLogicOpState().isEnabled()
                || GLStateManager.getPolygonStippleState().isEnabled()
                || GLStateManager.getPolygonSmoothState().isEnabled()
                || GLStateManager.getSampleAlphaToCoverageState().isEnabled()
                || GLStateManager.getSampleCoverageState().isEnabled()
                // The SDL backend disables effective stencil testing on color-only
                // targets. All three layouts in this route are color-only.
                || (GLStateManager.glIsEnabled(2960)
                    && !com.gtnewhorizons.angelica.glsm.backend.BackendManager.RENDER_BACKEND.getClass().getName()
                            .equals("com.gtnewhorizons.angelica.sdlgpu.SDLGPURenderBackend"))
                || GLStateManager.glIsEnabled(35977) /* RASTERIZER_DISCARD */) return false;
        com.gtnewhorizons.angelica.glsm.states.PolygonState polygon = GLStateManager.getPolygonState();
        boolean facing = !GLStateManager.getCullState().isEnabled()
                || polygon.getFrontFace() == 2305 && polygon.getCullFaceMode() == 1029
                || polygon.getFrontFace() == 2304 && polygon.getCullFaceMode() == 1028;
        if (!facing || polygon.getFrontMode() != 6914 || polygon.getBackMode() != 6914) return false;
        for (com.gtnewhorizons.angelica.glsm.stacks.BooleanStateStack clip : GLStateManager.getClipPlaneStates())
            if (clip.isEnabled()) return false;
        return true;
    }

    /** Validate each stable attachment layout once; a known unsupported layout retains the ordinary route. */
    static boolean prepare(int width, int height, int format, int type, int[] worldColors) {
        if (targetWidth != width || targetHeight != height || targetFormat != format) release();
        targetWidth = width; targetHeight = height; targetFormat = format;
        if (unsupported) return false;
        if (framebuffers[0] != 0 && colors[0] == worldColors[0] && colors[1] == worldColors[1]) return true;
        int draw = GlTextureStateCompat.drawFramebuffer(), read = GlTextureStateCompat.readFramebuffer();
        try {
            releaseFramebuffer();
            try {
                emission.ensure(width, height, format, type);
            } catch (WorldBloomFilterTarget.IncompleteFramebufferException unsupportedFormat) {
                unsupported = true;
                return false;
            }
            for (int slot = 0; slot < 2; slot++) {
                framebuffers[slot] = GLStateManager.glGenFramebuffers();
                GLStateManager.glBindFramebuffer(36160, framebuffers[slot]);
                GLStateManager.glFramebufferTexture2D(36160, 36064, 3553, worldColors[slot], 0);
                GLStateManager.glFramebufferTexture2D(36160, 36065, 3553, emission.texture, 0);
                OUTPUTS.position(0);
                GLStateManager.glDrawBuffers(OUTPUTS);
                GLStateManager.glReadBuffer(36064);
                if (GLStateManager.glCheckFramebufferStatus(36160) != 36053) {
                    releaseFramebuffer();
                    emission.release();
                    unsupported = true;
                    return false;
                }
                colors[slot] = worldColors[slot];
            }
            return true;
        } finally {
            GlTextureStateCompat.restoreFramebuffers(draw, read);
        }
    }

    static void bind(int colorIndex) {
        GLStateManager.glBindFramebuffer(36160, framebuffers[colorIndex]);
    }

    private static void releaseFramebuffer() {
        for (int i = 0; i < 2; i++) {
            if (framebuffers[i] != 0) GLStateManager.glDeleteFramebuffers(framebuffers[i]);
            framebuffers[i] = colors[i] = 0;
        }
    }

    static void release() {
        releaseFramebuffer();
        emission.release();
        targetWidth = targetHeight = targetFormat = 0;
        ready = unsupported = false;
    }

    static String fragment() {
        int common = PostProcessShaderSource.TRIANGLE | PostProcessShaderSource.PRUNED_RESOURCES;
        String world = PostProcessShaderSource.fragment(common | PostProcessShaderSource.BLOOM
                | PostProcessShaderSource.CACHED | PostProcessShaderSource.ADDITIVE | PostProcessShaderSource.PREFILTERED);
        Matcher constants = Pattern.compile("const (?:float|vec2) (u\\w+)").matcher(world);
        java.util.List<String> names = new java.util.ArrayList<String>();
        while (constants.find()) names.add(constants.group(1));
        for (String name : names) world = world.replaceAll("\\b" + name + "\\b", "rfWorld_" + name);
        world = world.replace("#version 330 core", "").replace("in vec2 vTexCoord;", "")
                .replace("out vec4 rf_FragColor;", "vec4 rfWorldBloom;")
                .replace("rf_FragColor", "rfWorldBloom").replace("void main()", "void rfWorldCompute()");
        String sky = PostProcessShaderSource.fragment(common | PostProcessShaderSource.CELESTIAL
                | PostProcessShaderSource.EXTRACT | PostProcessShaderSource.PIXEL_CENTER
                | PostProcessShaderSource.ATMOSPHERE | PostProcessShaderSource.FOG_MASK);
        sky = sky.replace("out vec4 rf_FragColor;", "layout(location=0) out vec4 rfScene;\n"
                + "layout(location=1) out vec4 rfEmission;\nvec4 rfFusedScene;\n" + world)
                .replace("vec4 sceneSample = texture(uScene, clamp(uv, vec2(0.0), vec2(1.0)));",
                        "vec4 sceneSample = rfFusedScene;");
        int main = sky.indexOf("void main()");
        return sky.substring(0, main) + "void main() {\n"
                + "rfWorldCompute();\nvec2 uv = gl_FragCoord.xy * uSceneTexelSize;\n"
                + "vec3 rgb = clamp(texture(uScene, uv).rgb + rfWorldBloom.rgb, 0.0, 1.0);\n"
                + "rfFusedScene = vec4(floor(rgb * 255.0 + 0.5) / 255.0, 1.0);\n"
                + "rfScene = rfFusedScene;\nrfEmission = vec4(bloomSampleAt(uv), 1.0);\n}\n";
    }
}

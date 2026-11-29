package com.voidsrift.riftflux.client;

import com.gtnewhorizons.angelica.glsm.GLStateManager;
import com.gtnewhorizons.angelica.glsm.ffp.Program;
import com.gtnewhorizons.angelica.glsm.ffp.ShaderCache;
import com.gtnewhorizons.angelica.glsm.ffp.ShaderManager;
import com.voidsrift.riftflux.ModConfig;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

/** Optional Angelica sky capture; the ordinary snapshot remains the compatibility route. */
public final class AngelicaSkyMrt {
    public static final boolean INSTALLED = ModConfig.angelicaSkyCaptureCompatible
            && (ModConfig.enablePostProcessAngelicaSkyCapture
                    || Boolean.getBoolean("riftflux.experimental.skyMrt"));
    public static boolean enabled = INSTALLED;
    public static long captures;
    private static boolean active, completed;
    private static int framebuffer;
    private static int skyFramebuffer, skyColor, skyDepth, skySnapshot, skyWidth, skyHeight;
    private static boolean unsupported;
    private static ShaderCache skyPrograms;
    private static final IntBuffer OUTPUTS = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder()).asIntBuffer();
    static { OUTPUTS.put(36064).put(36065).flip(); }

    private AngelicaSkyMrt() {}

    public static void release() {
        releaseFramebuffer();
        if (skyPrograms == null) return;
        for (Program program : ((AngelicaSkyCacheAccess) (Object) skyPrograms).riftflux$skyPrograms()) {
            if (program != null) GLStateManager.glDeleteProgram(program.getProgramId());
        }
        skyPrograms = null;
    }

    /** Detach shared textures before their owner deletes or replaces them, even if GL reuses their names. */
    public static void releaseFramebuffer() {
        end();
        completed = false;
        if (skyFramebuffer > 0) GLStateManager.glDeleteFramebuffers(skyFramebuffer);
        skyFramebuffer = skyColor = skyDepth = skySnapshot = skyWidth = skyHeight = 0;
        unsupported = false;
    }

    public static void reset() {
        end();
        completed = false;
    }

    public static int begin(int target, int texture, int color, int depth, boolean stencil, int width, int height) {
        if (!enabled || unsupported || ShaderManager.getInstance() == null
                || net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse()
                || com.gtnewhorizons.angelica.glsm.DisplayListManager.isRecording()) return target;
        if (active) throw new IllegalStateException("Nested MRT sky capture");
        if (GlTextureStateCompat.drawFramebuffer() != target) throw new IllegalStateException("Foreign sky target");
        if (skyPrograms == null) skyPrograms = new ShaderCache();
        framebuffer = target;
        completed = false;
        // The owner's recreation hooks invalidate this layout before deleting any shared texture.
        // No attachment mutation or draw-buffer selection is needed during ordinary frames.
        if (skyFramebuffer == 0 || skyColor != color || skyDepth != depth || skySnapshot != texture
                || skyWidth != width || skyHeight != height) {
            if (skyFramebuffer == 0) skyFramebuffer = GLStateManager.glGenFramebuffers();
            boolean allocated = false;
            try {
                GLStateManager.glBindFramebuffer(36160, skyFramebuffer);
                GLStateManager.glFramebufferTexture2D(36160, 36064, 3553, color, 0);
                GLStateManager.glFramebufferTexture2D(36160, 36065, 3553, texture, 0);
                GLStateManager.glFramebufferTexture2D(36160, stencil ? 33306 : 36096, 3553, depth, 0);
                OUTPUTS.position(0);
                GLStateManager.glDrawBuffers(OUTPUTS);
                GLStateManager.glReadBuffer(36064);
                if (GLStateManager.glCheckFramebufferStatus(36160) != 36053) {
                    unsupported = true;
                    return target;
                }
                skyColor = color;
                skyDepth = depth;
                skySnapshot = texture;
                skyWidth = width;
                skyHeight = height;
                allocated = true;
            } finally {
                if (!allocated) GLStateManager.glBindFramebuffer(36160, target);
            }
        } else {
            GLStateManager.glBindFramebuffer(36160, skyFramebuffer);
        }
        active = true;
        ((AngelicaSkyShaderAccess) (Object) ShaderManager.getInstance()).riftflux$invalidateSkyProgram();
        return skyFramebuffer;
    }

    public static void end() {
        if (!active) return;
        int draw = GlTextureStateCompat.drawFramebuffer(), read = GlTextureStateCompat.readFramebuffer();
        active = false;
        completed = draw == skyFramebuffer;
        try {
            GlTextureStateCompat.restoreFramebuffers(draw == skyFramebuffer ? framebuffer : draw,
                    read == skyFramebuffer ? framebuffer : read);
        } finally {
            ((AngelicaSkyShaderAccess) (Object) ShaderManager.getInstance()).riftflux$invalidateSkyProgram();
        }
    }

    public static boolean consume() {
        boolean result = completed;
        completed = false;
        if (result) captures++;
        return result;
    }

    public static Program program(ShaderCache normal, long vertex, long[] fragment, int length) {
        return (active ? skyPrograms : normal).getOrCreate(vertex, fragment, length);
    }

    public static String fragment(String source) {
        if (!active) return source;
        String output = "out vec4 fragColor;";
        if (!source.contains(output)) throw new IllegalStateException("Unsupported FFP output");
        source = source.replace(output, "layout(location = 0) out vec4 fragColor;\nlayout(location = 1) out vec4 riftfluxSkyCapture;");
        int end = source.lastIndexOf('}');
        return source.substring(0, end) + "  riftfluxSkyCapture = fragColor;\n" + source.substring(end);
    }
}



package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.Loader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;

/** Owns exactly one window presentation; optionally borrows the main scene without owning its attachments. */
public final class PostProcessPresentation {
    // Framebuffer constructors run before Forge has a mod list. Resolve optional APIs at client init.
    private static boolean angelica;
    private static Framebuffer source, lastSource;
    private static boolean pending, windowOutput;
    private static boolean borrowedScene;

    private PostProcessPresentation() {}

    static void initialize() { angelica = Loader.isModLoaded("angelica"); }

    static void beginWorld() {
        source = null;
        pending = false;
        borrowedScene = false;
    }

    static boolean prepare(Minecraft mc) {
        return prepare(mc, false);
    }

    static boolean prepare(Minecraft mc, boolean borrowScene) {
        if (!ModConfig.enablePostProcessDirectPresentation || !angelica || mc.currentScreen != null || mc.gameSettings.anaglyph
                || mc.entityRenderer.getShaderGroup() != null
                || angelica && AngelicaShaders.active() || !OpenGlHelper.isFramebufferEnabled()
                // A reduced render target must be upscaled into the main target, not presented to the window directly.
                || RenderResolution.active()) return false;
        Framebuffer framebuffer = mc.getFramebuffer();
        if (framebuffer == null || framebuffer.framebufferObject <= 0 || framebuffer.framebufferTexture <= 0
                || framebuffer.framebufferWidth != mc.displayWidth || framebuffer.framebufferHeight != mc.displayHeight
                || framebuffer.framebufferTextureWidth != mc.displayWidth
                || framebuffer.framebufferTextureHeight != mc.displayHeight
                || GlTextureStateCompat.drawFramebuffer() != framebuffer.framebufferObject
                || GlTextureStateCompat.readFramebuffer() != framebuffer.framebufferObject) return false;
        source = framebuffer;
        borrowedScene = borrowScene;
        return true;
    }

    static boolean active() { return source != null; }
    static boolean borrowedScene() { return borrowedScene; }
    static int framebuffer() { return source.framebufferObject; }
    static int texture() { return source.framebufferTexture; }
    static int width() { return source.framebufferTextureWidth; }
    static int height() { return source.framebufferTextureHeight; }

    static void bindWindow() {
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, 0);
    }

    static void presented() {
        lastSource = source;
        pending = true;
        windowOutput = true;
    }

    /** Called at the owning main-framebuffer draw, after world, hand, HUD and achievement rendering. */
    public static boolean consume(Framebuffer framebuffer, int width, int height) {
        if (pending && framebuffer == source && width == source.framebufferWidth && height == source.framebufferHeight) {
            pending = false;
            return true;
        }
        if (framebuffer == Minecraft.getMinecraft().getFramebuffer()) windowOutput = false;
        return false;
    }

    /** The main texture is bypassed; screenshots must read the actual presented output. */
    public static boolean captureWindow(Framebuffer framebuffer) {
        return windowOutput && framebuffer == lastSource;
    }

    public static boolean usedLastFrame() { return windowOutput; }

    /** Main-target restores inside HUD renderers follow the output we now own, not its scene texture. */
    public static boolean routeMainBind(Framebuffer framebuffer, boolean viewport) {
        if (!pending || framebuffer != source) return false;
        // Angelica temporarily redirects main-target binds into its HUD cache while recording it.
        // Let that owning redirect run; only its later restore belongs on the window.
        if (angelica && AngelicaShaders.recordingHud()) return false;
        bindWindow();
        if (viewport) org.lwjgl.opengl.GL11.glViewport(0, 0, source.framebufferWidth, source.framebufferHeight);
        return true;
    }

    static void cancel() {
        source = null;
        pending = false;
        borrowedScene = false;
    }

    static void release() {
        cancel();
        lastSource = null;
        windowOutput = false;
    }

    /** Optional API boundary, loaded only with Angelica. */
    private static final class AngelicaShaders {
        static boolean active() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
        }
        static boolean recordingHud() {
            return com.gtnewhorizons.angelica.hudcaching.HUDCaching.renderingCacheOverride;
        }
    }
}

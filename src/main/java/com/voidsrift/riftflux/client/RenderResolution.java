package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.MinecraftFramebufferAccessor;
import cpw.mods.fml.common.Loader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;

/**
 * Reduced internal render resolution for the world pass. For the duration of {@code EntityRenderer.renderWorld}, the
 * main framebuffer and {@code Minecraft.displayWidth/displayHeight} are swapped for a smaller owned target, so terrain,
 * entities, the hand and every post-processing pass size themselves from the same reduced dimensions. Afterwards the
 * window-sized main target is restored and receives the upscale (whole-number nearest by default, see
 * RenderResolutionScaling) before the HUD draws at full size.
 */
public final class RenderResolution {
    private static Framebuffer target;
    private static Framebuffer mainFramebuffer;
    private static int windowWidth;
    private static int windowHeight;
    private static boolean active;
    private static int angelica = -1;
    /** Integer upscale factor this frame, or 0 for the exact configured size. */
    private static int factor;

    private RenderResolution() {
    }

    /** True only while the world renders into the reduced target. */
    public static boolean active() {
        return active;
    }

    public static void begin(Minecraft mc) {
        int width = mc.displayWidth;
        int height = mc.displayHeight;
        if (width <= 0 || height <= 0 || !OpenGlHelper.isFramebufferEnabled() || shaderPackActive()) {
            return;
        }
        // Fit within the configured size while keeping the window's aspect ratio, so the projection is not stretched.
        float scale = Math.min((float) ModConfig.renderResolutionWidth / width, (float) ModConfig.renderResolutionHeight / height);
        if (scale >= 1.0F) {
            return;
        }
        int renderWidth;
        int renderHeight;
        if (ModConfig.renderResolutionScaling == 0) {
            // Whole-number factor closest to the configured size (at least 2, since the window is larger): every
            // source pixel covers the same k x k screen pixels. Fractional nearest scales duplicate some rows and
            // columns but not others, and that pattern crawls across textures as the camera moves.
            factor = Math.max(2, Math.round(1.0F / scale));
            renderWidth = Math.max(1, (width + factor - 1) / factor);
            renderHeight = Math.max(1, (height + factor - 1) / factor);
        } else {
            factor = 0;
            renderWidth = Math.max(1, Math.round(width * scale));
            renderHeight = Math.max(1, Math.round(height * scale));
        }
        if (target == null) {
            target = new Framebuffer(renderWidth, renderHeight, true);
            applyFilter();
        } else if (target.framebufferWidth != renderWidth || target.framebufferHeight != renderHeight) {
            target.createBindFramebuffer(renderWidth, renderHeight);
            applyFilter();
        }
        mainFramebuffer = mc.getFramebuffer();
        windowWidth = width;
        windowHeight = height;
        mc.displayWidth = renderWidth;
        mc.displayHeight = renderHeight;
        ((MinecraftFramebufferAccessor) mc).riftflux$setFramebufferMc(target);
        active = true;
        target.bindFramebuffer(true);
    }

    public static void end(Minecraft mc) {
        if (!active) {
            return;
        }
        active = false;
        mc.displayWidth = windowWidth;
        mc.displayHeight = windowHeight;
        ((MinecraftFramebufferAccessor) mc).riftflux$setFramebufferMc(mainFramebuffer);
        mainFramebuffer.bindFramebuffer(true);

        // framebufferRender resets both matrices and toggles depth/blend/alpha/lighting state; scope it so the
        // following vanilla shader group and HUD see the state the world pass left.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        if (factor > 0) {
            // Exact k x k pixels: the target is rounded up, so the scaled image can overhang the window's top and
            // right edges by less than one source pixel; the overhang is clipped.
            target.framebufferRender(target.framebufferWidth * factor, target.framebufferHeight * factor);
        } else {
            target.framebufferRender(windowWidth, windowHeight);
        }
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
        mainFramebuffer = null;
    }

    /** Framebuffer creation resets filtering to GL_NEAREST; linear scaling needs GL_LINEAR on every new texture. */
    private static void applyFilter() {
        if (ModConfig.renderResolutionScaling == 2) {
            target.setFramebufferFilter(GL11.GL_LINEAR);
        }
    }

    /** Iris shader packs size their own targets from the main framebuffer; keep them at window resolution. */
    private static boolean shaderPackActive() {
        if (angelica < 0) {
            angelica = Loader.isModLoaded("angelica") ? 1 : 0;
        }
        return angelica == 1 && AngelicaShaders.active();
    }

    /** Optional API boundary, loaded only with Angelica. */
    private static final class AngelicaShaders {
        static boolean active() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
        }
    }
}

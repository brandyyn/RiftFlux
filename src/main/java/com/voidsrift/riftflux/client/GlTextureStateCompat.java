package com.voidsrift.riftflux.client;

import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

/** Keeps optional Angelica texture-cache state aligned with raw GL restores. */
public final class GlTextureStateCompat {

    private static final boolean ANGELICA_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");

    private GlTextureStateCompat() {
    }

    /** Only trust Angelica's tracked state when caching is enabled. */
    static boolean canClearFullDepth() {
        return ANGELICA_LOADED && AngelicaTextureState.caching() && AngelicaTextureState.canClearFullDepth();
    }

    /** Only the immediate preceding owned draw can prove a neutral additive operation redundant. */
    static boolean neutralAdditivePreservesColor() {
        return ANGELICA_LOADED && AngelicaTextureState.neutralAdditivePreservesColor();
    }

    /** Equal-format owned attachments; callers establish copy-image capability before entering. */
    public static void copyImage2D(int source, int destination, int width, int height) {
        if (ANGELICA_LOADED) AngelicaTextureState.copyImage2D(source, destination, width, height);
        else NativeImageCopy.copy(source, destination, width, height);
    }

    /** Raw GL43 must never be loaded through Angelica's SDL GPU redirector. */
    private static final class NativeImageCopy {
        static void copy(int source, int destination, int width, int height) {
            org.lwjgl.opengl.GL43.glCopyImageSubData(source, GL11.GL_TEXTURE_2D, 0, 0, 0, 0,
                    destination, GL11.GL_TEXTURE_2D, 0, 0, 0, 0, width, height, 1);
        }
    }

    public static int activeTexture() {
        if (ANGELICA_LOADED) return AngelicaTextureState.active();
        return GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
    }

    public static int matrixMode() {
        if (ANGELICA_LOADED) return AngelicaTextureState.matrixMode();
        return GL11.glGetInteger(GL11.GL_MATRIX_MODE);
    }

    public static int activeProgram() {
        if (ANGELICA_LOADED && AngelicaTextureState.caching()) return AngelicaTextureState.program();
        return GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
    }

    public static int drawFramebuffer() {
        if (ANGELICA_LOADED && AngelicaTextureState.caching()) return AngelicaTextureState.drawFramebuffer();
        return GL11.glGetInteger(36006 /* GL_DRAW_FRAMEBUFFER_BINDING */);
    }

    public static int readFramebuffer() {
        if (ANGELICA_LOADED && AngelicaTextureState.caching()) return AngelicaTextureState.readFramebuffer();
        if (org.lwjgl.opengl.GLContext.getCapabilities().OpenGL30
                || org.lwjgl.opengl.GLContext.getCapabilities().GL_ARB_framebuffer_object) {
            return GL11.glGetInteger(36010 /* GL_READ_FRAMEBUFFER_BINDING */);
        }
        return GL11.glGetInteger(36006 /* EXT framebuffer binding; separate read targets are unavailable. */);
    }

    /** Buffer selections belong to each framebuffer; rebinding preserves them without querying or replaying them. */
    public static void restoreFramebuffers(int draw, int read) {
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, draw);
        if (read != draw) {
            org.lwjgl.opengl.GL30.glBindFramebuffer(36008 /* GL_READ_FRAMEBUFFER */, read);
        }
    }

    /** Changes the active texture unit and keeps Angelica's cached unit aligned. */
    public static void activate(int textureUnit) {
        if (ANGELICA_LOADED) {
            AngelicaTextureState.activate(textureUnit);
        } else {
            OpenGlHelper.setActiveTexture(textureUnit);
        }
    }

    /** Keeps Angelica's client-array texture unit aligned with raw OpenGL. */
    public static void activateClient(int textureUnit) {
        if (ANGELICA_LOADED) {
            AngelicaTextureState.activateClient(textureUnit);
        } else {
            OpenGlHelper.setClientActiveTexture(textureUnit);
        }
    }

    /**
     * The client-array texture unit as a GL enum, for saving it before {@link #activateClient} restores it.
     *
     * <p>Angelica emulates client arrays itself and does not answer {@code GL_CLIENT_ACTIVE_TEXTURE}, so a raw query
     * reaches the driver. Core-profile drivers that reject the legacy enum (AMD) return 0, and restoring that 0 sets
     * Angelica's unit to {@code -GL_TEXTURE0}. {@code glTexCoordPointer} is then dropped, so client-array draws and
     * every display list compiled meanwhile lose their texture coordinates and sample texel (0,0): black player
     * models, invisible mobs and items, flat gray block cubes.
     */
    public static int clientActiveTexture() {
        if (ANGELICA_LOADED) {
            return AngelicaTextureState.clientActive();
        }
        return GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
    }

    public static void restore(int texture) {
        // Callers often changed the raw unit immediately before restoring its binding.
        // Re-sync the cached unit first, or a cached bind can target a different unit.
        activate(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE));
        bind(texture);
    }

    /** Binds a 2D texture and updates Angelica's cached binding. */
    public static void bind(int texture) {
        if (ANGELICA_LOADED) {
            // Angelica's public bind updates both backend and cache, including display-list recording.
            // Importing the same binding afterward adds queries and a second bind to every texture change.
            AngelicaTextureState.restore(texture);
        } else {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        }
    }

    /**
     * The 2D binding of {@code activeUnit}, which the caller guarantees is the active unit: Angelica's cache when
     * present, otherwise one query with no unit switching (unlike {@link #bindingForUnit}).
     */
    public static int boundTexture(int activeUnit) {
        if (ANGELICA_LOADED) {
            int binding = AngelicaTextureState.bindingForUnit(activeUnit);
            if (binding >= 0) return binding;
        }
        return GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
    }

    /** Reads another unit's binding without switching units when Angelica caches server state. */
    public static int bindingForUnit(int textureUnit) {
        if (ANGELICA_LOADED) {
            int binding = AngelicaTextureState.bindingForUnit(textureUnit);
            if (binding >= 0) return binding;
        }
        // Angelica reports -1 when its cache is disabled; vanilla/Beddium likewise need a real query.
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        activate(textureUnit);
        int binding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        activate(previousActiveTexture);
        return binding;
    }

    /**
     * Imports the driver's current 2D binding into Angelica's cache. Attribute-stack
     * restores change the driver's active unit and binding without updating it.
     */
    public static void synchronizeCurrentBinding() {
        if (!ANGELICA_LOADED) {
            return;
        }
        AngelicaTextureState.activate(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE));
        AngelicaTextureState.restore(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D));
    }

    /** Loaded only when FML confirms Angelica is installed. */
    private static final class AngelicaTextureState {
        static boolean canClearFullDepth() {
            com.gtnewhorizons.angelica.glsm.states.DepthState depth =
                    com.gtnewhorizons.angelica.glsm.GLStateManager.getDepthState();
            return depth.isEnabled() && depth.getClearValue() == 1.0
                    && !com.gtnewhorizons.angelica.glsm.GLStateManager.getScissorTest().isEnabled();
        }

        static boolean neutralAdditivePreservesColor() {
            return !com.gtnewhorizons.angelica.glsm.GLStateManager.getColorLogicOpState().isEnabled();
        }
        static void copyImage2D(int source, int destination, int width, int height) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glCopyImageSubData(source, GL11.GL_TEXTURE_2D,
                    0, 0, 0, 0, destination, GL11.GL_TEXTURE_2D, 0, 0, 0, 0, width, height, 1);
        }

        private static int active() {
            return GL13.GL_TEXTURE0 + com.gtnewhorizons.angelica.glsm.GLStateManager.getActiveTextureUnitForServerState();
        }

        private static int matrixMode() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getMatrixMode().getMode();
        }

        private static boolean caching() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.isCachingEnabled();
        }

        private static int program() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getActiveProgram();
        }

        private static int drawFramebuffer() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getDrawFramebuffer();
        }

        private static int readFramebuffer() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getReadFramebuffer();
        }

        private AngelicaTextureState() {
        }

        private static void activate(int textureUnit) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.setActiveTexture(textureUnit);
        }

        private static void activateClient(int textureUnit) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glClientActiveTexture(textureUnit);
        }

        private static int clientActive() {
            return GL13.GL_TEXTURE0 + com.gtnewhorizons.angelica.glsm.GLStateManager.getClientActiveTextureUnit();
        }

        private static void restore(int texture) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        }

        private static int bindingForUnit(int textureUnit) {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getBoundTextureForServerState(textureUnit - GL13.GL_TEXTURE0);
        }
    }
}

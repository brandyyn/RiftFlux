package com.voidsrift.riftflux.client;

import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Keeps optional Angelica texture-cache state aligned with raw GL restores. */
public final class GlTextureStateCompat {

    private static final boolean ANGELICA_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");

    private GlTextureStateCompat() {
    }

    /** Changes the active texture unit and keeps Angelica's cached unit aligned. */
    public static void activate(int textureUnit) {
        OpenGlHelper.setActiveTexture(textureUnit);
        if (ANGELICA_LOADED) {
            AngelicaTextureState.activate(textureUnit);
        }
    }

    /** Keeps Angelica's client-array texture unit aligned with raw OpenGL. */
    public static void activateClient(int textureUnit) {
        OpenGlHelper.setClientActiveTexture(textureUnit);
        if (ANGELICA_LOADED) {
            AngelicaTextureState.activateClient(textureUnit);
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
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        synchronizeCurrentBinding();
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
    }
}

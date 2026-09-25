package com.voidsrift.riftflux.client;

import cpw.mods.fml.common.Loader;
import net.minecraft.client.renderer.OpenGlHelper;
import net.geckominecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Keeps optional Angelica texture-cache state aligned with raw GL restores. */
public final class GlTextureStateCompat {

    private static final boolean ANGELICA_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");

    private GlTextureStateCompat() {
    }

    /**
     * Changes active texture unit in every state tracker used by this client.
     * Raw OpenGL changes do not update GeckoLib or Angelica's cached unit.
     */
    public static void activate(int textureUnit) {
        OpenGlHelper.setActiveTexture(textureUnit);
        GlStateManager.setActiveTexture(textureUnit);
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

    public static void restore(int texture) {
        // Callers often changed the raw unit immediately before restoring its binding.
        // Re-sync the cached unit first, or a cached bind can target a different unit.
        activate(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE));
        bind(texture);
    }

    /** Binds a 2D texture and updates every renderer cache that mirrors the binding. */
    public static void bind(int texture) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        synchronizeCurrentBinding();
    }

    /**
     * Imports the driver's current 2D binding into the state caches used by
     * GeckoLib and Angelica.  TextureManager and older third-party renderers
     * bind through raw GL, so GeckoLib can otherwise believe an old texture is
     * still bound and skip the next bind.
     */
    public static void synchronizeCurrentBinding() {
        int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        // Attribute-stack restores change the driver's active unit without
        // updating GeckoLib or Angelica's unit caches. Align those caches with
        // the driver before recording the binding, or it can be assigned to
        // the wrong unit and make later item/entity texture binds get skipped.
        GlStateManager.setActiveTexture(activeTexture);
        if (ANGELICA_LOADED) {
            AngelicaTextureState.activate(activeTexture);
        }
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlStateManager.bindTexture(texture);
        if (ANGELICA_LOADED) {
            AngelicaTextureState.restore(texture);
        }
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

        private static void restore(int texture) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        }
    }
}

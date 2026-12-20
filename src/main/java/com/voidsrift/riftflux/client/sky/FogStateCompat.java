package com.voidsrift.riftflux.client.sky;

import cpw.mods.fml.common.Loader;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.FloatBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

/** Keeps fog calls visible to Angelica's GLSM transformer without creating an Angelica dependency.
 * The optional Angelica FogState mixin also supplies Mist's radial/per-object mode to
 * generated fixed-function shaders; raw GL state alone is not enough for that path.
 */
public final class FogStateCompat {
    private static final String BEDDIUM_FOG_GL = "com.ventooth.beddium.modules.TerrainRendering.fog.FogGL";
    private static final String BEDDIUM_FOG_STATE = "com.ventooth.beddium.modules.TerrainRendering.fog.FogState";
    private static final boolean ANGELICA_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
    private static final MethodHandle BEDDIUM_GL_FOG;
    private static final MethodHandle BEDDIUM_GL_FOGF;
    private static final MethodHandle BEDDIUM_GL_FOGI;
    private static final MethodHandle BEDDIUM_GL_ENABLE;
    private static final MethodHandle BEDDIUM_GL_DISABLE;
    private static final MethodHandle BEDDIUM_FOG_ENABLED_SETTER;
    private static final int GL_FOG_DISTANCE_MODE_NV = 34138;

    static {
        MethodHandle fog = null;
        MethodHandle fogf = null;
        MethodHandle fogi = null;
        MethodHandle enable = null;
        MethodHandle disable = null;
        MethodHandle enabledSetter = null;
        if (!ANGELICA_LOADED && com.voidsrift.riftflux.util.ModPresence.isLoaded("beddium")) {
            try {
                // Beddium's dev jar targets Java 17, so a typed Java 8 compile boundary is impossible here.
                Class<?> fogGl = Class.forName(BEDDIUM_FOG_GL);
                Class<?> fogState = Class.forName(BEDDIUM_FOG_STATE);
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                fog = lookup.findStatic(fogGl, "glFog", MethodType.methodType(void.class, int.class, FloatBuffer.class));
                fogf = lookup.findStatic(fogGl, "glFogf", MethodType.methodType(void.class, int.class, float.class));
                fogi = lookup.findStatic(fogGl, "glFogi", MethodType.methodType(void.class, int.class, int.class));
                enable = lookup.findStatic(fogGl, "glEnable", MethodType.methodType(void.class, int.class));
                disable = lookup.findStatic(fogGl, "glDisable", MethodType.methodType(void.class, int.class));
                enabledSetter = lookup.findStaticSetter(fogState, "enabled", boolean.class);
            } catch (ClassNotFoundException | NoSuchMethodException | NoSuchFieldException
                    | IllegalAccessException ignored) {
                fog = null;
                fogf = null;
                fogi = null;
                enable = null;
                disable = null;
                enabledSetter = null;
            }
        }
        BEDDIUM_GL_FOG = fog;
        BEDDIUM_GL_FOGF = fogf;
        BEDDIUM_GL_FOGI = fogi;
        BEDDIUM_GL_ENABLE = enable;
        BEDDIUM_GL_DISABLE = disable;
        BEDDIUM_FOG_ENABLED_SETTER = enabledSetter;
    }

    private FogStateCompat() {
    }

    /** Lazy typed boundary: vanilla and Beddium never load Angelica classes. */
    private static final class AngelicaFog {
        private static boolean mustIssueCommand() {
            return com.gtnewhorizons.angelica.glsm.DisplayListManager.isRecording()
                    || !com.gtnewhorizons.angelica.glsm.GLStateManager.isCachingEnabled();
        }

        private static boolean unchangedColor(int pname, FloatBuffer values) {
            // Display lists must record commands even when the live state matches.
            if (pname != GL11.GL_FOG_COLOR || mustIssueCommand()) return false;
            com.gtnewhorizons.angelica.glsm.states.FogState state =
                    com.gtnewhorizons.angelica.glsm.GLStateManager.getFogState();
            return state.getFogColor().x == values.get(0)
                    && state.getFogColor().y == values.get(1)
                    && state.getFogColor().z == values.get(2)
                    && state.getFogAlpha() == values.get(3);
        }

        private static boolean unchangedFloat(int pname, float value) {
            if (mustIssueCommand()) return false;
            com.gtnewhorizons.angelica.glsm.states.FogState state =
                    com.gtnewhorizons.angelica.glsm.GLStateManager.getFogState();
            switch (pname) {
                case GL11.GL_FOG_DENSITY: return state.getDensity() == value;
                case GL11.GL_FOG_START: return state.getStart() == value;
                case GL11.GL_FOG_END: return state.getEnd() == value;
                default: return false;
            }
        }

        private static boolean unchangedInt(int pname, int value) {
            if (mustIssueCommand()) return false;
            if (pname == GL_FOG_DISTANCE_MODE_NV) {
                // Angelica's GLSMFog.glFogi ignores GL_FOG_DISTANCE_MODE_NV after calling
                // rejectExitCapture(), and MixinAngelicaFogState_RadialDistance supplies
                // radial fog mode directly. Skip the redundant call on hot entity/TESR draws.
                return true;
            }
            com.gtnewhorizons.angelica.glsm.states.FogState state =
                    com.gtnewhorizons.angelica.glsm.GLStateManager.getFogState();
            switch (pname) {
                case GL11.GL_FOG_MODE: return state.getFogMode() == value;
                default: return false;
            }
        }

        private static boolean unchangedEnabled(boolean enabled) {
            if (mustIssueCommand()) return false;
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getFogMode().isEnabled() == enabled;
        }
    }

    public static void fog(int pname, FloatBuffer params) {
        if (ANGELICA_LOADED && AngelicaFog.unchangedColor(pname, params)) return;
        if (BEDDIUM_GL_FOG != null) {
            params.rewind();
            invokeBeddiumFog(pname, params);
        }
        params.rewind();
        GL11.glFog(pname, params);
    }

    public static void fogf(int pname, float param) {
        if (ANGELICA_LOADED && AngelicaFog.unchangedFloat(pname, param)) return;
        if (BEDDIUM_GL_FOGF != null) {
            invokeBeddiumFogf(pname, param);
        }
        GL11.glFogf(pname, param);
    }

    public static void fogi(int pname, int param) {
        if (ANGELICA_LOADED && AngelicaFog.unchangedInt(pname, param)) return;
        if (BEDDIUM_GL_FOGI != null) {
            invokeBeddiumFogi(pname, param);
        }
        if (pname != GL_FOG_DISTANCE_MODE_NV
                || ANGELICA_LOADED
                || GLContext.getCapabilities().GL_NV_fog_distance) {
            GL11.glFogi(pname, param);
        }
    }

    public static void enableFog() {
        if (ANGELICA_LOADED && AngelicaFog.unchangedEnabled(true)) return;
        if (BEDDIUM_GL_ENABLE != null) {
            invokeBeddiumEnable(GL11.GL_FOG);
            invokeBeddiumEnabledSetter(true);
        }
        GL11.glEnable(GL11.GL_FOG);
    }

    public static void disableFog() {
        if (ANGELICA_LOADED && AngelicaFog.unchangedEnabled(false)) return;
        if (BEDDIUM_GL_DISABLE != null) {
            invokeBeddiumDisable(GL11.GL_FOG);
            invokeBeddiumEnabledSetter(false);
        }
        GL11.glDisable(GL11.GL_FOG);
    }

    private static void invokeBeddiumEnable(int capability) {
        try {
            BEDDIUM_GL_ENABLE.invokeExact(capability);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Beddium fog bridge failed", throwable);
        }
    }

    private static void invokeBeddiumFog(int pname, FloatBuffer params) {
        try {
            BEDDIUM_GL_FOG.invokeExact(pname, params);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Beddium fog bridge failed", throwable);
        }
    }

    private static void invokeBeddiumFogf(int pname, float param) {
        try {
            BEDDIUM_GL_FOGF.invokeExact(pname, param);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Beddium fog bridge failed", throwable);
        }
    }

    private static void invokeBeddiumFogi(int pname, int param) {
        try {
            BEDDIUM_GL_FOGI.invokeExact(pname, param);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Beddium fog bridge failed", throwable);
        }
    }

    private static void invokeBeddiumDisable(int capability) {
        try {
            BEDDIUM_GL_DISABLE.invokeExact(capability);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Beddium fog bridge failed", throwable);
        }
    }

    private static void invokeBeddiumEnabledSetter(boolean enabled) {
        try {
            BEDDIUM_FOG_ENABLED_SETTER.invokeExact(enabled);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Beddium fog bridge failed", throwable);
        }
    }
}

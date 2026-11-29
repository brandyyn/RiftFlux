package com.voidsrift.riftflux.duckling;

import com.voidsrift.riftflux.util.CaseInsensitiveString;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

/**
 * Render-context helpers for duckling entities. Model rendering goes through Salamander's
 * vanilla-lifecycle renderer, which isolates its own GL state, so nothing here snapshots or
 * rewrites global GL state. The only state touched is the lightmap coordinate, and callers
 * restore it explicitly.
 */
final class DucklingRenderState {
    private static final int GUI_ENTITY_BRIGHTNESS = 0x00F000F0;
    private static final String WDMLA_ROOT = "com.gtnewhorizons.wdmla.";
    private static final String WAILA_ROOT = "mcp.mobius.waila.";
    private static final String DAMAGE_INDICATOR_STACK_TOKEN = "damageindicator";
    private static final DucklingLightmapCompat LIGHTMAP_COMPAT = createLightmapCompat();
    private static int entityRenderContextDepth;
    private static boolean entityPreviewRenderContext;

    /** Lightmap coordinate captured before an entity or item changed it. */
    static final class Lightmap {
        private final float brightnessX;
        private final float brightnessY;
        private final long rpleLightMapRGB64;

        private Lightmap(float brightnessX, float brightnessY, long rpleLightMapRGB64) {
            this.brightnessX = brightnessX;
            this.brightnessY = brightnessY;
            this.rpleLightMapRGB64 = rpleLightMapRGB64;
        }
    }

    private DucklingRenderState() {
    }

    static Lightmap captureLightmap() {
        return new Lightmap(OpenGlHelper.lastBrightnessX, OpenGlHelper.lastBrightnessY,
                LIGHTMAP_COMPAT.lastLightMapRGB64());
    }

    /** Sets the lightmap coordinate to a packed block/sky brightness. */
    static void applyLightmap(int packedBrightness) {
        float brightnessX = (float) (packedBrightness & 65535);
        float brightnessY = (float) (packedBrightness >> 16);
        if (!LIGHTMAP_COMPAT.setLightMapTextureCoords(brightnessX, brightnessY)) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, brightnessX, brightnessY);
        }
    }

    static void restoreLightmap(Lightmap lightmap) {
        if (!LIGHTMAP_COMPAT.restoreLightMapTextureCoords(lightmap.rpleLightMapRGB64)) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightmap.brightnessX,
                    lightmap.brightnessY);
        }
    }

    /**
     * Tooltip previews render outside the world, where the entity's own brightness is meaningless.
     * Returns the lightmap to restore, or null when the world lightmap is already correct.
     */
    static Lightmap applyPreviewLightmap() {
        if (!isTooltipPreviewRender()) {
            return null;
        }
        Lightmap previous = captureLightmap();
        applyLightmap(GUI_ENTITY_BRIGHTNESS);
        return previous;
    }

    static int resolveEntityBrightness(Entity entity, float partialTicks) {
        if (entity == null || isTooltipPreviewRender()) {
            return GUI_ENTITY_BRIGHTNESS;
        }
        return entity.getBrightnessForRender(partialTicks);
    }

    static boolean usesPackedLightmap() {
        return LIGHTMAP_COMPAT.usesPackedLightmap();
    }

    static boolean isTooltipPreviewRender() {
        if (entityRenderContextDepth > 0) {
            return entityPreviewRenderContext;
        }
        return scanEntityPreviewRender();
    }

    static boolean shouldRenderCustomName(Entity entity) {
        return entity instanceof EntityLiving
                && ((EntityLiving) entity).hasCustomNameTag()
                && !isTooltipPreviewRender();
    }

    static void pushEntityRenderContext() {
        if (entityRenderContextDepth++ == 0) {
            entityPreviewRenderContext = scanEntityPreviewRender();
        }
    }

    static void popEntityRenderContext() {
        entityRenderContextDepth--;
        if (entityRenderContextDepth <= 0) {
            entityRenderContextDepth = 0;
            entityPreviewRenderContext = false;
        }
    }

    private static boolean scanEntityPreviewRender() {
        // HUD/GUI previews only draw outside the world pass; skip the per-draw stack capture inside it.
        if (com.voidsrift.riftflux.client.WorldRenderPass.isActive()) return false;
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (int i = 0; i < stack.length; i++) {
            String className = stack[i].getClassName();
            if (className == null) {
                continue;
            }
            if (className.startsWith(WDMLA_ROOT) || className.startsWith(WAILA_ROOT)) {
                return true;
            }
            if (CaseInsensitiveString.contains(className, DAMAGE_INDICATOR_STACK_TOKEN)) {
                return true;
            }
        }
        return false;
    }

    private static DucklingLightmapCompat createLightmapCompat() {
        if (!hasClass("com.falsepattern.rple.api.client.RPLETessBrightnessUtil")) {
            return new NoopLightmapCompat();
        }

        return new DucklingRPLELightmapCompat();
    }

    private static boolean hasClass(String className) {
        try {
            ClassLoader loader = DucklingRenderState.class.getClassLoader();
            return loader.getResource(className.replace('.', '/') + ".class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class NoopLightmapCompat implements DucklingLightmapCompat {
        @Override
        public long lastLightMapRGB64() {
            return 0L;
        }

        @Override
        public boolean restoreLightMapTextureCoords(long rgb64) {
            return false;
        }

        @Override
        public boolean setLightMapTextureCoords(float brightnessX, float brightnessY) {
            return false;
        }

        @Override
        public boolean usesPackedLightmap() {
            return false;
        }
    }
}

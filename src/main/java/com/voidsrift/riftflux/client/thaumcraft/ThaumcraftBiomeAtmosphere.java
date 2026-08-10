package com.voidsrift.riftflux.client.thaumcraft;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.biome.BiomeGenBase;

/** Client-only atmosphere state shared by Thaumcraft biome and renderer mixins. */
public final class ThaumcraftBiomeAtmosphere {
    private static final float MAX_FRAME_SECONDS = 0.25F;

    private static final float EERIE_SKY_RED = 0.14F;
    private static final float EERIE_SKY_GREEN = 0.145F;
    private static final float EERIE_SKY_BLUE = 0.15F;
    private static final float TAINT_SKY_RED = 0.095F;
    private static final float TAINT_SKY_GREEN = 0.09F;
    private static final float TAINT_SKY_BLUE = 0.10F;

    private static final float EERIE_FOG_RED = 0.12F;
    private static final float EERIE_FOG_GREEN = 0.125F;
    private static final float EERIE_FOG_BLUE = 0.13F;
    private static final float TAINT_FOG_RED = 0.045F;
    private static final float TAINT_FOG_GREEN = 0.025F;
    private static final float TAINT_FOG_BLUE = 0.065F;

    private static final float EERIE_FOG_START = 2.0F;
    private static final float EERIE_FOG_END = 48.0F;
    private static final float TAINT_FOG_START = 0.0F;
    private static final float TAINT_FOG_END = 26.0F;

    private static int eerieBiomeId = -1;
    private static int taintBiomeId = -1;
    private static WorldClient activeWorld;
    private static long lastUpdateNanos;
    private static float eerieStrength;
    private static float taintStrength;

    private ThaumcraftBiomeAtmosphere() {
    }

    public static void registerEerieBiome(int biomeId) {
        eerieBiomeId = biomeId;
    }

    public static void registerTaintBiome(int biomeId) {
        taintBiomeId = biomeId;
    }

    public static Vec3 applySkyColor(WorldClient world, Entity view, float partialTicks, Vec3 original) {
        if (original == null || !isRenderView(view)) {
            return original;
        }

        update(world, view);
        float eerie = smoothStep(eerieStrength);
        float taint = smoothStep(taintStrength);
        float total = clamp01(eerie + taint);
        if (total <= 0.001F) {
            return original;
        }

        float weight = eerie + taint;
        float targetRed = (EERIE_SKY_RED * eerie + TAINT_SKY_RED * taint) / weight;
        float targetGreen = (EERIE_SKY_GREEN * eerie + TAINT_SKY_GREEN * taint) / weight;
        float targetBlue = (EERIE_SKY_BLUE * eerie + TAINT_SKY_BLUE * taint) / weight;
        return Vec3.createVectorHelper(
                mix((float) original.xCoord, targetRed, total),
                mix((float) original.yCoord, targetGreen, total),
                mix((float) original.zCoord, targetBlue, total)
        );
    }

    public static float[] resolveFogColor(
            WorldClient world,
            Entity view,
            float partialTicks,
            float originalRed,
            float originalGreen,
            float originalBlue
    ) {
        if (!isRenderView(view)) {
            return null;
        }

        update(world, view);
        float eerie = smoothStep(eerieStrength);
        float taint = smoothStep(taintStrength);
        float total = clamp01(eerie + taint);
        if (total <= 0.001F) {
            return null;
        }

        float weight = eerie + taint;
        float targetRed = (EERIE_FOG_RED * eerie + TAINT_FOG_RED * taint) / weight;
        float targetGreen = (EERIE_FOG_GREEN * eerie + TAINT_FOG_GREEN * taint) / weight;
        float targetBlue = (EERIE_FOG_BLUE * eerie + TAINT_FOG_BLUE * taint) / weight;
        return new float[] {
                mix(originalRed, targetRed, total),
                mix(originalGreen, targetGreen, total),
                mix(originalBlue, targetBlue, total)
        };
    }

    public static boolean isActive(WorldClient world, Entity view) {
        if (!isRenderView(view)) {
            return false;
        }
        update(world, view);
        return eerieStrength + taintStrength > 0.001F;
    }

    public static float[] resolveFogDistance(
            WorldClient world,
            Entity view,
            float farPlaneDistance,
            boolean negativeFogMode
    ) {
        if (!isRenderView(view)) {
            return null;
        }

        update(world, view);
        float eerie = smoothStep(eerieStrength);
        float taint = smoothStep(taintStrength);
        float total = clamp01(eerie + taint);
        if (total <= 0.001F) {
            return null;
        }

        float distanceStrength = clamp01(
                eerie * clamp01(ModConfig.thaumcraftEerieBiomeFogThicknessPercent / 100.0F)
                        + taint * clamp01(ModConfig.thaumcraftTaintedLandFogThicknessPercent / 100.0F)
        );
        if (distanceStrength <= 0.001F) {
            return null;
        }

        float weight = eerie + taint;
        float targetStart = (EERIE_FOG_START * eerie + TAINT_FOG_START * taint) / weight;
        float targetEnd = (EERIE_FOG_END * eerie + TAINT_FOG_END * taint) / weight;
        targetEnd = Math.max(targetStart + 1.0F, Math.min(farPlaneDistance, targetEnd));

        float vanillaStart = negativeFogMode ? 0.0F : farPlaneDistance * 0.75F;
        float vanillaEnd = negativeFogMode ? farPlaneDistance * 0.8F : farPlaneDistance;
        return new float[] {
                mix(vanillaStart, targetStart, distanceStrength),
                mix(vanillaEnd, targetEnd, distanceStrength)
        };
    }

    private static boolean isRenderView(Entity view) {
        Minecraft mc = Minecraft.getMinecraft();
        return view != null && mc != null && mc.renderViewEntity == view;
    }

    private static void update(WorldClient world, Entity view) {
        long now = System.nanoTime();
        if (world == null || activeWorld != world) {
            activeWorld = world;
            lastUpdateNanos = now;
            eerieStrength = 0.0F;
            taintStrength = 0.0F;
        }
        if (world == null || view == null) {
            return;
        }

        float elapsedSeconds = Math.min(
                MAX_FRAME_SECONDS,
                Math.max(0.0F, (now - lastUpdateNanos) / 1_000_000_000.0F)
        );
        lastUpdateNanos = now;

        BiomeGenBase biome = world.getBiomeGenForCoords(
                MathHelper.floor_double(view.posX),
                MathHelper.floor_double(view.posZ)
        );
        int biomeId = biome == null ? -1 : biome.biomeID;
        float eerieTarget = ModConfig.thaumcraftEerieBiomeHeavyDarkFog
                && eerieBiomeId >= 0
                && biomeId == eerieBiomeId ? 1.0F : 0.0F;
        float taintTarget = ModConfig.thaumcraftTaintedLandHeavyDarkFog
                && taintBiomeId >= 0
                && biomeId == taintBiomeId ? 1.0F : 0.0F;
        float eerieStep = elapsedSeconds / Math.max(0.1F, ModConfig.thaumcraftEerieBiomeFogFadeSeconds);
        float taintStep = elapsedSeconds / Math.max(0.1F, ModConfig.thaumcraftTaintedLandFogFadeSeconds);
        eerieStrength = approach(eerieStrength, eerieTarget, eerieStep);
        taintStrength = approach(taintStrength, taintTarget, taintStep);
    }

    private static float approach(float current, float target, float step) {
        if (current < target) {
            return Math.min(target, current + step);
        }
        return Math.max(target, current - step);
    }

    private static float smoothStep(float value) {
        float clamped = clamp01(value);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static float mix(float from, float to, float strength) {
        return from * (1.0F - strength) + to * strength;
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}

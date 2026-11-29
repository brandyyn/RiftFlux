package com.voidsrift.riftflux.client.thaumcraft;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mist.MistRenderer;
import com.voidsrift.riftflux.spawning.CurseCapHolder;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import java.lang.ref.WeakReference;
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
    private static final float TAINT_SKY_RED = 0.055F;
    private static final float TAINT_SKY_GREEN = 0.018F;
    private static final float TAINT_SKY_BLUE = 0.085F;

    private static final float EERIE_FOG_RED = EERIE_SKY_RED;
    private static final float EERIE_FOG_GREEN = EERIE_SKY_GREEN;
    private static final float EERIE_FOG_BLUE = EERIE_SKY_BLUE;
    private static final float TAINT_FOG_RED = TAINT_SKY_RED;
    private static final float TAINT_FOG_GREEN = TAINT_SKY_GREEN;
    private static final float TAINT_FOG_BLUE = TAINT_SKY_BLUE;

    private static final float EERIE_FOG_START = 2.0F;
    private static final float EERIE_FOG_END = 48.0F;
    private static final float TAINT_FOG_START = 0.0F;
    private static final float TAINT_FOG_END = 14.0F;
    private static final float[] CURSE_FOG_BLACK = {0.0F, 0.0F, 0.0F};

    private static int eerieBiomeId = -1;
    private static int taintBiomeId = -1;
    private static WeakReference<WorldClient> activeWorld = new WeakReference<WorldClient>(null);
    private static WeakReference<Entity> frameView = new WeakReference<Entity>(null);
    private static boolean frameActive, frameUpdated;
    private static int frameBiomeX, frameBiomeZ;
    private static long lastUpdateNanos;
    private static float eerieStrength;
    private static float taintStrength;

    private ThaumcraftBiomeAtmosphere() {
    }

    public static void beginFrame() {
        frameActive = true;
        frameUpdated = false;
    }

    public static void endFrame() {
        frameActive = frameUpdated = false;
    }

    public static void registerEerieBiome(int biomeId) {
        eerieBiomeId = biomeId;
    }

    public static void registerTaintBiome(int biomeId) {
        taintBiomeId = biomeId;
    }

    public static Vec3 applySkyColor(WorldClient world, Entity view, float partialTicks, Vec3 original) {
        if (original != null && hasCurseFog(view) && Minecraft.getMinecraft().renderViewEntity == view
                && MistRenderer.density(world, (EntityLivingBase) view, partialTicks) <= 0.0F) {
            Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, (EntityLivingBase) view, partialTicks);
            Material material = block == null ? Material.air : block.getMaterial();
            if (material != Material.water && material != Material.lava) {
                return Vec3.createVectorHelper(0.0, 0.0, 0.0);
            }
        }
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
        if (hasCurseFog(view)) return CURSE_FOG_BLACK;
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

    public static boolean hasCurseFog(Entity view) {
        return ModConfig.enableGravestoneModule && ModConfig.curseBlackFog
                && view instanceof EntityLivingBase && view instanceof CurseCapHolder
                && ((CurseCapHolder) view).riftflux$isCursed()
                && !((EntityLivingBase) view).isPotionActive(Potion.blindness);
    }

    public static boolean isActive(WorldClient world, Entity view) {
        if (hasCurseFog(view)) return true;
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

        float eerieThickness = clamp01(ModConfig.thaumcraftEerieBiomeFogThicknessPercent / 100.0F);
        float taintThickness = clamp01(ModConfig.thaumcraftTaintedLandFogThicknessPercent / 100.0F);
        if (eerie * eerieThickness + taint * taintThickness <= 0.001F) {
            return null;
        }

        float weight = eerie + taint;
        float vanillaStart = negativeFogMode ? 0.0F : farPlaneDistance * 0.75F;
        float vanillaEnd = negativeFogMode ? farPlaneDistance * 0.8F : farPlaneDistance;
        float eerieStart = eerieThickness <= 0.0F ? vanillaStart : EERIE_FOG_START;
        float taintStart = taintThickness <= 0.0F ? vanillaStart : TAINT_FOG_START;
        float eerieEnd = resolveConfiguredFogEnd(farPlaneDistance, EERIE_FOG_END, eerieThickness, vanillaEnd);
        float taintEnd = resolveConfiguredFogEnd(farPlaneDistance, TAINT_FOG_END, taintThickness, vanillaEnd);
        float targetStart = (eerieStart * eerie + taintStart * taint) / weight;
        float targetEnd = (eerieEnd * eerie + taintEnd * taint) / weight;
        targetEnd = Math.max(targetStart + 1.0F, targetEnd);
        return new float[] {
                mix(vanillaStart, targetStart, total),
                mix(vanillaEnd, targetEnd, total)
        };
    }

    private static boolean isRenderView(Entity view) {
        if (!ModConfig.thaumcraftEerieBiomeHeavyDarkFog && !ModConfig.thaumcraftTaintedLandHeavyDarkFog
                && eerieStrength == 0.0F && taintStrength == 0.0F) return false;
        Minecraft mc = Minecraft.getMinecraft();
        return view != null && mc != null && mc.renderViewEntity == view;
    }

    private static void update(WorldClient world, Entity view) {
        int biomeX = view == null ? 0 : MathHelper.floor_double(view.posX);
        int biomeZ = view == null ? 0 : MathHelper.floor_double(view.posZ);
        // Biome providers/packets may mutate biome data without a setter event. Read it
        // once per frame, shared by sky and fog consumers; never reuse across frames.
        if (frameActive && frameUpdated && activeWorld.get() == world && frameView.get() == view
                && frameBiomeX == biomeX && frameBiomeZ == biomeZ) return;
        long now = System.nanoTime();
        if (world == null || activeWorld.get() != world) {
            if (activeWorld.get() != world) activeWorld = new WeakReference<WorldClient>(world);
            lastUpdateNanos = now;
            eerieStrength = 0.0F;
            taintStrength = 0.0F;
        }
        if (world == null || view == null) {
            return;
        }
        frameUpdated = frameActive;
        if (frameView.get() != view) frameView = new WeakReference<Entity>(view);
        frameBiomeX = biomeX;
        frameBiomeZ = biomeZ;

        float elapsedSeconds = Math.min(
                MAX_FRAME_SECONDS,
                Math.max(0.0F, (now - lastUpdateNanos) / 1_000_000_000.0F)
        );
        lastUpdateNanos = now;

        BiomeGenBase biome = (ModConfig.thaumcraftEerieBiomeHeavyDarkFog && eerieBiomeId >= 0)
                || (ModConfig.thaumcraftTaintedLandHeavyDarkFog && taintBiomeId >= 0)
                ? world.getBiomeGenForCoords(biomeX, biomeZ) : null;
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

    private static float resolveConfiguredFogEnd(
            float farPlaneDistance,
            float fullThicknessEnd,
            float thickness,
            float vanillaEnd
    ) {
        if (thickness <= 0.0F) {
            return vanillaEnd;
        }
        return Math.min(farPlaneDistance, fullThicknessEnd / thickness);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}

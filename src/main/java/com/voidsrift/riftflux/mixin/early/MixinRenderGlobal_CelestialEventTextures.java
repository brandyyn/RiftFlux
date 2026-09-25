package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.mist.CelestialSpawnEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_CelestialEventTextures {

    @Unique
    private static final ResourceLocation rf$defaultSun = new ResourceLocation("textures/environment/sun.png");
    @Unique
    private static final ResourceLocation rf$defaultMoon = new ResourceLocation("textures/environment/moon_phases.png");

    @Unique
    private float rf$celestialSkyAlpha = 1.0F;
    @Unique
    private ResourceLocation rf$cachedSunTexture;
    @Unique
    private WorldClient rf$textureSelectionWorld;
    @Unique
    private long rf$textureSelectionDay = Long.MIN_VALUE;
    @Unique
    private long rf$textureSelectionSeed = Long.MIN_VALUE;
    @Unique
    private int rf$textureSelectionSyncRevision = Integer.MIN_VALUE;
    @Unique
    private ResourceLocation rf$selectedSunTexture;
    @Unique
    private ResourceLocation rf$selectedMoonTexture;

    @Shadow
    private WorldClient theWorld;

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
                    ordinal = 0,
                    remap = false
            ),
            require = 0
    )
    private void rf$applySunExposurePreColor(float red, float green, float blue, float alpha) {
        if (IsometricPhotoModeController.instance().isActive()) {
            this.rf$celestialSkyAlpha = 0.0F;
            GL11.glColor4f(red, green, blue, 0.0F);
            return;
        }
        this.rf$celestialSkyAlpha = alpha;
        ResourceLocation sunTexture = this.rf$resolveSunTexture();
        this.rf$cachedSunTexture = sunTexture;
        float compensation = rf$isEventTexture(sunTexture, rf$defaultSun)
                ? ModConfig.postProcessSunEventExposureCompensationPercent
                : ModConfig.postProcessSunExposureCompensationPercent;
        float multiplier = rf$exposureCompensationMultiplier(compensation);
        GL11.glColor4f(red * multiplier, green * multiplier, blue * multiplier, alpha);
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/RenderGlobal;locationSunPng:Lnet/minecraft/util/ResourceLocation;"
            )
    )
    private ResourceLocation rf$redirectSunTexture() {
        ResourceLocation texture = this.rf$cachedSunTexture != null ? this.rf$cachedSunTexture : this.rf$resolveSunTexture();
        this.rf$cachedSunTexture = null;
        return texture;
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/RenderGlobal;locationMoonPhasesPng:Lnet/minecraft/util/ResourceLocation;"
            )
    )
    private ResourceLocation rf$redirectMoonTexture() {
        ResourceLocation moonTexture = this.rf$resolveMoonTexture();
        if (IsometricPhotoModeController.instance().isActive()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.0F);
            return moonTexture;
        }
        float compensation = rf$isEventTexture(moonTexture, rf$defaultMoon)
                ? ModConfig.postProcessMoonEventExposureCompensationPercent
                : ModConfig.postProcessMoonExposureCompensationPercent;
        float multiplier = rf$exposureCompensationMultiplier(compensation);
        GL11.glColor4f(multiplier, multiplier, multiplier, this.rf$celestialSkyAlpha);
        return moonTexture;
    }

    @Unique
    private ResourceLocation rf$resolveSunTexture() {
        this.rf$refreshTextureSelection();
        return this.rf$selectedSunTexture;
    }

    @Unique
    private ResourceLocation rf$resolveMoonTexture() {
        this.rf$refreshTextureSelection();
        return this.rf$selectedMoonTexture;
    }

    @Unique
    private void rf$refreshTextureSelection() {
        long day = this.theWorld == null
                ? 0L
                : Math.floorDiv(this.theWorld.getWorldTime(), 24000L);
        long eventSeed = com.voidsrift.riftflux.client.sky.CelestialFogEventClientState.getEventSeed(this.theWorld);
        int syncRevision = com.voidsrift.riftflux.client.sky.CelestialFogEventClientState.getSyncRevision(this.theWorld);
        if (this.rf$textureSelectionSeed == eventSeed
                && this.rf$textureSelectionWorld == this.theWorld
                && this.rf$textureSelectionDay == day
                && this.rf$textureSelectionSyncRevision == syncRevision
                && this.rf$selectedSunTexture != null
                && this.rf$selectedMoonTexture != null) {
            return;
        }

        this.rf$textureSelectionWorld = this.theWorld;
        this.rf$textureSelectionDay = day;
        this.rf$textureSelectionSeed = eventSeed;
        this.rf$textureSelectionSyncRevision = syncRevision;
        this.rf$selectedSunTexture = rf$defaultSun;
        this.rf$selectedMoonTexture = rf$defaultMoon;
        if (!ModConfig.enableCelestialEventTextures) {
            return;
        }

        String sunTexture = CelestialSpawnEvents.getActiveSunEventTexture(this.theWorld, eventSeed);
        if (sunTexture != null) {
            ResourceLocation resolvedSun = this.rf$resolveVerifiedTexture(sunTexture);
            if (resolvedSun != null) {
                this.rf$selectedSunTexture = resolvedSun;
            }
        }
        String moonTexture = CelestialSpawnEvents.getActiveMoonEventTexture(this.theWorld, eventSeed);
        if (moonTexture != null) {
            ResourceLocation resolvedMoon = this.rf$resolveVerifiedTexture(moonTexture);
            if (resolvedMoon != null) {
                this.rf$selectedMoonTexture = resolvedMoon;
            }
        }
    }

    @Unique
    private static boolean rf$isEventTexture(ResourceLocation texture, ResourceLocation fallback) {
        return texture != null
                && (!texture.getResourceDomain().equals(fallback.getResourceDomain())
                || !texture.getResourcePath().equals(fallback.getResourcePath()));
    }

    @Unique
    private float rf$exposureCompensationMultiplier(float compensationPercent) {
        int dimensionId = this.theWorld == null ? 0 : this.theWorld.provider.dimensionId;
        if (!ModConfig.isPostProcessingEnabledForDimension(dimensionId)) {
            return 1.0F;
        }
        float compensation = rf$clamp(compensationPercent / 100.0F, 0.0F, 10.0F);
        if (compensation <= 0.0F) {
            return 1.0F;
        }
        float exposureScale = Math.max(0.001F, 1.0F + rf$clamp(
                ModConfig.getPostProcessExposureForDimension(dimensionId), -1.0F, 1.0F));
        float inverseExposure = 1.0F / exposureScale;
        return 1.0F + (inverseExposure - 1.0F) * compensation;
    }

    @Unique
    private static float rf$clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    @Unique
    private ResourceLocation rf$resolveVerifiedTexture(String rawPath) {
        String path = rawPath == null ? "" : rawPath.trim();
        if (path.isEmpty()) {
            return null;
        }

        ResourceLocation location;
        try {
            location = new ResourceLocation(path);
        } catch (Throwable ignored) {
            return null;
        }

        if (!rf$resourceExists(location)) {
            return null;
        }

        return location;
    }

    @Unique
    private static boolean rf$resourceExists(ResourceLocation location) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getResourceManager() == null) {
            return false;
        }

        InputStream in = null;
        try {
            IResource resource = mc.getResourceManager().getResource(location);
            if (resource == null) {
                return false;
            }
            in = resource.getInputStream();
            BufferedImage image = ImageIO.read(in);
            return image != null && image.getWidth() > 0 && image.getHeight() > 0;
        } catch (IOException ignored) {
            return false;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

}

package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.Locale;

/** Immutable post-processing values resolved once per config load. */
public final class PostProcessDimensionSettings {
    public final boolean enabled;
    public final boolean bloomAffectsHeldItem;
    public final float gamma;
    public final float brightness;
    public final float contrast;
    public final float exposure;
    public final float saturationPercent;
    public final float vibrancyPercent;
    public final float luminosityPercent;
    public final float redMultiplier;
    public final float greenMultiplier;
    public final float blueMultiplier;
    public final float shadowProtectionPercent;
    public final float bloomStrengthPercent;
    public final float bloomThreshold;
    public final float bloomRadiusPixels;
    public final float bloomResolutionPercent;
    public final float celestialBloomStrengthPercent;
    public final float celestialBloomThreshold;
    public final float celestialBloomRadiusPixels;

    private PostProcessDimensionSettings(
            boolean enabled,
            boolean bloomAffectsHeldItem,
            float gamma,
            float brightness,
            float contrast,
            float exposure,
            float saturationPercent,
            float vibrancyPercent,
            float luminosityPercent,
            float redMultiplier,
            float greenMultiplier,
            float blueMultiplier,
            float shadowProtectionPercent,
            float bloomStrengthPercent,
            float bloomThreshold,
            float bloomRadiusPixels,
            float bloomResolutionPercent,
            float celestialBloomStrengthPercent,
            float celestialBloomThreshold,
            float celestialBloomRadiusPixels
    ) {
        this.enabled = enabled;
        this.bloomAffectsHeldItem = bloomAffectsHeldItem;
        this.gamma = gamma;
        this.brightness = brightness;
        this.contrast = contrast;
        this.exposure = exposure;
        this.saturationPercent = saturationPercent;
        this.vibrancyPercent = vibrancyPercent;
        this.luminosityPercent = luminosityPercent;
        this.redMultiplier = redMultiplier;
        this.greenMultiplier = greenMultiplier;
        this.blueMultiplier = blueMultiplier;
        this.shadowProtectionPercent = shadowProtectionPercent;
        this.bloomStrengthPercent = bloomStrengthPercent;
        this.bloomThreshold = bloomThreshold;
        this.bloomRadiusPixels = bloomRadiusPixels;
        this.bloomResolutionPercent = bloomResolutionPercent;
        this.celestialBloomStrengthPercent = celestialBloomStrengthPercent;
        this.celestialBloomThreshold = celestialBloomThreshold;
        this.celestialBloomRadiusPixels = celestialBloomRadiusPixels;
    }

    public static PostProcessDimensionSettings fromGlobal() {
        return new PostProcessDimensionSettings(
                true,
                ModConfig.postProcessBloomAffectsHeldItem,
                ModConfig.postProcessGamma,
                ModConfig.postProcessBrightness,
                ModConfig.postProcessContrast,
                ModConfig.postProcessExposure,
                ModConfig.postProcessSaturationPercent,
                ModConfig.postProcessVibrancyPercent,
                ModConfig.postProcessLuminosityPercent,
                ModConfig.postProcessRedMultiplier,
                ModConfig.postProcessGreenMultiplier,
                ModConfig.postProcessBlueMultiplier,
                ModConfig.postProcessColorGradeShadowProtection,
                ModConfig.postProcessBloomStrengthPercent,
                ModConfig.postProcessBloomThreshold,
                ModConfig.postProcessBloomRadiusPixels,
                ModConfig.postProcessBloomResolutionPercent,
                ModConfig.postProcessCelestialBloomStrengthPercent,
                ModConfig.postProcessCelestialBloomThreshold,
                ModConfig.postProcessCelestialBloomRadiusPixels
        );
    }

    public static Int2ObjectMap<PostProcessDimensionSettings> parse(
            String[] entries,
            PostProcessDimensionSettings defaults
    ) {
        Int2ObjectOpenHashMap<PostProcessDimensionSettings> parsed =
                new Int2ObjectOpenHashMap<PostProcessDimensionSettings>();
        if (entries == null || defaults == null) {
            return parsed;
        }

        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }
            String[] fields = entry.split("\\|", -1);
            if (fields.length < 2) {
                warn(entry, "expected dimensionId|key=value fields");
                continue;
            }

            int dimensionId;
            try {
                dimensionId = Integer.parseInt(fields[0].trim());
            } catch (NumberFormatException ignored) {
                warn(entry, "invalid dimension ID");
                continue;
            }

            MutableSettings mutable = new MutableSettings(parsed.containsKey(dimensionId)
                    ? parsed.get(dimensionId)
                    : defaults);
            boolean valid = true;
            for (int i = 1; i < fields.length; ++i) {
                String field = fields[i].trim();
                if (field.isEmpty()) {
                    continue;
                }
                int separator = field.indexOf('=');
                if (separator <= 0 || separator == field.length() - 1) {
                    warn(entry, "invalid key=value field");
                    valid = false;
                    break;
                }
                if (!mutable.apply(field.substring(0, separator), field.substring(separator + 1))) {
                    warn(entry, "invalid or out-of-range value in " + field);
                    valid = false;
                    break;
                }
            }
            if (valid) {
                parsed.put(dimensionId, mutable.build());
            }
        }
        return parsed;
    }

    private static final class MutableSettings {
        private boolean enabled;
        private boolean bloomAffectsHeldItem;
        private float gamma;
        private float brightness;
        private float contrast;
        private float exposure;
        private float saturationPercent;
        private float vibrancyPercent;
        private float luminosityPercent;
        private float redMultiplier;
        private float greenMultiplier;
        private float blueMultiplier;
        private float shadowProtectionPercent;
        private float bloomStrengthPercent;
        private float bloomThreshold;
        private float bloomRadiusPixels;
        private float bloomResolutionPercent;
        private float celestialBloomStrengthPercent;
        private float celestialBloomThreshold;
        private float celestialBloomRadiusPixels;

        private MutableSettings(PostProcessDimensionSettings source) {
            this.enabled = source.enabled;
            this.bloomAffectsHeldItem = source.bloomAffectsHeldItem;
            this.gamma = source.gamma;
            this.brightness = source.brightness;
            this.contrast = source.contrast;
            this.exposure = source.exposure;
            this.saturationPercent = source.saturationPercent;
            this.vibrancyPercent = source.vibrancyPercent;
            this.luminosityPercent = source.luminosityPercent;
            this.redMultiplier = source.redMultiplier;
            this.greenMultiplier = source.greenMultiplier;
            this.blueMultiplier = source.blueMultiplier;
            this.shadowProtectionPercent = source.shadowProtectionPercent;
            this.bloomStrengthPercent = source.bloomStrengthPercent;
            this.bloomThreshold = source.bloomThreshold;
            this.bloomRadiusPixels = source.bloomRadiusPixels;
            this.bloomResolutionPercent = source.bloomResolutionPercent;
            this.celestialBloomStrengthPercent = source.celestialBloomStrengthPercent;
            this.celestialBloomThreshold = source.celestialBloomThreshold;
            this.celestialBloomRadiusPixels = source.celestialBloomRadiusPixels;
        }

        private boolean apply(String rawKey, String rawValue) {
            String key = rawKey.trim().toLowerCase(Locale.ROOT);
            try {
                if ("enabled".equals(key)) {
                    enabled = parseBoolean(rawValue);
                } else if ("bloomaffectshelditem".equals(key)) {
                    bloomAffectsHeldItem = parseBoolean(rawValue);
                } else if ("gamma".equals(key)) {
                    gamma = parseFloat(rawValue, 0.0F, 1.0F);
                } else if ("brightness".equals(key)) {
                    brightness = parseFloat(rawValue, -1.0F, 1.0F);
                } else if ("contrast".equals(key)) {
                    contrast = parseFloat(rawValue, -1.0F, 1.0F);
                } else if ("exposure".equals(key)) {
                    exposure = parseFloat(rawValue, -1.0F, 1.0F);
                } else if ("saturation".equals(key) || "saturationpercent".equals(key)) {
                    saturationPercent = parseFloat(rawValue, -100.0F, 100.0F);
                } else if ("vibrancy".equals(key) || "vibrancypercent".equals(key)) {
                    vibrancyPercent = parseFloat(rawValue, -100.0F, 100.0F);
                } else if ("luminosity".equals(key) || "luminositypercent".equals(key)) {
                    luminosityPercent = parseFloat(rawValue, -100.0F, 100.0F);
                } else if ("red".equals(key) || "redmultiplier".equals(key)) {
                    redMultiplier = parseFloat(rawValue, 0.0F, 3.0F);
                } else if ("green".equals(key) || "greenmultiplier".equals(key)) {
                    greenMultiplier = parseFloat(rawValue, 0.0F, 3.0F);
                } else if ("blue".equals(key) || "bluemultiplier".equals(key)) {
                    blueMultiplier = parseFloat(rawValue, 0.0F, 3.0F);
                } else if ("shadowprotection".equals(key) || "shadowprotectionpercent".equals(key)) {
                    shadowProtectionPercent = parseFloat(rawValue, 0.0F, 100.0F);
                } else if ("bloomstrength".equals(key) || "bloomstrengthpercent".equals(key)) {
                    bloomStrengthPercent = parseFloat(rawValue, 0.0F, 100.0F);
                } else if ("bloomthreshold".equals(key)) {
                    bloomThreshold = parseFloat(rawValue, 0.0F, 1.0F);
                } else if ("bloomradius".equals(key) || "bloomradiuspixels".equals(key)) {
                    bloomRadiusPixels = parseFloat(rawValue, 0.25F, 16.0F);
                } else if ("bloomresolution".equals(key) || "bloomresolutionpercent".equals(key)) {
                    bloomResolutionPercent = parseFloat(rawValue, 25.0F, 100.0F);
                } else if ("celestialbloomstrength".equals(key) || "celestialbloomstrengthpercent".equals(key)) {
                    celestialBloomStrengthPercent = parseFloat(rawValue, 0.0F, 800.0F);
                } else if ("celestialbloomthreshold".equals(key)) {
                    celestialBloomThreshold = parseFloat(rawValue, 0.0F, 100.0F);
                } else if ("celestialbloomradius".equals(key) || "celestialbloomradiuspixels".equals(key)) {
                    celestialBloomRadiusPixels = parseFloat(rawValue, 0.25F, 32.0F);
                } else {
                    return false;
                }
                return true;
            } catch (NumberFormatException ignored) {
                return false;
            }
        }

        private PostProcessDimensionSettings build() {
            return new PostProcessDimensionSettings(
                    enabled,
                    bloomAffectsHeldItem,
                    gamma,
                    brightness,
                    contrast,
                    exposure,
                    saturationPercent,
                    vibrancyPercent,
                    luminosityPercent,
                    redMultiplier,
                    greenMultiplier,
                    blueMultiplier,
                    shadowProtectionPercent,
                    bloomStrengthPercent,
                    bloomThreshold,
                    bloomRadiusPixels,
                    bloomResolutionPercent,
                    celestialBloomStrengthPercent,
                    celestialBloomThreshold,
                    celestialBloomRadiusPixels
            );
        }

        private static boolean parseBoolean(String value) {
            if ("true".equalsIgnoreCase(value.trim())) {
                return true;
            }
            if ("false".equalsIgnoreCase(value.trim())) {
                return false;
            }
            throw new NumberFormatException("not a boolean");
        }

        private static float parseFloat(String value, float minimum, float maximum) {
            float parsed = Float.parseFloat(value.trim());
            if (Float.isNaN(parsed) || Float.isInfinite(parsed) || parsed < minimum || parsed > maximum) {
                throw new NumberFormatException("outside range");
            }
            return parsed;
        }
    }

    private static void warn(String entry, String reason) {
        FMLLog.warning("[RiftFlux] Ignoring PostProcessDimensionOverrides entry '%s': %s.", entry, reason);
    }
}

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
    // Derived once per immutable settings object; consumed by all passes/programs.
    public final boolean colorGradeActive;
    final float bloomResolutionScale;
    final float uploadGamma;
    final float gradeGain;
    final float gradeBias;
    final float gradeExponent;
    final float gradeDeltaLn2;
    final boolean fastGammaEligible;
    final boolean fastGammaPolynomialEligible;
    final float gammaPolynomialX;
    final float gammaPolynomialY;
    final float gammaPolynomialZ;
    final float gammaPolynomialErrorBound;
    final float bloomLogStrength;
    final boolean linearGradeEligible;
    final float gradeLinearScale;
    final float gradeLinearLuma;
    final float gradeLinearBias;
    final float gradeShadowEdge;
    final float gradeShadowInverseRange;
    final float gradeShadowLumaRed;
    final float gradeShadowLumaGreen;
    final float gradeShadowLumaBlue;
    final float gradeShadowLumaOffset;
    final float uploadBrightness;
    final float uploadContrast;
    final float uploadExposure;
    final float uploadSaturation;
    final float uploadVibrancy;
    final float uploadLuminosity;
    final float uploadRedMultiplier;
    final float uploadGreenMultiplier;
    final float uploadBlueMultiplier;
    final float uploadColorGradeShadowProtection;
    final float uploadBloomStrength;
    final float uploadBloomThreshold;
    final float uploadBloomRadius;
    final float uploadCelestialBloomStrength;
    final float uploadCelestialBloomThreshold;
    final float uploadCelestialBloomRadius;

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
        this.uploadGamma = clamp01(gamma);
        this.uploadBrightness = clamp(brightness, -1.0F, 1.0F);
        this.uploadContrast = clamp(contrast, -1.0F, 1.0F);
        this.uploadExposure = clamp(exposure, -1.0F, 1.0F);
        this.uploadSaturation = clamp(saturationPercent / 100.0F, -1.0F, 1.0F);
        this.uploadVibrancy = clamp(vibrancyPercent / 100.0F, -1.0F, 1.0F);
        this.uploadLuminosity = clamp(luminosityPercent / 100.0F, -1.0F, 1.0F);
        this.uploadRedMultiplier = clamp(redMultiplier, 0.0F, 3.0F);
        this.uploadGreenMultiplier = clamp(greenMultiplier, 0.0F, 3.0F);
        this.uploadBlueMultiplier = clamp(blueMultiplier, 0.0F, 3.0F);
        // Fold the sequential brightness, contrast and exposure operations once per settings change.
        this.gradeGain = (1.0F + uploadContrast) * (1.0F + uploadExposure);
        this.gradeBias = (uploadBrightness * (1.0F + uploadContrast) - 0.5F * uploadContrast)
                * (1.0F + uploadExposure);
        this.gradeExponent = 1.5F - uploadGamma;
        this.gradeDeltaLn2 = (gradeExponent - 1.0F) * 0.6931471805599453F;
        // The second-order gamma remainder on [0,1] is below 0.000033 in this range.
        // Bound subsequent amplification; other settings retain the exact power function.
        float amplification = gradeGain * (1.0F + 1.8556F * Math.max(0.0F, uploadSaturation))
                * (1.0F + 4.0F * Math.abs(uploadVibrancy))
                * Math.max(uploadRedMultiplier, Math.max(uploadGreenMultiplier, uploadBlueMultiplier));
        this.fastGammaEligible = uploadGamma >= 0.45F && uploadGamma <= 0.55F && amplification <= 24.0F;
        // Cubics approximate x*ln(x) and x*ln(x)^2 with exact zero/unity endpoints.
        // Bound both this approximation and the previous Taylor path before selecting it.
        double delta = (double) gradeExponent - 1.0D;
        double halfDeltaSquared = delta * delta * 0.5D;
        double coefficientX = 1.0D - 2.280735763251118D * delta + 4.260420839948786D * halfDeltaSquared;
        double coefficientY = 3.9086349542088623D * delta - 10.120355497225296D * halfDeltaSquared;
        double coefficientZ = -1.6278991909577447D * delta + 5.85993465727651D * halfDeltaSquared;
        this.gammaPolynomialX = (float) coefficientX;
        this.gammaPolynomialY = (float) coefficientY;
        this.gammaPolynomialZ = (float) coefficientZ;
        double absoluteDelta = Math.abs(delta);
        double remainder = absoluteDelta * absoluteDelta * absoluteDelta / 6.0D
                * Math.exp(-3.0D) * Math.pow(3.0D / (1.0D - absoluteDelta), 3.0D);
        double coefficientRounding = Math.abs(gammaPolynomialX - coefficientX)
                + Math.abs(gammaPolynomialY - coefficientY) + Math.abs(gammaPolynomialZ - coefficientZ);
        this.gammaPolynomialErrorBound = (float) (amplification * (absoluteDelta * 0.04571D
                + halfDeltaSquared * 0.26103D + 2.0D * remainder + coefficientRounding + 0.000001D));
        this.fastGammaPolynomialEligible = fastGammaEligible && gammaPolynomialErrorBound <= 0.003F;
        this.uploadColorGradeShadowProtection = clamp01(shadowProtectionPercent / 100.0F);
        // With vibrancy inactive, saturation and luminosity are linear transforms.
        // Match the reference shader's epsilon before folding their coefficients.
        this.linearGradeEligible = Math.abs(uploadVibrancy) <= 0.00001F;
        float saturation = Math.abs(uploadSaturation) > 0.00001F ? uploadSaturation : 0.0F;
        float luminosity = Math.abs(uploadLuminosity) > 0.00001F ? uploadLuminosity : 0.0F;
        float luminosityScale = 1.0F - Math.abs(luminosity);
        this.gradeLinearScale = gradeGain * (1.0F + saturation) * luminosityScale;
        this.gradeLinearLuma = -gradeGain * saturation * luminosityScale;
        this.gradeLinearBias = gradeBias * luminosityScale + Math.max(0.0F, luminosity);
        this.gradeShadowEdge = uploadColorGradeShadowProtection * 0.35F;
        this.gradeShadowInverseRange = 1.0F / (Math.max(uploadColorGradeShadowProtection, 0.001F)
                - gradeShadowEdge);
        this.gradeShadowLumaRed = 0.2126F * gradeShadowInverseRange;
        this.gradeShadowLumaGreen = 0.7152F * gradeShadowInverseRange;
        this.gradeShadowLumaBlue = 0.0722F * gradeShadowInverseRange;
        this.gradeShadowLumaOffset = -gradeShadowEdge * gradeShadowInverseRange;
        this.uploadBloomStrength = clamp01(bloomStrengthPercent / 100.0F);
        this.bloomLogStrength = uploadBloomStrength > 0.0F
                ? (float) (Math.log((double) uploadBloomStrength * 0.22D) / Math.log(2.0D)) : 0.0F;
        this.uploadBloomThreshold = clamp01(bloomThreshold);
        this.uploadBloomRadius = Math.max(0.25F, bloomRadiusPixels);
        this.uploadCelestialBloomStrength = Math.max(0.0F, celestialBloomStrengthPercent / 100.0F);
        this.uploadCelestialBloomThreshold = clamp01(celestialBloomThreshold / 100.0F);
        this.uploadCelestialBloomRadius = Math.max(0.25F, celestialBloomRadiusPixels);
        this.bloomResolutionScale = clamp(bloomResolutionPercent / 100.0F, 0.25F, 1.0F);
        this.colorGradeActive = Math.abs(gamma - 0.5F) > 0.001F
                || Math.abs(brightness) > 0.001F || Math.abs(contrast) > 0.001F
                || Math.abs(exposure) > 0.001F || Math.abs(saturationPercent) > 0.001F
                || Math.abs(vibrancyPercent) > 0.001F || Math.abs(luminosityPercent) > 0.001F
                || Math.abs(redMultiplier - 1.0F) > 0.001F
                || Math.abs(greenMultiplier - 1.0F) > 0.001F
                || Math.abs(blueMultiplier - 1.0F) > 0.001F;
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    private static float clamp01(float value) {
        return clamp(value, 0.0F, 1.0F);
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

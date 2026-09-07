package com.voidsrift.riftflux.painting;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.EnumHelper;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class CustomPaintingRegistry {

    private static final Map<String, ResourceLocation> CUSTOM_TEXTURES_BY_TITLE = new HashMap<String, ResourceLocation>();
    private static final Set<String> CUSTOM_FULL_TEXTURES = new HashSet<String>();
    private static final String FALLBACK_TEXTURE = "riftflux:textures/painting/custom_paintings.png";

    private static boolean registered;

    private CustomPaintingRegistry() {}

    private static boolean mistRegistered;

    private static void registerMistPaintings() {
        if (mistRegistered || !com.voidsrift.riftflux.mist.MistConfig.enabled
                || !com.voidsrift.riftflux.mist.MistConfig.paintings) return;
        mistRegistered = true;
        ResourceLocation texture = new ResourceLocation("mist:textures/painting/mist_paintings.png");
        EnumHelper.addArt("MIST_CLIFF", "Mist_cliff", 16, 16, 0, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_cliff", texture);
        EnumHelper.addArt("MIST_BUSHES", "Mist_bushes", 16, 16, 16, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_bushes", texture);
        EnumHelper.addArt("MIST_FOG_OCEAN", "Mist_fog_ocean", 16, 16, 32, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_fog_ocean", texture);
        EnumHelper.addArt("MIST_MORNING", "Mist_morning", 16, 16, 48, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_morning", texture);
        EnumHelper.addArt("MIST_WATERING_PLACE", "Mist_watering_place", 16, 16, 64, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_watering_place", texture);
        EnumHelper.addArt("MIST_EARLY_SPRING", "Mist_early_spring", 16, 16, 80, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_early_spring", texture);
        EnumHelper.addArt("MIST_HOT_DAY", "Mist_hot_day", 16, 16, 96, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_hot_day", texture);
        EnumHelper.addArt("MIST_ETUDE", "Mist_etude", 16, 16, 112, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_etude", texture);
        EnumHelper.addArt("MIST_OAKS", "Mist_oaks", 32, 16, 0, 32);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_oaks", texture);
        EnumHelper.addArt("MIST_SOMEWHERE", "Mist_somewhere", 32, 16, 32, 32);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_somewhere", texture);
        EnumHelper.addArt("MIST_EDGE", "Mist_edge", 32, 16, 64, 32);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_edge", texture);
        EnumHelper.addArt("MIST_SWAMP", "Mist_swamp", 16, 32, 0, 64);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_swamp", texture);
        EnumHelper.addArt("MIST_MEADOW", "Mist_meadow", 16, 16, 128, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_meadow", texture);
        EnumHelper.addArt("MIST_FALL", "Mist_fall", 16, 32, 16, 64);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_fall", texture);
        EnumHelper.addArt("MIST_POPLARS", "Mist_poplars", 16, 16, 144, 0);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_poplars", texture);
        EnumHelper.addArt("MIST_WANDERER", "Mist_wanderer", 16, 32, 32, 64);
        CUSTOM_TEXTURES_BY_TITLE.put("Mist_wanderer", texture);
    }

    public static synchronized void registerFromConfig() {
        if (registered) {
            return;
        }

        // If the config hasn't loaded yet, bail out so we can retry later.
        if (ModConfig.config == null) {
            return;
        }

        registerMistPaintings();

        if (!ModConfig.enableCustomPaintings) {
            registered = true;
            return;
        }

        String defaultTexture = normalizeTexture(ModConfig.customPaintingDefaultTexture);
        if (defaultTexture == null) {
            defaultTexture = FALLBACK_TEXTURE;
        }

        String[] entries = ModConfig.customPaintingEntries;
        if (entries == null || entries.length == 0) {
            registered = true;
            return;
        }

        Set<String> knownTitles = new HashSet<String>();
        Set<String> knownEnumNames = new HashSet<String>();
        for (EntityPainting.EnumArt art : EntityPainting.EnumArt.values()) {
            knownTitles.add(art.title);
            knownEnumNames.add(art.name());
        }

        int addedCount = 0;
        for (String raw : entries) {
            PaintingSpec spec = parseSpec(raw, defaultTexture);
            if (spec == null) {
                continue;
            }
            if (knownTitles.contains(spec.title)) {
                FMLLog.warning("[RiftFlux] Skipping custom painting '%s': motive title already exists.", spec.title);
                continue;
            }
            if (!isValidMultipleOf16(spec.sizeX) || !isValidMultipleOf16(spec.sizeY)) {
                FMLLog.warning("[RiftFlux] Skipping custom painting '%s': size must be > 0 and divisible by 16.", spec.title);
                continue;
            }
            if (spec.offsetX < 0 || spec.offsetY < 0) {
                FMLLog.warning("[RiftFlux] Skipping custom painting '%s': offsets must be >= 0.", spec.title);
                continue;
            }

            String enumName = uniqueEnumName(spec.title, knownEnumNames);
            EntityPainting.EnumArt added = EnumHelper.addArt(
                    enumName,
                    spec.title,
                    spec.sizeX,
                    spec.sizeY,
                    spec.offsetX,
                    spec.offsetY
            );

            if (added == null) {
                FMLLog.warning("[RiftFlux] Failed to add custom painting '%s'.", spec.title);
                continue;
            }

            knownEnumNames.add(enumName);
            knownTitles.add(spec.title);
            CUSTOM_TEXTURES_BY_TITLE.put(spec.title, new ResourceLocation(spec.texture));
            if (shouldUseFullTexture(spec.texture, defaultTexture)) {
                CUSTOM_FULL_TEXTURES.add(spec.title);
            }
            addedCount++;
        }

        if (addedCount > 0) {
            FMLLog.info("[RiftFlux] Registered %d custom paintings.", addedCount);
        }

        registered = true;
    }

    public static synchronized ResourceLocation getCustomTexture(EntityPainting.EnumArt art) {
        if (!registered) {
            registerFromConfig();
        }
        if (art == null) {
            return null;
        }
        return CUSTOM_TEXTURES_BY_TITLE.get(art.title);
    }

    public static synchronized boolean usesFullTexture(EntityPainting.EnumArt art) {
        if (!registered) {
            registerFromConfig();
        }
        if (art == null) {
            return false;
        }
        return CUSTOM_FULL_TEXTURES.contains(art.title);
    }

    private static boolean isValidMultipleOf16(int value) {
        return value > 0 && (value & 15) == 0;
    }

    private static String uniqueEnumName(String title, Set<String> knownEnumNames) {
        String base = sanitizeEnumName(title);
        String candidate = base;
        int i = 1;
        while (knownEnumNames.contains(candidate)) {
            candidate = base + "_" + i;
            i++;
        }
        return candidate;
    }

    private static String sanitizeEnumName(String title) {
        StringBuilder out = new StringBuilder();
        boolean previousUnderscore = false;

        for (int i = 0; i < title.length(); i++) {
            char c = title.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                out.append(Character.toUpperCase(c));
                previousUnderscore = false;
            } else if (!previousUnderscore) {
                out.append('_');
                previousUnderscore = true;
            }
        }

        int start = 0;
        int end = out.length();
        while (start < end && out.charAt(start) == '_') {
            start++;
        }
        while (end > start && out.charAt(end - 1) == '_') {
            end--;
        }

        String trimmed = start >= end ? "" : out.substring(start, end);
        if (trimmed.isEmpty()) {
            trimmed = "RIFTFLUX_ART";
        }
        if (Character.isDigit(trimmed.charAt(0))) {
            trimmed = "ART_" + trimmed;
        }
        return trimmed.toUpperCase(Locale.ROOT);
    }

    private static PaintingSpec parseSpec(String raw, String defaultTexture) {
        if (raw == null) {
            return null;
        }

        String line = raw.trim();
        if (line.isEmpty()) {
            return null;
        }

        String[] parts = line.split(";", 6);
        if (parts.length < 5) {
            FMLLog.warning("[RiftFlux] Invalid custom painting entry '%s'. Expected at least 5 ';'-separated fields.", line);
            return null;
        }

        String title = parts[0].trim();
        if (title.isEmpty()) {
            FMLLog.warning("[RiftFlux] Invalid custom painting entry '%s'. Title cannot be empty.", line);
            return null;
        }

        Integer sizeX = parseInt(parts[1], "sizeX", line);
        Integer sizeY = parseInt(parts[2], "sizeY", line);
        Integer offsetX = parseInt(parts[3], "offsetX", line);
        Integer offsetY = parseInt(parts[4], "offsetY", line);
        if (sizeX == null || sizeY == null || offsetX == null || offsetY == null) {
            return null;
        }

        String texture = parts.length >= 6 ? normalizeTexture(parts[5]) : null;
        if (texture == null) {
            texture = defaultTexture;
        }
        if (texture == null) {
            texture = FALLBACK_TEXTURE;
        }

        return new PaintingSpec(title, sizeX, sizeY, offsetX, offsetY, texture);
    }

    private static Integer parseInt(String raw, String fieldName, String sourceLine) {
        if (raw == null) {
            FMLLog.warning("[RiftFlux] Invalid custom painting entry '%s'. Field '%s' is missing.", sourceLine, fieldName);
            return null;
        }
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            FMLLog.warning("[RiftFlux] Invalid custom painting entry '%s'. Field '%s' must be an integer.", sourceLine, fieldName);
            return null;
        }
    }

    private static String normalizeTexture(String raw) {
        if (raw == null) {
            return null;
        }
        String texture = raw.trim();
        return texture.isEmpty() ? null : texture;
    }

    private static boolean shouldUseFullTexture(String texture, String defaultTexture) {
        String normalizedTexture = normalizeTexture(texture);
        if (normalizedTexture == null) {
            return false;
        }
        String normalizedDefault = normalizeTexture(defaultTexture);
        if (normalizedDefault != null && normalizedTexture.equalsIgnoreCase(normalizedDefault)) {
            return false;
        }
        return !normalizedTexture.equalsIgnoreCase(FALLBACK_TEXTURE);
    }

    private static final class PaintingSpec {
        private final String title;
        private final int sizeX;
        private final int sizeY;
        private final int offsetX;
        private final int offsetY;
        private final String texture;

        private PaintingSpec(String title, int sizeX, int sizeY, int offsetX, int offsetY, String texture) {
            this.title = title;
            this.sizeX = sizeX;
            this.sizeY = sizeY;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.texture = texture;
        }
    }
}

package com.voidsrift.riftflux.fishing;

import java.util.Locale;
import cpw.mods.fml.common.FMLLog;

/** One fish name and texture key from the server-authoritative fish registry. */
public final class FishingCatch {
    public final String id;
    public final String displayName;
    public final String rarity;
    /** Explicit selection weight, or -1 when the rarity fallback should be used. */
    public final int lootWeight;

    public FishingCatch(String id, String displayName) {
        this(id, displayName, "common", -1);
    }

    public FishingCatch(String id, String displayName, String rarity) {
        this(id, displayName, rarity, -1);
    }

    public FishingCatch(String id, String displayName, String rarity, int lootWeight) {
        this.id = id;
        this.displayName = displayName;
        this.rarity = normalizeRarity(rarity);
        this.lootWeight = lootWeight < 0 ? -1 : lootWeight;
    }

    public static FishingCatch parse(String raw) {
        if (raw == null) {
            return null;
        }
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 2) {
            return null;
        }

        String id = sanitizeId(parts[0]);
        String displayName = parts[1].trim();
        if (id.isEmpty() || displayName.isEmpty()) {
            return null;
        }

        String rarity = parts.length > 2 ? parts[2] : "common";
        int lootWeight = -1;
        if (parts.length > 3 && !parts[3].trim().isEmpty()) {
            try {
                lootWeight = Integer.parseInt(parts[3].trim());
                if (lootWeight < 0) {
                    FMLLog.warning("[RiftFlux] Fishing fish loot weight cannot be negative: %s", raw);
                    lootWeight = -1;
                }
            } catch (NumberFormatException exception) {
                FMLLog.warning("[RiftFlux] Ignoring invalid fishing fish loot weight: %s", raw);
                lootWeight = -1;
            }
        }
        return new FishingCatch(id, displayName, rarity, lootWeight);
    }

    static String normalizeRarity(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        StringBuilder result = new StringBuilder(normalized.length());
        boolean underscore = false;
        for (int i = 0; i < normalized.length(); i++) {
            char character = normalized.charAt(i);
            if ((character >= 'a' && character <= 'z')
                    || (character >= '0' && character <= '9')) {
                result.append(character);
                underscore = false;
            } else if (!underscore) {
                result.append('_');
                underscore = true;
            }
        }
        int length = result.length();
        while (length > 0 && result.charAt(length - 1) == '_') {
            result.deleteCharAt(--length);
        }
        return result.length() == 0 ? "common" : result.toString();
    }

    private static String sanitizeId(String value) {
        String lower = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        StringBuilder result = new StringBuilder(lower.length());
        boolean underscore = false;
        for (int i = 0; i < lower.length(); i++) {
            char character = lower.charAt(i);
            if ((character >= 'a' && character <= 'z')
                    || (character >= '0' && character <= '9')) {
                result.append(character);
                underscore = false;
            } else if (!underscore) {
                result.append('_');
                underscore = true;
            }
        }
        int length = result.length();
        while (length > 0 && result.charAt(length - 1) == '_') {
            result.deleteCharAt(--length);
        }
        return result.toString();
    }
}

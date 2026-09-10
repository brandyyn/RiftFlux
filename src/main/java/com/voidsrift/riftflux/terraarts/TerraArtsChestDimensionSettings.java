package com.voidsrift.riftflux.terraarts;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

/**
 * Immutable per-dimension TerraArts chest spawn settings.  The configured
 * entries also form the dimension whitelist: a dimension is allowed when it
 * has an entry, while an empty list keeps the existing "all dimensions"
 * convention and uses the global ranges.
 */
public final class TerraArtsChestDimensionSettings {
    public final int woodMinY;
    public final int woodMaxY;
    public final int goldMinY;
    public final int goldMaxY;

    private TerraArtsChestDimensionSettings(int woodMinY, int woodMaxY, int goldMinY, int goldMaxY) {
        this.woodMinY = woodMinY;
        this.woodMaxY = woodMaxY;
        this.goldMinY = goldMinY;
        this.goldMaxY = goldMaxY;
    }

    public static Int2ObjectMap<TerraArtsChestDimensionSettings> parse(
            String[] entries,
            int defaultWoodMinY,
            int defaultWoodMaxY,
            int defaultGoldMinY,
            int defaultGoldMaxY) {
        Int2ObjectOpenHashMap<TerraArtsChestDimensionSettings> parsed =
                new Int2ObjectOpenHashMap<TerraArtsChestDimensionSettings>();
        if (entries == null) {
            return parsed;
        }

        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }

            String[] fields = entry.split("\\|", -1);
            if (fields.length != 1 && fields.length != 3 && fields.length != 5) {
                warn(entry, "expected dimensionId, dimensionId|woodMin-woodMax|goldMin-goldMax, or five numeric fields");
                continue;
            }

            final int dimensionId;
            try {
                dimensionId = Integer.parseInt(fields[0].trim());
            } catch (NumberFormatException ignored) {
                warn(entry, "invalid dimension ID");
                continue;
            }

            int woodMinY = defaultWoodMinY;
            int woodMaxY = defaultWoodMaxY;
            int goldMinY = defaultGoldMinY;
            int goldMaxY = defaultGoldMaxY;
            try {
                if (fields.length == 3) {
                    int[] woodRange = parseRange(fields[1]);
                    int[] goldRange = parseRange(fields[2]);
                    woodMinY = woodRange[0];
                    woodMaxY = woodRange[1];
                    goldMinY = goldRange[0];
                    goldMaxY = goldRange[1];
                } else if (fields.length == 5) {
                    woodMinY = parseY(fields[1]);
                    woodMaxY = parseY(fields[2]);
                    goldMinY = parseY(fields[3]);
                    goldMaxY = parseY(fields[4]);
                }
            } catch (NumberFormatException ignored) {
                warn(entry, "invalid Y range");
                continue;
            }

            if (woodMinY > woodMaxY) {
                int swap = woodMinY;
                woodMinY = woodMaxY;
                woodMaxY = swap;
            }
            if (goldMinY > goldMaxY) {
                int swap = goldMinY;
                goldMinY = goldMaxY;
                goldMaxY = swap;
            }
            parsed.put(
                    dimensionId,
                    new TerraArtsChestDimensionSettings(woodMinY, woodMaxY, goldMinY, goldMaxY));
        }
        return parsed;
    }

    private static int[] parseRange(String raw) throws NumberFormatException {
        String[] parts = raw.trim().split("\\s*-\\s*", 2);
        if (parts.length != 2) {
            throw new NumberFormatException(raw);
        }
        return new int[]{parseY(parts[0]), parseY(parts[1])};
    }

    private static int parseY(String raw) throws NumberFormatException {
        int value = Integer.parseInt(raw.trim());
        if (value < 0 || value > 255) {
            throw new NumberFormatException(raw);
        }
        return value;
    }

    private static void warn(String entry, String reason) {
        FMLLog.warning("[RiftFlux] Ignoring TerraArts ChestDimensionWhitelist entry '%s': %s.", entry, reason);
    }
}

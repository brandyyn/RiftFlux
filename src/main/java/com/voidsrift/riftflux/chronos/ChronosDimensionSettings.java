package com.voidsrift.riftflux.chronos;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

/** Immutable per-dimension calendar override parsed only during config loading. */
public final class ChronosDimensionSettings {
    public final double baseTimescale;
    public final double dayDurationMinutes;
    public final double nightDurationMinutes;
    public final int nightStartTick;
    public final double firstDayDurationMinutes;

    private ChronosDimensionSettings(
            double baseTimescale,
            double dayDurationMinutes,
            double nightDurationMinutes,
            int nightStartTick,
            double firstDayDurationMinutes
    ) {
        this.baseTimescale = baseTimescale;
        this.dayDurationMinutes = dayDurationMinutes;
        this.nightDurationMinutes = nightDurationMinutes;
        this.nightStartTick = nightStartTick;
        this.firstDayDurationMinutes = firstDayDurationMinutes;
    }

    public static Int2ObjectMap<ChronosDimensionSettings> parse(String[] entries) {
        Int2ObjectOpenHashMap<ChronosDimensionSettings> parsed =
                new Int2ObjectOpenHashMap<ChronosDimensionSettings>();
        if (entries == null) {
            return parsed;
        }

        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }
            String[] fields = entry.split("\\|", -1);
            if (fields.length != 6) {
                warn(entry, "expected 6 pipe-separated fields");
                continue;
            }

            try {
                int dimensionId = Integer.parseInt(fields[0].trim());
                double baseTimescale = Double.parseDouble(fields[1].trim());
                double dayDurationMinutes = Double.parseDouble(fields[2].trim());
                double nightDurationMinutes = Double.parseDouble(fields[3].trim());
                int nightStartTick = Integer.parseInt(fields[4].trim());
                double firstDayDurationMinutes = Double.parseDouble(fields[5].trim());

                if (!within(baseTimescale, 0.0D, 1000.0D)
                        || !within(dayDurationMinutes, 0.0D, 100000.0D)
                        || !within(nightDurationMinutes, 0.0D, 100000.0D)
                        || nightStartTick < 1 || nightStartTick > 23999
                        || !within(firstDayDurationMinutes, 0.0D, 100000.0D)) {
                    warn(entry, "value outside global setting bounds");
                    continue;
                }

                parsed.put(dimensionId, new ChronosDimensionSettings(
                        baseTimescale,
                        dayDurationMinutes,
                        nightDurationMinutes,
                        nightStartTick,
                        firstDayDurationMinutes
                ));
            } catch (NumberFormatException ignored) {
                warn(entry, "invalid number");
            }
        }
        return parsed;
    }

    private static boolean within(double value, double minimum, double maximum) {
        return !Double.isNaN(value) && value >= minimum && value <= maximum;
    }

    private static void warn(String entry, String reason) {
        FMLLog.warning("[RiftFlux] Ignoring Chronos DimensionSettings entry '%s': %s.", entry, reason);
    }
}

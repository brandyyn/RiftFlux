package com.voidsrift.riftflux.world;

import com.voidsrift.riftflux.ModConfig;

/**
 * Deterministic weighted star colour for each Minecraft night, shared by the client sky renderer and server-side
 * rules so both always agree. Both sides must pass the server world seed (the client receives it with the
 * celestial event sync).
 */
public final class StarColorEvents {
    public static final int WHITE = 0xFFFFFF;
    private static final long NIGHT_START_TICK = 12000L;
    private static final long DAY_TICKS = 24000L;
    private static final long COLOR_ROLL_SALT = 0x53544152434F4C52L;

    private StarColorEvents() {
    }

    /** Night index used for the colour roll; changes at dusk. */
    public static long nightIndex(long worldTime) {
        return Math.floorDiv(worldTime - NIGHT_START_TICK, DAY_TICKS);
    }

    public static boolean isNight(long worldTime) {
        return Math.floorMod(worldTime, DAY_TICKS) >= NIGHT_START_TICK;
    }

    /** Colour for the given night as RRGGBB, or white when star colour events are disabled. */
    public static int colorForNight(long seed, long night) {
        int[] colors = ModConfig.celestialStarEventColors;
        int[] cumulativeWeights = ModConfig.celestialStarEventCumulativeWeights;
        int totalWeight = ModConfig.celestialStarEventTotalWeight;
        if (!ModConfig.celestialStarColorEvents || colors == null || cumulativeWeights == null
                || colors.length == 0 || colors.length != cumulativeWeights.length || totalWeight <= 0) {
            return WHITE;
        }
        long mixed = mix64(seed ^ (night * 341873128712L) ^ COLOR_ROLL_SALT);
        int roll = (int) ((mixed & Long.MAX_VALUE) % (long) totalWeight);
        for (int i = 0; i < cumulativeWeights.length; ++i) {
            if (roll < cumulativeWeights[i]) {
                return colors[i];
            }
        }
        return colors[colors.length - 1];
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 33)) * -49064778989728563L;
        value = (value ^ (value >>> 33)) * -4265267296055464877L;
        return value ^ (value >>> 33);
    }
}

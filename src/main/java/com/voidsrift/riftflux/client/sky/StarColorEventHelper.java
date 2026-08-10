package com.voidsrift.riftflux.client.sky;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

public final class StarColorEventHelper {
    private static final long NIGHT_START_TICK = 12000L;
    private static final long DAY_TICKS = 24000L;
    private static final long COLOR_ROLL_SALT = 0x53544152434F4C52L;

    private static WorldClient cachedWorld;
    private static long cachedNight = Long.MIN_VALUE;
    private static int[] cachedColors;
    private static int[] cachedCumulativeWeights;
    private static int cachedTotalWeight;
    private static int cachedColor = 0xFFFFFF;

    private StarColorEventHelper() {
    }

    public static int resolveCurrentColor(Minecraft mc) {
        if (!ModConfig.celestialStarColorEvents || mc == null || mc.theWorld == null) {
            return 0xFFFFFF;
        }

        int[] colors = ModConfig.celestialStarEventColors;
        int[] cumulativeWeights = ModConfig.celestialStarEventCumulativeWeights;
        int totalWeight = ModConfig.celestialStarEventTotalWeight;
        if (colors == null || cumulativeWeights == null || colors.length == 0
                || colors.length != cumulativeWeights.length || totalWeight <= 0) {
            return 0xFFFFFF;
        }

        WorldClient world = mc.theWorld;
        long night = Math.floorDiv(world.getWorldTime() - NIGHT_START_TICK, DAY_TICKS);
        if (cachedWorld == world
                && cachedNight == night
                && cachedColors == colors
                && cachedCumulativeWeights == cumulativeWeights
                && cachedTotalWeight == totalWeight) {
            return cachedColor;
        }

        long mixed = mix64(world.getSeed() ^ (night * 341873128712L) ^ COLOR_ROLL_SALT);
        int roll = (int) ((mixed & Long.MAX_VALUE) % (long) totalWeight);
        int selectedColor = colors[colors.length - 1];
        for (int i = 0; i < cumulativeWeights.length; ++i) {
            if (roll < cumulativeWeights[i]) {
                selectedColor = colors[i];
                break;
            }
        }

        cachedWorld = world;
        cachedNight = night;
        cachedColors = colors;
        cachedCumulativeWeights = cumulativeWeights;
        cachedTotalWeight = totalWeight;
        cachedColor = selectedColor;
        return selectedColor;
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 33)) * -49064778989728563L;
        value = (value ^ (value >>> 33)) * -4265267296055464877L;
        return value ^ (value >>> 33);
    }
}

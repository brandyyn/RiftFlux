package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.server.CelestialFogEventServerEvents;
import java.util.Locale;
import net.minecraft.world.World;

/** Optional whitelist/blacklist fields, compiled once during configuration initialization. */
final class SpawnConditions {
    private final int events;
    private final boolean clear;
    private final int start, end, minY, maxY;
    private final boolean timed;

    private SpawnConditions(int events, boolean clear, int start, int end, int minY, int maxY, boolean timed) {
        this.events = events;
        this.clear = clear;
        this.start = start;
        this.end = end;
        this.minY = minY;
        this.maxY = maxY;
        this.timed = timed;
    }

    static SpawnConditions parse(String[] fields) {
        int events = 0;
        boolean clear = false;
        String eventField = field(fields, 6);
        if (!eventField.isEmpty()) for (String token : eventField.toLowerCase(Locale.ROOT).split(",")) {
            switch (token.trim()) {
                case "any": break;
                case "clear": clear = true; break;
                case "fog": events |= 7; break;
                case "day_fog": events |= 1; break;
                case "night_fog": events |= 2; break;
                case "weather_fog": events |= 4; break;
                case "mist": events |= 24; break;
                case "day_mist": events |= 8; break;
                case "night_mist": events |= 16; break;
                case "sun": events |= 32; break;
                case "moon": events |= 64; break;
                default: throw new IllegalArgumentException("Unknown spawn event: " + token);
            }
        }
        String time = field(fields, 7);
        int start = 0, end = 0;
        if ("night".equalsIgnoreCase(time)) { start = 13000; end = 23000; }
        else if ("all".equalsIgnoreCase(time)) { start = 0; end = 24000; }
        else if (!time.isEmpty()) {
            String[] ticks = time.split(":", -1);
            if (ticks.length != 2) throw new IllegalArgumentException("Spawn time must be start:end or night");
            start = integer(ticks[0], 0, 23999);
            end = integer(ticks[1], 0, 23999);
        }
        int min = field(fields, 8).isEmpty() ? 0 : integer(field(fields, 8), 0, 255);
        int max = field(fields, 9).isEmpty() ? 255 : integer(field(fields, 9), 0, 255);
        if (min > max) throw new IllegalArgumentException("Minimum spawn Y exceeds maximum Y");
        return new SpawnConditions(events, clear, start, end, min, max, !time.isEmpty());
    }

    boolean matches(World world, int y) {
        if (y < minY || y > maxY) return false;
        long tick = Math.floorMod(world.getWorldTime(), 24000L);
        if (timed && !(start < end ? tick >= start && tick < end : start > end && (tick >= start || tick < end))) return false;
        if (events == 0 && !clear) return true;
        int active = CelestialFogEventServerEvents.getActiveEventFlags(world);
        return (events & active) != 0 || clear && active == 0;
    }

    boolean isUnconditional() { return events == 0 && !clear && !timed && minY == 0 && maxY == 255; }
    boolean hasTimeWindow() { return timed; }
    boolean hasEventTrigger() { return events != 0 || clear; }
    int eventMask() { return events; }
    boolean clearEvent() { return clear; }

    private static String field(String[] fields, int index) {
        return fields.length > index ? fields[index].trim() : "";
    }

    private static int integer(String value, int min, int max) {
        int result = Integer.parseInt(value.trim());
        if (result < min || result > max) throw new IllegalArgumentException("Spawn condition out of range: " + value);
        return result;
    }
}

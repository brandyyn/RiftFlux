package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mist.CelestialSpawnEvents;
import com.voidsrift.riftflux.server.CelestialFogEventServerEvents;
import com.voidsrift.riftflux.world.MoonPhaseHelper;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.World;

/**
 * Optional whitelist/blacklist fields, compiled once during configuration initialization and matched without
 * allocation against the shared {@link WorldEventSnapshot}.
 *
 * <p>Events: comma-separated alternatives; within one alternative, + requires every part at once
 * (mist+sunspiked). Weather, star colours, and moon phases are each comma-separated alternatives. Every
 * non-empty field must match.
 *
 * <p>Kills (field 14): comma-separated alternatives; within one, + joins parts and !name means not killed. Matched
 * against the unlocks of players near the spawn position, see {@link KillUnlockSpawns}.
 */
final class SpawnConditions {
    private static final int WEATHER_CLEAR = 1;
    private static final int WEATHER_RAIN = 1 << 1;
    private static final int WEATHER_THUNDER = 1 << 2;

    /** Event alternatives; empty means any event state. */
    private final EventTerm[] eventTerms;
    private final int weatherMask;
    private final int[] starColors;
    private final int moonPhaseMask;
    private final int start, end, minY, maxY;
    private final boolean timed;
    /** Kill alternatives: each holds when every required bit and no forbidden bit is in the nearby unlocks. */
    private final long[] killRequired;
    private final long[] killForbidden;
    /** Precomputed: any of events, weather, star colours, or moon phases is set. */
    private final boolean eventTrigger;

    private SpawnConditions(EventTerm[] eventTerms, int weatherMask, int[] starColors, int moonPhaseMask,
            int start, int end, int minY, int maxY, boolean timed, long[][] kills) {
        this.eventTerms = eventTerms;
        this.weatherMask = weatherMask;
        this.starColors = starColors;
        this.moonPhaseMask = moonPhaseMask;
        this.start = start;
        this.end = end;
        this.minY = minY;
        this.maxY = maxY;
        this.timed = timed;
        this.killRequired = kills[0];
        this.killForbidden = kills[1];
        this.eventTrigger = eventTerms.length > 0 || weatherMask != 0 || starColors.length > 0 || moonPhaseMask != 0;
    }

    static SpawnConditions parse(String[] fields) {
        EventTerm[] terms = parseEvents(field(fields, 6));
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
        SpawnConditions conditions = new SpawnConditions(terms, parseWeather(field(fields, 11)), parseStarColors(field(fields, 12)),
                parseMoonPhases(field(fields, 13)), start, end, min, max, !time.isEmpty(),
                KillUnlockSpawns.parseKills(field(fields, 14)));
        return conditions;
    }

    boolean matches(World world, int x, int y, int z) {
        if (y < minY || y > maxY) return false;
        if (timed) {
            long tick = Math.floorMod(world.getWorldTime(), 24000L);
            if (!(start < end ? tick >= start && tick < end : start > end && (tick >= start || tick < end))) return false;
        }
        if (eventTrigger && !matchesEvents(WorldEventSnapshot.of(world))) return false;
        // Last: one cached chunk lookup, and only for rows with a kill field.
        return killRequired.length == 0 || matchesKills(KillUnlockSpawns.unlockedAt(world, x >> 4, z >> 4));
    }

    /** Whether the kill field holds for these merged nearby unlocks; true when the row has none. */
    boolean matchesKills(long unlocked) {
        for (int i = 0; i < killRequired.length; i++) {
            if ((killRequired[i] & ~unlocked) == 0L && (killForbidden[i] & unlocked) == 0L) return true;
        }
        return killRequired.length == 0;
    }

    boolean hasKills() { return killRequired.length > 0; }

    /** Event, weather, star colour, and moon phase fields only; used to decide event despawning. */
    boolean matchesEvents(WorldEventSnapshot snapshot) {
        if (eventTerms.length > 0) {
            boolean any = false;
            for (EventTerm term : eventTerms) {
                if (term.matches(snapshot)) { any = true; break; }
            }
            if (!any) return false;
        }
        if (weatherMask != 0) {
            int active = snapshot.thundering ? WEATHER_THUNDER
                    : snapshot.raining ? WEATHER_RAIN : WEATHER_CLEAR;
            if ((weatherMask & active) == 0) return false;
        }
        if (starColors.length > 0) {
            if (snapshot.starColor < 0) return false;
            boolean any = false;
            for (int color : starColors) {
                if (color == snapshot.starColor) { any = true; break; }
            }
            if (!any) return false;
        }
        return moonPhaseMask == 0 || (moonPhaseMask & (1 << snapshot.moonPhase)) != 0;
    }

    boolean isUnconditional() { return !hasEventTrigger() && !hasKills() && !timed && minY == 0 && maxY == 255; }
    boolean hasTimeWindow() { return timed; }
    boolean hasEventTrigger() { return eventTrigger; }

    private static EventTerm[] parseEvents(String value) {
        if (value.isEmpty()) return new EventTerm[0];
        List<EventTerm> terms = new ArrayList<EventTerm>();
        for (String alternative : value.toLowerCase(Locale.ROOT).split(",")) {
            String trimmed = alternative.trim();
            if (trimmed.isEmpty() || "any".equals(trimmed)) {
                // "any" in an alternative means that alternative always matches, so the field matches anything.
                if ("any".equals(trimmed)) return new EventTerm[0];
                continue;
            }
            EventTerm term = new EventTerm();
            for (String part : trimmed.split("\\+")) {
                term.add(part.trim());
            }
            terms.add(term);
        }
        return terms.toArray(new EventTerm[terms.size()]);
    }

    private static int parseWeather(String value) {
        int mask = 0;
        if (value.isEmpty()) return mask;
        for (String token : value.toLowerCase(Locale.ROOT).split(",")) {
            switch (token.trim()) {
                case "": break;
                case "any": return 0;
                case "clear": mask |= WEATHER_CLEAR; break;
                case "rain": mask |= WEATHER_RAIN; break;
                case "thunder": mask |= WEATHER_THUNDER; break;
                default: throw new IllegalArgumentException("Unknown spawn weather: " + token);
            }
        }
        return mask;
    }

    private static int[] parseStarColors(String value) {
        IntArrayList colors = new IntArrayList();
        if (value.isEmpty()) return colors.toIntArray();
        for (String token : value.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) continue;
            if ("any".equalsIgnoreCase(trimmed)) return new int[0];
            Integer color = ModConfig.parseRgbColorOrNull(trimmed);
            if (color == null) throw new IllegalArgumentException("Unknown star colour: " + trimmed);
            colors.add(color & 0xFFFFFF);
        }
        return colors.toIntArray();
    }

    private static int parseMoonPhases(String value) {
        int mask = 0;
        if (value.isEmpty()) return mask;
        for (String token : value.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) continue;
            if ("any".equalsIgnoreCase(trimmed) || "all".equalsIgnoreCase(trimmed)) return 0;
            int phase = MoonPhaseHelper.parsePhase(trimmed, -1);
            if (phase < 0) throw new IllegalArgumentException("Unknown moon phase: " + trimmed);
            mask |= 1 << phase;
        }
        return mask;
    }

    private static String field(String[] fields, int index) {
        return fields.length > index ? fields[index].trim() : "";
    }

    private static int integer(String value, int min, int max) {
        int result = Integer.parseInt(value.trim());
        if (result < min || result > max) throw new IllegalArgumentException("Spawn condition out of range: " + value);
        return result;
    }

    /** One events alternative: every part must hold at once. */
    private static final class EventTerm {
        /** Each entry is a set of event flags of which at least one must be active (fog = any fog). */
        private int[] flagGroups = new int[0];
        private int sunEvent = -1;
        private int moonEvent = -1;
        private boolean clear;

        private void add(String token) {
            switch (token) {
                case "clear": clear = true; return;
                case "fog": addFlags(7); return;
                case "day_fog": addFlags(1); return;
                case "night_fog": addFlags(2); return;
                case "weather_fog": addFlags(4); return;
                case "mist": addFlags(24); return;
                case "day_mist": addFlags(8); return;
                case "night_mist": addFlags(16); return;
                case "sun": addFlags(CelestialSpawnEvents.SUN_EVENT_FLAG); return;
                case "moon": addFlags(CelestialSpawnEvents.MOON_EVENT_FLAG); return;
                case "star_shower": addFlags(CelestialFogEventServerEvents.FALLING_STARS_EVENT_FLAG); return;
                default: break;
            }
            int sun = indexOfName(CelestialSpawnEvents.getConfiguredSunEventNames(), token);
            if (sun >= 0) {
                if (sunEvent >= 0 && sunEvent != sun) throw new IllegalArgumentException("Only one sun event can be active at a time: " + token);
                sunEvent = sun;
                return;
            }
            int moon = indexOfName(CelestialSpawnEvents.getConfiguredMoonEventNames(), token);
            if (moon >= 0) {
                if (moonEvent >= 0 && moonEvent != moon) throw new IllegalArgumentException("Only one moon event can be active at a time: " + token);
                moonEvent = moon;
                return;
            }
            throw new IllegalArgumentException("Unknown spawn event: " + token);
        }

        private void addFlags(int flags) {
            int[] expanded = java.util.Arrays.copyOf(flagGroups, flagGroups.length + 1);
            expanded[flagGroups.length] = flags;
            flagGroups = expanded;
        }

        private boolean matches(WorldEventSnapshot snapshot) {
            if (clear && (snapshot.eventFlags != 0)) return false;
            for (int flags : flagGroups) {
                if ((snapshot.eventFlags & flags) == 0) return false;
            }
            return (sunEvent < 0 || sunEvent == snapshot.sunEventIndex)
                    && (moonEvent < 0 || moonEvent == snapshot.moonEventIndex);
        }

        private static int indexOfName(String[] names, String token) {
            for (int i = 0; i < names.length; i++) {
                if (names[i] != null && names[i].equalsIgnoreCase(token)) return i;
            }
            return -1;
        }
    }
}

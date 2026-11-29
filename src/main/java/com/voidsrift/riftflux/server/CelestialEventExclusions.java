package com.voidsrift.riftflux.server;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mist.CelestialSpawnEvents;
import cpw.mods.fml.common.FMLLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parsed form of {@link ModConfig#celestialEventExclusionGroups}. Each group lists events that may not be
 * active together. Sun and moon events are rolled independently on server and client from the synchronized
 * seed, so they cannot be suppressed without desynchronizing the sky; an active sun/moon event in a group
 * therefore always wins. Otherwise the first active event in the group's listed order wins and the rest are
 * suppressed for that update.
 */
final class CelestialEventExclusions {
    static final int FOG = 0;
    static final int DAY_FOG = 1;
    static final int NIGHT_FOG = 2;
    static final int WEATHER_FOG = 3;
    static final int MIST = 4;
    static final int DAY_MIST = 5;
    static final int NIGHT_MIST = 6;
    static final int STAR_SHOWER = 7;
    static final int SUN_EVENT = 8;
    static final int MOON_EVENT = 9;
    /** Named sun event; the texture is stored in {@link Group#textures}. */
    static final int NAMED_SUN = 10;
    /** Named moon event; the texture is stored in {@link Group#textures}. */
    static final int NAMED_MOON = 11;

    static final class Group {
        final int[] tokens;
        /** Event texture for NAMED_SUN/NAMED_MOON tokens, otherwise null. */
        final String[] textures;

        Group(int[] tokens, String[] textures) {
            this.tokens = tokens;
            this.textures = textures;
        }
    }

    private static final Group[] NONE = new Group[0];
    private static String[] parsedSource;
    private static String[] parsedSunTextures;
    private static String[] parsedMoonTextures;
    private static String[] parsedSunNames;
    private static String[] parsedMoonNames;
    private static Group[] parsed = NONE;

    private CelestialEventExclusions() {}

    /** Returns the parsed groups, reparsing only when the config arrays are replaced (reload). */
    static Group[] groups() {
        String[] source = ModConfig.celestialEventExclusionGroups;
        if (source != parsedSource
                || ModConfig.celestialSunEventTextures != parsedSunTextures
                || ModConfig.celestialMoonEventTextures != parsedMoonTextures
                || ModConfig.celestialSunEventNames != parsedSunNames
                || ModConfig.celestialMoonEventNames != parsedMoonNames) {
            parsedSunNames = ModConfig.celestialSunEventNames;
            parsedMoonNames = ModConfig.celestialMoonEventNames;
            parsedSource = source;
            parsedSunTextures = ModConfig.celestialSunEventTextures;
            parsedMoonTextures = ModConfig.celestialMoonEventTextures;
            parsed = parse(source);
        }
        return parsed;
    }

    private static Group[] parse(String[] entries) {
        if (entries == null || entries.length == 0) {
            return NONE;
        }
        List<Group> groups = new ArrayList<Group>();
        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) continue;
            String[] names = entry.split(",");
            int[] tokens = new int[names.length];
            String[] textures = new String[names.length];
            int count = 0;
            for (String raw : names) {
                String name = raw.trim();
                if (name.isEmpty()) continue;
                int token = token(name.toLowerCase(Locale.ROOT));
                String texture = null;
                if (token < 0) {
                    texture = CelestialSpawnEvents.getSunEventTextureForName(name);
                    token = NAMED_SUN;
                    if (texture == null) {
                        texture = CelestialSpawnEvents.getMoonEventTextureForName(name);
                        token = NAMED_MOON;
                    }
                    if (texture == null) {
                        // Unresolved names are dropped so they never widen or narrow other rules.
                        FMLLog.warning("[RiftFlux] CelestialEventExclusionGroups: unknown event '%s' in '%s'", name, entry);
                        continue;
                    }
                }
                tokens[count] = token;
                textures[count] = texture;
                count++;
            }
            if (count < 2) continue;
            int[] t = new int[count];
            String[] x = new String[count];
            System.arraycopy(tokens, 0, t, 0, count);
            System.arraycopy(textures, 0, x, 0, count);
            groups.add(new Group(t, x));
        }
        return groups.isEmpty() ? NONE : groups.toArray(new Group[0]);
    }

    private static int token(String name) {
        switch (name) {
            case "fog": return FOG;
            case "day_fog": return DAY_FOG;
            case "night_fog": return NIGHT_FOG;
            case "weather_fog": return WEATHER_FOG;
            case "mist": return MIST;
            case "day_mist": return DAY_MIST;
            case "night_mist": return NIGHT_MIST;
            case "star_shower": case "starshower": return STAR_SHOWER;
            case "sun_event": return SUN_EVENT;
            case "moon_event": return MOON_EVENT;
            default: return -1;
        }
    }

    static boolean isCelestial(int token) {
        return token == SUN_EVENT || token == MOON_EVENT || token == NAMED_SUN || token == NAMED_MOON;
    }
}

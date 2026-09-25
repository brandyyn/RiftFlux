package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.ModConfig;
import it.unimi.dsi.fastutil.ints.Int2ByteOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.World;

/** Same daily rolls as the celestial texture renderer, shared by server rules and client rendering. */
public final class CelestialSpawnEvents {
    public static final int SUN_EVENT_FLAG = 32;
    public static final int MOON_EVENT_FLAG = 64;
    private static final long DAY_TICKS = 24000L;
    private static final long SUN_ROLL_SALT = 0x53D15EEDBEEFL;
    private static final long MOON_ROLL_SALT = 0x4D00B5EEDL;
    private static final long SUN_PICK_SALT = 0x53554E5049434BL;
    private static final long MOON_PICK_SALT = 0x4D4F4F4E5049434BL;
    private static final Int2ByteOpenHashMap SUN_OVERRIDES = new Int2ByteOpenHashMap();
    private static final Int2ByteOpenHashMap MOON_OVERRIDES = new Int2ByteOpenHashMap();
    private static final Int2ObjectOpenHashMap<String> SUN_TEXTURE_OVERRIDES = new Int2ObjectOpenHashMap<String>();
    private static final Int2ObjectOpenHashMap<String> MOON_TEXTURE_OVERRIDES = new Int2ObjectOpenHashMap<String>();

    static {
        SUN_OVERRIDES.defaultReturnValue((byte) -1);
        MOON_OVERRIDES.defaultReturnValue((byte) -1);
    }

    private CelestialSpawnEvents() {}

    public static int flags(World world) {
        int flags = 0;
        if (isSunEventActive(world)) flags |= SUN_EVENT_FLAG;
        if (isMoonEventActive(world)) flags |= MOON_EVENT_FLAG;
        return flags;
    }

    /** Returns the exact configured sun texture selected for today's event, or null when inactive. */
    public static String getActiveSunEventTexture(World world) {
        return getActiveSunEventTexture(world, world == null ? 0L : world.getSeed());
    }

    /** Client-safe overload using the server-synchronized event seed. */
    public static String getActiveSunEventTexture(World world, long eventSeed) {
        return getActiveEventTexture(world, true, eventSeed);
    }

    /** Returns the exact configured moon texture selected for today's event, or null when inactive. */
    public static String getActiveMoonEventTexture(World world) {
        return getActiveMoonEventTexture(world, world == null ? 0L : world.getSeed());
    }

    /** Client-safe overload using the server-synchronized event seed. */
    public static String getActiveMoonEventTexture(World world, long eventSeed) {
        return getActiveEventTexture(world, false, eventSeed);
    }

    public static boolean isSunEventActive(World world) {
        return isSunEventActive(world, world == null ? 0L : world.getSeed());
    }

    public static boolean isSunEventActive(World world, long eventSeed) {
        byte override = getOverride(world, SUN_OVERRIDES);
        if (override >= 0) {
            return override == 1;
        }
        return isEventActive(world, true, eventSeed);
    }

    public static boolean isMoonEventActive(World world) {
        return isMoonEventActive(world, world == null ? 0L : world.getSeed());
    }

    public static boolean isMoonEventActive(World world, long eventSeed) {
        byte override = getOverride(world, MOON_OVERRIDES);
        if (override >= 0) {
            return override == 1;
        }
        return isEventActive(world, false, eventSeed);
    }

    /** Apply a command-controlled sun event state for a dimension (-1 clears the override). */
    public static synchronized void setSunEventOverride(int dimensionId, byte override) {
        setOverride(SUN_OVERRIDES, dimensionId, override);
    }

    /** Apply a command-controlled moon event state for a dimension (-1 clears the override). */
    public static synchronized void setMoonEventOverride(int dimensionId, byte override) {
        setOverride(MOON_OVERRIDES, dimensionId, override);
    }

    /** Select one configured sun texture while the manual sun event is enabled. */
    public static synchronized void setSunEventTextureOverride(int dimensionId, String texture) {
        setTextureOverride(SUN_TEXTURE_OVERRIDES, dimensionId, texture);
    }

    /** Select one configured moon texture while the manual moon event is enabled. */
    public static synchronized void setMoonEventTextureOverride(int dimensionId, String texture) {
        setTextureOverride(MOON_TEXTURE_OVERRIDES, dimensionId, texture);
    }

    /** Return the command-controlled sun state, or -1 when the natural schedule is active. */
    public static synchronized byte getSunEventOverride(int dimensionId) {
        return SUN_OVERRIDES.get(dimensionId);
    }

    /** Return the command-controlled moon state, or -1 when the natural schedule is active. */
    public static synchronized byte getMoonEventOverride(int dimensionId) {
        return MOON_OVERRIDES.get(dimensionId);
    }

    public static synchronized String getSunEventTextureOverride(int dimensionId) {
        return SUN_TEXTURE_OVERRIDES.get(dimensionId);
    }

    public static synchronized String getMoonEventTextureOverride(int dimensionId) {
        return MOON_TEXTURE_OVERRIDES.get(dimensionId);
    }

    /** Candidate identities exposed by the event command and fishing rules. */
    public static String[] getConfiguredSunEventTextures() {
        return getConfiguredEventTextures(true);
    }

    /** Candidate identities exposed by the event command and fishing rules. */
    public static String[] getConfiguredMoonEventTextures() {
        return getConfiguredEventTextures(false);
    }

    /** Command/event IDs paired positionally with the configured sun textures. */
    public static String[] getConfiguredSunEventNames() {
        return getConfiguredEventNames(true);
    }

    /** Command/event IDs paired positionally with the configured moon textures. */
    public static String[] getConfiguredMoonEventNames() {
        return getConfiguredEventNames(false);
    }

    public static boolean isConfiguredSunEventTexture(String texture) {
        return isConfiguredEventTexture(true, texture);
    }

    public static boolean isConfiguredMoonEventTexture(String texture) {
        return isConfiguredEventTexture(false, texture);
    }

    public static String canonicalSunEventTexture(String texture) {
        return canonicalEventTexture(true, texture);
    }

    public static String canonicalMoonEventTexture(String texture) {
        return canonicalEventTexture(false, texture);
    }

    public static String canonicalSunEventName(String name) {
        return canonicalEventName(true, name);
    }

    public static String canonicalMoonEventName(String name) {
        return canonicalEventName(false, name);
    }

    public static String getSunEventTextureForName(String name) {
        return getEventTextureForName(true, name);
    }

    public static String getMoonEventTextureForName(String name) {
        return getEventTextureForName(false, name);
    }

    /** Remove command overrides when a dimension unloads. */
    public static synchronized void clearEventOverrides(int dimensionId) {
        SUN_OVERRIDES.remove(dimensionId);
        MOON_OVERRIDES.remove(dimensionId);
        SUN_TEXTURE_OVERRIDES.remove(dimensionId);
        MOON_TEXTURE_OVERRIDES.remove(dimensionId);
    }

    public static synchronized void clearAllEventOverrides() {
        SUN_OVERRIDES.clear();
        MOON_OVERRIDES.clear();
        SUN_TEXTURE_OVERRIDES.clear();
        MOON_TEXTURE_OVERRIDES.clear();
    }

    private static byte getOverride(World world, Int2ByteOpenHashMap overrides) {
        if (world == null || world.provider == null) {
            return (byte) -1;
        }
        synchronized (CelestialSpawnEvents.class) {
            return overrides.get(world.provider.dimensionId);
        }
    }

    private static void setOverride(Int2ByteOpenHashMap overrides, int dimensionId, byte override) {
        if (override < 0) {
            overrides.remove(dimensionId);
        } else {
            overrides.put(dimensionId, override == 0 ? (byte) 0 : (byte) 1);
        }
    }

    private static void setTextureOverride(Int2ObjectOpenHashMap<String> overrides, int dimensionId, String texture) {
        if (texture == null || texture.trim().isEmpty()) {
            overrides.remove(dimensionId);
        } else {
            overrides.put(dimensionId, texture.trim());
        }
    }

    private static String[] getConfiguredEventTextures(boolean sun) {
        String[] configured = sun ? ModConfig.celestialSunEventTextures : ModConfig.celestialMoonEventTextures;
        if (configured != null && configured.length > 0) {
            return configured;
        }
        String legacy = sun ? ModConfig.celestialSunEventTexture : ModConfig.celestialMoonEventTexture;
        return legacy == null || legacy.trim().isEmpty() ? new String[0] : new String[]{legacy};
    }

    private static String[] getConfiguredEventNames(boolean sun) {
        String[] configured = sun ? ModConfig.celestialSunEventNames : ModConfig.celestialMoonEventNames;
        return configured == null ? new String[0] : configured;
    }

    private static boolean isConfiguredEventTexture(boolean sun, String texture) {
        return canonicalEventTexture(sun, texture) != null;
    }

    private static String canonicalEventTexture(boolean sun, String texture) {
        if (texture == null || texture.trim().isEmpty()) {
            return null;
        }
        String candidate = texture.trim();
        String[] configured = getConfiguredEventTextures(sun);
        for (String entry : configured) {
            if (entry != null && entry.equalsIgnoreCase(candidate)) {
                return entry;
            }
        }
        return null;
    }

    private static String canonicalEventName(boolean sun, String name) {
        int index = getConfiguredEventNameIndex(sun, name);
        if (index < 0) {
            return null;
        }
        String[] names = getConfiguredEventNames(sun);
        return index < names.length ? names[index] : null;
    }

    private static String getEventTextureForName(boolean sun, String name) {
        int index = getConfiguredEventNameIndex(sun, name);
        if (index < 0) {
            return null;
        }
        String[] textures = getConfiguredEventTextures(sun);
        return index < textures.length ? textures[index] : null;
    }

    private static int getConfiguredEventNameIndex(boolean sun, String name) {
        if (name == null || name.trim().isEmpty()) {
            return -1;
        }
        String candidate = name.trim();
        String[] names = getConfiguredEventNames(sun);
        String[] textures = getConfiguredEventTextures(sun);
        int count = Math.min(names.length, textures.length);
        for (int i = 0; i < count; i++) {
            String entry = names[i];
            if (entry != null && entry.equalsIgnoreCase(candidate)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isEventActive(World world, boolean sun, long eventSeed) {
        if (world == null || world.provider == null
                || !ModConfig.enableCelestialEventTextures || world.provider.hasNoSky) {
            return false;
        }
        long time = Math.floorMod(world.getWorldTime(), DAY_TICKS);
        boolean inSkyWindow = sun ? time < 13000L : time >= 12000L;
        if (!inSkyWindow) {
            return false;
        }
        return roll(
                eventSeed,
                world.getWorldTime(),
                sun ? ModConfig.celestialSunEventChance : ModConfig.celestialMoonEventChance,
                sun ? SUN_ROLL_SALT : MOON_ROLL_SALT
        );
    }

    private static String getActiveEventTexture(World world, boolean sun, long eventSeed) {
        boolean active = sun
                ? isSunEventActive(world, eventSeed)
                : isMoonEventActive(world, eventSeed);
        if (!active) {
            return null;
        }
        String[] configured = sun ? ModConfig.celestialSunEventTextures : ModConfig.celestialMoonEventTextures;
        if (configured != null && configured.length > 0) {
            String forced = getTextureOverride(world, sun);
            if (forced != null) {
                return forced;
            }
            int index = pickIndex(
                    eventSeed,
                    world.getWorldTime(),
                    configured.length,
                    sun ? SUN_PICK_SALT : MOON_PICK_SALT
            );
            return configured[index];
        }
        String forced = getTextureOverride(world, sun);
        if (forced != null) {
            return forced;
        }
        return sun ? ModConfig.celestialSunEventTexture : ModConfig.celestialMoonEventTexture;
    }

    private static String getTextureOverride(World world, boolean sun) {
        if (world == null || world.provider == null) {
            return null;
        }
        synchronized (CelestialSpawnEvents.class) {
            return (sun ? SUN_TEXTURE_OVERRIDES : MOON_TEXTURE_OVERRIDES).get(world.provider.dimensionId);
        }
    }

    private static int pickIndex(long seed, long time, int bound, long salt) {
        if (bound <= 1) {
            return 0;
        }
        long day = Math.floorDiv(time, DAY_TICKS);
        long mixed = mix64(seed ^ (day * 132897987541L) ^ salt);
        return (int) ((mixed & Long.MAX_VALUE) % (long) bound);
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 33)) * -49064778989728563L;
        value = (value ^ (value >>> 33)) * -4265267296055464877L;
        return value ^ (value >>> 33);
    }

    public static boolean roll(long seed, long time, float chance, long salt) {
        long day = Math.floorDiv(time, DAY_TICKS);
        long value = seed ^ day * 341873128712L ^ salt;
        value = (value ^ value >>> 33) * -49064778989728563L;
        value = (value ^ value >>> 33) * -4265267296055464877L;
        value ^= value >>> 33;
        return (value >>> 11) * 0x1.0p-53 < chance;
    }
}

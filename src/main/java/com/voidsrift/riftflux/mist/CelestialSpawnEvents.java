package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.ModConfig;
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
        return isEventActive(world, true, eventSeed);
    }

    public static boolean isMoonEventActive(World world) {
        return isMoonEventActive(world, world == null ? 0L : world.getSeed());
    }

    public static boolean isMoonEventActive(World world, long eventSeed) {
        return isEventActive(world, false, eventSeed);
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
        if (!isEventActive(world, sun, eventSeed)) {
            return null;
        }
        String[] configured = sun ? ModConfig.celestialSunEventTextures : ModConfig.celestialMoonEventTextures;
        if (configured != null && configured.length > 0) {
            int index = pickIndex(
                    eventSeed,
                    world.getWorldTime(),
                    configured.length,
                    sun ? SUN_PICK_SALT : MOON_PICK_SALT
            );
            return configured[index];
        }
        return sun ? ModConfig.celestialSunEventTexture : ModConfig.celestialMoonEventTexture;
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

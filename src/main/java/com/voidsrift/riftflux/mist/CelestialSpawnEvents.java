package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.world.World;

/** Same daily rolls as the celestial texture renderer, evaluated on the server. */
public final class CelestialSpawnEvents {
    private CelestialSpawnEvents() {}

    public static int flags(World world) {
        if (!ModConfig.enableCelestialEventTextures || world.provider.hasNoSky) return 0;
        long time = Math.floorMod(world.getWorldTime(), 24000L);
        int flags = 0;
        if (time < 13000 && roll(world.getSeed(), world.getWorldTime(), ModConfig.celestialSunEventChance, 0x53D15EEDBEEFL)) flags |= 32;
        if (time >= 12000 && roll(world.getSeed(), world.getWorldTime(), ModConfig.celestialMoonEventChance, 0x4D00B5EEDL)) flags |= 64;
        return flags;
    }

    public static boolean roll(long seed, long time, float chance, long salt) {
        long day = Math.floorDiv(time, 24000L);
        long value = seed ^ day * 341873128712L ^ salt;
        value = (value ^ value >>> 33) * -49064778989728563L;
        value = (value ^ value >>> 33) * -4265267296055464877L;
        value ^= value >>> 33;
        return (value >>> 11) * 0x1.0p-53 < chance;
    }
}

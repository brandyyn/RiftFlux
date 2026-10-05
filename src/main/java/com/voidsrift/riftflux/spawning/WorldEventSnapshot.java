package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.mist.CelestialSpawnEvents;
import com.voidsrift.riftflux.server.CelestialFogEventServerEvents;
import com.voidsrift.riftflux.world.StarColorEvents;
import net.minecraft.world.World;

/**
 * Every server-side event condition for one world, computed at most once per world tick and shared by natural
 * spawn rules, event despawning, and fishing. Spawn passes evaluate many rules per tick, so caching avoids
 * re-rolling celestial events and looking up overrides for every candidate.
 *
 * <p>Only used on the server thread; the cache holds one world, which covers a spawn pass since the server ticks
 * worlds one at a time.
 */
public final class WorldEventSnapshot {
    /** Fog, mist, sun, moon, and star shower flags from {@link CelestialFogEventServerEvents#getActiveEventFlags}. */
    public int eventFlags;
    /** Index of today's active sun event in CelestialSunEventNames, or -1 when none is active. */
    public int sunEventIndex;
    /** Index of tonight's active moon event in CelestialMoonEventNames, or -1 when none is active. */
    public int moonEventIndex;
    public boolean raining;
    public boolean thundering;
    /** Tonight's star colour as RRGGBB, or -1 during the day. */
    public int starColor;
    public int moonPhase;

    private static final WorldEventSnapshot CACHE = new WorldEventSnapshot();
    private static World cachedWorld;
    private static long cachedTick = Long.MIN_VALUE;

    private WorldEventSnapshot() {
    }

    public static WorldEventSnapshot of(World world) {
        long tick = world.getTotalWorldTime();
        if (cachedWorld == world && cachedTick == tick) {
            return CACHE;
        }
        WorldEventSnapshot snapshot = CACHE;
        snapshot.eventFlags = CelestialFogEventServerEvents.getActiveEventFlags(world);
        snapshot.sunEventIndex = (snapshot.eventFlags & CelestialSpawnEvents.SUN_EVENT_FLAG) != 0
                ? indexOf(CelestialSpawnEvents.getConfiguredSunEventTextures(), CelestialSpawnEvents.getActiveSunEventTexture(world))
                : -1;
        snapshot.moonEventIndex = (snapshot.eventFlags & CelestialSpawnEvents.MOON_EVENT_FLAG) != 0
                ? indexOf(CelestialSpawnEvents.getConfiguredMoonEventTextures(), CelestialSpawnEvents.getActiveMoonEventTexture(world))
                : -1;
        snapshot.raining = world.isRaining();
        snapshot.thundering = world.isThundering();
        long worldTime = world.getWorldTime();
        snapshot.starColor = StarColorEvents.isNight(worldTime)
                ? StarColorEvents.colorForNight(world.getSeed(), StarColorEvents.nightIndex(worldTime))
                : -1;
        snapshot.moonPhase = world.provider == null ? 0 : world.provider.getMoonPhase(worldTime);
        cachedWorld = world;
        cachedTick = tick;
        return snapshot;
    }

    /** Drops the cached world when it unloads so the snapshot never keeps it alive. */
    public static void forget(World world) {
        if (cachedWorld == world) {
            cachedWorld = null;
            cachedTick = Long.MIN_VALUE;
        }
    }

    private static int indexOf(String[] values, String value) {
        if (value == null) {
            return -1;
        }
        for (int i = 0; i < values.length; i++) {
            if (value.equalsIgnoreCase(values[i])) {
                return i;
            }
        }
        return -1;
    }
}

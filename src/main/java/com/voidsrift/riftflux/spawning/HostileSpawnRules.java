package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public final class HostileSpawnRules {
    private static final long TICKS_PER_DAY = 24000L;

    private HostileSpawnRules() {
    }

    public static boolean allowsNaturalHostileSpawning(World world) {
        if (world == null) {
            return true;
        }

        long worldDay = Math.floorDiv(world.getWorldTime(), TICKS_PER_DAY);
        if (worldDay < ModConfig.hostileMobSpawnGracePeriodDays) {
            return false;
        }

        if (world.provider == null) {
            return true;
        }

        if (!ModConfig.isHostileMobSpawnGracePeriodDimensionAllowed(world.provider.dimensionId)) {
            return true;
        }

        int phase = world.provider.getMoonPhase(world.getWorldTime());
        boolean[] disabledPhases = ModConfig.hostileMobSpawnDisabledMoonPhaseFlags;
        return disabledPhases == null
                || phase < 0
                || phase >= disabledPhases.length
                || !disabledPhases[phase];
    }

    public static boolean allowsNaturalHostileSpawnAt(World world, int x, int y, int z) {
        return allowsNaturalHostileSpawnAt(world, x, y, z, false);
    }

    public static boolean allowsNaturalHostileSpawnAt(World world, int x, int y, int z, boolean ownTimeWindow) {
        if (world == null) {
            return true;
        }
        if (!allowsNaturalHostileSpawning(world)) {
            return false;
        }

        if (ModConfig.strictMobSpawnsZeroBlockLight
                && world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) != 0) {
            return false;
        }

        return ownTimeWindow || !ModConfig.limitSurfaceHostileMobSpawningToTimeWindow
                || !isSurfacePosition(world, x, y, z)
                || isWithinSurfaceSpawnTimeWindow(world.getWorldTime());
    }

    private static boolean isSurfacePosition(World world, int x, int y, int z) {
        return world.provider != null
                && !world.provider.hasNoSky
                && world.canBlockSeeTheSky(x, y, z);
    }

    static boolean isWithinSurfaceSpawnTimeWindow(long worldTime) {
        long timeOfDay = Math.floorMod(worldTime, TICKS_PER_DAY);
        int start = ModConfig.surfaceHostileMobSpawnStartTime;
        int end = ModConfig.surfaceHostileMobSpawnEndTime;

        if (start < end) {
            return timeOfDay >= start && timeOfDay < end;
        }
        if (start > end) {
            return timeOfDay >= start || timeOfDay < end;
        }
        return false;
    }

    public static boolean isHostile(EntityLivingBase entity) {
        return entity instanceof IMob || entity instanceof EntityMob;
    }

    public static boolean isHostileClass(Class<?> entityClass) {
        return entityClass != null
                && (IMob.class.isAssignableFrom(entityClass)
                || EntityMob.class.isAssignableFrom(entityClass));
    }
}

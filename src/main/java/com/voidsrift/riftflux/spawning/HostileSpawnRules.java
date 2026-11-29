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
        boolean gracePeriod = ModConfig.hostileMobSpawnGracePeriodDays > 0;
        // With no grace period and no disabled moon phases there is nothing to check.
        if (world == null || world.provider == null
                || !gracePeriod && !ModConfig.hasHostileMobSpawnDisabledMoonPhases) {
            return true;
        }

        if (!ModConfig.isHostileMobSpawnGracePeriodDimensionAllowed(world.provider.dimensionId)) {
            return true;
        }

        if (gracePeriod && Math.floorDiv(world.getWorldTime(), TICKS_PER_DAY) < ModConfig.hostileMobSpawnGracePeriodDays) {
            return false;
        }
        if (!ModConfig.hasHostileMobSpawnDisabledMoonPhases) {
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

    /**
     * Resolved once per class: spawn selection asks this for every candidate of every pick, so two
     * isAssignableFrom checks per call added up across long modded spawn lists. ClassValue is thread-safe and holds
     * classes weakly; the Boolean values are the shared TRUE/FALSE constants, so nothing is allocated per call.
     */
    private static final ClassValue<Boolean> HOSTILE_CLASS = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return IMob.class.isAssignableFrom(type) || EntityMob.class.isAssignableFrom(type);
        }
    };

    public static boolean isHostileClass(Class<?> entityClass) {
        return entityClass != null && HOSTILE_CLASS.get(entityClass);
    }
}

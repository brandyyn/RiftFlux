package com.voidsrift.riftflux.chronos;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgSyncChronosScale;
import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Integrated form of Chronos's fractional calendar clock.
 *
 * Only WorldInfo.worldTime is scaled. WorldInfo.totalTime, world ticks, entities, tile entities,
 * scheduled block updates, cooldowns, and networking continue at one tick per server tick.
 */
public final class ChronosClock {
    private static final long DAY_TICKS = 24000L;
    private static final double REAL_TICKS_PER_MINUTE = 1200.0D;
    private static final double SERVER_TICKS_PER_SECOND = 20.0D;
    private static final int SLEEP_SAMPLE_INTERVAL_TICKS = 5;
    private static final int SCALE_SYNC_INTERVAL_TICKS = 5;

    private ChronosClock() {
    }

    public static long advanceServer(WorldServer world, long vanillaNextTime) {
        ChronosState state = state(world);
        long currentTime = world.getWorldTime();
        alignAccumulator(state, currentTime);

        if (!isDimensionControlled(world.provider.dimensionId)) {
            state.accumulatedTime = vanillaNextTime;
            updateEffectiveScale(world, state, 1.0D);
            return vanillaNextTime;
        }

        sampleSleepTarget(world, state);
        state.sleepMultiplier = rampSleepMultiplier(state.sleepMultiplier, state.sleepTargetMultiplier);

        boolean firstDay = isFirstDay(world, state, currentTime);
        double phaseScale = phaseScale(currentTime, firstDay);
        double effectiveScale = phaseScale * state.sleepMultiplier;
        state.accumulatedTime += effectiveScale;

        if (firstDay && !isWithinFirstDaytime((long) state.accumulatedTime)) {
            state.savedData.completeFirstDay();
        }

        updateEffectiveScale(world, state, effectiveScale);
        return (long) state.accumulatedTime;
    }

    public static long advanceClient(World world, long vanillaNextTime) {
        ChronosState state = state(world);
        long currentTime = world.getWorldTime();
        alignAccumulator(state, currentTime);
        state.accumulatedTime += state.effectiveScale;
        return (long) state.accumulatedTime;
    }

    public static void syncClientScale(World world, double effectiveScale) {
        if (!(world instanceof ChronosStateHolder)) {
            return;
        }
        ChronosState state = state(world);
        state.effectiveScale = Math.max(0.0D, effectiveScale);
        alignAccumulator(state, world.getWorldTime());
    }

    public static void syncPlayer(EntityPlayerMP player) {
        // Network bootstrap and player login are separate FML lifecycle boundaries.
        if (RFNetwork.CH == null) {
            return;
        }
        WorldServer world = (WorldServer) player.worldObj;
        ChronosState state = state(world);
        double scale = isDimensionControlled(world.provider.dimensionId) ? state.effectiveScale : 1.0D;
        RFNetwork.CH.sendTo(new MsgSyncChronosScale(world.provider.dimensionId, scale), player);
    }

    public static boolean isDimensionControlled(int dimensionId) {
        return ModConfig.enableChronosModule && isConfiguredDimension(dimensionId);
    }

    private static boolean isConfiguredDimension(int dimensionId) {
        int[] whitelist = ModConfig.chronosDimensionWhitelist;
        if (whitelist == null || whitelist.length == 0) {
            return true;
        }
        for (int configuredId : whitelist) {
            if (configuredId == dimensionId) {
                return true;
            }
        }
        return false;
    }

    private static ChronosState state(World world) {
        return ((ChronosStateHolder) world).riftflux$getChronosState();
    }

    private static void alignAccumulator(ChronosState state, long currentTime) {
        if (Double.isNaN(state.accumulatedTime) || (long) state.accumulatedTime != currentTime) {
            state.accumulatedTime = currentTime;
        }
    }

    private static void sampleSleepTarget(WorldServer world, ChronosState state) {
        if (state.sleepSampleTicks > 0) {
            state.sleepSampleTicks--;
            return;
        }
        state.sleepSampleTicks = SLEEP_SAMPLE_INTERVAL_TICKS - 1;

        int totalPlayers = 0;
        int sleepingPlayers = 0;
        for (int i = 0; i < world.playerEntities.size(); i++) {
            EntityPlayer player = (EntityPlayer) world.playerEntities.get(i);
            totalPlayers++;
            if (player.isPlayerSleeping()) {
                sleepingPlayers++;
            }
        }

        double participation = totalPlayers == 0 ? 0.0D : (double) sleepingPlayers / (double) totalPlayers;
        state.sleepTargetMultiplier = 1.0D
                + (ModConfig.chronosSleepMaximumMultiplier - 1.0D) * participation;
    }

    private static double rampSleepMultiplier(double current, double target) {
        if (current == target) {
            return current;
        }

        double fullRange = ModConfig.chronosSleepMaximumMultiplier - 1.0D;
        double seconds = target > current
                ? ModConfig.chronosSleepRampUpSeconds
                : ModConfig.chronosSleepRampDownSeconds;
        if (seconds <= 0.0D || fullRange <= 0.0D) {
            return target;
        }

        double step = fullRange / (seconds * SERVER_TICKS_PER_SECOND);
        return target > current ? Math.min(target, current + step) : Math.max(target, current - step);
    }

    private static boolean isFirstDay(WorldServer world, ChronosState state, long currentTime) {
        if (ModConfig.chronosFirstDayDurationMinutes <= 0.0D) {
            return false;
        }
        if (state.savedData == null) {
            state.savedData = ChronosSavedData.get(world);
        }
        if (state.savedData.isFirstDayComplete()) {
            return false;
        }
        if (!isWithinFirstDaytime(currentTime)) {
            state.savedData.completeFirstDay();
            return false;
        }
        return true;
    }

    private static boolean isWithinFirstDaytime(long worldTime) {
        return Math.floorDiv(worldTime, DAY_TICKS) == 0L
                && Math.floorMod(worldTime, DAY_TICKS) < ModConfig.chronosNightStartTick;
    }

    private static double phaseScale(long worldTime, boolean firstDay) {
        int nightStart = ModConfig.chronosNightStartTick;
        if (firstDay) {
            return durationScale(nightStart, ModConfig.chronosFirstDayDurationMinutes);
        }

        long timeOfDay = Math.floorMod(worldTime, DAY_TICKS);
        if (timeOfDay < nightStart && ModConfig.chronosDayDurationMinutes > 0.0D) {
            return durationScale(nightStart, ModConfig.chronosDayDurationMinutes);
        }
        if (timeOfDay >= nightStart && ModConfig.chronosNightDurationMinutes > 0.0D) {
            return durationScale(DAY_TICKS - nightStart, ModConfig.chronosNightDurationMinutes);
        }
        return ModConfig.chronosBaseTimescale;
    }

    private static double durationScale(long calendarTicks, double realMinutes) {
        return calendarTicks / (realMinutes * REAL_TICKS_PER_MINUTE);
    }

    private static void updateEffectiveScale(WorldServer world, ChronosState state, double effectiveScale) {
        state.effectiveScale = effectiveScale;
        state.scaleSyncTicks++;

        boolean initialSync = Double.isNaN(state.lastSyncedScale);
        boolean changed = Double.compare(state.lastSyncedScale, effectiveScale) != 0;
        if (!initialSync && (!changed || state.scaleSyncTicks < SCALE_SYNC_INTERVAL_TICKS)) {
            return;
        }

        state.lastSyncedScale = effectiveScale;
        state.scaleSyncTicks = 0;
        if (RFNetwork.CH != null && !world.playerEntities.isEmpty()) {
            RFNetwork.CH.sendToDimension(
                    new MsgSyncChronosScale(world.provider.dimensionId, effectiveScale),
                    world.provider.dimensionId
            );
        }
    }
}

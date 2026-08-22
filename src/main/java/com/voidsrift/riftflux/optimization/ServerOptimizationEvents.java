package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public final class ServerOptimizationEvents {
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && ModConfig.lowTpsTimerCompensationEnabled) {
            LowTpsCompensator.onServerTickStart();
        }
        if (event.phase == TickEvent.Phase.END) {
            if (ModConfig.multithreadedMobPathfindingEnabled) {
                AsyncMobPathfinding.drainCompleted();
            }
            if (ModConfig.multithreadedMobDecisionPlanningEnabled
                    || ModConfig.multithreadedSootTargetPlanningEnabled
                    || ModConfig.multithreadedInvasionDensityPlanningEnabled
                    || ModConfig.multithreadedMobTargetSelectionEnabled) {
                AsyncMobDecisionPlanning.drainCompleted();
            }
        }
    }
}

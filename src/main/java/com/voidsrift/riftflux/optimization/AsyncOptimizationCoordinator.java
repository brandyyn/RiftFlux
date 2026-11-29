package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;

/**
 * Single server-thread admission and completion coordinator for every async
 * planner. The cursor survives ticks so a continuously busy planner cannot
 * monopolize result application order.
 */
final class AsyncOptimizationCoordinator {
    static final int PATHFINDING = 0;
    static final int FISHING = 1;
    static final int SOOT = 2;
    static final int INVASION = 3;
    static final int TARGET = 4;
    private static final int EXTERNAL_PATH = 5;
    private static final int KIND_COUNT = 6;

    private static int drainCursor;

    private AsyncOptimizationCoordinator() {
    }

    static void beginServerTick() {
        if (ModConfig.multithreadedMobPathfindingEnabled) {
            AsyncMobPathfinding.beginServerTick();
        }
        if (ModConfig.multithreadedMobDecisionPlanningEnabled
                || ModConfig.multithreadedSootTargetPlanningEnabled
                || ModConfig.multithreadedInvasionDensityPlanningEnabled
                || ModConfig.multithreadedMobTargetSelectionEnabled) {
            AsyncMobDecisionPlanning.beginServerTick();
        }
    }

    static void drainCompleted() {
        if (!ModConfig.multithreadedMobPathfindingEnabled
                && !ModConfig.multithreadedMobDecisionPlanningEnabled
                && !ModConfig.multithreadedSootTargetPlanningEnabled
                && !ModConfig.multithreadedInvasionDensityPlanningEnabled
                && !ModConfig.multithreadedMobTargetSelectionEnabled) {
            return;
        }

        int emptyKinds = 0;
        while (AsyncOptimizationExecutor.resultBudgetOpen()) {
            int kind = drainCursor;
            drainCursor = kind + 1 == KIND_COUNT ? 0 : kind + 1;
            boolean available;
            switch (kind) {
                case PATHFINDING:
                    available = ModConfig.multithreadedMobPathfindingEnabled
                            && AsyncMobPathfinding.drainOneCompleted();
                    break;
                case FISHING:
                    available = ModConfig.multithreadedMobDecisionPlanningEnabled
                            && AsyncMobDecisionPlanning.drainOneCompleted(FISHING);
                    break;
                case SOOT:
                    available = ModConfig.multithreadedSootTargetPlanningEnabled
                            && AsyncMobDecisionPlanning.drainOneCompleted(SOOT);
                    break;
                case INVASION:
                    available = ModConfig.multithreadedInvasionDensityPlanningEnabled
                            && AsyncMobDecisionPlanning.drainOneCompleted(INVASION);
                    break;
                case TARGET:
                    available = ModConfig.multithreadedMobTargetSelectionEnabled
                            && AsyncMobDecisionPlanning.drainOneCompleted(TARGET);
                    break;
                case EXTERNAL_PATH:
                    available = ModConfig.millenaireAsyncPathfindingEnabled
                            && ModConfig.multithreadedMobPathfindingEnabled
                            && AsyncMobPathfinding.drainOneExternalPath();
                    break;
                default:
                    available = false;
                    break;
            }
            if (available) {
                emptyKinds = 0;
            } else if (++emptyKinds >= KIND_COUNT) {
                break;
            }
        }
    }
}

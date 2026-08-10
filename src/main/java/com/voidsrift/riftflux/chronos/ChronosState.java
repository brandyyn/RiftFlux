package com.voidsrift.riftflux.chronos;

/** Per-world runtime state. Stored on World by a mixin to avoid global map lookups. */
public final class ChronosState {
    double accumulatedTime = Double.NaN;
    double sleepMultiplier = 1.0D;
    double sleepTargetMultiplier = 1.0D;
    double effectiveScale = 1.0D;
    double lastSyncedScale = Double.NaN;
    int sleepSampleTicks;
    int scaleSyncTicks;
    ChronosSavedData savedData;
}

package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;

/**
 * Bounds only vanilla's accumulated catch-up budget after a long stall. The
 * normal MinecraftServer tick method still owns every executed tick, so Forge,
 * Chronos, async result draining, and RiftFlux world hooks keep their order.
 */
public final class AdaptiveServerTickLoop {
    private AdaptiveServerTickLoop() {
    }

    public static long limitCatchUpBudget(long vanillaBudget) {
        if (!ModConfig.adaptiveServerTickLoopEnabled) {
            return vanillaBudget;
        }
        long configured = ModConfig.adaptiveServerTickLoopCatchUpMilliseconds;
        if (configured < 50L) {
            return 50L;
        }
        return Math.min(vanillaBudget, configured);
    }
}

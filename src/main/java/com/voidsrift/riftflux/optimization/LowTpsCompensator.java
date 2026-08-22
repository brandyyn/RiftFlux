package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;

/** Server-thread clock for bounded TT20-style real-time timer compensation. */
public final class LowTpsCompensator {
    private static final long TARGET_TICK_NANOS = 50_000_000L;
    private static final double[] TPS_HISTORY = new double[40];

    private static long previousTickNanos;
    private static double missedTickFraction;
    private static int historySize;
    private static int historyIndex;
    private static double historyTotal;
    private static int extraTicks;

    private LowTpsCompensator() {}

    public static void onServerTickStart() {
        long now = System.nanoTime();
        if (previousTickNanos == 0L) {
            previousTickNanos = now;
            extraTicks = 0;
            return;
        }

        long elapsed = Math.max(1L, now - previousTickNanos);
        previousTickNanos = now;
        double instantaneousTps = Math.min(20.0D, 1_000_000_000.0D / elapsed);
        recordTps(instantaneousTps);

        if (!ModConfig.lowTpsTimerCompensationEnabled
                || getMeasuredTps() >= ModConfig.lowTpsCompensationThreshold) {
            missedTickFraction = 0.0D;
            extraTicks = 0;
            return;
        }

        double missed = Math.max(0.0D, elapsed / (double) TARGET_TICK_NANOS - 1.0D);
        missedTickFraction = Math.min(
                ModConfig.lowTpsMaxCompensationTicks,
                missedTickFraction + missed
        );
        extraTicks = Math.min(
                ModConfig.lowTpsMaxCompensationTicks,
                (int) Math.floor(missedTickFraction)
        );
        missedTickFraction -= extraTicks;
    }

    public static int extraTicks() {
        return ModConfig.lowTpsTimerCompensationEnabled ? extraTicks : 0;
    }

    public static void reset() {
        previousTickNanos = 0L;
        missedTickFraction = 0.0D;
        historySize = 0;
        historyIndex = 0;
        historyTotal = 0.0D;
        extraTicks = 0;
    }

    private static void recordTps(double tps) {
        if (historySize == TPS_HISTORY.length) {
            historyTotal -= TPS_HISTORY[historyIndex];
        } else {
            historySize++;
        }
        TPS_HISTORY[historyIndex] = tps;
        historyTotal += tps;
        historyIndex = (historyIndex + 1) % TPS_HISTORY.length;
    }

    private static double getMeasuredTps() {
        return historySize == 0 ? 20.0D : historyTotal / historySize;
    }
}

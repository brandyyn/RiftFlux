package com.voidsrift.riftflux.client.battlegear;

/** Render-thread scope for Backhand drawing Battlegear's selected offhand. */
public final class BattlegearBackhandRenderState {
    private static int depth;

    private BattlegearBackhandRenderState() {}

    public static void begin() {
        ++depth;
    }

    public static void end() {
        if (depth > 0) {
            --depth;
        }
    }

    public static boolean isActive() {
        return depth > 0;
    }
}

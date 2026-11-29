package com.voidsrift.riftflux.dualhotbar;

import com.voidsrift.riftflux.ModConfig;

public final class DualHotbarConfig {
    private static boolean initialized;
    public static boolean enable;
    public static boolean twoLayerRendering;
    public static boolean doubleTap;
    public static boolean keyCombo;
    public static int doubleTapTime;
    public static int numHotbars = 2;
    public static boolean heldItemTooltipAboveBars;
    public static int heldItemTooltipPadding;

    private DualHotbarConfig() {
    }

    public static void syncFromModConfig() {
        if (!initialized) {
            enable = ModConfig.dualHotbarEnable;
            numHotbars = Math.max(1, Math.min(2, ModConfig.dualHotbarNumHotbars));
            initialized = true;
        }
        twoLayerRendering = !ModConfig.dualHotbarLongHotbar;
        doubleTap = ModConfig.dualHotbarDoubleTap;
        keyCombo = ModConfig.dualHotbarKeyCombo;
        doubleTapTime = ModConfig.dualHotbarDoubleTapTime;
        heldItemTooltipAboveBars = ModConfig.dualHotbarHeldItemTooltipAboveBars;
        heldItemTooltipPadding = Math.max(0, ModConfig.dualHotbarHeldItemTooltipPadding);

        if (numHotbars == 1) {
            twoLayerRendering = true;
        }

        DualHotbarState.applyConfigDefaults();
    }

    /**
     * Returns the vertical offset needed to align Backhand's single offhand
     * slot with the lowest row rendered by RiftFlux's dual hotbar.
     *
     * Backhand draws its HUD slot independently from RiftFlux.  When extra
     * hotbar rows are stacked, the Backhand draw must be translated down by
     * the same amount as the lowest row so it remains on the visible hotbar.
     */
    public static int getLowestRowOffsetY() {
        if (!enable || (!twoLayerRendering && numHotbars != 4)) {
            return 0;
        }
        if (twoLayerRendering) {
            return 20 * (numHotbars - 1);
        }
        return 20 * (numHotbars / 2 - 1);
    }
}

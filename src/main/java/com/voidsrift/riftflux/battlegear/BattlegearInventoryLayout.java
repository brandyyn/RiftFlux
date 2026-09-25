package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;

/** Positions the three mainhand and three offhand slots beside Baubles. */
public final class BattlegearInventoryLayout {
    private static final int SLOT_SIZE = 18;
    private static final int SLOT_ICON_SIZE = 16;
    private static final int SIDE_SLOT_COUNT = 3;
    private static int layoutVersion;

    private BattlegearInventoryLayout() {
    }

    public static void markLayoutDirty() {
        layoutVersion++;
    }

    public static int getLayoutVersion() {
        return layoutVersion;
    }

    /** Absolute screen X for one of the six side slots. */
    public static int getSlotXOnScreen(int screenWidth, int order, int baubleCount) {
        int[] bounds = getBaubleHorizontalBounds(screenWidth, baubleCount);
        return order < SIDE_SLOT_COUNT
                ? bounds[1] + SLOT_SIZE + SLOT_SIZE / 2
                : bounds[0] - SLOT_SIZE - SLOT_SIZE / 2;
    }

    /** Absolute screen Y for one of the six side slots. */
    public static int getSlotYOnScreen(int screenWidth, int screenHeight,
                                       int order, int baubleCount) {
        int[] bounds = getBaubleBounds(screenWidth, screenHeight, baubleCount);
        int gridHeight = Math.max(SLOT_SIZE, bounds[3] - bounds[2]);
        int sideTop = bounds[2] + (gridHeight - SIDE_SLOT_COUNT * SLOT_SIZE) / 2;
        return sideTop + (order % SIDE_SLOT_COUNT) * SLOT_SIZE;
    }

    /** Returns left, right, top, bottom screen bounds of the visible Baubles icons. */
    private static int[] getBaubleBounds(int screenWidth, int screenHeight, int baubleCount) {
        int count = Math.max(1, baubleCount);
        int left = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        int top = Integer.MAX_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (int order = 0; order < count; order++) {
            int x = BaublesInventoryLayout.getSlotXOnScreen(screenWidth, order, count);
            int y = BaublesInventoryLayout.getSlotYOnScreen(screenWidth, screenHeight, order, count);
            left = Math.min(left, x);
            right = Math.max(right, x + SLOT_ICON_SIZE);
            top = Math.min(top, y);
            bottom = Math.max(bottom, y + SLOT_ICON_SIZE);
        }
        return new int[]{left, right, top, bottom};
    }

    private static int[] getBaubleHorizontalBounds(int screenWidth, int baubleCount) {
        int count = Math.max(1, baubleCount);
        int left = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        for (int order = 0; order < count; order++) {
            int x = BaublesInventoryLayout.getSlotXOnScreen(screenWidth, order, count);
            left = Math.min(left, x);
            right = Math.max(right, x);
        }
        return new int[]{left, right};
    }
}

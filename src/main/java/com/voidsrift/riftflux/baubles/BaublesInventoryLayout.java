package com.voidsrift.riftflux.baubles;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.BaublesConfig;
import com.voidsrift.riftflux.ModConfig;

/**
 * Shared layout for the Baubles Expanded slots shown in the vanilla inventory.
 * The container owns the slots; this class keeps the configured slot scan and
 * coordinate calculation in one place.
 */
public final class BaublesInventoryLayout {
    private static final int SLOT_SIZE = 18;
    private static final int SLOT_ICON_SIZE = 16;
    private static final int VANILLA_INVENTORY_WIDTH = 176;
    private static final int VANILLA_INVENTORY_HEIGHT = 166;
    private static final int SEARCH_BAR_TOP_FROM_SCREEN_BOTTOM = 22;
    private static int slotLayoutVersion;

    private BaublesInventoryLayout() {
    }

    public static void markSlotLayoutDirty() {
        slotLayoutVersion++;
    }

    public static int getSlotLayoutVersion() {
        return slotLayoutVersion;
    }

    public static int getSlotCount() {
        int count = 0;
        for (int slot = 0; slot < BaubleSlotRegistry.capacity(); slot++) {
            if (isVisibleSlot(slot)) {
                count++;
            }
        }
        return count;
    }

    public static int getSlotIndexAtOrder(int order) {
        if (order < 0) {
            return -1;
        }
        int visible = 0;
        for (int slot = 0; slot < BaubleSlotRegistry.capacity(); slot++) {
            if (!isVisibleSlot(slot)) {
                continue;
            }
            if (visible++ == order) {
                return slot;
            }
        }
        return -1;
    }

    public static int getSlotX(int order, int slotCount) {
        int columns = getColumns(slotCount);
        int row = order / columns;
        int column = order % columns;
        int rowSlotCount = Math.min(columns, slotCount - row * columns);
        int rowWidth = rowSlotCount <= 0
                ? 0
                : SLOT_ICON_SIZE + (rowSlotCount - 1) * SLOT_SIZE;
        return (VANILLA_INVENTORY_WIDTH - rowWidth) / 2
                + column * SLOT_SIZE
                + ModConfig.baublesSlotsX;
    }

    public static int getSlotY(int order, int slotCount) {
        return VANILLA_INVENTORY_HEIGHT
                + ModConfig.baublesSlotsY
                + getRowOffset(slotCount) * SLOT_SIZE
                + (order / getColumns(slotCount)) * SLOT_SIZE;
    }

    public static int getGridTopOnScreen(int screenHeight, int slotCount) {
        return screenHeight
                - SEARCH_BAR_TOP_FROM_SCREEN_BOTTOM
                - ModConfig.baublesSlotsY
                - getRows(slotCount) * SLOT_SIZE;
    }

    /**
     * Absolute top of the first visible row using the same anchor as the
     * survival GuiInventory. Creative wraps these slots but must not move
     * their grid with its shorter, wider panel.
     */
    public static int getActualGridTopOnScreen(int screenHeight, int slotCount) {
        int desiredGridTop = getGridTopOnScreen(screenHeight, slotCount);
        int desiredActualTop = desiredGridTop + getRowOffset(slotCount) * SLOT_SIZE;
        int survivalGuiTop = (screenHeight - VANILLA_INVENTORY_HEIGHT) / 2;
        int minimumActualTop = survivalGuiTop + VANILLA_INVENTORY_HEIGHT + 4;
        return Math.max(desiredActualTop, minimumActualTop);
    }

    /** Absolute screen X for a slot in the centered vanilla inventory grid. */
    public static int getSlotXOnScreen(int screenWidth, int order, int slotCount) {
        return (screenWidth - VANILLA_INVENTORY_WIDTH) / 2
                + getSlotX(order, slotCount);
    }

    /** Absolute screen Y for a slot in the shared vanilla inventory grid. */
    public static int getSlotYOnScreen(int screenHeight, int order, int slotCount) {
        return getActualGridTopOnScreen(screenHeight, slotCount)
                + (order / getColumns(slotCount)) * SLOT_SIZE;
    }

    public static int getColumns(int slotCount) {
        return Math.max(1, Math.min(Math.max(1, slotCount), ModConfig.baublesSlotsColumns));
    }

    public static int getRows(int slotCount) {
        int configured = Math.max(1, Math.min(Math.max(1, slotCount), ModConfig.baublesSlotsRows));
        int rowsNeeded = Math.max(1, (slotCount + getColumns(slotCount) - 1) / getColumns(slotCount));
        return Math.max(configured, rowsNeeded);
    }

    public static int getRowOffset(int slotCount) {
        int actualRows = Math.max(1, (slotCount + getColumns(slotCount) - 1) / getColumns(slotCount));
        return getRows(slotCount) - actualRows;
    }

    private static boolean isVisibleSlot(int slot) {
        return BaublesConfig.showUnusedSlots || !"unknown".equals(BaubleExpandedSlots.getSlotType(slot));
    }
}

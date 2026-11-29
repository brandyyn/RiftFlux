package com.voidsrift.riftflux.placeditem;

/**
 * Depth counters for "currently inside a placed-item or gravestone TESR". Both owners are
 * TileEntitySpecialRenderers, which only run on the client render thread (never on Angelica's
 * chunk-meshing workers), so plain static ints replace the previous boxed ThreadLocal lookups.
 */
public final class VanillaToolRenderContext {
    private static int placedItemDepth;
    private static int gravestoneDepth;

    private VanillaToolRenderContext() {
    }

    public static void enterPlacedItem() {
        placedItemDepth++;
    }

    public static void exitPlacedItem() {
        if (placedItemDepth > 0) placedItemDepth--;
    }

    public static void enterGravestone() {
        gravestoneDepth++;
    }

    public static void exitGravestone() {
        if (gravestoneDepth > 0) gravestoneDepth--;
    }

    public static boolean isPlacedItem() {
        return placedItemDepth > 0;
    }

    public static boolean isActive() {
        return placedItemDepth > 0 || gravestoneDepth > 0;
    }
}

package com.voidsrift.riftflux.vortex.event;

/**
 * Primitive loaded-dimension snapshot shared by the DimensionManager mixin and
 * RiftFlux's server-side unloader. The array is replaced atomically and is
 * never exposed to code that is allowed to mutate it.
 */
public final class DimensionManagerFastLookupCache {
    private static volatile int[] loadedDimensionIds = new int[0];

    private DimensionManagerFastLookupCache() {
    }

    public static int[] getLoadedDimensionIds() {
        return loadedDimensionIds;
    }

    public static void publishLoadedDimensionIds(int[] ids) {
        loadedDimensionIds = ids == null ? new int[0] : ids;
    }
}

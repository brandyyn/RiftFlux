package com.voidsrift.riftflux.fence;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public final class FenceOverrideClientState {
    private static final Int2ObjectOpenHashMap<LongOpenHashSet> OVERRIDES = new Int2ObjectOpenHashMap<LongOpenHashSet>();

    private FenceOverrideClientState() {
    }

    public static synchronized void clearAll() {
        OVERRIDES.clear();
    }

    public static synchronized void applySync(boolean fullSync, int dim, boolean enabled, int[] coordinates) {
        if (fullSync) {
            LongOpenHashSet entries = new LongOpenHashSet();
            addCoordinates(entries, coordinates);
            if (entries.isEmpty()) {
                OVERRIDES.remove(dim);
            } else {
                OVERRIDES.put(dim, entries);
            }
            return;
        }

        if (coordinates == null || coordinates.length < 3) {
            return;
        }

        LongOpenHashSet entries = OVERRIDES.get(dim);
        if (enabled) {
            if (entries == null) {
                entries = new LongOpenHashSet();
                OVERRIDES.put(dim, entries);
            }
            entries.add(key(coordinates[0], coordinates[1], coordinates[2]));
        } else if (entries != null) {
            entries.remove(key(coordinates[0], coordinates[1], coordinates[2]));
            if (entries.isEmpty()) {
                OVERRIDES.remove(dim);
            }
        }
    }

    public static synchronized boolean isOriginalFence(int dim, int x, int y, int z) {
        LongOpenHashSet entries = OVERRIDES.get(dim);
        return entries != null && entries.contains(key(x, y, z));
    }

    private static void addCoordinates(LongOpenHashSet entries, int[] coordinates) {
        if (entries == null || coordinates == null) {
            return;
        }
        for (int i = 0; i + 2 < coordinates.length; i += 3) {
            entries.add(key(coordinates[i], coordinates[i + 1], coordinates[i + 2]));
        }
    }

    private static long key(int x, int y, int z) {
        return CoordinatePacker.pack(x, y, z);
    }
}

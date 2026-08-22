package com.voidsrift.riftflux.fence;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public final class FenceOverrideClientState {
    private static volatile Int2ObjectOpenHashMap<LongOpenHashSet> overrides =
            new Int2ObjectOpenHashMap<LongOpenHashSet>();

    private FenceOverrideClientState() {
    }

    public static synchronized void clearAll() {
        overrides = new Int2ObjectOpenHashMap<LongOpenHashSet>();
    }

    public static synchronized void applySync(boolean fullSync, int dim, boolean enabled, int[] coordinates) {
        Int2ObjectOpenHashMap<LongOpenHashSet> replacement =
                new Int2ObjectOpenHashMap<LongOpenHashSet>(overrides);
        if (fullSync) {
            LongOpenHashSet entries = new LongOpenHashSet();
            addCoordinates(entries, coordinates);
            if (entries.isEmpty()) {
                replacement.remove(dim);
            } else {
                replacement.put(dim, entries);
            }
            overrides = replacement;
            return;
        }

        if (coordinates == null || coordinates.length < 3) {
            return;
        }

        LongOpenHashSet current = overrides.get(dim);
        LongOpenHashSet entries = current == null ? null : new LongOpenHashSet(current);
        if (enabled) {
            if (entries == null) {
                entries = new LongOpenHashSet();
            }
            entries.add(key(coordinates[0], coordinates[1], coordinates[2]));
            replacement.put(dim, entries);
        } else if (entries != null) {
            entries.remove(key(coordinates[0], coordinates[1], coordinates[2]));
            if (entries.isEmpty()) {
                replacement.remove(dim);
            } else {
                replacement.put(dim, entries);
            }
        }
        overrides = replacement;
    }

    public static boolean isOriginalFence(int dim, int x, int y, int z) {
        LongOpenHashSet entries = overrides.get(dim);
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

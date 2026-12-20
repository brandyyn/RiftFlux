package com.voidsrift.riftflux.baubles;

import baubles.common.container.InventoryBaubles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Rift Flux's uncapped Baubles Expanded slot assignment table.
 *
 * Baubles Expanded 2.x stores its assignments in a fixed 20-element array.
 * Keeping the table here lets the integrated slot UI and the compatibility
 * layer use the complete CustomBaubleSlots list while the small mixins bridge
 * the old API to a dynamically sized inventory.
 */
public final class BaubleSlotRegistry {
    private static final String UNKNOWN = "unknown";
    // Registered names are only the type vocabulary. Native slot assignments
    // belong to Baubles and its addons; do not seed or remove them here.
    private static final List<String> REGISTERED_TYPES = new ArrayList<String>(Arrays.asList(
            UNKNOWN, "ring", "amulet", "belt", "universal", "head", "body", "charm",
            "cape", "shield", "quiver", "gauntlet", "earring", "wings"
    ));
    /** Type -> index in REGISTERED_TYPES (-1 when absent): one hash lookup for contains/indexOf. */
    private static final it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String> REGISTERED_INDEX = indexOf(REGISTERED_TYPES);
    private static final List<String> ASSIGNED_SLOTS = new ArrayList<String>();
    private static final int[] EMPTY_INT_ARRAY = new int[0];
    private static volatile String[] assignedSlotsSnapshot = new String[0];
    private static volatile it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, int[]> assignedSlotIndexesSnapshot =
            new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, int[]>(0);

    static {
        // Preserve only Baubles Expanded's built-in assignments. Custom
        // types are appended after these slots during pre-initialization.
        ASSIGNED_SLOTS.add("amulet");
        ASSIGNED_SLOTS.add("ring");
        ASSIGNED_SLOTS.add("ring");
        ASSIGNED_SLOTS.add("belt");
        rebuildSlotSnapshotsLocked();
    }

    private BaubleSlotRegistry() {
    }

    private static it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String> indexOf(List<String> types) {
        it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String> index =
                new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String>(types.size() * 2);
        index.defaultReturnValue(-1);
        for (int i = 0; i < types.size(); i++) {
            index.put(types.get(i), i);
        }
        return index;
    }

    public static synchronized boolean tryRegisterType(String type) {
        if (type == null || type.length() == 0 || UNKNOWN.equals(type)) {
            return false;
        }
        if (!REGISTERED_INDEX.containsKey(type)) {
            REGISTERED_INDEX.put(type, REGISTERED_TYPES.size());
            REGISTERED_TYPES.add(type);
        }
        return true;
    }

    public static synchronized boolean tryAssignSlotsUpToMinimum(String type, int minimum) {
        if (minimum < 1 || !tryRegisterType(type)) {
            return false;
        }
        while (count(type) < minimum) {
            ASSIGNED_SLOTS.add(type);
        }
        rebuildSlotSnapshotsLocked();
        return true;
    }

    public static synchronized boolean tryUnassignSlotsDownToMaximum(String type, int maximum) {
        if (maximum < 0 || !REGISTERED_INDEX.containsKey(type)) {
            return false;
        }
        while (count(type) > maximum) {
            for (int i = ASSIGNED_SLOTS.size() - 1; i >= 0; --i) {
                if (type.equals(ASSIGNED_SLOTS.get(i))) {
                    ASSIGNED_SLOTS.set(i, UNKNOWN);
                    break;
                }
            }
        }
        trimUnknownTail();
        rebuildSlotSnapshotsLocked();
        return true;
    }

    public static synchronized boolean tryAssignSlotOfType(String type) {
        if (!tryRegisterType(type)) {
            return false;
        }
        ASSIGNED_SLOTS.add(type);
        rebuildSlotSnapshotsLocked();
        return true;
    }

    public static synchronized boolean tryUnassignSlotOfType(String type) {
        if (type == null || UNKNOWN.equals(type)) {
            return false;
        }
        for (int i = ASSIGNED_SLOTS.size() - 1; i >= 0; --i) {
            if (type.equals(ASSIGNED_SLOTS.get(i))) {
                ASSIGNED_SLOTS.set(i, UNKNOWN);
                trimUnknownTail();
                rebuildSlotSnapshotsLocked();
                return true;
            }
        }
        return false;
    }

    public static int totalCurrentlyAssignedSlotsOfType(String type) {
        if (type == null) {
            synchronized (BaubleSlotRegistry.class) {
                return count(null);
            }
        }
        int[] indexes = assignedSlotIndexesSnapshot.get(type);
        return indexes != null ? indexes.length : 0;
    }

    public static int[] getIndexesOfAssignedSlotsOfType(String type) {
        if (type == null) {
            return EMPTY_INT_ARRAY;
        }
        int[] indexes = assignedSlotIndexesSnapshot.get(type);
        return indexes != null ? indexes : EMPTY_INT_ARRAY;
    }

    public static synchronized boolean isTypeRegistered(String type) {
        return REGISTERED_INDEX.containsKey(type);
    }

    public static synchronized int slotsCurrentlyUsed() {
        int used = 0;
        for (String type : ASSIGNED_SLOTS) {
            if (!UNKNOWN.equals(type)) {
                ++used;
            }
        }
        return used;
    }

    public static synchronized int slotsCurrentlyUnused() {
        return ASSIGNED_SLOTS.size() - slotsCurrentlyUsed();
    }

    public static String getSlotType(int index) {
        String[] snapshot = assignedSlotsSnapshot;
        return index >= 0 && index < snapshot.length ? snapshot[index] : UNKNOWN;
    }

    public static synchronized int getIndexOfTypeInRegisteredTypes(String type) {
        return REGISTERED_INDEX.getInt(type);
    }

    public static synchronized ArrayList<String> getCurrentlyRegisteredTypes() {
        return new ArrayList<String>(REGISTERED_TYPES);
    }

    public static synchronized String[] getCurrentSlotAssignments() {
        return ASSIGNED_SLOTS.toArray(new String[ASSIGNED_SLOTS.size()]);
    }

    public static synchronized void overrideSlots(String[] assignments) {
        ASSIGNED_SLOTS.clear();
        if (assignments != null) {
            for (String type : assignments) {
                String normalized = type == null || type.length() == 0 ? UNKNOWN : type;
                if (!UNKNOWN.equals(normalized)) {
                    tryRegisterType(normalized);
                }
                ASSIGNED_SLOTS.add(normalized);
            }
        }
        if (ASSIGNED_SLOTS.isEmpty()) {
            ASSIGNED_SLOTS.add(UNKNOWN);
        }
        rebuildSlotSnapshotsLocked();
    }

    public static int capacity() {
        return assignedSlotsSnapshot.length;
    }

    /** Expands inventories created before the final slot list was available. */
    public static synchronized void ensureInventoryCapacity(InventoryBaubles inventory) {
        if (inventory == null || inventory.stackList == null || inventory.stackList.length >= ASSIGNED_SLOTS.size()) {
            return;
        }
        inventory.stackList = Arrays.copyOf(inventory.stackList, ASSIGNED_SLOTS.size());
    }

    private static int count(String type) {
        int count = 0;
        for (String assigned : ASSIGNED_SLOTS) {
            if (type == null ? assigned == null : type.equals(assigned)) {
                ++count;
            }
        }
        return count;
    }

    private static void trimUnknownTail() {
        while (ASSIGNED_SLOTS.size() > 4
                && UNKNOWN.equals(ASSIGNED_SLOTS.get(ASSIGNED_SLOTS.size() - 1))) {
            ASSIGNED_SLOTS.remove(ASSIGNED_SLOTS.size() - 1);
        }
    }

    private static void rebuildSlotSnapshotsLocked() {
        int size = ASSIGNED_SLOTS.size();
        String[] slots = ASSIGNED_SLOTS.toArray(new String[size]);
        it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String> counts =
                new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String>(Math.max(8, size));
        for (int i = 0; i < size; i++) {
            String t = slots[i];
            if (t != null) {
                counts.addTo(t, 1);
            }
        }
        it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, int[]> byType =
                new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, int[]>(counts.size() * 2 + 1);
        it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String> cursors =
                new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<String>(counts.size() * 2 + 1);
        for (int i = 0; i < size; i++) {
            String t = slots[i];
            if (t == null) {
                continue;
            }
            int[] arr = byType.get(t);
            if (arr == null) {
                arr = new int[counts.getInt(t)];
                byType.put(t, arr);
            }
            int pos = cursors.getInt(t);
            arr[pos] = i;
            cursors.put(t, pos + 1);
        }
        assignedSlotsSnapshot = slots;
        assignedSlotIndexesSnapshot = byType;
    }
}

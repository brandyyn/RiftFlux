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

    static {
        // Preserve only Baubles Expanded's built-in assignments. Custom
        // types are appended after these slots during pre-initialization.
        ASSIGNED_SLOTS.add("amulet");
        ASSIGNED_SLOTS.add("ring");
        ASSIGNED_SLOTS.add("ring");
        ASSIGNED_SLOTS.add("belt");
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
        return true;
    }

    public static synchronized boolean tryAssignSlotOfType(String type) {
        if (!tryRegisterType(type)) {
            return false;
        }
        ASSIGNED_SLOTS.add(type);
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
                return true;
            }
        }
        return false;
    }

    public static synchronized int totalCurrentlyAssignedSlotsOfType(String type) {
        return count(type);
    }

    public static synchronized int[] getIndexesOfAssignedSlotsOfType(String type) {
        int matches = count(type);
        int[] indexes = new int[matches];
        int out = 0;
        for (int i = 0; i < ASSIGNED_SLOTS.size(); ++i) {
            if (type.equals(ASSIGNED_SLOTS.get(i))) {
                indexes[out++] = i;
            }
        }
        return indexes;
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

    public static synchronized String getSlotType(int index) {
        return index >= 0 && index < ASSIGNED_SLOTS.size() ? ASSIGNED_SLOTS.get(index) : UNKNOWN;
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
    }

    public static synchronized int capacity() {
        return ASSIGNED_SLOTS.size();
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
}

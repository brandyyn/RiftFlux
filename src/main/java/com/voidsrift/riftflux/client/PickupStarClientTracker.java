package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import it.unimi.dsi.fastutil.objects.Reference2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Client-side pickup star state. A star is a per-slot flag of the player's own inventories (main inventory, plus
 * Satchels and rucksack storage), never data on the item: the star used to be an NBT tag written on the item by the
 * server, which stopped tagged items stacking, leaked into saves and other mods' NBT comparisons, and was kept in sync
 * by comparing every slot against a snapshot every tick on both sides.
 * <p>
 * A slot gains a star when:
 * <ul>
 *     <li>the server adds items to it (pickups, /give, mod insertions; {@code MsgPickupStar} lists the slots);</li>
 *     <li>its stack grows, if ItemPickupStarOnStackIncrease is on (server slot updates and the player's own clicks);</li>
 *     <li>a new stack lands in it that matches an item picked up in the last two seconds.</li>
 * </ul>
 * A star is shown only while the slot still holds the starred item; it clears on hover, when the slot changes to a
 * different item, on inventory close (config) and while the item is held (config). Nothing here ticks.
 */
public final class PickupStarClientTracker {
    private static final int MAIN_SLOTS = 36;
    private static final long PICKUP_KEY_WINDOW_MS = 2000L;
    private static final int MAX_PICKUP_KEYS = 32;

    /** Starred item per main inventory slot, null when unstarred. */
    private static final Item[] MAIN_STARS = new Item[MAIN_SLOTS];
    /** Starred items of the player's other storage (Satchels, rucksack), per inventory instance. */
    private static final Reference2ObjectOpenHashMap<IInventory, Item[]> EXTRA_STARS =
            new Reference2ObjectOpenHashMap<IInventory, Item[]>();
    /** Whether a non-main inventory counts as the player's own storage; the name check is done once per inventory. */
    private static final Reference2BooleanOpenHashMap<IInventory> OWNED_INVENTORIES =
            new Reference2BooleanOpenHashMap<IInventory>();

    /** Recently picked up items (ring buffer), for stacks that land in a new slot of the player's storage. */
    private static final Item[] KEY_ITEMS = new Item[MAX_PICKUP_KEYS];
    private static final int[] KEY_METAS = new int[MAX_PICKUP_KEYS];
    private static final boolean[] KEY_WILDCARD = new boolean[MAX_PICKUP_KEYS];
    private static final long[] KEY_EXPIRES = new long[MAX_PICKUP_KEYS];
    private static int nextKey;

    private PickupStarClientTracker() {
    }

    /** No per-tick work any more; kept so the client proxy's bootstrap call stays valid. */
    public static void bootstrap() {
    }

    // ---- inputs ----

    /** An item the player just picked up (server pickup event, or the pickup notifier packet). */
    public static void enqueue(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return;
        }
        int i = nextKey;
        nextKey = (nextKey + 1) % MAX_PICKUP_KEYS;
        KEY_ITEMS[i] = stack.getItem();
        KEY_METAS[i] = stack.getItemDamage();
        KEY_WILDCARD[i] = stack.isItemStackDamageable();
        KEY_EXPIRES[i] = Minecraft.getSystemTime() + PICKUP_KEY_WINDOW_MS;
    }

    /** Main inventory slots the server added items to; the slot updates themselves may arrive just after this. */
    public static void starMainSlots(int[] slots, Item[] items) {
        if (!ModConfig.enableItemPickupStar) {
            return;
        }
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] >= 0 && slots[i] < MAIN_SLOTS) {
                MAIN_STARS[slots[i]] = items[i];
            }
        }
    }

    /**
     * A slot of the player's storage changed, from a server slot update or the player's own click. {@code before*}
     * describe the stack before the change (null item: empty).
     */
    public static void onSlotChanged(Slot slot, Item beforeItem, int beforeMeta, int beforeSize) {
        if (!ModConfig.enableItemPickupStar) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || !isPlayerOwned(slot, player)) {
            return;
        }
        ItemStack now = slot.getStack();
        if (now == null || now.getItem() == null) {
            setStar(slot, player, null);
            return;
        }
        boolean sameItem = beforeItem == now.getItem() && beforeMeta == now.getItemDamage();
        if (sameItem) {
            if (ModConfig.itemPickupStarOnStackIncrease && now.stackSize > beforeSize) {
                setStar(slot, player, now.getItem());
            }
            return;
        }
        // A different stack: starred when it is something just picked up, or when the server already reported adding
        // this item to the slot (its MsgPickupStar can arrive before the slot update that delivers the stack).
        Item[] stars = starsFor(slot, player, false);
        int index = slot.getSlotIndex();
        boolean alreadyStarred = stars != null && index >= 0 && index < stars.length && stars[index] == now.getItem();
        if (!alreadyStarred) {
            setStar(slot, player, matchesRecentPickup(now) ? now.getItem() : null);
        }
    }

    // ---- queries and clearing ----

    /** Whether the slot shows a star now. */
    public static boolean hasStar(Slot slot, EntityPlayer player) {
        if (slot == null || player == null || !ModConfig.enableItemPickupStar) {
            return false;
        }
        Item[] stars = starsFor(slot, player, false);
        int index = slot.getSlotIndex();
        if (stars == null || index < 0 || index >= stars.length || stars[index] == null) {
            return false;
        }
        return isStarShown(stars, index, slot.getStack(), slot.inventory == player.inventory, player);
    }

    /** Whether a main inventory slot shows a star now (hotbar HUD). */
    public static boolean hasMainStar(EntityPlayer player, int index) {
        if (player == null || index < 0 || index >= MAIN_SLOTS || MAIN_STARS[index] == null
                || !ModConfig.enableItemPickupStar) {
            return false;
        }
        return isStarShown(MAIN_STARS, index, player.inventory.mainInventory[index], true, player);
    }

    /** Whether any main inventory slot has a star (lets the HUD skip its slot loop). */
    public static boolean hasAnyMainStar() {
        for (int i = 0; i < MAIN_SLOTS; i++) {
            if (MAIN_STARS[i] != null) {
                return true;
            }
        }
        return false;
    }

    public static void clear(Slot slot, EntityPlayer player) {
        setStar(slot, player, null);
    }

    /**
     * Inventory closed: forget the ownership cache and drop star arrays with no stars left (a rucksack inventory is
     * recreated each time it opens, so its old array would otherwise never be released).
     */
    public static void onContainerClosed() {
        OWNED_INVENTORIES.clear();
        it.unimi.dsi.fastutil.objects.ObjectIterator<Item[]> iterator = EXTRA_STARS.values().iterator();
        while (iterator.hasNext()) {
            if (isEmpty(iterator.next())) {
                iterator.remove();
            }
        }
    }

    private static boolean isEmpty(Item[] stars) {
        for (int i = 0; i < stars.length; i++) {
            if (stars[i] != null) {
                return false;
            }
        }
        return true;
    }

    private static boolean isStarShown(Item[] stars, int index, ItemStack stack, boolean main, EntityPlayer player) {
        if (stack == null || stack.getItem() != stars[index]) {
            // The starred item left the slot: the star does not follow it, and a later stack must not inherit it.
            stars[index] = null;
            return false;
        }
        if (main && ModConfig.itemPickupStarClearHeldItem && index == player.inventory.currentItem) {
            stars[index] = null;
            return false;
        }
        return true;
    }

    private static void setStar(Slot slot, EntityPlayer player, Item item) {
        Item[] stars = starsFor(slot, player, item != null);
        int index = slot.getSlotIndex();
        if (stars != null && index >= 0 && index < stars.length) {
            stars[index] = item;
        }
    }

    private static Item[] starsFor(Slot slot, EntityPlayer player, boolean create) {
        if (slot.inventory == player.inventory) {
            return MAIN_STARS;
        }
        if (!isPlayerOwned(slot, player)) {
            return null;
        }
        Item[] stars = EXTRA_STARS.get(slot.inventory);
        if (stars == null && create) {
            stars = new Item[slot.inventory.getSizeInventory()];
            EXTRA_STARS.put(slot.inventory, stars);
        }
        return stars;
    }

    private static boolean isPlayerOwned(Slot slot, EntityPlayer player) {
        IInventory inventory = slot == null ? null : slot.inventory;
        if (inventory == null) {
            return false;
        }
        if (inventory == player.inventory) {
            return true;
        }
        if (OWNED_INVENTORIES.containsKey(inventory)) {
            return OWNED_INVENTORIES.getBoolean(inventory);
        }
        String name = inventory.getInventoryName();
        boolean owned = name != null
                && (CaseInsensitiveString.contains(name, "satchel") || CaseInsensitiveString.contains(name, "rucksack"));
        OWNED_INVENTORIES.put(inventory, owned);
        return owned;
    }

    private static boolean matchesRecentPickup(ItemStack stack) {
        long now = Minecraft.getSystemTime();
        for (int i = 0; i < MAX_PICKUP_KEYS; i++) {
            if (KEY_ITEMS[i] == stack.getItem() && KEY_EXPIRES[i] > now
                    && (KEY_WILDCARD[i] || stack.isItemStackDamageable() || KEY_METAS[i] == stack.getItemDamage())) {
                return true;
            }
        }
        return false;
    }
}

package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerCreativeSlotAccessor;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import makamys.satchels.EntityPropertiesSatchels;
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

    /** Recently picked up items (ring buffer), for stacks that land in a new slot of the player's storage. */
    private static final Item[] KEY_ITEMS = new Item[MAX_PICKUP_KEYS];
    private static final int[] KEY_METAS = new int[MAX_PICKUP_KEYS];
    private static final boolean[] KEY_WILDCARD = new boolean[MAX_PICKUP_KEYS];
    private static final long[] KEY_EXPIRES = new long[MAX_PICKUP_KEYS];
    private static int nextKey;
    /** Expiry of the newest pickup key (keys are added in time order, so it is also the latest). */
    private static long keysActiveUntil;

    /**
     * Held hotbar slot when stars were last read or added. ItemPickupStarClearHeldItem clears a star when the player
     * switches to its slot; comparing against this on read detects the switch without a tick hook. A star added to the
     * slot already held (an item picked up into the held stack) is kept.
     */
    private static int lastHeldSlot = -1;

    /**
     * Live star counts, maintained by {@link #put} on every write, so renderers and the hover check skip all slot work
     * when nothing is starred (the common case) instead of scanning slots to find out.
     */
    private static int mainStarCount;
    private static int starCount;

    private PickupStarClientTracker() {
    }

    /** No per-tick work any more; kept so the client proxy's bootstrap call stays valid. */
    public static void bootstrap() {
    }

    // ---- inputs ----

    /** An item the player just picked up while carrying satchel/pouch/rucksack storage (server pickup event). */
    public static void enqueue(Item item, int meta, boolean anyMeta) {
        int i = nextKey;
        nextKey = (nextKey + 1) % MAX_PICKUP_KEYS;
        KEY_ITEMS[i] = item;
        KEY_METAS[i] = meta;
        KEY_WILDCARD[i] = anyMeta;
        KEY_EXPIRES[i] = Minecraft.getSystemTime() + PICKUP_KEY_WINDOW_MS;
        keysActiveUntil = KEY_EXPIRES[i];
    }

    /**
     * Whether slot changes can add a star right now: stack growth stars (config) or an unexpired recent pickup. When
     * false, the slot-change hooks skip their snapshots and comparisons entirely. Skipping is safe for clearing too:
     * a star whose item left its slot is dropped when read ({@link #isStarShown}), and main-inventory pickups are
     * starred from MsgPickupStar, not from slot changes.
     */
    public static boolean tracksSlotChanges() {
        return ModConfig.enableItemPickupStar && (ModConfig.itemPickupStarOnStackIncrease
                || Minecraft.getSystemTime() < keysActiveUntil);
    }

    /** Main inventory slots the server added items to; the slot updates themselves may arrive just after this. */
    public static void starMainSlots(int[] slots, int[] itemIds, int count) {
        if (!ModConfig.enableItemPickupStar) {
            return;
        }
        syncHeldSlot(Minecraft.getMinecraft().thePlayer);
        for (int i = 0; i < count; i++) {
            if (slots[i] >= 0 && slots[i] < MAIN_SLOTS) {
                put(MAIN_STARS, slots[i], Item.getItemById(itemIds[i]));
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
        slot = sourceSlot(slot);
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
        slot = sourceSlot(slot);
        boolean main = slot.inventory == player.inventory;
        // Per-frame per-slot path: decide from the counters before any map lookup (chest/machine slots of an open
        // container are never starred, and usually no satchel/rucksack star exists either).
        if (main ? mainStarCount == 0 : starCount == mainStarCount) {
            return false;
        }
        Item[] stars = main ? MAIN_STARS : EXTRA_STARS.get(slot.inventory);
        int index = slot.getSlotIndex();
        if (stars == null || index < 0 || index >= stars.length || stars[index] == null) {
            return false;
        }
        return isStarShown(stars, index, slot.getStack(), main, player);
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
        return mainStarCount != 0;
    }

    /** Whether any slot of any tracked inventory has a star (lets GUI rendering and hover checks skip slot loops). */
    public static boolean hasAnyStar() {
        return starCount != 0;
    }

    /** Every star write goes through here so the counts stay exact. */
    private static void put(Item[] stars, int index, Item item) {
        Item old = stars[index];
        stars[index] = item;
        if ((old == null) != (item == null)) {
            int delta = item == null ? -1 : 1;
            starCount += delta;
            if (stars == MAIN_STARS) {
                mainStarCount += delta;
            }
        }
    }

    public static void clear(Slot slot, EntityPlayer player) {
        setStar(sourceSlot(slot), player, null);
    }

    /**
     * Creative mode shows the player's slots through wrappers whose slot index is their position in the creative
     * container (armor 5-8, hotbar 36-44), not the inventory index; reading stars through that index compared the
     * wrong slot and cleared hotbar stars when the creative inventory opened.
     */
    private static Slot sourceSlot(Slot slot) {
        return slot instanceof GuiContainerCreativeSlotAccessor
                ? ((GuiContainerCreativeSlotAccessor) slot).getSourceSlot() : slot;
    }

    /**
     * Inventory closed: drop star arrays with no stars left (a rucksack inventory is
     * recreated each time it opens, so its old array would otherwise never be released).
     */
    public static void onContainerClosed() {
        it.unimi.dsi.fastutil.objects.ObjectIterator<Reference2ObjectMap.Entry<IInventory, Item[]>> iterator =
                EXTRA_STARS.reference2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Reference2ObjectMap.Entry<IInventory, Item[]> entry = iterator.next();
            Item[] stars = entry.getValue();
            // A rucksack inventory is never shown again once closed, so its remaining stars are unreachable: drop
            // them from the counts too, or hasAnyStar() would stay true forever.
            if (entry.getKey() instanceof InventoryRucksack) {
                for (int i = 0; i < stars.length; i++) {
                    put(stars, i, null);
                }
            }
            if (isEmpty(stars)) {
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
            put(stars, index, null);
            return false;
        }
        if (main && ModConfig.itemPickupStarClearHeldItem) {
            int held = player.inventory.currentItem;
            if (held != lastHeldSlot) {
                // The player switched to a slot: its star has been seen.
                lastHeldSlot = held;
                if (held >= 0 && held < MAIN_SLOTS) {
                    put(MAIN_STARS, held, null);
                }
            }
            return stars[index] != null;
        }
        return true;
    }

    /** Adding a star is not a slot switch, so record the slot held now. */
    private static void syncHeldSlot(EntityPlayer player) {
        if (player != null) {
            lastHeldSlot = player.inventory.currentItem;
        }
    }

    private static void setStar(Slot slot, EntityPlayer player, Item item) {
        Item[] stars = starsFor(slot, player, item != null);
        int index = slot.getSlotIndex();
        if (stars != null && index >= 0 && index < stars.length) {
            if (item != null && stars == MAIN_STARS) {
                syncHeldSlot(player);
            }
            put(stars, index, item);
        }
    }

    private static Item[] starsFor(Slot slot, EntityPlayer player, boolean create) {
        if (slot.inventory == player.inventory) {
            return MAIN_STARS;
        }
        Item[] stars = EXTRA_STARS.get(slot.inventory);
        if (stars == null && create && isPlayerOwned(slot, player)) {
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
        if (inventory == player.inventory || inventory instanceof InventoryRucksack) {
            return true;
        }
        EntityPropertiesSatchels satchels = EntityPropertiesSatchels.fromPlayer(player);
        return satchels != null
                && (inventory == satchels.satchel || inventory == satchels.leftPouch || inventory == satchels.rightPouch);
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

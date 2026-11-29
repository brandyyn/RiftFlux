package com.voidsrift.riftflux.rpginventory;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaubleDuplicateRule;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Maps RPGInventory's fixed seven slots onto the canonical Baubles inventory.
 *
 * RPGInventory has historically stored a second seven-item array on its player
 * properties. The bridge keeps RPGInventory's old array available for
 * non-canonical fallback slots, while canonical RPG slots read and write the
 * shared Baubles inventory directly. No automatic item relocation is done.
 */
public final class RpgInventoryBaubleBridge {
    public static final int SLOT_COUNT = 7;

    /** Distinct storage types identify RPGInventory's dedicated slot family. */
    public static final String TYPE_AMULET = "gem_amulet";
    public static final String TYPE_SHIELD = "gem_shield";
    public static final String TYPE_CAPE = "gem_cape";
    public static final String TYPE_GAUNTLET = "gem_gauntlet";
    public static final String TYPE_RING = "gem_ring";
    public static final String TYPE_CHARM = "gem_charm";

    private static final String[] BAUBLE_TYPES = {
            TYPE_AMULET,   // necklace
            TYPE_SHIELD,   // shield
            TYPE_CAPE,     // cloak
            TYPE_GAUNTLET, // gloves
            TYPE_RING,     // ring 1
            TYPE_RING,     // ring 2
            TYPE_CHARM     // crystal
    };
    private static final int[] TYPE_ORDINALS = {0, 0, 0, 0, 0, 1, 0};
    private static final int[] BAUBLE_SLOT_INDEXES = new int[SLOT_COUNT];
    private static boolean mappingReady;

    private RpgInventoryBaubleBridge() {
    }

    /**
     * Refreshes the fixed RPG-to-Baubles mapping after Baubles config loading.
     * Slot creation is intentionally owned by CustomBaubleSlots; this bridge
     * must never register or assign gem_* slots behind that configuration.
     */
    public static void refreshSlotIndexes() {
        for (int i = 0; i < BAUBLE_SLOT_INDEXES.length; ++i) {
            BAUBLE_SLOT_INDEXES[i] = -1;
        }

        int[] seenOrdinals = new int[BAUBLE_TYPES.length];
        for (int baubleSlot = 0; baubleSlot < BaubleSlotRegistry.capacity(); ++baubleSlot) {
            String slotType = BaubleExpandedSlots.getSlotType(baubleSlot);
            if (slotType == null || "unknown".equals(slotType)) {
                continue;
            }
            int typeIndex = -1;
            for (int rpgSlot = 0; rpgSlot < BAUBLE_TYPES.length; ++rpgSlot) {
                if (slotType.equals(BAUBLE_TYPES[rpgSlot])) {
                    typeIndex = rpgSlot;
                    break;
                }
            }
            if (typeIndex < 0) {
                continue;
            }
            int ordinal = seenOrdinals[typeIndex]++;
            for (int rpgSlot = 0; rpgSlot < BAUBLE_TYPES.length; ++rpgSlot) {
                if (!slotType.equals(BAUBLE_TYPES[rpgSlot])) {
                    continue;
                }
                if (ordinal == TYPE_ORDINALS[rpgSlot]) {
                    BAUBLE_SLOT_INDEXES[rpgSlot] = baubleSlot;
                }
            }
        }
        mappingReady = true;
    }

    public static int getBaubleIndex(int rpgSlot) {
        if (rpgSlot < 0 || rpgSlot >= SLOT_COUNT) {
            return -1;
        }
        if (!mappingReady) {
            refreshSlotIndexes();
        }
        return BAUBLE_SLOT_INDEXES[rpgSlot];
    }

    public static String getBaubleType(int rpgSlot) {
        return rpgSlot >= 0 && rpgSlot < BAUBLE_TYPES.length
                ? BAUBLE_TYPES[rpgSlot] : "unknown";
    }

    /** Returns whether an RPGInventory armor item belongs in a private slot type. */
    public static boolean isRpgItemForBaubleType(ItemStack stack, String baubleType) {
        if (stack == null || baubleType == null
                || !(stack.getItem() instanceof rpgInventory.item.armor.ItemRpgInvArmor)) {
            return false;
        }
        rpgInventory.item.armor.ItemRpgInvArmor item =
                (rpgInventory.item.armor.ItemRpgInvArmor) stack.getItem();
        if (TYPE_AMULET.equals(baubleType)) {
            return item.armorType == rpgInventory.item.armor.ItemRpgInvArmor.NECKLACE;
        }
        if (TYPE_SHIELD.equals(baubleType)) {
            return item.armorType == rpgInventory.item.armor.ItemRpgInvArmor.SHIELD;
        }
        if (TYPE_CAPE.equals(baubleType)) {
            return item.armorType == rpgInventory.item.armor.ItemRpgInvArmor.CLOAK;
        }
        if (TYPE_GAUNTLET.equals(baubleType)) {
            return item.armorType == rpgInventory.item.armor.ItemRpgInvArmor.GLOVES;
        }
        if (TYPE_RING.equals(baubleType)) {
            return item.armorType == rpgInventory.item.armor.ItemRpgInvArmor.RING;
        }
        return TYPE_CHARM.equals(baubleType)
                && item.armorType == 5;
    }

    public static boolean isCanonicalSlot(EntityPlayer player, int rpgSlot) {
        return ModConfig.enableRpgInventoryModule
                && player != null
                && getBaubles(player) != null
                && getBaubleIndex(rpgSlot) >= 0;
    }

    /**
     * The player's Baubles inventory, for callers reading several slots at once: each lookup is a map lookup by
     * player name that also allocates, so look it up once and pass it to {@link #getStack(InventoryBaubles, int)}.
     */
    public static InventoryBaubles getInventory(EntityPlayer player) {
        return ModConfig.enableRpgInventoryModule ? getBaubles(player) : null;
    }

    /** The stack in an RPG slot of an already looked-up Baubles inventory; null when the slot is not a Baubles slot. */
    public static ItemStack getStack(InventoryBaubles baubles, int rpgSlot) {
        int baubleIndex = getBaubleIndex(rpgSlot);
        return baubles == null || baubleIndex < 0 ? null : baubles.getStackInSlot(baubleIndex);
    }

    /** Whether an RPG slot is backed by the given Baubles inventory (see {@link #isCanonicalSlot}). */
    public static boolean isCanonicalSlot(InventoryBaubles baubles, int rpgSlot) {
        return baubles != null && getBaubleIndex(rpgSlot) >= 0;
    }

    public static ItemStack getStack(EntityPlayer player, int rpgSlot) {
        int baubleIndex = getBaubleIndex(rpgSlot);
        InventoryBaubles baubles = getBaubles(player);
        return baubles == null || baubleIndex < 0
                ? null : baubles.getStackInSlot(baubleIndex);
    }

    /**
     * Finds an item in the live Baubles inventory, including native and
     * configured slot types that are not the fixed RPGInventory mirror slots.
     */
    public static ItemStack findEquippedItem(EntityPlayer player, Item item) {
        if (player == null || item == null) {
            return null;
        }
        InventoryBaubles baubles = getBaubles(player);
        if (baubles == null) {
            return null;
        }
        BaubleSlotRegistry.ensureInventoryCapacity(baubles);
        for (int index = 0; index < baubles.getSizeInventory(); ++index) {
            ItemStack stack = baubles.getStackInSlot(index);
            if (stack != null && stack.getItem() == item) {
                return stack;
            }
        }
        return null;
    }

    /** Applies the shared duplicate-Bauble rule to a canonical RPGInventory slot. */
    public static boolean isDuplicateBlocked(EntityPlayer player, int rpgSlot, ItemStack stack) {
        int baubleIndex = getBaubleIndex(rpgSlot);
        if (baubleIndex < 0) {
            return false;
        }
        return BaubleDuplicateRule.isBlocked(getBaubles(player), baubleIndex, stack);
    }

    public static void setStack(EntityPlayer player, int rpgSlot, ItemStack stack) {
        int baubleIndex = getBaubleIndex(rpgSlot);
        InventoryBaubles baubles = getBaubles(player);
        if (baubles == null || baubleIndex < 0) {
            return;
        }
        baubles.setInventorySlotContents(baubleIndex, stack);
        baubles.markDirty();
    }

    public static ItemStack decrStackSize(EntityPlayer player, int rpgSlot, int amount) {
        int baubleIndex = getBaubleIndex(rpgSlot);
        InventoryBaubles baubles = getBaubles(player);
        if (baubles == null || baubleIndex < 0) {
            return null;
        }
        ItemStack result = baubles.decrStackSize(baubleIndex, amount);
        baubles.markDirty();
        return result;
    }

    private static InventoryBaubles getBaubles(EntityPlayer player) {
        return player == null ? null : PlayerHandler.getPlayerBaubles(player);
    }
}

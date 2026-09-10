package com.voidsrift.riftflux.rpginventory;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import net.minecraft.entity.player.EntityPlayer;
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

    /** Registers the dedicated RPGInventory slots before Baubles registers icons. */
    public static void ensureDedicatedSlotTypes() {
        if (!ModConfig.enableRpgInventoryModule) {
            return;
        }
        BaubleExpandedSlots.tryRegisterType(TYPE_AMULET);
        BaubleExpandedSlots.tryRegisterType(TYPE_SHIELD);
        BaubleExpandedSlots.tryRegisterType(TYPE_CAPE);
        BaubleExpandedSlots.tryRegisterType(TYPE_GAUNTLET);
        BaubleExpandedSlots.tryRegisterType(TYPE_RING);
        BaubleExpandedSlots.tryRegisterType(TYPE_CHARM);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(TYPE_AMULET, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(TYPE_SHIELD, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(TYPE_CAPE, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(TYPE_GAUNTLET, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(TYPE_RING, 2);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(TYPE_CHARM, 1);
        removeNativeAccessorySlots();
        mappingReady = false;
    }

    /**
     * RPGInventory owns the gem_* accessory family. The similarly named
     * native Baubles accessory slots are not part of that family and must not
     * remain visible when an old/manual Baubles assignment lists them.
     */
    public static void removeNativeAccessorySlots() {
        if (!ModConfig.enableRpgInventoryModule) {
            return;
        }
        BaubleSlotRegistry.tryUnassignSlotsDownToMaximum("shield", 0);
        BaubleSlotRegistry.tryUnassignSlotsDownToMaximum("cape", 0);
        BaubleSlotRegistry.tryUnassignSlotsDownToMaximum("gauntlet", 0);
        BaubleSlotRegistry.tryUnassignSlotsDownToMaximum("charm", 0);
    }

    /** Refreshes the fixed RPG-to-Baubles mapping after Baubles config loading. */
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

    public static ItemStack getStack(EntityPlayer player, int rpgSlot) {
        int baubleIndex = getBaubleIndex(rpgSlot);
        InventoryBaubles baubles = getBaubles(player);
        return baubles == null || baubleIndex < 0
                ? null : baubles.getStackInSlot(baubleIndex);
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

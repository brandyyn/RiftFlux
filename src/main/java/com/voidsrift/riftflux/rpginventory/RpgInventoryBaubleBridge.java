package com.voidsrift.riftflux.rpginventory;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.baubles.BaubleSlotCompatibility;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * Maps RPGInventory's fixed seven slots onto the canonical Baubles inventory.
 *
 * RPGInventory has historically stored a second seven-item array on its player
 * properties. Keeping two live inventories is what caused the normal inventory
 * slots, the RPG screen, rendering, and death handling to disagree. The
 * bridge keeps the old array only as a migration/compatibility mirror; all
 * normal reads and writes use Baubles when the corresponding type is assigned.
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
        mappingReady = false;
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
                && item.armorType == 5
                && stack.getItemDamage() > 0;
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

    /**
     * Moves old RPGInventory NBT-array contents into empty canonical slots.
     * Existing Baubles data wins, so loading cannot overwrite real equipped
     * items with a stale compatibility copy.
     */
    public static void migrateLegacySlots(EntityPlayer player, ItemStack[] legacy) {
        // Legacy data is imported into server-owned Baubles storage only.
        // Client login/dimension packets arrive incrementally; writing a
        // compatibility copy on the client can be overwritten by a later
        // authoritative null packet and look like item deletion.
        if (player == null || player.worldObj == null || player.worldObj.isRemote
                || legacy == null) {
            return;
        }
        for (int rpgSlot = 0; rpgSlot < SLOT_COUNT && rpgSlot < legacy.length; ++rpgSlot) {
            if (!isCanonicalSlot(player, rpgSlot)) {
                continue;
            }
            ItemStack current = getStack(player, rpgSlot);
            if (current == null && legacy[rpgSlot] != null) {
                setStack(player, rpgSlot, legacy[rpgSlot]);
                current = legacy[rpgSlot];
            }
            legacy[rpgSlot] = current;
        }
    }

    /**
     * Moves RPGInventory items left in ordinary Baubles slots by older Rift
     * Flux builds into their canonical RPGInventory slots. Existing target
     * contents always win; no unrelated Baubles item is displaced.
     */
    public static void migrateMisplacedItems(EntityPlayer player) {
        // The server owns canonical Baubles contents.  Client sync packets
        // arrive one slot at a time; migrating on the client can move an item
        // into a target slot and have the next packet overwrite it with null.
        if (player == null || player.worldObj == null || player.worldObj.isRemote
                || !ModConfig.enableRpgInventoryModule) {
            return;
        }
        InventoryBaubles baubles = getBaubles(player);
        if (baubles == null) {
            return;
        }

        boolean changed = false;
        for (int rpgSlot = 0; rpgSlot < SLOT_COUNT; ++rpgSlot) {
            int targetIndex = getBaubleIndex(rpgSlot);
            if (targetIndex < 0 || baubles.getStackInSlot(targetIndex) != null) {
                continue;
            }

            for (int sourceIndex = 0; sourceIndex < baubles.getSizeInventory(); ++sourceIndex) {
                if (isRpgTargetIndex(sourceIndex)) {
                    continue;
                }
                String sourceType = BaubleExpandedSlots.getSlotType(sourceIndex);
                if (BaubleSlotCompatibility.areCompatible(sourceType, BAUBLE_TYPES[rpgSlot])) {
                    // This ordinary slot is explicitly allowed to hold this
                    // RPGInventory item family; do not migrate it away from
                    // the location the player selected.
                    continue;
                }
                ItemStack candidate = baubles.getStackInSlot(sourceIndex);
                if (!isItemForRpgSlot(candidate, rpgSlot)) {
                    continue;
                }
                baubles.setInventorySlotContents(targetIndex, candidate);
                baubles.setInventorySlotContents(sourceIndex, null);
                changed = true;
                break;
            }
        }
        if (changed) {
            baubles.markDirty();
        }
    }

    private static boolean isRpgTargetIndex(int baubleIndex) {
        for (int rpgSlot = 0; rpgSlot < SLOT_COUNT; ++rpgSlot) {
            if (getBaubleIndex(rpgSlot) == baubleIndex) {
                return true;
            }
        }
        return false;
    }

    private static boolean isItemForRpgSlot(ItemStack stack, int rpgSlot) {
        return rpgSlot >= 0 && rpgSlot < BAUBLE_TYPES.length
                && isRpgItemForBaubleType(stack, BAUBLE_TYPES[rpgSlot]);
    }

    private static InventoryBaubles getBaubles(EntityPlayer player) {
        return player == null ? null : PlayerHandler.getPlayerBaubles(player);
    }
}

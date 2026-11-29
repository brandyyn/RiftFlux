package com.voidsrift.riftflux.baubles;

import baubles.common.container.InventoryBaubles;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Rejects equipping a Bauble when an identical Bauble type is already worn in
 * any other slot of the canonical Baubles inventory.
 *
 * Identity is the item plus, for items with subtypes, its metadata. That keeps
 * metadata-variant items such as different Thaumcraft rings distinct while
 * still treating damageable items with different durability as the same type.
 * NBT is intentionally ignored: charge, enchantments, and names do not make a
 * different accessory.
 */
public final class BaubleDuplicateRule {
    private BaubleDuplicateRule() {
    }

    /**
     * Returns true when {@code stack} may not enter {@code slot} because the
     * same Bauble type is already equipped in another slot. The target slot
     * itself is skipped so swapping a worn item with an identical one remains
     * possible.
     */
    public static boolean isBlocked(InventoryBaubles inventory, int slot, ItemStack stack) {
        if (!ModConfig.baublesPreventDuplicates || inventory == null || stack == null) {
            return false;
        }
        Item item = stack.getItem();
        ItemStack[] stacks = inventory.stackList;
        if (item == null || stacks == null) {
            return false;
        }
        boolean compareMetadata = item.getHasSubtypes();
        int metadata = stack.getItemDamage();
        for (int index = 0; index < stacks.length; index++) {
            if (index == slot) {
                continue;
            }
            ItemStack worn = stacks[index];
            // A stackSize 0 entry is a removed stack waiting for its update.
            if (worn == null || worn.stackSize <= 0 || worn.getItem() != item) {
                continue;
            }
            if (!compareMetadata || worn.getItemDamage() == metadata) {
                return true;
            }
        }
        return false;
    }
}

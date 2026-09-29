package com.voidsrift.riftflux.util;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.nmccoy.legendgear.legacy.LegendGear;

/** Shared server-authoritative checks for Magic Powder block conversions. */
public final class MagicPowderBlockHelper {
    private MagicPowderBlockHelper() {
    }

    public static boolean isHoldingMagicPowder(EntityPlayer player) {
        if (!ModConfig.magicPowderPermanentBlockConversionEnabled || player == null) {
            return false;
        }
        return isMagicPowder(player.getCurrentEquippedItem());
    }

    public static boolean isMagicPowder(ItemStack stack) {
        return stack != null
                && stack.getItem() != null
                && LegendGear.itemMagicPowder != null
                && stack.getItem() == LegendGear.itemMagicPowder;
    }

    public static void consume(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote
                || player.capabilities.isCreativeMode) {
            return;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (!isMagicPowder(held)) {
            return;
        }
        --held.stackSize;
        if (held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }
}

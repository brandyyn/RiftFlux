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
        ItemStack held = player.getCurrentEquippedItem();
        return held != null
                && held.getItem() != null
                && LegendGear.itemMagicPowder != null
                && held.getItem() == LegendGear.itemMagicPowder;
    }

    public static void consume(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote
                || player.capabilities.isCreativeMode) {
            return;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (!isHoldingMagicPowder(player) || held == null) {
            return;
        }
        --held.stackSize;
        if (held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }
}

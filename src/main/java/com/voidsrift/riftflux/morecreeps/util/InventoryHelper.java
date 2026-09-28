package com.voidsrift.riftflux.morecreeps.util;

import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.container.ContainerRucksack;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;
import makamys.satchels.EntityPropertiesSatchels;
import makamys.satchels.inventory.ContainerSatchels;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Item counting and removal for More Creeps checks (payments, feeding costs, ammo-like costs). Looks through the
 * player's main inventory, then equipped satchel and pouches, then an equipped rucksack, in that order. Slots that
 * are not enabled (missing satchel/pouch) are skipped; 1.7.10 slots may be null.
 */
public final class InventoryHelper {
    private InventoryHelper() {
    }

    public static int getItemCount(InventoryPlayer inv, Item item) {
        int count = countIn(inv, 0, inv.mainInventory.length, item);

        EntityPropertiesSatchels satchels = satchels(inv.player);
        if (satchels != null) {
            for (int slot : satchels.getEnabledSlots()) {
                ItemStack stack = satchels.aggregate.getStackInSlot(slot);
                if (stack != null && stack.getItem() == item) {
                    count += stack.stackSize;
                }
            }
        }

        IInventory rucksack = rucksack(inv.player);
        if (rucksack != null) {
            count += countIn(rucksack, 0, rucksack.getSizeInventory(), item);
        }
        return count;
    }

    public static boolean hasItem(InventoryPlayer inv, Item item) {
        return getItemCount(inv, item) > 0;
    }

    /** Removes {@code amount} of {@code item}; does nothing and returns false when the player holds fewer. */
    public static boolean takeItem(InventoryPlayer inv, Item item, int amount) {
        if (getItemCount(inv, item) < amount) {
            return false;
        }

        amount = takeFrom(inv, 0, inv.mainInventory.length, item, amount);

        EntityPropertiesSatchels satchels = satchels(inv.player);
        if (amount > 0 && satchels != null) {
            for (int slot : satchels.getEnabledSlots()) {
                amount = takeFrom(satchels.aggregate, slot, slot + 1, item, amount);
                if (amount <= 0) {
                    break;
                }
            }
        }

        IInventory rucksack = rucksack(inv.player);
        if (amount > 0 && rucksack != null) {
            takeFrom(rucksack, 0, rucksack.getSizeInventory(), item, amount);
        }

        inv.markDirty();
        if (inv.player instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) inv.player;
            player.inventoryContainer.detectAndSendChanges();
            player.openContainer.detectAndSendChanges();
        }
        return true;
    }

    private static int countIn(IInventory inventory, int from, int to, Item item) {
        int count = 0;
        for (int i = from; i < to; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == item) {
                count += stack.stackSize;
            }
        }
        return count;
    }

    private static int takeFrom(IInventory inventory, int from, int to, Item item, int amount) {
        for (int i = from; i < to && amount > 0; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == item && stack.stackSize > 0) {
                int take = Math.min(stack.stackSize, amount);
                inventory.decrStackSize(i, take);
                amount -= take;
            }
        }
        return amount;
    }

    private static EntityPropertiesSatchels satchels(EntityPlayer player) {
        return player == null ? null : EntityPropertiesSatchels.fromPlayer(player);
    }

    /** The equipped rucksack's inventory, preferring the live container copy when the rucksack GUI is open. */
    private static IInventory rucksack(EntityPlayer player) {
        if (player == null || ModItems.rucksack == null) {
            return null;
        }
        ItemStack rucksackStack = ItemRucksack.getEquippedRucksack(player);
        if (rucksackStack == null || rucksackStack.getItem() != ModItems.rucksack) {
            return null;
        }
        if (player.openContainer instanceof ContainerRucksack) {
            return ((ContainerRucksack) player.openContainer).inventoryRucksack;
        }
        if (player.openContainer instanceof ContainerSatchels) {
            InventoryRucksack open = ((ContainerSatchels) player.openContainer).inventoryRucksack;
            if (open != null) {
                return open;
            }
        }
        return ContainerHelper.getRucksackInventory(rucksackStack);
    }
}

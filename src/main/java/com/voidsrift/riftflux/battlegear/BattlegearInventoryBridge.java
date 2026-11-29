package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.ModConfig;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import mods.battlegear2.gui.WeaponSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Adds Battlegear's canonical six weapon slots to the normal player container. */
public final class BattlegearInventoryBridge {
    private static final int SLOT_COUNT = 6;

    private BattlegearInventoryBridge() {
    }

    public static void install(Container container, EntityPlayer player) {
        if (!ModConfig.battlegearSlotsInInventoryEnabled
                || container == null
                || player == null
                || player.inventory == null) {
            return;
        }

        InventoryPlayer inventory = player.inventory;
        WeaponSlot[] slots = new WeaponSlot[SLOT_COUNT];
        for (Object value : container.inventorySlots) {
            if (!(value instanceof WeaponSlot)) {
                continue;
            }
            WeaponSlot slot = (WeaponSlot) value;
            if (slot.inventory != inventory) {
                continue;
            }
            int index = slot.getSlotIndex();
            int order = getOrderForInventoryIndex(index);
            if (order >= 0 && slots[order] == null) {
                slots[order] = slot;
            }
        }

        boolean changed = false;
        for (int order = 0; order < SLOT_COUNT; order++) {
            if (slots[order] != null) {
                continue;
            }
            int index = getInventoryIndexForOrder(order);
            // The coordinates are replaced by the inventory-screen mixins. A
            // neutral initial position keeps the slot harmless in containers
            // that have not opened their GUI yet.
            slots[order] = new WeaponSlot(inventory, index, 0, 0, order < 3);
            container.inventorySlots.add(slots[order]);
            ItemStack current = inventory.getStackInSlot(index);
            container.inventoryItemStacks.add(current == null ? null : current.copy());
            changed = true;
        }

        // WeaponSlot validation consults its partner. Link every pair even if
        // Battlegear or another integration supplied some of the slots first.
        for (int row = 0; row < 3; row++) {
            slots[row].setPartner(slots[row + 3]);
            slots[row + 3].setPartner(slots[row]);
        }
        if (changed) {
            renumberSlots(container);
            BattlegearInventoryLayout.markLayoutDirty();
        }
    }

    public static boolean isWeaponSlot(Object slot) {
        return slot instanceof WeaponSlot;
    }

    public static boolean isBattlegearIndex(int index) {
        return index >= IInventoryPlayerBattle.OFFSET
                && index < IInventoryPlayerBattle.OFFSET + SLOT_COUNT;
    }

    public static int getOrderForInventoryIndex(int index) {
        return isBattlegearIndex(index) ? index - IInventoryPlayerBattle.OFFSET : -1;
    }

    public static int getInventoryIndexForOrder(int order) {
        return order >= 0 && order < SLOT_COUNT
                ? IInventoryPlayerBattle.OFFSET + order
                : -1;
    }

    private static void renumberSlots(Container container) {
        for (int index = 0; index < container.inventorySlots.size(); index++) {
            ((Slot) container.inventorySlots.get(index)).slotNumber = index;
        }
    }
}

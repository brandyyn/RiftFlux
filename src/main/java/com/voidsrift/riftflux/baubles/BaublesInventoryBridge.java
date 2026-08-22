package com.voidsrift.riftflux.baubles;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

/** Keeps normal-inventory slots attached to Baubles' current canonical inventory. */
public final class BaublesInventoryBridge {
    private BaublesInventoryBridge() {
    }

    public static void install(Container container, EntityPlayer player) {
        if (!ModConfig.baublesSlotsInInventoryEnabled) {
            return;
        }
        rebindContainer(container, player);
    }

    public static void rebindPlayer(EntityPlayer player) {
        if (!ModConfig.baublesSlotsInInventoryEnabled || player == null) {
            return;
        }
        rebindContainer(player.inventoryContainer, player);
        if (player.openContainer != null && player.openContainer != player.inventoryContainer) {
            rebindContainer(player.openContainer, player);
        }
    }

    private static void rebindContainer(Container container, EntityPlayer player) {
        if (container == null || player == null) {
            return;
        }

        InventoryBaubles baubles = PlayerHandler.getPlayerBaubles(player);
        if (baubles == null) {
            return;
        }
        BaubleSlotRegistry.ensureInventoryCapacity(baubles);

        List<RiftFluxBaubleSlot> existing = new ArrayList<RiftFluxBaubleSlot>();
        boolean alreadyBound = true;
        int expected = BaublesInventoryLayout.getSlotCount();
        for (int position = 0; position < container.inventorySlots.size(); position++) {
            Object value = container.inventorySlots.get(position);
            if (!(value instanceof RiftFluxBaubleSlot)) {
                continue;
            }
            RiftFluxBaubleSlot slot = (RiftFluxBaubleSlot) value;
            existing.add(slot);
            if (slot.inventory != baubles || slot.slotNumber != position
                    || container.inventoryItemStacks.size() != container.inventorySlots.size()) {
                alreadyBound = false;
            }
        }
        if (alreadyBound && existing.size() == expected) {
            baubles.blockEvents = false;
            baubles.setEventHandler(container);
            return;
        }

        baubles.blockEvents = false;
        // Never migrate or clear stacks while rebinding GUI slots.  Baubles
        // replaces its client inventory during initial sync and can replace
        // its server inventory during player load.  During that handoff the
        // old Slot and current InventoryBaubles can contain different,
        // partially synchronized views of the same slot.  Clearing the old
        // array here can destroy an item when the current inventory already
        // contains a newer value.  The current PlayerHandler inventory is
        // authoritative; rebinding must only replace Slot objects.

        for (int i = container.inventorySlots.size() - 1; i >= 0; i--) {
            if (container.inventorySlots.get(i) instanceof RiftFluxBaubleSlot) {
                container.inventorySlots.remove(i);
                if (i < container.inventoryItemStacks.size()) {
                    container.inventoryItemStacks.remove(i);
                }
            }
        }
        renumberSlots(container);

        baubles.setEventHandler(container);
        for (int order = 0; order < expected; order++) {
            int baubleIndex = BaublesInventoryLayout.getSlotIndexAtOrder(order);
            String slotType = BaubleExpandedSlots.getSlotType(baubleIndex);
            RiftFluxBaubleSlot slot = new RiftFluxBaubleSlot(
                    baubles,
                    slotType,
                    baubleIndex,
                    BaublesInventoryLayout.getSlotX(order, expected),
                    BaublesInventoryLayout.getSlotY(order, expected)
            );
            container.inventorySlots.add(slot);
            container.inventoryItemStacks.add(null);
            slot.slotNumber = container.inventorySlots.size() - 1;
        }
        BaublesInventoryLayout.markSlotLayoutDirty();
    }

    private static void renumberSlots(Container container) {
        for (int i = 0; i < container.inventorySlots.size(); i++) {
            ((Slot) container.inventorySlots.get(i)).slotNumber = i;
        }
    }
}

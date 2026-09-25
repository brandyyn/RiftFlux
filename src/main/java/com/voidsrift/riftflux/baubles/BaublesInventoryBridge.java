package com.voidsrift.riftflux.baubles;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.container.ContainerPlayerExpanded;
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
        // ContainerPlayerExpanded already owns the canonical SlotBauble list.
        // Appending the normal-inventory mirror here creates a second set of
        // slots with different indexes, so shift-clicks can target the wrong
        // Bauble slot. The mirror belongs only in vanilla-style containers.
        if (container instanceof ContainerPlayerExpanded) {
            return;
        }

        InventoryBaubles baubles = PlayerHandler.getPlayerBaubles(player);
        if (baubles == null) {
            return;
        }
        BaubleSlotRegistry.ensureInventoryCapacity(baubles);

        List<RiftFluxBaubleSlot> existing = new ArrayList<RiftFluxBaubleSlot>();
        boolean alreadyBound = true;
        int firstBaublePosition = -1;
        int expected = BaublesInventoryLayout.getSlotCount();
        for (int position = 0; position < container.inventorySlots.size(); position++) {
            Object value = container.inventorySlots.get(position);
            if (!(value instanceof RiftFluxBaubleSlot)) {
                continue;
            }
            if (firstBaublePosition < 0) {
                firstBaublePosition = position;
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
        // Rebinds happen when Baubles replaces the canonical InventoryBaubles
        // object during login.  Appending the replacement slots used to move
        // them behind Battlegear's WeaponSlots, while the server kept the
        // original order.  The next S2FPacketSetSlot then delivered a sword
        // to a client SlotBauble.  Preserve the old group position and, for
        // a first install after Battlegear, put Baubles before WeaponSlots.
        int insertionIndex = firstBaublePosition < 0
                ? container.inventorySlots.size() : firstBaublePosition;
        int firstBattlegearSlot = rf$findFirstBattlegearSlot(container);
        if (firstBattlegearSlot >= 0) {
            insertionIndex = Math.min(insertionIndex, firstBattlegearSlot);
        }
        insertionIndex = Math.max(0, Math.min(insertionIndex, container.inventorySlots.size()));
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
            container.inventorySlots.add(insertionIndex + order, slot);
            container.inventoryItemStacks.add(insertionIndex + order, null);
        }
        renumberSlots(container);
        BaublesInventoryLayout.markSlotLayoutDirty();
    }

    private static int rf$findFirstBattlegearSlot(Container container) {
        for (int index = 0; index < container.inventorySlots.size(); index++) {
            Object value = container.inventorySlots.get(index);
            if (value != null
                    && "mods.battlegear2.gui.WeaponSlot".equals(value.getClass().getName())) {
                return index;
            }
        }
        return -1;
    }

    private static void renumberSlots(Container container) {
        for (int i = 0; i < container.inventorySlots.size(); i++) {
            ((Slot) container.inventorySlots.get(i)).slotNumber = i;
        }
    }
}

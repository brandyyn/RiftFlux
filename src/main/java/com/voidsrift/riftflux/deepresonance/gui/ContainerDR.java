package com.voidsrift.riftflux.deepresonance.gui;

import com.voidsrift.riftflux.deepresonance.tile.TileDRInventory;
import com.voidsrift.riftflux.deepresonance.tile.TileLaser;
import com.voidsrift.riftflux.deepresonance.tile.TileValve;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Shared machine container (180x152 layout of the original GUIs). Energy and machine values are synced as 16-bit
 * halves through the vanilla progress-bar channel; the valve's thresholds change through vanilla enchant-button
 * packets, so the module needs no custom packets.
 */
public class ContainerDR extends Container {
    final TileDRInventory tile;
    private final int[] last;
    final int[] values;
    int energy;

    public ContainerDR(InventoryPlayer playerInv, TileDRInventory tile) {
        this.tile = tile;
        int count = tile.getGuiValueCount();
        last = new int[count + 1];
        values = new int[count];
        for (int i = 0; i < last.length; i++) {
            last[i] = Integer.MIN_VALUE;
        }
        if (tile instanceof TileLaser) {
            addSlotToContainer(new MachineSlot(tile, TileLaser.SLOT_CRYSTAL, 154, 48));
            addSlotToContainer(new MachineSlot(tile, TileLaser.SLOT_CATALYST, 20, 7));
        } else if (tile.getSizeInventory() > 0) {
            addSlotToContainer(new MachineSlot(tile, 0, 64, 24));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 10 + col * 18, 70 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInv, col, 10 + col * 18, 128));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.isUseableByPlayer(player);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (int i = 0; i < last.length; i++) {
            int value = i == 0 ? tile.getEnergy() : tile.getGuiValue(i - 1);
            if (value != last[i]) {
                last[i] = value;
                for (Object o : crafters) {
                    ((ICrafting) o).sendProgressBarUpdate(this, i * 2, value & 0xFFFF);
                    ((ICrafting) o).sendProgressBarUpdate(this, i * 2 + 1, value >>> 16);
                }
            }
        }
    }

    @Override
    public void updateProgressBar(int id, int data) {
        int index = id / 2;
        int current = index == 0 ? energy : index - 1 < values.length ? values[index - 1] : 0;
        int next = (id & 1) == 0 ? (current & 0xFFFF0000) | (data & 0xFFFF) : (current & 0xFFFF) | (data << 16);
        if (index == 0) {
            energy = next;
        } else if (index - 1 < values.length) {
            values[index - 1] = next;
        }
    }

    @Override
    public boolean enchantItem(EntityPlayer player, int id) {
        if (tile instanceof TileValve) {
            int[] steps = {-10, -1, 1, 10};
            ((TileValve) tile).adjust(id / 4, steps[id & 3]);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        int machineSlots = tile.getSizeInventory();
        if (index < machineSlots) {
            if (!mergeItemStack(stack, machineSlots, inventorySlots.size(), true)) {
                return null;
            }
        } else {
            boolean moved = false;
            for (int i = 0; i < machineSlots && !moved; i++) {
                if (tile.isItemValidForSlot(i, stack)) {
                    moved = mergeItemStack(stack, i, i + 1, false);
                }
            }
            if (!moved) {
                return null;
            }
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return stack.stackSize == copy.stackSize ? null : copy;
    }

    private static final class MachineSlot extends Slot {
        MachineSlot(TileDRInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return inventory.isItemValidForSlot(getSlotIndex(), stack);
        }

        @Override
        public int getSlotStackLimit() {
            return inventory.getInventoryStackLimit();
        }
    }
}

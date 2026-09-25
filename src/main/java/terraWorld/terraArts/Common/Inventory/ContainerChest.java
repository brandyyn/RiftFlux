/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.ItemStack
 */
package terraWorld.terraArts.Common.Inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineChest;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

public class ContainerChest
extends Container {
    private TileEntityTAChest tileEntityDispenser;
    private final int chestSlotCount;
    private final int chestRows;

    public ContainerChest(IInventory par1IInventory, TileEntityTAChest par2TileEntityDispenser) {
        int j;
        int i;
        this.tileEntityDispenser = par2TileEntityDispenser;
        this.chestSlotCount = Math.max(1, par2TileEntityDispenser.getSizeInventory());
        // Legacy TerraArts chests retain their 3x3 dispenser layout. The
        // Terramine variants are real 9-column chests, so one configured row
        // is nine slots and each additional row is visible in the GUI.
        boolean dispenserLayout = !(par2TileEntityDispenser instanceof TileEntityTerraMineChest)
                && this.chestSlotCount <= 9;
        this.chestRows = dispenserLayout ? 3 : Math.max(1, (this.chestSlotCount + 8) / 9);
        this.tileEntityDispenser.openInventory();
        int chestX = dispenserLayout ? 62 : 8;
        int chestY = dispenserLayout ? 17 : 18;
        if (dispenserLayout) {
            for (i = 0; i < this.chestRows; ++i) {
                for (j = 0; j < 3; ++j) {
                    int slot = j + i * 3;
                    if (slot >= this.chestSlotCount) {
                        break;
                    }
                    this.addSlotToContainer(new Slot(
                            (IInventory)par2TileEntityDispenser,
                            slot,
                            chestX + j * 18,
                            chestY + i * 18));
                }
            }
        } else {
            for (i = 0; i < this.chestRows; ++i) {
                for (j = 0; j < 9; ++j) {
                    int slot = j + i * 9;
                    if (slot >= this.chestSlotCount) {
                        break;
                    }
                    this.addSlotToContainer(new Slot(
                            (IInventory)par2TileEntityDispenser,
                            slot,
                            chestX + j * 18,
                            chestY + i * 18));
                }
            }
        }
        int playerInventoryY = dispenserLayout ? 84 : 31 + this.chestRows * 18;
        for (i = 0; i < 3; ++i) {
            for (j = 0; j < 9; ++j) {
                this.addSlotToContainer(new Slot(par1IInventory, j + i * 9 + 9, 8 + j * 18, playerInventoryY + i * 18));
            }
        }
        int hotbarY = dispenserLayout ? 142 : 89 + this.chestRows * 18;
        for (i = 0; i < 9; ++i) {
            this.addSlotToContainer(new Slot(par1IInventory, i, 8 + i * 18, hotbarY));
        }
    }

    public boolean canInteractWith(EntityPlayer par1EntityPlayer) {
        return this.tileEntityDispenser.isUseableByPlayer(par1EntityPlayer);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        this.tileEntityDispenser.closeInventory();
    }

    public ItemStack transferStackInSlot(EntityPlayer par1EntityPlayer, int par2) {
        ItemStack itemstack = null;
        Slot slot = (Slot)this.inventorySlots.get(par2);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();
            if (par2 < this.chestSlotCount
                    ? !this.mergeItemStack(itemstack1, this.chestSlotCount, this.chestSlotCount + 36, true)
                    : !this.mergeItemStack(itemstack1, 0, this.chestSlotCount, false)) {
                return null;
            }
            if (itemstack1.stackSize == 0) {
                slot.putStack((ItemStack)null);
            } else {
                slot.onSlotChanged();
            }
            if (itemstack1.stackSize == itemstack.stackSize) {
                return null;
            }
            slot.onPickupFromSlot(par1EntityPlayer, itemstack1);
        }
        return itemstack;
    }
}

/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.inventory.ICrafting
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.ItemStack
 */
package rpgInventory.block.te;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import rpgInventory.block.te.TEMold;
import rpgInventory.block.te.slot.GoldBlockSlot;
import rpgInventory.block.te.slot.MoldSlot;
import rpgInventory.block.te.slot.SlotFuel;
import rpgInventory.block.te.slot.SlotMineral;
import rpgInventory.block.te.slot.SlotMold;

public class MoldContainer
extends Container {
    private TEMold temold;
    private int lastGoldOvenCookTime = 0;
    private int lastGoldOvenBurnTime = 0;
    private int lastGoldOvenItemBurnTime = 0;

    public MoldContainer(InventoryPlayer par1InventoryPlayer, TEMold par2TileEntityGoldOven) {
        this.temold = par2TileEntityGoldOven;
        this.addSlotToContainer(new SlotFuel(par2TileEntityGoldOven, 0, 48, 72));
        this.addSlotToContainer(new GoldBlockSlot(par2TileEntityGoldOven, 1, 48, 32));
        this.addSlotToContainer(new MoldSlot(par2TileEntityGoldOven, 2, 96, 51));
        this.addSlotToContainer(new SlotMineral(par2TileEntityGoldOven, 3, 96, 32));
        this.addSlotToContainer(new SlotMold(par1InventoryPlayer.player, par2TileEntityGoldOven, 4, 136, 40));
        for (int i = 0; i < 3; ++i) {
            for (int k = 0; k < 9; ++k) {
                this.addSlotToContainer(new Slot((IInventory)par1InventoryPlayer, k + i * 9 + 9, 8 + k * 18, 84 + i * 18 + 18));
            }
        }
        for (int j = 0; j < 9; ++j) {
            this.addSlotToContainer(new Slot((IInventory)par1InventoryPlayer, j, 8 + j * 18, 160));
        }
    }

    public boolean canInteractWith(EntityPlayer par1EntityPlayer) {
        return this.temold.isUseableByPlayer(par1EntityPlayer);
    }

    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (Object crafter : this.crafters) {
            ICrafting var2 = (ICrafting)crafter;
            if (this.lastGoldOvenCookTime != this.temold.goldCookTime) {
                var2.sendProgressBarUpdate((Container)this, 0, this.temold.goldCookTime);
            }
            if (this.lastGoldOvenBurnTime != this.temold.goldBurnTime) {
                var2.sendProgressBarUpdate((Container)this, 1, this.temold.goldBurnTime);
            }
            if (this.lastGoldOvenItemBurnTime == this.temold.goldItemBurnTime) continue;
            var2.sendProgressBarUpdate((Container)this, 2, this.temold.goldItemBurnTime);
        }
        this.lastGoldOvenCookTime = this.temold.goldCookTime;
        this.lastGoldOvenBurnTime = this.temold.goldBurnTime;
        this.lastGoldOvenItemBurnTime = this.temold.goldItemBurnTime;
    }

    public ItemStack transferStackInSlot(EntityPlayer player, int slotnumber) {
        if (slotnumber < 0 || slotnumber >= inventorySlots.size() || !canInteractWith(player)
                || !getSlot(slotnumber).canTakeStack(player)) return null;
        ItemStack original = null;
        Slot slot = (Slot)this.inventorySlots.get(slotnumber);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        original = stack.copy();
        if (slotnumber < 5) {
            if (!this.mergeItemStack(stack, 5, 41, true)) {
                return null;
            }
            slot.onSlotChange(stack, original);
        } else {
            int target = getHellforgeTarget(stack);
            if (target < 0 || !this.mergeItemStack(stack, target, target + 1, false)) {
                return null;
            }
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        if (stack.stackSize == original.stackSize) {
            return null;
        }
        slot.onPickupFromSlot(player, stack);
        return original;
    }

    private static int getHellforgeTarget(ItemStack stack) {
        if (TEMold.isMold(stack)) return 2;
        if (TEMold.isMineral(stack)) return 3;
        if (TEMold.isCatalyst(stack)) return 1;
        if (TEMold.isItemFuel(stack)) return 0;
        return -1;
    }

    public void updateProgressBar(int par1, int par2) {
        if (par1 == 0) {
            this.temold.goldCookTime = par2;
        }
        if (par1 == 1) {
            this.temold.goldBurnTime = par2;
        }
        if (par1 == 2) {
            this.temold.goldItemBurnTime = par2;
        }
    }
}

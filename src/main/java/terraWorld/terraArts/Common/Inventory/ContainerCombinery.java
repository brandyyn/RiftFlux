/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.inventory.SlotFurnace
 *  net.minecraft.item.ItemStack
 *  net.minecraft.tileentity.TileEntity
 */
package terraWorld.terraArts.Common.Inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

public class ContainerCombinery
extends Container {
    private IInventory inv;

    public IInventory getCombinerInventory() {
        return this.inv;
    }

    public boolean combine(EntityPlayer player) {
        if (!player.isEntityAlive() || !canInteractWith(player) || inv.getStackInSlot(2) != null) return false;
        terraWorld.terraArts.API.CombineryRecipe recipe = terraWorld.terraArts.API.TAApi.getRecipeByCP(
                inv.getStackInSlot(0), inv.getStackInSlot(1));
        if (recipe == null || recipe.recCost < 0
                || (!player.capabilities.isCreativeMode && player.experienceLevel < recipe.recCost)) return false;
        boolean ordered = recipe.matches(inv.getStackInSlot(0), inv.getStackInSlot(1));
        // Pay the actual quantities before publishing the result, including reversed recipes.
        inv.decrStackSize(0, recipe.recipeItems[ordered ? 0 : 1].stackSize);
        inv.decrStackSize(1, recipe.recipeItems[ordered ? 1 : 0].stackSize);
        if (!player.capabilities.isCreativeMode) player.addExperienceLevel(-recipe.recCost);
        inv.setInventorySlotContents(2, recipe.result.copy());
        inv.markDirty();
        return true;
    }

    public ContainerCombinery(InventoryPlayer par1InventoryPlayer, TileEntity par2) {
        int i;
        this.inv = (IInventory)par2;
        this.addSlotToContainer(new Slot((IInventory)par2, 0, 26, 23));
        this.addSlotToContainer(new Slot((IInventory)par2, 1, 136, 23));
        this.addSlotToContainer((Slot)new SlotFurnace(par1InventoryPlayer.player, (IInventory)par2, 2, 81, 23));
        for (i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlotToContainer(new Slot((IInventory)par1InventoryPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (i = 0; i < 9; ++i) {
            this.addSlotToContainer(new Slot((IInventory)par1InventoryPlayer, i, 8 + i * 18, 142));
        }
    }

    public boolean canInteractWith(EntityPlayer p_75145_1_) {
        return this.inv.isUseableByPlayer(p_75145_1_);
    }

    public ItemStack transferStackInSlot(EntityPlayer p_82846_1_, int p_82846_2_) {
        ItemStack itemstack = null;
        Slot slot = (Slot)this.inventorySlots.get(p_82846_2_);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();
            if (p_82846_2_ < this.inv.getSizeInventory()) {
                if (!this.mergeItemStack(itemstack1, this.inv.getSizeInventory(), 36 + this.inv.getSizeInventory(), true)) {
                    if (itemstack1.stackSize == 0) {
                        slot.putStack((ItemStack)null);
                    }
                    slot.onSlotChange(itemstack1, itemstack);
                    return null;
                }
            } else if (p_82846_2_ > this.inv.getSizeInventory()) {
                for (int i = 0; i < this.inv.getSizeInventory(); ++i) {
                    if (!this.mergeItemStack(itemstack1, i, i + 1, false)) continue;
                    if (itemstack1.stackSize == 0) {
                        slot.putStack((ItemStack)null);
                    }
                    return null;
                }
            }
            if (p_82846_2_ > this.inv.getSizeInventory() && p_82846_2_ < 27 + this.inv.getSizeInventory()) {
                if (!this.mergeItemStack(itemstack1, 27 + this.inv.getSizeInventory(), 36 + this.inv.getSizeInventory(), false)) {
                    if (itemstack1.stackSize == 0) {
                        slot.putStack((ItemStack)null);
                    }
                    return null;
                }
            } else if (p_82846_2_ > 27 + this.inv.getSizeInventory() && p_82846_2_ < 36 + this.inv.getSizeInventory() && !this.mergeItemStack(itemstack1, this.inv.getSizeInventory(), 27 + this.inv.getSizeInventory(), false)) {
                if (itemstack1.stackSize == 0) {
                    slot.putStack((ItemStack)null);
                }
                return null;
            }
            if (itemstack.stackSize == 0) {
                slot.putStack((ItemStack)null);
            }
            if (itemstack1.stackSize == 0) {
                slot.putStack((ItemStack)null);
            } else {
                slot.onSlotChanged();
            }
            if (itemstack1.stackSize == itemstack.stackSize) {
                return null;
            }
            slot.onPickupFromSlot(p_82846_1_, itemstack1);
        }
        return itemstack;
    }
}

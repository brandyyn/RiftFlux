/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.nbt.NBTTagList
 *  net.minecraft.tileentity.TileEntity
 */
package terraWorld.terraArts.Common.Tile;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;

public class TileEntityTACombiner
extends TileEntity
implements IInventory {
    private ItemStack[] dispenserContents = new ItemStack[4];
    private Random dispenserRandom = new Random();
    protected String customName;

    public void updateEntity() {
    }

    public int getSizeInventory() {
        return 3;
    }

    public ItemStack getStackInSlot(int par1) {
        return this.dispenserContents[par1];
    }

    public ItemStack decrStackSize(int par1, int par2) {
        if (this.dispenserContents[par1] != null) {
            if (this.dispenserContents[par1].stackSize <= par2) {
                ItemStack itemstack = this.dispenserContents[par1];
                this.dispenserContents[par1] = null;
                this.markDirty();
                return itemstack;
            }
            ItemStack itemstack = this.dispenserContents[par1].splitStack(par2);
            if (this.dispenserContents[par1].stackSize == 0) {
                this.dispenserContents[par1] = null;
            }
            this.markDirty();
            return itemstack;
        }
        return null;
    }

    public ItemStack getStackInSlotOnClosing(int par1) {
        if (this.dispenserContents[par1] != null) {
            ItemStack itemstack = this.dispenserContents[par1];
            this.dispenserContents[par1] = null;
            return itemstack;
        }
        return null;
    }

    public int getRandomStackFromInventory() {
        int i = -1;
        int j = 1;
        for (int k = 0; k < this.dispenserContents.length; ++k) {
            if (this.dispenserContents[k] == null || this.dispenserRandom.nextInt(j++) != 0) continue;
            i = k;
        }
        return i;
    }

    public void setInventorySlotContents(int par1, ItemStack par2ItemStack) {
        this.dispenserContents[par1] = par2ItemStack;
        if (par2ItemStack != null && par2ItemStack.stackSize > this.getInventoryStackLimit()) {
            par2ItemStack.stackSize = this.getInventoryStackLimit();
        }
        this.markDirty();
    }

    public int addItem(ItemStack par1ItemStack) {
        for (int i = 0; i < this.dispenserContents.length; ++i) {
            if (this.dispenserContents[i] != null && this.dispenserContents[i].stackSize != 0) continue;
            this.setInventorySlotContents(i, par1ItemStack);
            return i;
        }
        return -1;
    }

    public String getInvName() {
        return "container.terraarts.combiner";
    }

    public void setCustomName(String par1Str) {
        this.customName = par1Str;
    }

    public boolean isInvNameLocalized() {
        return this.customName != null;
    }

    public void readFromNBT(NBTTagCompound par1NBTTagCompound) {
        super.readFromNBT(par1NBTTagCompound);
        NBTTagList nbttaglist = par1NBTTagCompound.getTagList("Items", 10);
        this.dispenserContents = new ItemStack[this.getSizeInventory()];
        for (int i = 0; i < nbttaglist.tagCount(); ++i) {
            NBTTagCompound nbttagcompound1 = nbttaglist.getCompoundTagAt(i);
            int j = nbttagcompound1.getByte("Slot") & 0xFF;
            if (j < 0 || j >= this.dispenserContents.length) continue;
            this.dispenserContents[j] = ItemStack.loadItemStackFromNBT((NBTTagCompound)nbttagcompound1);
        }
        if (par1NBTTagCompound.hasKey("CustomName")) {
            this.customName = par1NBTTagCompound.getString("CustomName");
        }
    }

    public void writeToNBT(NBTTagCompound par1NBTTagCompound) {
        super.writeToNBT(par1NBTTagCompound);
        NBTTagList nbttaglist = new NBTTagList();
        for (int i = 0; i < this.dispenserContents.length; ++i) {
            if (this.dispenserContents[i] == null) continue;
            NBTTagCompound nbttagcompound1 = new NBTTagCompound();
            nbttagcompound1.setByte("Slot", (byte)i);
            this.dispenserContents[i].writeToNBT(nbttagcompound1);
            nbttaglist.appendTag((NBTBase)nbttagcompound1);
        }
        par1NBTTagCompound.setTag("Items", (NBTBase)nbttaglist);
        if (this.isInvNameLocalized()) {
            par1NBTTagCompound.setString("CustomName", this.customName);
        }
    }

    public int getInventoryStackLimit() {
        return 64;
    }

    public boolean isUseableByPlayer(EntityPlayer par1EntityPlayer) {
        return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this ? false : par1EntityPlayer.getDistanceSq((double)this.xCoord + 0.5, (double)this.yCoord + 0.5, (double)this.zCoord + 0.5) <= 64.0;
    }

    public void openChest() {
    }

    public void closeChest() {
    }

    public boolean isItemValidForSlot(int par1, ItemStack par2ItemStack) {
        return true;
    }

    public String getInventoryName() {
        return this.getInvName();
    }

    public boolean hasCustomInventoryName() {
        return this.isInvNameLocalized();
    }

    public void openInventory() {
    }

    public void closeInventory() {
    }
}

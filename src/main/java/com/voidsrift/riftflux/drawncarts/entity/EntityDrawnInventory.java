package com.voidsrift.riftflux.drawncarts.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;

/** A drawn cart with an inventory. Port of AstikorCarts' {@code AbstractDrawnInventoryEntity}. */
public abstract class EntityDrawnInventory extends EntityDrawn implements IInventory {
    protected final ItemStack[] slots;

    protected EntityDrawnInventory(World world, int size) {
        super(world);
        this.slots = new ItemStack[size];
    }

    /** Server: the inventory changed (slot edits, container clicks, loading). */
    protected abstract void onContentsChanged();

    protected abstract String getContainerName();

    @Override
    protected void dropContents() {
        for (int i = 0; i < this.slots.length; i++) {
            if (this.slots[i] != null) {
                entityDropItem(this.slots[i], 0.0F);
                this.slots[i] = null;
            }
        }
    }

    @Override
    public int getSizeInventory() {
        return this.slots.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot >= 0 && slot < this.slots.length ? this.slots[slot] : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack stack = this.slots[slot];
        if (stack == null) {
            return null;
        }
        ItemStack result;
        if (stack.stackSize <= amount) {
            result = stack;
            this.slots[slot] = null;
        } else {
            result = stack.splitStack(amount);
        }
        markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.slots[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return getContainerName();
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        if (!this.worldObj.isRemote) {
            onContentsChanged();
        }
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return !this.isDead && getDistanceToEntity(player) < 8.0F;
    }

    @Override
    public void openInventory() {
    }

    @Override
    public void closeInventory() {
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        NBTTagList list = compound.getTagList("Items", 10);
        for (int i = 0; i < this.slots.length; i++) {
            this.slots[i] = null;
        }
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int slot = tag.getByte("Slot") & 255;
            if (slot < this.slots.length) {
                this.slots[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
        }
        markDirty();
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.slots.length; i++) {
            if (this.slots[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                this.slots[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        compound.setTag("Items", list);
    }
}

package com.voidsrift.riftflux.deepresonance.tile;

import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

/** Machine tile with a small sided inventory and an optional RF buffer (capacity 0 = no RF connection). */
public abstract class TileDRInventory extends TileDR implements ISidedInventory, IEnergyReceiver {
    protected final ItemStack[] slots;
    private final int[] accessible;
    private final int energyCapacity;
    private final int energyInput;
    protected int energy;

    protected TileDRInventory(int slotCount, int energyCapacity, int energyInput) {
        this.slots = new ItemStack[slotCount];
        this.accessible = new int[slotCount];
        for (int i = 0; i < slotCount; i++) {
            accessible[i] = i;
        }
        this.energyCapacity = energyCapacity;
        this.energyInput = energyInput;
    }

    /** Called after a slot changes through the inventory API. */
    protected void onSlotChanged(int slot) {
    }

    public int getEnergy() {
        return energy;
    }

    public int getEnergyCapacity() {
        return energyCapacity;
    }

    protected boolean useEnergy(int amount) {
        if (energy < amount) {
            return false;
        }
        energy -= amount;
        return true;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) {
                NBTTagCompound slotTag = new NBTTagCompound();
                slotTag.setByte("Slot", (byte) i);
                slots[i].writeToNBT(slotTag);
                list.appendTag(slotTag);
            }
        }
        tag.setTag("Items", list);
        tag.setInteger("Energy", energy);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < slots.length; i++) {
            slots[i] = null;
        }
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound slotTag = list.getCompoundTagAt(i);
            int slot = slotTag.getByte("Slot") & 255;
            if (slot < slots.length) {
                slots[slot] = ItemStack.loadItemStackFromNBT(slotTag);
            }
        }
        energy = Math.min(tag.getInteger("Energy"), energyCapacity);
    }

    // IEnergyReceiver

    @Override
    public boolean canConnectEnergy(ForgeDirection from) {
        return energyCapacity > 0;
    }

    @Override
    public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
        int received = Math.min(energyCapacity - energy, Math.min(energyInput, maxReceive));
        if (received <= 0) {
            return 0;
        }
        if (!simulate) {
            energy += received;
        }
        return received;
    }

    @Override
    public int getEnergyStored(ForgeDirection from) {
        return energy;
    }

    @Override
    public int getMaxEnergyStored(ForgeDirection from) {
        return energyCapacity;
    }

    // ISidedInventory

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return accessible;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return false;
    }

    @Override
    public int getSizeInventory() {
        return slots.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slots[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack stack = slots[slot];
        if (stack == null) {
            return null;
        }
        ItemStack result;
        if (stack.stackSize <= amount) {
            result = stack;
            slots[slot] = null;
        } else {
            result = stack.splitStack(amount);
        }
        markDirty();
        onSlotChanged(slot);
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        slots[slot] = stack;
        markDirty();
        onSlotChanged(slot);
    }

    @Override
    public String getInventoryName() {
        return getBlockType() == null ? "container.riftflux.deepresonance" : getBlockType().getUnlocalizedName() + ".name";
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
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
                && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {
    }

    @Override
    public void closeInventory() {
    }

    /** Machine-specific progress values shown in the GUI: index 0..n through the container. */
    public int getGuiValue(int index) {
        return 0;
    }

    public int getGuiValueCount() {
        return 0;
    }
}

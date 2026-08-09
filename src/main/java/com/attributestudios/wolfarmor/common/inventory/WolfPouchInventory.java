package com.attributestudios.wolfarmor.common.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** Three-slot view backed directly by an equipped pouch ItemStack's NBT. */
public final class WolfPouchInventory implements IInventory {
    public static final String CONTENTS_TAG = "RiftFluxStoredItems";
    private static final int SIZE = 3;

    private final IInventory equipment;
    private final int equipmentSlot;
    private final ItemStack[] contents = new ItemStack[SIZE];
    private ItemStack boundCarrier;

    public WolfPouchInventory(IInventory equipment, int equipmentSlot) {
        this.equipment = equipment;
        this.equipmentSlot = equipmentSlot;
    }

    @Override
    public int getSizeInventory() {
        return SIZE;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        refreshCarrier();
        return slot >= 0 && slot < SIZE ? contents[slot] : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        refreshCarrier();
        ItemStack stack = contents[slot];
        if (stack == null) {
            return null;
        }
        ItemStack result;
        if (stack.stackSize <= amount) {
            result = stack;
            contents[slot] = null;
        } else {
            result = stack.splitStack(amount);
            if (stack.stackSize == 0) {
                contents[slot] = null;
            }
        }
        markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        refreshCarrier();
        ItemStack stack = contents[slot];
        contents[slot] = null;
        if (stack != null) {
            markDirty();
        }
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        refreshCarrier();
        contents[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        markDirty();
    }

    @Override
    public String getInventoryName() {
        refreshCarrier();
        return boundCarrier != null ? boundCarrier.getDisplayName() : "container.wolfarmor.pouch";
    }

    @Override
    public boolean hasCustomInventoryName() {
        refreshCarrier();
        return boundCarrier != null && boundCarrier.hasDisplayName();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        refreshCarrier();
        if (boundCarrier == null) {
            return;
        }

        NBTTagList stored = new NBTTagList();
        for (int slot = 0; slot < SIZE; ++slot) {
            ItemStack stack = contents[slot];
            if (stack != null) {
                append(stored, slot, stack);
            }
        }

        // Wolf exposes only first three pouch slots. Preserve upgraded pouch slots.
        NBTTagList existing = getStoredItems(boundCarrier);
        for (int index = 0; index < existing.tagCount(); ++index) {
            NBTTagCompound tag = existing.getCompoundTagAt(index);
            if ((tag.getByte("Slot") & 255) >= SIZE) {
                stored.appendTag(tag.copy());
            }
        }

        if (stored.tagCount() == 0) {
            if (boundCarrier.hasTagCompound()) {
                boundCarrier.getTagCompound().removeTag(CONTENTS_TAG);
            }
        } else {
            boundCarrier.setTagInfo(CONTENTS_TAG, stored);
        }
        equipment.markDirty();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return equipment.isUseableByPlayer(player);
    }

    @Override
    public void openInventory() {
    }

    @Override
    public void closeInventory() {
        markDirty();
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

    public static void importLegacyStack(ItemStack pouch, int slot, ItemStack stack) {
        if (pouch == null || stack == null || slot < 0 || slot >= SIZE) {
            return;
        }
        NBTTagList stored = getStoredItems(pouch);
        for (int index = 0; index < stored.tagCount(); ++index) {
            if ((stored.getCompoundTagAt(index).getByte("Slot") & 255) == slot) {
                return;
            }
        }
        append(stored, slot, stack);
        pouch.setTagInfo(CONTENTS_TAG, stored);
    }

    private void refreshCarrier() {
        ItemStack current = equipment.getStackInSlot(equipmentSlot);
        if (current == boundCarrier) {
            return;
        }
        boundCarrier = current;
        for (int slot = 0; slot < SIZE; ++slot) {
            contents[slot] = null;
        }
        NBTTagList stored = getStoredItems(current);
        for (int index = 0; index < stored.tagCount(); ++index) {
            NBTTagCompound tag = stored.getCompoundTagAt(index);
            int slot = tag.getByte("Slot") & 255;
            if (slot < SIZE) {
                contents[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
        }
    }

    private static NBTTagList getStoredItems(ItemStack carrier) {
        return carrier != null && carrier.hasTagCompound()
                ? carrier.getTagCompound().getTagList(CONTENTS_TAG, 10)
                : new NBTTagList();
    }

    private static void append(NBTTagList list, int slot, ItemStack stack) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("Slot", (byte) slot);
        stack.writeToNBT(tag);
        list.appendTag(tag);
    }
}

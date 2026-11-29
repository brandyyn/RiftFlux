package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.nmccoy.legendgear.legacy.LegendGear;

public class TileEntityJar extends TileEntity implements ISidedInventory {
    /** Nothing to tick: keeps every placed block of this type off the world tick list. */
    @Override
    public boolean canUpdate() {
        return false;
    }

    public static final String TAG_ITEM = "Item";
    public static final String TAG_JAR_DATA = "JarData";
    public static final String TAG_STORED_COUNT = "StoredCount";
    private static final int[] ACCESSIBLE_SLOTS = new int[]{0};

    public ItemStack contents = null;
    private ItemStack inventoryView = null;
    private int storedCount = 0;

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (slot != 0) {
            return null;
        }
        this.syncView();
        return this.inventoryView;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (slot != 0 || this.contents == null || amount <= 0) {
            return null;
        }

        int extractAmount = Math.min(amount, this.getStoredItemCount());
        if (extractAmount <= 0) {
            return null;
        }

        ItemStack result = this.copyWithSize(this.contents, extractAmount);
        this.storedCount -= extractAmount;
        if (this.storedCount <= 0) {
            this.contents = null;
            this.storedCount = 0;
        } else {
            this.contents.stackSize = this.storedCount;
        }

        this.syncView();
        this.markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (slot != 0 || this.contents == null) {
            return null;
        }

        ItemStack stack = this.copyWithSize(this.contents, this.getStoredItemCount());
        this.contents = null;
        this.inventoryView = null;
        this.storedCount = 0;
        this.markDirty();
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot != 0) {
            return;
        }

        if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
            this.contents = null;
            this.inventoryView = null;
            this.storedCount = 0;
            this.markDirty();
            return;
        }

        if (this.contents == null) {
            this.contents = this.copyWithSize(stack, Math.min(stack.stackSize, this.getCapacityFor(stack)));
            this.storedCount = this.contents.stackSize;
            this.syncView();
            this.markDirty();
            return;
        }

        if (!this.canStacksCombine(this.contents, stack)) {
            return;
        }

        this.inventoryView = this.copyWithSize(stack, stack.stackSize);
        this.markDirty();
    }

    @Override
    public String getInventoryName() {
        return "container.blockClayJar";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return Math.max(1, LegendGear.clayJarItemCapacity);
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj != null
                && this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
                && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {
    }

    @Override
    public void closeInventory() {
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == 0 && this.canAccept(stack);
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return ACCESSIBLE_SLOTS;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return slot == 0 && this.canAccept(stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return slot == 0 && this.contents != null;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.readJarData(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        this.writeJarData(tag);
    }

    @Override
    public void markDirty() {
        this.absorbExternalViewMutation();
        this.syncView();
        super.markDirty();
        if (this.worldObj != null) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    public int getStoredItemCount() {
        return this.contents == null ? 0 : this.storedCount;
    }

    public String getContentsDescription() {
        return describeContents(this.contents, this.getStoredItemCount());
    }

    public static String describeJarData(NBTTagCompound tag) {
        if (tag != null && tag.hasKey(TAG_ITEM, 10)) {
            ItemStack loaded = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(TAG_ITEM));
            int storedCount = getStoredCountFromTag(tag, loaded);
            if (loaded != null && loaded.getItem() != null && storedCount > 0) {
                return describeContents(loaded, storedCount);
            }
        }
        return describeContents(null, 0);
    }

    public static String describeContents(ItemStack stack, int amount) {
        if (stack == null || stack.getItem() == null || amount <= 0) {
            return "Contains: Empty";
        }
        return "Contains: " + amount + "x " + stack.getDisplayName();
    }

    public boolean canAccept(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        if (this.contents == null) {
            return true;
        }
        return this.canStacksCombine(this.contents, stack) && this.getStoredItemCount() < this.getCapacityFor(this.contents);
    }

    public int insertItems(ItemStack stack, int requestedAmount) {
        if (stack == null || stack.getItem() == null || stack.stackSize <= 0 || requestedAmount <= 0 || !this.canAccept(stack)) {
            return 0;
        }

        int capacity = this.getCapacityFor(this.contents != null ? this.contents : stack);
        int insertAmount = Math.min(Math.min(stack.stackSize, requestedAmount), Math.max(0, capacity - this.getStoredItemCount()));
        if (insertAmount <= 0) {
            return 0;
        }

        if (this.contents == null) {
            this.contents = this.copyWithSize(stack, insertAmount);
            this.storedCount = insertAmount;
        } else {
            this.storedCount += insertAmount;
            this.contents.stackSize = this.storedCount;
        }

        this.syncView();
        this.markDirty();
        return insertAmount;
    }

    public ItemStack extractItems(int requestedAmount) {
        if (this.contents == null || requestedAmount <= 0) {
            return null;
        }

        int extractAmount = Math.min(requestedAmount, this.getStoredItemCount());
        if (extractAmount <= 0) {
            return null;
        }

        ItemStack extracted = this.copyWithSize(this.contents, extractAmount);
        this.storedCount -= extractAmount;
        if (this.storedCount <= 0) {
            this.contents = null;
            this.storedCount = 0;
        } else {
            this.contents.stackSize = this.storedCount;
        }
        this.syncView();
        this.markDirty();
        return extracted;
    }

    public void clearContents() {
        this.contents = null;
        this.inventoryView = null;
        this.storedCount = 0;
        this.markDirty();
    }

    public ItemStack createJarDrop(ItemStack jarBlockStack) {
        ItemStack drop = jarBlockStack == null ? null : jarBlockStack.copy();
        if (drop == null) {
            return null;
        }

        if (this.contents == null) {
            if (drop.hasTagCompound()) {
                drop.getTagCompound().removeTag(TAG_JAR_DATA);
                if (drop.getTagCompound().hasNoTags()) {
                    drop.setTagCompound(null);
                }
            }
            return drop;
        }

        NBTTagCompound stackTag = drop.hasTagCompound() ? drop.getTagCompound() : new NBTTagCompound();
        stackTag.setTag(TAG_JAR_DATA, this.writeJarData(new NBTTagCompound()));
        drop.setTagCompound(stackTag);
        return drop;
    }

    public void loadFromJarItem(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            this.clearContents();
            return;
        }

        NBTTagCompound stackTag = stack.getTagCompound();
        if (stackTag != null && stackTag.hasKey(TAG_JAR_DATA, 10)) {
            this.readJarData(stackTag.getCompoundTag(TAG_JAR_DATA));
        } else {
            this.clearContents();
        }
    }

    public NBTTagCompound writeJarData(NBTTagCompound tag) {
        if (tag == null) {
            tag = new NBTTagCompound();
        }

        if (this.contents != null) {
            int visibleStackSize = Math.max(1, Math.min(this.contents.getItem().getItemStackLimit(this.contents), this.getStoredItemCount()));
            tag.setTag(TAG_ITEM, this.copyWithSize(this.contents, visibleStackSize).writeToNBT(new NBTTagCompound()));
            tag.setInteger(TAG_STORED_COUNT, this.getStoredItemCount());
        } else {
            tag.removeTag(TAG_ITEM);
            tag.removeTag(TAG_STORED_COUNT);
        }
        return tag;
    }

    public void readJarData(NBTTagCompound tag) {
        if (tag != null && tag.hasKey(TAG_ITEM, 10)) {
            ItemStack loaded = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(TAG_ITEM));
            int storedCount = getStoredCountFromTag(tag, loaded);
            if (loaded != null && loaded.getItem() != null && storedCount > 0) {
                this.contents = this.copyWithSize(loaded, storedCount);
                this.storedCount = storedCount;
            } else {
                this.contents = null;
                this.storedCount = 0;
            }
        } else {
            this.contents = null;
            this.storedCount = 0;
        }
        this.syncView();
    }

    private void absorbExternalViewMutation() {
        if (this.contents == null) {
            this.inventoryView = null;
            this.storedCount = 0;
            return;
        }
        if (this.inventoryView == null || !this.canStacksCombine(this.contents, this.inventoryView)) {
            return;
        }

        int expectedViewCount = this.getVisibleCount();
        int mutatedViewCount = Math.max(0, this.inventoryView.stackSize);
        if (mutatedViewCount == expectedViewCount) {
            return;
        }

        int delta = mutatedViewCount - expectedViewCount;
        int capacity = this.getCapacityFor(this.contents);
        this.storedCount = Math.max(0, Math.min(capacity, this.storedCount + delta));
        if (this.storedCount <= 0) {
            this.contents = null;
            this.inventoryView = null;
            this.storedCount = 0;
        } else {
            this.contents.stackSize = this.storedCount;
        }
    }

    private void syncView() {
        if (this.contents == null || this.storedCount <= 0) {
            this.contents = null;
            this.inventoryView = null;
            this.storedCount = 0;
            return;
        }

        this.contents.stackSize = this.storedCount;
        this.inventoryView = this.copyWithSize(this.contents, this.getVisibleCount());
    }

    private int getVisibleCount() {
        if (this.contents == null || this.storedCount <= 0) {
            return 0;
        }

        int itemLimit = Math.max(1, this.contents.getItem().getItemStackLimit(this.contents));
        int capacity = this.getCapacityFor(this.contents);
        if (itemLimit <= 1 || this.storedCount >= capacity) {
            return Math.min(itemLimit, this.storedCount);
        }
        if (this.storedCount >= itemLimit) {
            return Math.max(1, itemLimit - 1);
        }
        return this.storedCount;
    }

    private int getCapacityFor(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return 0;
        }
        if (stack.getItem().getItemStackLimit(stack) <= 1) {
            return 1;
        }
        return Math.max(1, LegendGear.clayJarItemCapacity);
    }

    private ItemStack copyWithSize(ItemStack source, int amount) {
        if (source == null || source.getItem() == null || amount <= 0) {
            return null;
        }

        ItemStack copy = new ItemStack(source.getItem(), amount, source.getItemDamage());
        if (source.hasTagCompound()) {
            copy.setTagCompound((NBTTagCompound) source.getTagCompound().copy());
        }
        return copy;
    }

    private boolean canStacksCombine(ItemStack first, ItemStack second) {
        return first != null
                && second != null
                && first.getItem() == second.getItem()
                && first.getItemDamage() == second.getItemDamage()
                && ItemStack.areItemStackTagsEqual(first, second);
    }

    private static int getStoredCountFromTag(NBTTagCompound tag, ItemStack loaded) {
        if (loaded == null || loaded.getItem() == null) {
            return 0;
        }

        int storedCount = tag != null && tag.hasKey(TAG_STORED_COUNT, 3)
                ? tag.getInteger(TAG_STORED_COUNT)
                : loaded.stackSize;
        int itemLimit = loaded.getItem().getItemStackLimit(loaded);
        int capacity = itemLimit <= 1 ? 1 : Math.max(1, LegendGear.clayJarItemCapacity);
        return Math.max(0, Math.min(capacity, storedCount));
    }
}

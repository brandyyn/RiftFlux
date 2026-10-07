package makamys.satchels.inventory;

import java.util.NoSuchElementException;
import org.apache.commons.lang3.tuple.Pair;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/** Aggregate of multiple inventories, retaining their current slot ranges. */
public class InventoryAggregate implements IInventory {
    private final IInventory[] inventories;

    public InventoryAggregate(IInventory... inventories) {
        this.inventories = inventories.clone();
    }

    @Override
    public int getSizeInventory() {
        int size = 0;
        for (IInventory inventory : inventories) size += inventory.getSizeInventory();
        return size;
    }

    /** Packs the inventory index and local slot without allocating a lookup object. */
    private long resolveSlot(int globalIndex) {
        if (globalIndex < 0) return -1L;
        for (int i = 0; i < inventories.length; i++) {
            int size = inventories[i].getSizeInventory();
            if (globalIndex < size) return ((long) i << 32) | globalIndex;
            globalIndex -= size;
        }
        return -1L;
    }

    /** Preserves the public Pair API; internal slot operations avoid its boxed index. */
    public Pair<IInventory, Integer> toLocalIdx(int globalIndex) {
        long slot = resolveSlot(globalIndex);
        return slot < 0 ? Pair.of(null, -1)
                : Pair.of(inventories[(int) (slot >>> 32)], (int) slot);
    }

    @Override
    public ItemStack getStackInSlot(int globalIndex) {
        long slot = resolveSlot(globalIndex);
        return slot < 0 ? null : inventories[(int) (slot >>> 32)].getStackInSlot((int) slot);
    }

    public int toGlobalIdx(IInventory target, int localIndex) {
        int start = 0;
        for (IInventory inventory : inventories) {
            if (inventory == target) return start + localIndex;
            start += inventory.getSizeInventory();
        }
        return -1;
    }

    @Override
    public ItemStack decrStackSize(int globalIndex, int count) {
        long slot = resolveSlot(globalIndex);
        return slot < 0 ? null : inventories[(int) (slot >>> 32)].decrStackSize((int) slot, count);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int globalIndex) {
        long slot = resolveSlot(globalIndex);
        return slot < 0 ? null : inventories[(int) (slot >>> 32)].getStackInSlotOnClosing((int) slot);
    }

    @Override
    public void setInventorySlotContents(int globalIndex, ItemStack stack) {
        long slot = resolveSlot(globalIndex);
        if (slot >= 0) inventories[(int) (slot >>> 32)].setInventorySlotContents((int) slot, stack);
    }

    @Override
    public String getInventoryName() {
        StringBuilder name = new StringBuilder("aggregate{");
        for (int i = 0; i < inventories.length; i++) {
            if (i > 0) name.append(',');
            name.append(inventories[i].getInventoryName());
        }
        return name.append('}').toString();
    }

    @Override
    public boolean hasCustomInventoryName() {
        for (IInventory inventory : inventories) if (inventory.hasCustomInventoryName()) return true;
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        if (inventories.length == 0) throw new NoSuchElementException();
        int limit = Integer.MAX_VALUE;
        for (IInventory inventory : inventories) limit = Math.min(limit, inventory.getInventoryStackLimit());
        return limit;
    }

    @Override
    public void markDirty() {
        for (IInventory inventory : inventories) inventory.markDirty();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        for (IInventory inventory : inventories) if (!inventory.isUseableByPlayer(player)) return false;
        return true;
    }

    @Override
    public void openInventory() {
        for (IInventory inventory : inventories) inventory.openInventory();
    }

    @Override
    public void closeInventory() {
        for (IInventory inventory : inventories) inventory.closeInventory();
    }

    @Override
    public boolean isItemValidForSlot(int globalIndex, ItemStack stack) {
        long slot = resolveSlot(globalIndex);
        return slot >= 0 && inventories[(int) (slot >>> 32)].isItemValidForSlot((int) slot, stack);
    }
}

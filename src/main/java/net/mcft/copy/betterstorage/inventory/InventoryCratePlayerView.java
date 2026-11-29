package net.mcft.copy.betterstorage.inventory;

import java.util.Iterator;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.concurrent.ThreadLocalRandom;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import net.mcft.copy.betterstorage.api.crate.ICrateWatcher;
import net.mcft.copy.betterstorage.misc.Constants;
import net.mcft.copy.betterstorage.misc.ItemIdentifier;
import net.mcft.copy.betterstorage.tile.crate.CratePileData;
import net.mcft.copy.betterstorage.tile.crate.TileEntityCrate;
import net.mcft.copy.betterstorage.utils.StackUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** An inventory interface built for players accessing crate piles. */
public class InventoryCratePlayerView extends InventoryBetterStorage implements ICrateWatcher {
	
	private static final int inventoryMaxSize = 9 * 6;
	
	public final CratePileData data;
	public final TileEntityCrate crate;
	
	private ItemStack[] tempContents;
	private final Object2IntOpenHashMap<ItemIdentifier> countData = new Object2IntOpenHashMap<>();
	 
	private boolean ignoreModifiedItems = false;
	
	public InventoryCratePlayerView(TileEntityCrate crate) {
		super(Constants.containerCrate);
		this.data = crate.getPileData();
		this.crate = crate;
		
		int size = Math.min(data.getCapacity(), inventoryMaxSize);
		tempContents = new ItemStack[size];
		
		// Fill temp contents with some random items from the crate pile.
		int[] slotAccess = new int[size];
		for (int i = 0; i < size; i++) slotAccess[i] = i;
		if (data.getOccupiedSlots() < size) IntArrays.shuffle(slotAccess, ThreadLocalRandom.current());
		
		Iterator<ItemStack> iter = data.getContents().getRandomStacks().iterator();
		for (int slot = 0; ((slot < size) && iter.hasNext()); slot++) {
			ItemStack stack = iter.next();
			countData.addTo(new ItemIdentifier(stack), stack.stackSize);
			tempContents[slotAccess[slot]] = stack;
		}
	}
	
	// IInventory implementation
	
	@Override
	public int getSizeInventory() { return tempContents.length; }
	
	@Override
	public ItemStack getStackInSlot(int slot) {
		if ((slot < 0) || (slot >= getSizeInventory())) return null;
		return tempContents[slot];
	}
	
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if ((slot < 0) || (slot >= getSizeInventory())) return;
		ItemStack oldStack = getStackInSlot(slot);
		ignoreModifiedItems = true;
		if (oldStack != null) {
			ItemIdentifier item = new ItemIdentifier(oldStack);
			countData.addTo(item, -oldStack.stackSize);
			data.removeItems(item, oldStack.stackSize);
		}
		if (stack != null) {
			int amount = Math.min(stack.stackSize,
					Math.min(data.getSpaceForItem(stack),
					         stack.getMaxStackSize()));
			if (amount <= 0) {
				ignoreModifiedItems = false;
				tempContents[slot] = null;
				onSlotEmptied(slot);
				return;
			}
			stack = StackUtils.copyStack(stack, amount);
			countData.addTo(new ItemIdentifier(stack), amount);
			data.addItems(stack);
		}
		ignoreModifiedItems = false;
		tempContents[slot] = stack;
		if (stack == null)
			onSlotEmptied(slot);
	}
	
	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		if (amount <= 0) return null;
		ItemStack stack = getStackInSlot(slot);
		if (stack == null) return null;
		amount = Math.min(amount, stack.stackSize);
		
		ItemIdentifier item = new ItemIdentifier(stack);
		countData.addTo(item, -amount);
		
		stack.stackSize -= amount;
		if (stack.stackSize <= 0)
			tempContents[slot] = null;
		
		ignoreModifiedItems = true;
		ItemStack result = data.removeItems(item, amount);
		ignoreModifiedItems = false;
		
		if (tempContents[slot] == null)
			onSlotEmptied(slot);
		
		return result;
	}
	
	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		int x = crate.xCoord;
		int y = crate.yCoord;
		int z = crate.zCoord;
		return ((player.worldObj.getTileEntity(x, y, z) == crate) &&
				(player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) < 64.0) &&
				(getSizeInventory() <= data.getCapacity()));
	}
	
	@Override
	public void markDirty() { }
	
	@Override
	public void openInventory() { data.addWatcher(this); }
	@Override
	public void closeInventory() { data.removeWatcher(this); }
	
	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		return decrStackSize(slot, Integer.MAX_VALUE);
	}

	// ICrateWatcher implementation
	
	@Override
	public void onCrateItemsModified(ItemStack changed) {
		if (ignoreModifiedItems) return;
		
		ItemIdentifier item = new ItemIdentifier(changed);
		int amount = changed.stackSize;
		
		IntArrayFIFOQueue emptySlots = amount > 0 ? new IntArrayFIFOQueue(tempContents.length) : null;
		
		for (int slot = 0; slot < tempContents.length; slot++) {
			ItemStack stack = tempContents[slot];
			if (stack == null) {
				if (emptySlots != null) emptySlots.enqueue(slot);
				continue;
			}
			if (!item.matches(stack)) continue;
			amount -= modifyItemsInSlot(slot, stack, amount);
			if (amount == 0) {
				countData.addTo(item, changed.stackSize);
				return;
			}
		}
		
		while ((amount > 0) && !emptySlots.isEmpty())
			amount -= setItemsInSlot(emptySlots.dequeueInt(), item, amount);
		// One map update per notification, not one lookup per modified slot.
		int applied = changed.stackSize - amount;
		if (applied != 0) countData.addTo(item, applied);
	}
	
	// Misc functions
	
	/** Returns if at least 1 item from the stack could be
	 *  stored in the player view, but doesn't change anything. */
	public boolean canFitSome(ItemStack item) {
		for (ItemStack stack : tempContents) {
			if ((stack == null) || (StackUtils.matches(stack, item) &&
			                        (stack.stackSize < stack.getMaxStackSize())))
				return true;
		}
		return false;
	}
	
	private void onSlotEmptied(int slot) {
		int emptySlots = 0;
		for (int s = 0; s < tempContents.length; s++)
			if (tempContents[s] == null) emptySlots++;
		
		if (emptySlots <= data.getFreeSlots()) return;
		
		for (ItemStack stack : data.getContents().getItems()) {
			ItemIdentifier item = new ItemIdentifier(stack);
			int count = (stack.stackSize - countData.getInt(item));
			if (count <= 0) continue;
			countData.addTo(item, setItemsInSlot(slot, item, count));
			break;
		}
	}
	
	private int modifyItemsInSlot(int slot, ItemStack stack, int amount) {
		int count = Math.max(-stack.stackSize, Math.min(amount, stack.getMaxStackSize() - stack.stackSize));
		if ((stack.stackSize += count) <= 0)
			tempContents[slot] = null;
		return count;
	}
	
	private int setItemsInSlot(int slot, ItemIdentifier item, int maxAmount) {
		int size = Math.min(maxAmount, item.createStack(1).getMaxStackSize());
		tempContents[slot] = item.createStack(size);
		return size;
	}
	
}

package net.mcft.copy.betterstorage.inventory;

import net.mcft.copy.betterstorage.utils.StackUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class InventoryItem extends InventoryStacks {
	
	private final String title;
	
	protected final EntityPlayer player;
	protected final int slot;
	
	protected final ItemStack stack;
	
	public InventoryItem(EntityPlayer player, int size, String title, boolean localized) {
		super(StackUtils.getStackContents(player.getCurrentEquippedItem(), size));
		this.title = title;
		this.player = player;
		this.slot = player.inventory.currentItem;
		this.stack = player.getCurrentEquippedItem();
	}
	
	@Override
	public String getInventoryName() { return title; }
	
	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return player == this.player && !player.isDead && stack.stackSize > 0
				&& player.inventory.currentItem == slot && player.inventory.getStackInSlot(slot) == stack;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack contents) {
		super.setInventorySlotContents(slot, contents);
		markDirty();
	}

	@Override
	public void markDirty() {
		updateStack();
	}
	
	@Override
	public void closeInventory() {
		updateStack();
	}
	
	protected void updateStack() {
		// A closed or invalid GUI must never recreate a removed carrier from a snapshot.
		if (player.inventory.getStackInSlot(slot) != stack || stack.stackSize <= 0) return;
		StackUtils.setStackContents(stack, allContents[0]);
		player.inventory.markDirty();
	}
	
}

package net.mcft.copy.betterstorage.container;

import net.mcft.copy.betterstorage.item.ItemBackpack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class SlotArmorBackpack extends Slot {
	
	private static final int armorType = 1;
	
	public SlotArmorBackpack(IInventory inventory, int slot, int x, int y) {
		super(inventory, slot, x, y);
	}
	
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getBackgroundIconIndex() {
		return ItemArmor.func_94602_b(armorType);
	}
	
	@Override
	public int getSlotStackLimit() { return 1; }
	
	@Override
	public boolean isItemValid(ItemStack stack) {
		if (stack == null) return false;
		EntityPlayer player = ((InventoryPlayer)inventory).player;
		Item item = stack.getItem();
		if ((item instanceof ItemBackpack) &&
		    !ItemBackpack.canEquipBackpack(player)) return false;
		return item.isValidArmor(stack, armorType, player);
	}
	
	@Override
	public boolean canTakeStack(EntityPlayer player) { 
		ItemStack backpack = getStack();
		// BetterStorage normally keeps an equipped backpack in the chest slot so
		// it can only be removed by placing it back into the world.  Creative
		// inventory actions are authoritative and must still be able to extract
		// the stack; otherwise a shift-click equip leaves the backpack trapped in
		// the chest slot forever.
		return player != null && player.capabilities.isCreativeMode
				|| backpack == null
				|| !(backpack.getItem() instanceof ItemBackpack);
	}
	
}

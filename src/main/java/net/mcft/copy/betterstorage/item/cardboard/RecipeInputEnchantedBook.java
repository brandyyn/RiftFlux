package net.mcft.copy.betterstorage.item.cardboard;

import java.util.List;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import net.mcft.copy.betterstorage.api.crafting.ContainerInfo;
import net.mcft.copy.betterstorage.api.crafting.IRecipeInput;
import net.mcft.copy.betterstorage.content.BetterStorageItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class RecipeInputEnchantedBook implements IRecipeInput {
	
	private static IntOpenHashSet validEnchantments = null;
	
	public static final RecipeInputEnchantedBook instance = new RecipeInputEnchantedBook();
	
	private RecipeInputEnchantedBook() {  }
	
	@Override
	public int getAmount() { return 1; }
	
	@Override
	public boolean matches(ItemStack stack) {
		if (!(stack.getItem() instanceof ItemEnchantedBook)) return false;
		if (validEnchantments == null) {
			validEnchantments = new IntOpenHashSet();
			ItemStack[] items = {
				new ItemStack(BetterStorageItems.cardboardHelmet),
				new ItemStack(BetterStorageItems.cardboardChestplate),
				new ItemStack(BetterStorageItems.cardboardLeggings),
				new ItemStack(BetterStorageItems.cardboardBoots),
				new ItemStack(BetterStorageItems.cardboardSword),
				new ItemStack(BetterStorageItems.cardboardPickaxe),
				new ItemStack(BetterStorageItems.cardboardShovel),
				new ItemStack(BetterStorageItems.cardboardAxe),
				new ItemStack(BetterStorageItems.cardboardHoe)
			};
			for (Enchantment ench : Enchantment.enchantmentsList) {
				if ((ench == null) || !ench.isAllowedOnBooks()) continue;
				for (ItemStack item : items)
					if (item.getItem() != null && ench.canApply(item)) {
						validEnchantments.add(ench.effectId);
						break;
					}
			}
		}
		// Match EnchantmentHelper's exact tag selection, including custom book subclasses.
		// Only ID membership matters here; duplicate IDs and zero levels still match.
		NBTTagList enchants = stack.getItem() == Items.enchanted_book
				? Items.enchanted_book.func_92110_g(stack) : stack.getEnchantmentTagList();
		if (enchants != null) {
			for (int i = 0; i < enchants.tagCount(); i++)
				if (validEnchantments.contains((int) enchants.getCompoundTagAt(i).getShort("id"))) return true;
		}
		return false;
	}
	
	@Override
	public void craft(ItemStack input, ContainerInfo containerInfo) {  }
	
	@Override
	@SideOnly(Side.CLIENT)
	public List<ItemStack> getPossibleMatches() { return null; }
	
}

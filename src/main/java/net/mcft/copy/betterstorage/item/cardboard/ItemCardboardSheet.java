package net.mcft.copy.betterstorage.item.cardboard;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;

import net.mcft.copy.betterstorage.item.ItemBetterStorage;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

public class ItemCardboardSheet extends ItemBetterStorage {

	public static final ToolMaterial toolMaterial =
			EnumHelper.addToolMaterial("cardboard", 0, 64, 2.0F, -0.5F, 0);
	public static final ArmorMaterial armorMaterial =
			EnumHelper.addArmorMaterial("cardboard", 5, new int[]{ 1, 2, 2, 1 }, 0);
	
	public ItemCardboardSheet() {
		setMaxStackSize(8);
	}
	
	public static boolean isEffective(ItemStack stack) {
		return (stack.getItemDamage() < stack.getMaxDamage());
	}
	
	public static boolean canHarvestBlock(ItemStack stack, boolean canHarvestDefault) {
		return (isEffective(stack) ? canHarvestDefault : false);
	}
	
	public static boolean damageItem(ItemStack stack, int damage, EntityLivingBase entity) {
		
		if (!isEffective(stack)) return true;
		
		double changeForNoDamage = damageAvoidanceChance(stack);
		
		if (entity.worldObj.rand.nextDouble() >= changeForNoDamage)
			stack.damageItem(1, entity);
		
		if (!isEffective(stack)) {
			entity.renderBrokenItemStack(stack);
			stack.setItemDamage(stack.getMaxDamage());
			stack.stackSize = 1;
		}
		
		return true;
		
	}

	static double damageAvoidanceChance(ItemStack stack) {
		// Use the same tag selection as EnchantmentHelper, including non-vanilla books.
		NBTTagList tags = stack.getItem() == Items.enchanted_book
				? Items.enchanted_book.func_92110_g(stack) : stack.getEnchantmentTagList();
		int numEnchants = 0;
		int numLevelTotal = 0;
		if (tags != null && tags.tagCount() > 0) {
			Int2IntOpenHashMap levels = new Int2IntOpenHashMap(tags.tagCount());
			for (int i = 0; i < tags.tagCount(); i++) {
				int id = tags.getCompoundTagAt(i).getShort("id");
				int level = tags.getCompoundTagAt(i).getShort("lvl");
				// Vanilla's map keeps the last level for a duplicate ID.
				numLevelTotal += level - levels.put(id, level);
			}
			numEnchants = levels.size();
		}
		// Preserve the original integer division and probability, not a new balance rule.
		double chance = -1 / Math.pow(numLevelTotal / 10 + 1, 2) + 1;
		return numEnchants / 10 + chance * (1 - numEnchants / 10);
	}
	
	public static boolean onBlockDestroyed(World world, Block block, int x, int y, int z,
	                                       ItemStack stack, EntityLivingBase entity) {
		return ((block.getBlockHardness(world, x, y, z) > 0)
				? ItemCardboardSheet.damageItem(stack, 1, entity) : true);
	}
	
}

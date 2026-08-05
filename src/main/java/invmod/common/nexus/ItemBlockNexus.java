package invmod.common.nexus;

import invmod.common.mod_Invasion;
import net.minecraft.block.Block;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlockNexus extends ItemBlock {
	public ItemBlockNexus(Block block) {
		super(block);
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return mod_Invasion.rarityGold;
	}
}

package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.nmccoy.legendgear.legacy.LegendGear;

public class ShrubItemBlock extends ItemBlock {
    public ShrubItemBlock(Block block) {
        super(block);
        this.setHasSubtypes(true);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return stack.getItemDamage() == 0 ? "itemMysticShrub" : "itemMysticShrubCharged";
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public int getMetadata(int damageValue) {
        return damageValue;
    }
}

package com.voidsrift.riftflux.vortex.hexxitgear.block;

import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFlower;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Random;

public final class BlockVoidLotus extends BlockFlower {
    public BlockVoidLotus() {
        super(0);
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(0.0F);
        setStepSound(soundTypeGrass);
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        return HexxitGearItems.voidEssence;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item));
    }
}

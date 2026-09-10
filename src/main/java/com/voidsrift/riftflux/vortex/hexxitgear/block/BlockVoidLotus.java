package com.voidsrift.riftflux.vortex.hexxitgear.block;

import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFlower;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import java.util.List;
import java.util.Random;

public final class BlockVoidLotus extends BlockFlower {
    @SideOnly(Side.CLIENT)
    private IIcon voidLotusIcon;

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
    public void registerBlockIcons(IIconRegister iconRegister) {
        voidLotusIcon = iconRegister.registerIcon(getTextureName());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        return voidLotusIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item));
    }
}

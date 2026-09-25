package com.voidsrift.riftflux.rose;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFlower;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import java.util.List;

/** Vanilla poppy behavior with the Rift Rose texture. */
public class BlockRiftRose extends BlockFlower {
    private static final String TEXTURE = "riftflux:flower_rose";

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockRiftRose() {
        super(1);
        setBlockName("riftflux.rift_rose");
        setStepSound(soundTypeGrass);
        setHardness(0.0F);
        setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon(TEXTURE);
        blockIcon = icon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
    }
}

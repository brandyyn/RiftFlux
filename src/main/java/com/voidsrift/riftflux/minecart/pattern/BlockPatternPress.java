package com.voidsrift.riftflux.minecart.pattern;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** The Pattern Press: right-click to cut Pattern Stickers from paper. A plain block, like a crafting table. */
public class BlockPatternPress extends Block {
    @SideOnly(Side.CLIENT)
    private IIcon top;

    public BlockPatternPress() {
        super(Material.iron);
        setHardness(3.5F);
        setStepSound(soundTypeMetal);
        setBlockName("riftflux.pattern_press");
        setCreativeTab(CreativeTabs.tabTransport);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(riftflux.instance, PatternContent.PRESS_GUI_ID, world, x, y, z);
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        top = register.registerIcon("riftflux:minecart/pattern_press_top");
        blockIcon = register.registerIcon("riftflux:minecart/pattern_press_open");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side <= 1 ? top : blockIcon;
    }
}

package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class BlockSkybeam extends BlockContainer {
    public BlockSkybeam(int par1) {
        super(Material.rock);
        this.setHardness(50.0F);
        this.setResistance(2000.0F);
        this.setStepSound(soundTypeStone);
        this.setCreativeTab(LegendGear.creativeTab);
        this.setBlockName("blockSkybeam");
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("legendgear:skybeam");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntitySkybeam();
    }
}

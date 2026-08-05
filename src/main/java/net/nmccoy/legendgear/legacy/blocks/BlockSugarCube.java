package net.nmccoy.legendgear.legacy.blocks;

import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class BlockSugarCube extends Block {
    public BlockSugarCube(int par1, Material par2Material) {
        super(par2Material);
        this.setStepSound(soundTypeGravel);
        this.setCreativeTab(LegendGear.creativeTab);
        this.setBlockName("sugarCube");
        this.setLightOpacity(5);
        this.setHardness(0.25f);
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("legendgear:sugar_cube");
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> items = new ArrayList<ItemStack>();
        items.add(new ItemStack(Items.sugar, 9));
        return items;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        this.checkForDissolve(world, x, y, z);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        this.checkForDissolve(world, x, y, z);
    }

    private void checkForDissolve(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this) {
            return;
        }

        boolean dissolve = world.getBlock(x, y, z - 1).getMaterial() == Material.water
                || world.getBlock(x, y, z + 1).getMaterial() == Material.water
                || world.getBlock(x - 1, y, z).getMaterial() == Material.water
                || world.getBlock(x + 1, y, z).getMaterial() == Material.water
                || world.getBlock(x, y + 1, z).getMaterial() == Material.water;

        if (dissolve) {
            world.setBlockToAir(x, y, z);
            if (!world.isRemote) {
                this.dropBlockAsItem(world, x, y, z, new ItemStack(Items.sugar, 9));
            }
        }
    }

    @Override
    public void fillWithRain(World world, int x, int y, int z) {
        if (!world.isRemote) {
            world.setBlockToAir(x, y, z);
            this.dropBlockAsItem(world, x, y, z, new ItemStack(Items.sugar, 9));
        }
    }
}

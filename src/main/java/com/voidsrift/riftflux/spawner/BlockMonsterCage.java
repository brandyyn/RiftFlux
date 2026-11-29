package com.voidsrift.riftflux.spawner;

import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** The decorative spawner cage only needs a tile entity while it contains a pet. */
public class BlockMonsterCage extends Block {
    public static final int OCCUPIED = 1;

    public BlockMonsterCage() {
        super(Material.rock);
        setBlockName("riftflux.monster_cage");
        setBlockTextureName("mob_spawner");
        setHardness(5.0F);
        setStepSound(soundTypeMetal);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return world.getBlock(x, y, z) != this && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return metadata == OCCUPIED;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return hasTileEntity(metadata) ? new TileKimchiCage() : null;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int side, float hitX, float hitY, float hitZ) {
        if (world.getBlockMetadata(x, y, z) != OCCUPIED) {
            return false;
        }
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileKimchiCage) {
                ((TileKimchiCage) tile).release(player, side);
            }
        }
        return true;
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int metadata) {
        return metadata != OCCUPIED && super.canSilkHarvest(world, player, x, y, z, metadata);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        // The tile itself drops the occupied item when removed, even in creative or by an explosion.
        return metadata == OCCUPIED ? new ArrayList<ItemStack>() : super.getDrops(world, x, y, z, metadata, fortune);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
        if (metadata == OCCUPIED && !world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileKimchiCage) {
                NBTTagCompound pet = ((TileKimchiCage) tile).take();
                if (pet != null) {
                    dropBlockAsItem(world, x, y, z, ItemMonsterCage.occupiedStack(this, pet));
                }
            }
        }
        super.breakBlock(world, x, y, z, block, metadata);
    }
}

package net.nmccoy.legendgear.legacy.blocks;

import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class BlockSwordPedestalTechnical extends Block {
    public BlockSwordPedestalTechnical(int par1) {
        super(Material.rock);
        this.setLightOpacity(0);
        this.setHardness(4.0f);
        this.setBlockName("blockSwordPedestalTechnical");
    }

    @Override
    public void registerBlockIcons(IIconRegister iconRegister) {
        this.blockIcon = iconRegister.registerIcon("legendgear:blank");
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        if (world != null) {
            TileEntityPedestal pedestal = world.getTileEntity(x, y - 1, z) instanceof TileEntityPedestal
                    ? (TileEntityPedestal) world.getTileEntity(x, y - 1, z)
                    : null;
            if (pedestal != null && pedestal.contents != null) {
                ItemStack displayStack = pedestal.contents.copy();
                displayStack.stackSize = 1;
                return displayStack;
            }
        }
        return new ItemStack(LegendGear.blockPedestal);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        if ((world.getBlockMetadata(x, y, z) & 2) != 0) {
            this.setBlockBounds(0.25f, -0.5625F, 0.5f - 0.03125f, 0.75F, 0.5f, 0.5f + 0.03125f);
        } else {
            this.setBlockBounds(0.5f - 0.03125f, -0.5625F, 0.25f, 0.5f + 0.03125f, 0.5f, 0.75f);
        }
    }

    @Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z) {
        return 0;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        if (world.getBlock(x, y - 1, z) == LegendGear.blockPedestal) {
            return BlockSwordPedestal.getPedestalComparatorSignal(world, x, y - 1, z);
        }
        return 0;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.getBlock(x, y - 1, z) != LegendGear.blockPedestal
                || (world.getBlockMetadata(x, y - 1, z) & 8) != 8) {
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return world.getBlock(x, y - 1, z) == LegendGear.blockPedestal;
        }
        return LegendGear.blockPedestal != null
                && LegendGear.blockPedestal.onBlockActivated(world, x, y - 1, z, player, side, hitX, hitY, hitZ);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getBlock(x, y - 1, z) == LegendGear.blockPedestal
                && (world.getBlockMetadata(x, y - 1, z) & 8) == 8) {
            if (LegendGear.blockPedestal instanceof BlockSwordPedestal) {
                ((BlockSwordPedestal) LegendGear.blockPedestal).ejectSword(world, x, y - 1, z, true);
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        return new ArrayList<ItemStack>();
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return false;
    }
}

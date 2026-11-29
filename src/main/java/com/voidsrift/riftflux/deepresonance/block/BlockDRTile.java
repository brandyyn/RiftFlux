package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.tile.TileDR;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Tile block base. Drops are built while the tile still exists (removal is deferred until after harvest), so blocks
 * that keep contents in the item need no ordering tricks. Inventories spill on break.
 */
public abstract class BlockDRTile extends BlockContainer {
    protected BlockDRTile(Material material) {
        super(material);
        setHardness(2.0F);
        setResistance(4.5F);
        setStepSound(soundTypeMetal);
        setCreativeTab(DeepResonanceContent.tab);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileDR) {
            ((TileDR) te).onNeighborChanged();
        }
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (!world.isRemote) {
            onNeighborBlockChange(world, x, y, z, this);
        }
    }

    /** Adds the drops for this block; the tile is still present. */
    protected void addDrops(World world, int x, int y, int z, int meta, TileEntity te, ArrayList<ItemStack> drops) {
        drops.add(new ItemStack(this, 1, damageDropped(meta)));
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        addDrops(world, x, y, z, meta, world.getTileEntity(x, y, z), drops);
        return drops;
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        // Keep the tile until harvestBlock has collected the drops.
        return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        super.harvestBlock(world, player, x, y, z, meta);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof IInventory && !world.isRemote) {
            IInventory inv = (IInventory) te;
            for (int i = 0; i < inv.getSizeInventory(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack != null) {
                    dropBlockAsItem(world, x, y, z, stack);
                    inv.setInventorySlotContents(i, null);
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}

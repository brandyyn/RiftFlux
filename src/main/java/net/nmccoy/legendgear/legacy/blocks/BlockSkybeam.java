package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;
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
    public boolean canProvidePower() {
        return true;
    }

    /** Outputs the beam strength (0-15) to its sides and top; never downward, where it reads its switch signal. */
    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        if (side == 1) {
            return 0;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntitySkybeam ? ((TileEntitySkybeam) tile).getStrength() : 0;
    }

    /** Starts the update chain; the pending update is saved with the chunk, so it survives unloads. */
    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        this.refreshOutput(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        this.refreshOutput(world, x, y, z);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        this.refreshOutput(world, x, y, z);
    }

    /**
     * Announces a changed output to neighbours and schedules the next update for when the output will next change.
     * Sky access has no event, so a beam that is switched off rechecks it every {@link #OFF_RECHECK_TICKS}.
     */
    private void refreshOutput(World world, int x, int y, int z) {
        if (world.isRemote) {
            return;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntitySkybeam)) {
            return;
        }
        TileEntitySkybeam beam = (TileEntitySkybeam) tile;
        int strength = beam.getStrength();
        if (strength != beam.announcedStrength) {
            beam.announcedStrength = strength;
            world.notifyBlocksOfNeighborChange(x, y, z, this);
        }
        int delay = beam.ticksUntilStrengthChange();
        world.scheduleBlockUpdate(x, y, z, this, delay > 0 ? delay : OFF_RECHECK_TICKS);
    }

    private static final int OFF_RECHECK_TICKS = 600;

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntitySkybeam();
    }
}

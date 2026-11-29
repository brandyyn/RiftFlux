package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.tile.TileTank;
import java.util.ArrayList;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * Tank. Right-click with a bucket or other fluid container to fill or empty it, otherwise cycles the clicked side
 * between none, accept and provide. Metadata is the fill level (0..15) for rendering and comparators.
 */
public class BlockTank extends BlockDRTile {
    /** [mode][0 side, 1 top, 2 bottom]. */
    public final IIcon[][] icons = new IIcon[3][3];

    public BlockTank() {
        super(Material.glass);
        setStepSound(soundTypeGlass);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileTank();
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        String[] faces = {"tankSide", "tankTop", "tankBottom"};
        String[] modes = {"", "Accept", "Provide"};
        for (int mode = 0; mode < 3; mode++) {
            for (int face = 0; face < 3; face++) {
                icons[mode][face] = reg.registerIcon(DeepResonanceContent.tex(faces[face] + modes[mode]));
            }
        }
    }

    private static int face(int side) {
        return side == 1 ? 1 : side == 0 ? 2 : 0;
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icons[0][face(side)];
    }

    @Override
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        TileEntity te = world.getTileEntity(x, y, z);
        int mode = te instanceof TileTank ? ((TileTank) te).getSideMode(side) : 0;
        return icons[mode][face(side)];
    }

    @Override
    public int getRenderType() {
        return DeepResonanceContent.renderId;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public boolean canRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return world.getBlock(x, y, z) != this && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) == 0) {
            return 0;
        }
        TileEntity te = world.getTileEntity(x, y, z);
        Fluid fluid = te instanceof TileTank ? ((TileTank) te).getRenderFluid() : null;
        return fluid == null ? 0 : fluid.getLuminosity();
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileTank tank = TileTank.at(world, x, y, z);
        return tank == null ? 0 : tank.comparatorLevel();
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    protected void addDrops(World world, int x, int y, int z, int meta, TileEntity te, ArrayList<ItemStack> drops) {
        ItemStack stack = new ItemStack(this);
        if (te instanceof TileTank && ((TileTank) te).getFluid() != null) {
            NBTTagCompound tag = new NBTTagCompound();
            ((TileTank) te).writeContents(tag);
            stack.setTagCompound(tag);
        }
        drops.add(stack);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        TileTank tank = TileTank.at(world, x, y, z);
        if (tank != null && !world.isRemote && stack.getTagCompound() != null) {
            tank.readContents(stack.getTagCompound());
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        TileTank tank = TileTank.at(world, x, y, z);
        if (tank == null) {
            return false;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && FluidContainerRegistry.isContainer(held)) {
            if (!world.isRemote) {
                if (FluidContainerRegistry.isFilledContainer(held)) {
                    fillFromContainer(player, tank, held);
                } else {
                    drainIntoContainer(player, tank, held);
                }
            }
            return true;
        }
        if (!world.isRemote) {
            tank.cycleSide(side);
        }
        return true;
    }

    private static void fillFromContainer(EntityPlayer player, TileTank tank, ItemStack held) {
        FluidStack fluid = FluidContainerRegistry.getFluidForFilledItem(held);
        if (fluid != null && tank.fillInternal(fluid, false) == fluid.amount) {
            tank.fillInternal(fluid, true);
            if (!player.capabilities.isCreativeMode) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, FluidContainerRegistry.drainFluidContainer(held));
            }
        }
    }

    private static void drainIntoContainer(EntityPlayer player, TileTank tank, ItemStack held) {
        FluidStack stored = tank.getFluid();
        if (stored == null) {
            return;
        }
        int capacity = FluidContainerRegistry.getContainerCapacity(stored, held);
        if (capacity <= 0 || tank.getAmount() < capacity) {
            return;
        }
        FluidStack drained = tank.drainInternal(capacity, false);
        ItemStack filled = FluidContainerRegistry.fillFluidContainer(drained, held);
        if (filled == null) {
            return;
        }
        tank.drainInternal(capacity, true);
        player.inventory.decrStackSize(player.inventory.currentItem, 1);
        if (!player.inventory.addItemStackToInventory(filled)) {
            player.dropPlayerItemWithRandomChoice(filled, false);
        }
        player.inventoryContainer.detectAndSendChanges();
    }
}

package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.generator.TileEnergyCollector;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Places the stored crystal in front of itself, hands it to the nearest energy collector, and ejects it once empty.
 * Checks once per second, staggered per block (crystal power drains without events).
 */
public class TilePedestal extends TileDRInventory {
    private int collectorX;
    private int collectorY = -1;
    private int collectorZ;

    public TilePedestal() {
        super(1, 0, 0);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || (worldObj.getTotalWorldTime() + (xCoord ^ zCoord)) % 20 != 0) {
            return;
        }
        ForgeDirection dir = DeepResonanceContent.facingFull(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
        int x = xCoord + dir.offsetX, y = yCoord + dir.offsetY, z = zCoord + dir.offsetZ;
        Block block = worldObj.getBlock(x, y, z);
        if (block.isAir(worldObj, x, y, z)) {
            placeCrystal(x, y, z, dir.ordinal());
        } else if (block == DeepResonanceContent.crystal) {
            TileCrystal crystal = TileCrystal.at(worldObj, x, y, z);
            if (crystal != null && crystal.isEmpty()) {
                ItemStack spent = DeepResonanceContent.crystalStack(crystal);
                worldObj.setBlockToAir(x, y, z);
                worldObj.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, block.stepSound.getBreakSound(), 1.0F, 1.0F);
                DeepResonanceContent.eject(this, spent);
            }
        }
    }

    private void placeCrystal(int x, int y, int z, int facing) {
        ItemStack stack = slots[0];
        if (stack == null) {
            return;
        }
        Block crystalBlock = DeepResonanceContent.crystal;
        worldObj.setBlock(x, y, z, crystalBlock, 0, 3);
        TileCrystal crystal = TileCrystal.at(worldObj, x, y, z);
        if (crystal != null && stack.getTagCompound() != null) {
            crystal.readStats(stack.getTagCompound());
            crystal.syncNow();
            crystal.markDirty();
        }
        if (crystal != null) {
            // Grows away from the pedestal.
            crystal.setFacing(facing);
            crystal.setColor(stack.getItemDamage());
        }
        decrStackSize(0, 1);
        worldObj.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, crystalBlock.stepSound.func_150496_b(), 1.0F, 1.0F);
        TileEnergyCollector collector = findCollector(x, y, z);
        if (collector != null) {
            collector.addCrystal(x, y, z);
        }
    }

    private TileEnergyCollector findCollector(int cx, int cy, int cz) {
        if (collectorY >= 0) {
            TileEntity te = worldObj.getTileEntity(collectorX, collectorY, collectorZ);
            if (te instanceof TileEnergyCollector) {
                return (TileEnergyCollector) te;
            }
            collectorY = -1;
        }
        int h = DeepResonanceConfig.collectorHorizontalRange;
        int v = DeepResonanceConfig.collectorVerticalRange;
        int best = Integer.MAX_VALUE;
        for (int y = Math.max(0, cy - v); y <= Math.min(worldObj.getHeight() - 1, cy + v); y++) {
            for (int x = cx - h; x <= cx + h; x++) {
                for (int z = cz - h; z <= cz + h; z++) {
                    if (worldObj.getBlock(x, y, z) == DeepResonanceContent.collector) {
                        int d = (x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz);
                        if (d < best) {
                            best = d;
                            collectorX = x;
                            collectorY = y;
                            collectorZ = z;
                        }
                    }
                }
            }
        }
        if (collectorY < 0) {
            return null;
        }
        TileEntity te = worldObj.getTileEntity(collectorX, collectorY, collectorZ);
        return te instanceof TileEnergyCollector ? (TileEnergyCollector) te : null;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(DeepResonanceContent.crystal);
    }
}

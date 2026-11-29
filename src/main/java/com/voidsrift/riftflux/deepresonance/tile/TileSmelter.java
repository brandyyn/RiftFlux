package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * Smelts resonating ore into liquid crystal: lava tank below, liquid crystal tank above. Lava between 40% and 60% full
 * gives the best quality; above 75% the batch is wasted.
 */
public class TileSmelter extends TileDRInventory {
    private final TankRef lavaTank = new TankRef(this, 0, -1, 0);
    private final TankRef rclTank = new TankRef(this, 0, 1, 0);
    private int progress;
    private int totalProgress;
    private float finalQuality = 1.0F;
    private float finalPurity = 0.1F;

    public TileSmelter() {
        super(1, DeepResonanceConfig.smelterRfMaximum, DeepResonanceConfig.smelterRfPerTick);
    }

    @Override
    public void onNeighborChanged() {
        lavaTank.invalidate();
        rclTank.invalidate();
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) {
            return;
        }
        if (progress > 0) {
            if (useEnergy(DeepResonanceConfig.smelterRfPerOre)) {
                progress--;
                markChunkDirty();
                if (progress == 0) {
                    finish();
                }
            }
            return;
        }
        // Idle: tank contents change without events, so check every 10 ticks, staggered per block.
        if ((worldObj.getTotalWorldTime() + (xCoord ^ zCoord)) % 10 != 0) {
            return;
        }
        boolean canStart = energy >= DeepResonanceConfig.smelterRfPerOre && hasOre() && tanksReady();
        if (canStart) {
            start();
        }
        DeepResonanceContent.setActiveMeta(worldObj, xCoord, yCoord, zCoord, canStart);
    }

    private boolean hasOre() {
        return slots[0] != null && slots[0].getItem() == Item.getItemFromBlock(DeepResonanceContent.ore);
    }

    private boolean tanksReady() {
        TileTank lava = lavaTank.get();
        TileTank rcl = rclTank.liquidCrystal();
        return lava != null && rcl != null && lava.getFluid() != null && lava.getFluid().getFluid() == FluidRegistry.LAVA
                && lava.getAmount() > lava.getCapacity() * 0.25F && rcl.getFreeSpace() >= DeepResonanceConfig.smelterRclPerOre;
    }

    private void start() {
        decrStackSize(0, 1);
        TileTank lava = lavaTank.get();
        float percentage = lava.getAmount() / (float) lava.getCapacity();
        if (percentage < 0.40F) {
            finalQuality = 1.0F - (0.40F - percentage);
            finalPurity = 0.1F;
        } else if (percentage > 0.75F) {
            finalQuality = -1.0F;
            finalPurity = 0.0F;
        } else if (percentage > 0.60F) {
            finalQuality = 1.0F - (percentage - 0.60F) * 6.666F;
            finalPurity = 0.1F - (percentage - 0.60F) * 0.3F;
        } else {
            finalQuality = 1.0F;
            finalPurity = 0.1F;
        }
        lava.drainInternal(DeepResonanceConfig.smelterLavaCost, true);
        progress = Math.max(1, DeepResonanceConfig.smelterProcessTime + (int) ((percentage - 0.5F) * DeepResonanceConfig.smelterProcessTime));
        totalProgress = progress;
        markDirty();
    }

    private void finish() {
        TileTank rcl = rclTank.liquidCrystal();
        if (finalQuality > 0.0F && rcl != null) {
            FluidStack stack = LiquidCrystal.make(DeepResonanceConfig.smelterRclPerOre, finalQuality, finalPurity, 0.1F, 0.1F);
            rcl.fillInternal(stack, true);
        }
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(DeepResonanceContent.ore);
    }

    @Override
    public int getGuiValueCount() {
        return 1;
    }

    @Override
    public int getGuiValue(int index) {
        return totalProgress == 0 || progress == 0 ? 0 : (totalProgress - progress) * 100 / totalProgress;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        super.writeState(tag);
        tag.setInteger("progress", progress);
        tag.setInteger("totalProgress", totalProgress);
        tag.setFloat("finalQuality", finalQuality);
        tag.setFloat("finalPurity", finalPurity);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        super.readState(tag);
        progress = tag.getInteger("progress");
        totalProgress = tag.getInteger("totalProgress");
        finalQuality = tag.getFloat("finalQuality");
        finalPurity = tag.getFloat("finalPurity");
    }
}

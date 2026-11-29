package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

/**
 * Raises liquid crystal purity using filter material: input tank above, output tank below (either alone works as
 * both). Spent filter is ejected into an adjacent inventory or dropped.
 */
public class TilePurifier extends TileDRInventory {
    private final TankRef topTank = new TankRef(this, 0, 1, 0);
    private final TankRef bottomTank = new TankRef(this, 0, -1, 0);
    private int progress;
    private FluidStack processing;

    public TilePurifier() {
        super(1, 0, 0);
    }

    @Override
    public void onNeighborChanged() {
        topTank.invalidate();
        bottomTank.invalidate();
    }

    private TileTank input() {
        TileTank top = topTank.liquidCrystal();
        return top != null ? top : bottomTank.liquidCrystal();
    }

    private TileTank output() {
        TileTank bottom = bottomTank.liquidCrystal();
        return bottom != null ? bottom : topTank.liquidCrystal();
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) {
            return;
        }
        if (progress > 0) {
            progress--;
            markChunkDirty();
            if (progress == 0 && processing != null) {
                TileTank out = output();
                if (out != null && out.getFreeSpace() >= processing.amount && hasFilter()) {
                    if (worldObj.rand.nextInt(purify(out)) == 0) {
                        consumeFilter();
                    }
                } else {
                    progress = 1;
                }
            }
            return;
        }
        // Idle: tank contents change without events, so check every 10 ticks, staggered per block.
        if ((worldObj.getTotalWorldTime() + (xCoord ^ zCoord)) % 10 != 0 || !hasFilter()) {
            return;
        }
        TileTank in = input();
        TileTank out = output();
        if (in == null || out == null || !LiquidCrystal.is(in.getFluid()) || in.getAmount() < DeepResonanceConfig.purifierRclPerPurify) {
            return;
        }
        if (in != out && out.getFreeSpace() < DeepResonanceConfig.purifierRclPerPurify) {
            return;
        }
        processing = in.drainInternal(DeepResonanceConfig.purifierRclPerPurify, true);
        progress = DeepResonanceConfig.purifierTicksPerPurify;
        markDirty();
    }

    private boolean hasFilter() {
        return slots[0] != null && slots[0].getItem() == DeepResonanceContent.filterMaterial;
    }

    /** Returns the filter wear divisor: 1 means the filter is always used up. */
    private int purify(TileTank out) {
        float purity = LiquidCrystal.get(processing, LiquidCrystal.PURITY);
        float maxAdd = DeepResonanceConfig.purifierAddedPurity / 100.0F;
        float add = maxAdd;
        float maxPurity = DeepResonanceConfig.purifierMaxPurity / 100.0F * LiquidCrystal.get(processing, LiquidCrystal.QUALITY);
        int wear;
        if (purity + add > maxPurity) {
            add = maxPurity - purity;
        }
        if (add < 0.0001F) {
            add = 0.0F;
            wear = 1000;
        } else {
            wear = (int) ((maxAdd - add) * 1000 / maxAdd + 1);
        }
        processing.tag.setFloat(LiquidCrystal.PURITY, purity + add);
        out.fillInternal(processing, true);
        processing = null;
        return wear;
    }

    private void consumeFilter() {
        decrStackSize(0, 1);
        DeepResonanceContent.eject(this, new ItemStack(DeepResonanceContent.spentFilterMaterial));
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return stack != null && stack.getItem() == DeepResonanceContent.filterMaterial;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        super.writeState(tag);
        tag.setInteger("progress", progress);
        if (processing != null) {
            tag.setTag("processing", processing.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        super.readState(tag);
        progress = tag.getInteger("progress");
        processing = tag.hasKey("processing") ? FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("processing")) : null;
    }
}

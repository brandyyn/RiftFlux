package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

/** Grows a crystal from the liquid crystal in the tank below; the crystal inherits the averaged characteristics. */
public class TileCrystalizer extends TileDRInventory {
    private final TankRef tank = new TankRef(this, 0, -1, 0);
    private int progress;
    private FluidStack merged;
    /** Client mirror for the TESR: 0 none, 1 growing, 2 finished crystal in the slot. */
    private int renderState;

    public TileCrystalizer() {
        super(1, DeepResonanceConfig.crystalizerRfMaximum, DeepResonanceConfig.crystalizerRfPerTick);
    }

    public static int totalProgress() {
        return Math.max(1, DeepResonanceConfig.crystalizerRclPerCrystal / DeepResonanceConfig.crystalizerRclPerTick);
    }

    public int getRenderState() {
        return renderState;
    }

    @Override
    public void onNeighborChanged() {
        tank.invalidate();
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || slots[0] != null || energy < DeepResonanceConfig.crystalizerRfPerRcl) {
            return;
        }
        TileTank rcl = tank.liquidCrystal();
        if (rcl == null || !LiquidCrystal.is(rcl.getFluid()) || rcl.getAmount() < DeepResonanceConfig.crystalizerRclPerTick) {
            return;
        }
        useEnergy(DeepResonanceConfig.crystalizerRfPerRcl);
        FluidStack drained = rcl.drainInternal(DeepResonanceConfig.crystalizerRclPerTick, true);
        if (merged == null) {
            merged = drained;
        } else {
            LiquidCrystal.mixInto(merged, merged.amount, drained, drained.amount);
            merged.amount += drained.amount;
        }
        progress++;
        if (progress >= totalProgress()) {
            progress = 0;
            ItemStack crystal = new ItemStack(DeepResonanceContent.crystal, 1, DRColor.NATURAL);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setFloat("power", 100.0F);
            tag.setFloat("strength", LiquidCrystal.get(merged, LiquidCrystal.STRENGTH) * 100.0F);
            tag.setFloat("efficiency", LiquidCrystal.get(merged, LiquidCrystal.EFFICIENCY) * 100.0F);
            tag.setFloat("purity", LiquidCrystal.get(merged, LiquidCrystal.PURITY) * 100.0F);
            crystal.setTagCompound(tag);
            merged = null;
            setInventorySlotContents(0, crystal);
        } else if (progress == 1) {
            updateRenderState();
        }
        markChunkDirty();
    }

    @Override
    protected void onSlotChanged(int slot) {
        updateRenderState();
    }

    private void updateRenderState() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        int state = slots[0] != null ? 2 : progress > 0 ? 1 : 0;
        if (state != renderState) {
            renderState = state;
            sync();
        }
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return true;
    }

    @Override
    public int getGuiValueCount() {
        return 1;
    }

    @Override
    public int getGuiValue(int index) {
        return progress * 100 / totalProgress();
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        super.writeState(tag);
        tag.setInteger("progress", progress);
        if (merged != null) {
            tag.setTag("merged", merged.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        super.readState(tag);
        progress = tag.getInteger("progress");
        merged = tag.hasKey("merged") ? FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("merged")) : null;
    }

    @Override
    protected void writeSync(NBTTagCompound tag) {
        tag.setByte("render", (byte) (slots[0] != null ? 2 : progress > 0 ? 1 : 0));
    }

    @Override
    protected void readSync(NBTTagCompound tag) {
        renderState = tag.getByte("render");
    }
}

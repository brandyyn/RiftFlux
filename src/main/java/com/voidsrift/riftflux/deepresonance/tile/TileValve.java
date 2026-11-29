package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

/**
 * Moves liquid crystal from the tank above to the tank below when it meets the minimum purity, strength and
 * efficiency, optionally stopping once the bottom tank holds {@code maxMb}.
 */
public class TileValve extends TileDRInventory {
    /** GUI values: 0 purity %, 1 strength %, 2 efficiency %, 3 max mB, 4 redstone mode. */
    public static final int VALUE_COUNT = 5;
    /** Redstone modes (from 1.10+): always run, run only with a signal, run only without one. */
    public static final int REDSTONE_IGNORED = 0;
    public static final int REDSTONE_ON = 1;
    public static final int REDSTONE_OFF = 2;

    private final TankRef topTank = new TankRef(this, 0, 1, 0);
    private final TankRef bottomTank = new TankRef(this, 0, -1, 0);
    private int minPurity;
    private int minStrength;
    private int minEfficiency;
    private int maxMb;
    private int redstoneMode;
    private boolean powered;
    private boolean poweredChecked;

    public TileValve() {
        super(0, 0, 0);
    }

    @Override
    public void onNeighborChanged() {
        topTank.invalidate();
        bottomTank.invalidate();
        powered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || (worldObj.getTotalWorldTime() + (xCoord ^ zCoord)) % DeepResonanceConfig.valveTicksPerOperation != 0) {
            return;
        }
        if (!poweredChecked) {
            // Neighbour events cover later changes; the first check covers a valve placed next to a live signal.
            poweredChecked = true;
            onNeighborChanged();
        }
        if (redstoneMode == REDSTONE_ON && !powered || redstoneMode == REDSTONE_OFF && powered) {
            return;
        }
        TileTank top = topTank.liquidCrystal();
        TileTank bottom = bottomTank.liquidCrystal();
        if (top == null || bottom == null || !LiquidCrystal.is(top.getFluid())) {
            return;
        }
        FluidStack peek = top.getFluid();
        if (LiquidCrystal.get(peek, LiquidCrystal.PURITY) * 100.0F < minPurity
                || LiquidCrystal.get(peek, LiquidCrystal.STRENGTH) * 100.0F < minStrength
                || LiquidCrystal.get(peek, LiquidCrystal.EFFICIENCY) * 100.0F < minEfficiency) {
            return;
        }
        int amount = Math.min(DeepResonanceConfig.valveRclPerOperation, bottom.getFreeSpace());
        if (maxMb > 0) {
            amount = Math.min(amount, maxMb - bottom.getAmount());
        }
        if (amount <= 0) {
            return;
        }
        FluidStack moved = top.drainInternal(amount, true);
        if (moved != null) {
            bottom.fillInternal(moved, true);
        }
    }

    /** Container button: index 0..3 is the value, delta is the step. */
    public void adjust(int index, int delta) {
        switch (index) {
            case 0: minPurity = clamp(minPurity + delta, 0, 100); break;
            case 1: minStrength = clamp(minStrength + delta, 0, 100); break;
            case 2: minEfficiency = clamp(minEfficiency + delta, 0, 100); break;
            case 3: maxMb = clamp(maxMb + delta * 100, 0, 1000000); break;
            case 4: redstoneMode = (redstoneMode + 1) % 3; break;
            default: return;
        }
        markDirty();
    }

    private static int clamp(int v, int min, int max) {
        return v < min ? min : v > max ? max : v;
    }

    @Override
    public int getGuiValueCount() {
        return VALUE_COUNT;
    }

    @Override
    public int getGuiValue(int index) {
        switch (index) {
            case 0: return minPurity;
            case 1: return minStrength;
            case 2: return minEfficiency;
            case 3: return maxMb;
            default: return redstoneMode;
        }
    }

    @Override
    public boolean isItemValidForSlot(int slot, net.minecraft.item.ItemStack stack) {
        return false;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        super.writeState(tag);
        tag.setInteger("minPurity", minPurity);
        tag.setInteger("minStrength", minStrength);
        tag.setInteger("minEfficiency", minEfficiency);
        tag.setInteger("maxMb", maxMb);
        tag.setByte("redstoneMode", (byte) redstoneMode);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        super.readState(tag);
        minPurity = tag.getInteger("minPurity");
        minStrength = tag.getInteger("minStrength");
        minEfficiency = tag.getInteger("minEfficiency");
        maxMb = tag.getInteger("maxMb");
        redstoneMode = tag.getByte("redstoneMode") % 3;
    }
}

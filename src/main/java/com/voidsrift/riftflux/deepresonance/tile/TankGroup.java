package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/**
 * Connected tanks sharing one fluid. Capacity is 16 buckets per tank; liquid crystal mixes by volume. Each tank saves an
 * equal share, so a group can always be rebuilt from its loaded tanks. Fill levels are recomputed at most once per
 * tick (bottom layer first) and only touch block metadata that actually changes.
 */
public final class TankGroup {
    final ObjectArrayList<TileTank> tanks = new ObjectArrayList<TileTank>();
    FluidStack fluid;
    private boolean levelsDirty;
    private Fluid syncedFluid;
    private int sortedSize = -1;

    public int capacity() {
        return tanks.size() * TileTank.CAPACITY;
    }

    public int amount() {
        return fluid == null ? 0 : fluid.amount;
    }

    public FluidStack fluid() {
        return fluid;
    }

    /** Adds a stack (a tank's saved share or a fill); returns the amount accepted. */
    int fill(FluidStack resource, boolean doFill) {
        if (resource == null || resource.amount <= 0) {
            return 0;
        }
        if (fluid != null && !fluid.isFluidEqual(resource) && !(LiquidCrystal.is(fluid) && LiquidCrystal.is(resource))) {
            return 0;
        }
        int filled = Math.min(capacity() - amount(), resource.amount);
        if (filled <= 0 || !doFill) {
            return Math.max(0, filled);
        }
        if (fluid == null) {
            fluid = resource.copy();
            fluid.amount = filled;
        } else {
            if (LiquidCrystal.is(fluid)) {
                LiquidCrystal.mixInto(fluid, fluid.amount, resource, filled);
            }
            fluid.amount += filled;
        }
        changed();
        return filled;
    }

    FluidStack drain(int max, boolean doDrain) {
        if (fluid == null || max <= 0) {
            return null;
        }
        int drained = Math.min(max, fluid.amount);
        FluidStack result = fluid.copy();
        result.amount = drained;
        if (doDrain) {
            fluid.amount -= drained;
            if (fluid.amount <= 0) {
                fluid = null;
            }
            changed();
        }
        return result;
    }

    private void changed() {
        if (!levelsDirty) {
            levelsDirty = true;
            TankGroups.markDirty(this);
        }
    }

    /** Share saved by one tank: equal split, remainder on the first tank. */
    FluidStack shareFor(TileTank tank) {
        if (fluid == null || tanks.isEmpty()) {
            return null;
        }
        int n = tanks.size();
        int share = fluid.amount / n + (tanks.get(0) == tank ? fluid.amount % n : 0);
        if (share <= 0) {
            return null;
        }
        FluidStack stack = fluid.copy();
        stack.amount = share;
        return stack;
    }

    /** Fills layers from the lowest tanks up and mirrors each tank's level into its metadata; syncs fluid type changes. */
    void updateLevels() {
        levelsDirty = false;
        if (sortedSize != tanks.size()) {
            // Members only ever get added (a leaving tank dissolves the group), so a size change means re-sort.
            tanks.sort((a, b) -> a.yCoord - b.yCoord);
            sortedSize = tanks.size();
        }
        int remaining = amount();
        int i = 0;
        while (i < tanks.size()) {
            int y = tanks.get(i).yCoord;
            int j = i;
            while (j < tanks.size() && tanks.get(j).yCoord == y) {
                j++;
            }
            int layerCapacity = (j - i) * TileTank.CAPACITY;
            int inLayer = Math.min(remaining, layerCapacity);
            remaining -= inLayer;
            int level = inLayer <= 0 ? 0 : Math.max(1, (int) Math.ceil(inLayer * 15.0D / layerCapacity));
            for (int k = i; k < j; k++) {
                tanks.get(k).setLevel(level);
            }
            i = j;
        }
        Fluid type = fluid == null ? null : fluid.getFluid();
        if (type != syncedFluid) {
            syncedFluid = type;
            for (int k = 0; k < tanks.size(); k++) {
                tanks.get(k).syncFluid();
            }
        }
    }

    Fluid type() {
        return fluid == null ? null : fluid.getFluid();
    }
}

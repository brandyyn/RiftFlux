package com.voidsrift.riftflux.deepresonance.tile;

import net.minecraft.tileentity.TileEntity;

/** Cached adjacent tank, resolved lazily and dropped on neighbour changes or when the tile is invalidated. */
public final class TankRef {
    private final TileEntity owner;
    private final int dx;
    private final int dy;
    private final int dz;
    private TileTank tank;
    private boolean resolved;

    public TankRef(TileEntity owner, int dx, int dy, int dz) {
        this.owner = owner;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
    }

    public void invalidate() {
        resolved = false;
        tank = null;
    }

    public TileTank get() {
        if (!resolved || tank != null && tank.isInvalid()) {
            resolved = true;
            tank = TileTank.at(owner.getWorldObj(), owner.xCoord + dx, owner.yCoord + dy, owner.zCoord + dz);
        }
        return tank;
    }

    /** The tank when it is empty or holds liquid crystal. */
    public TileTank liquidCrystal() {
        TileTank t = get();
        return t != null && t.acceptsLiquidCrystal() ? t : null;
    }
}

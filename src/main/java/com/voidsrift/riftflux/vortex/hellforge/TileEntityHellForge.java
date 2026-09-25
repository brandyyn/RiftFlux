package com.voidsrift.riftflux.vortex.hellforge;

import rpgInventory.block.te.TEMold;

/** Shared mold-forge mechanics with a Vortex-owned Hellforge identity. */
public class TileEntityHellForge extends TEMold {
    @Override
    public String getInventoryName() {
        return "container.riftflux.hellforge";
    }
}

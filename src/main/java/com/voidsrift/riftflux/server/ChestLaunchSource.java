package com.voidsrift.riftflux.server;

import net.minecraft.tileentity.TileEntity;

/**
 * Implemented by modded chest tile entities (directly or through a mixin) so
 * chest launching reads their real front without guessing from names or
 * reflection. Containers that are not lidded chests, such as BetterStorage
 * cardboard boxes, simply do not implement it.
 */
public interface ChestLaunchSource {

    /** Side of the chest's front using vanilla chest metadata (2 north, 3 south, 4 west, 5 east), or -1. */
    int riftflux$getLaunchFacing();

    /** The other half of a double chest, or null. */
    TileEntity riftflux$getLaunchPartner();
}

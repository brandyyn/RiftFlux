package com.voidsrift.riftflux.util;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.gen.structure.StructureBoundingBox;

/** Stable RiftFlux view implemented by the optional Angelica WorldSlice mixin. */
public interface RFWorldSliceAccess {
    WorldClient riftflux$getWorld();

    StructureBoundingBox riftflux$getVolume();
}

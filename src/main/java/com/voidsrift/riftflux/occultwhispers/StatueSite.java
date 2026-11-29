package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

final class StatueSite {
    private final CultStatue statue;
    private final int dimension;
    private final int x;
    private final int y;
    private final int z;

    StatueSite(CultStatue statue, World world, int x, int y, int z) {
        this.statue = statue;
        this.dimension = world.provider.dimensionId;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    boolean isNear(Entity entity) {
        return entity.worldObj.provider.dimensionId == dimension
                && entity.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) < 25.0;
    }

    boolean isPresent(World world, String cult) {
        return statue.id.equals(cult) && world.blockExists(x, y, z) && world.getBlock(x, y, z) == statue;
    }
}

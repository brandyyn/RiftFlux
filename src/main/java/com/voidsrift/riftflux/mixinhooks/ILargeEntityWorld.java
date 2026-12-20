package com.voidsrift.riftflux.mixinhooks;

import net.minecraft.entity.Entity;

/** Added to {@code World} by {@code IndexLargeEntities}: the copy-on-write array of large entities in this world. */
public interface ILargeEntityWorld {
    /** Never null. Replaced, never mutated, so async readers can iterate a snapshot. */
    Entity[] riftflux$getLargeEntities();

    void riftflux$setLargeEntities(Entity[] entities);
}

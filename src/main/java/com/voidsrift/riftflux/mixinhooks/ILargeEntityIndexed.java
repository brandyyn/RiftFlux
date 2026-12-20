package com.voidsrift.riftflux.mixinhooks;

/**
 * Added to {@code Entity} by {@code IndexLargeEntities}. An entity marked large is kept in its world's
 * large-entity index while it is in that world, so box searches find it without a widened chunk scan.
 */
public interface ILargeEntityIndexed {
    boolean riftflux$isLargeEntity();

    void riftflux$setLargeEntity(boolean large);

    /** True between the world's onEntityAdded and onEntityRemoved for this entity. */
    boolean riftflux$isInWorldEntityList();

    void riftflux$setInWorldEntityList(boolean inWorld);
}

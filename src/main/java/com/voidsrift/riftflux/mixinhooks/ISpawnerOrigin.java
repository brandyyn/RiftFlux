package com.voidsrift.riftflux.mixinhooks;

/** Added to EntityLivingBase only when a conditional drop rule uses spawned=. */
public interface ISpawnerOrigin {
    boolean riftflux$isFromSpawner();

    void riftflux$markFromSpawner();
}

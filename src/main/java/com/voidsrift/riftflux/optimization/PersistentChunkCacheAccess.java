package com.voidsrift.riftflux.optimization;

public interface PersistentChunkCacheAccess {
    void riftflux$invalidatePersistentChunkCache();

    void riftflux$refreshPersistentChunkCache();

    void riftflux$clearPersistentChunkCache();
}

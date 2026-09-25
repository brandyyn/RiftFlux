package com.voidsrift.riftflux.optimization;

/** Server-thread-owned per-chunk block revision store exposed by the World mixin. */
public interface BlockRevisionAccess {
    void riftflux$incrementBlockRevision(long chunkKey);

    int riftflux$registerBlockRevision(long chunkKey);

    int riftflux$getBlockRevision(long chunkKey);

    void riftflux$unregisterBlockRevision(long chunkKey);

    void riftflux$clearBlockRevisions();
}

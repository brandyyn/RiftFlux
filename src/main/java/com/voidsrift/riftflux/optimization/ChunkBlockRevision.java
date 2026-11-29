package com.voidsrift.riftflux.optimization;

/**
 * Per-chunk counter that changes whenever any block or metadata in the chunk changes, the chunk is refilled from a
 * packet, or the chunk unloads. Implemented on {@code Chunk} by {@code MixinChunk_BlockRevision}; consumers keep the
 * chunk reference and the value they saw, and compare later with no lookup.
 */
public interface ChunkBlockRevision {
    int riftflux$getBlockRevision();
}

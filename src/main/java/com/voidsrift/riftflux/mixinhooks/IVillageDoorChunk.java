package com.voidsrift.riftflux.mixinhooks;

/** Added to {@code Chunk} by {@code CachedVillageDoorScan}: cached wooden-door positions per section. */
public interface IVillageDoorChunk {
    /**
     * Wooden-door blocks in one section as local indices ({@code y << 8 | z << 4 | x}), in that index order. The
     * array is shared and must not be modified. Rebuilt after any block change in the chunk.
     */
    short[] riftflux$getWoodenDoors(int sectionY);
}

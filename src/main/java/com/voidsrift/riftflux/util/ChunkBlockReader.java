package com.voidsrift.riftflux.util;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * Same results as {@code World.getBlock} for dense block scans (worldgen, area checks), reading through the
 * chunk last used instead of a chunk-provider hash lookup per block. Unloaded chunks read as air and are
 * never loaded or generated. Create one per scan and drop it afterwards; it holds the chunk only that long.
 * Writes made through the World during the scan are visible, since they change the same Chunk object.
 */
public final class ChunkBlockReader {
    private final World world;
    private Chunk chunk;
    private int chunkX;
    private int chunkZ;

    public ChunkBlockReader(World world) {
        this.world = world;
    }

    public Block get(int x, int y, int z) {
        if (y < 0 || y >= 256) {
            return Blocks.air;
        }
        int cx = x >> 4;
        int cz = z >> 4;
        Chunk current = this.chunk;
        if (current == null || cx != this.chunkX || cz != this.chunkZ) {
            if (!this.world.getChunkProvider().chunkExists(cx, cz)) {
                return Blocks.air;
            }
            current = this.world.getChunkFromChunkCoords(cx, cz);
            this.chunk = current;
            this.chunkX = cx;
            this.chunkZ = cz;
        }
        return current.getBlock(x & 15, y, z & 15);
    }
}

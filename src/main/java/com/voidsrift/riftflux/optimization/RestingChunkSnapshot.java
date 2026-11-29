package com.voidsrift.riftflux.optimization;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * The loaded chunks covering a box plus one block around it (at most 2x2) and their block revisions. Created only
 * when an entity settles; checking it later is a few field reads with no lookups.
 */
public final class RestingChunkSnapshot {
    private final Chunk[] chunks;
    private final int[] revisions;

    private RestingChunkSnapshot(Chunk[] chunks, int[] revisions) {
        this.chunks = chunks;
        this.revisions = revisions;
    }

    /** Null when the box spans more than 2x2 chunks or a neighbouring chunk is not loaded (never loads one). */
    public static RestingChunkSnapshot capture(World world, AxisAlignedBB box) {
        int minCX = (MathHelper.floor_double(box.minX) - 1) >> 4;
        int maxCX = (MathHelper.floor_double(box.maxX) + 1) >> 4;
        int minCZ = (MathHelper.floor_double(box.minZ) - 1) >> 4;
        int maxCZ = (MathHelper.floor_double(box.maxZ) + 1) >> 4;
        if (maxCX - minCX > 1 || maxCZ - minCZ > 1) {
            return null;
        }
        IChunkProvider provider = world.getChunkProvider();
        int count = (maxCX - minCX + 1) * (maxCZ - minCZ + 1);
        Chunk[] chunks = new Chunk[count];
        int[] revisions = new int[count];
        int slot = 0;
        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                if (!provider.chunkExists(cx, cz)) {
                    return null;
                }
                Chunk chunk = provider.provideChunk(cx, cz);
                chunks[slot] = chunk;
                revisions[slot] = ((ChunkBlockRevision) chunk).riftflux$getBlockRevision();
                slot++;
            }
        }
        return new RestingChunkSnapshot(chunks, revisions);
    }

    public boolean unchanged() {
        for (int i = 0; i < this.chunks.length; i++) {
            if (((ChunkBlockRevision) this.chunks[i]).riftflux$getBlockRevision() != this.revisions[i]) {
                return false;
            }
        }
        return true;
    }
}

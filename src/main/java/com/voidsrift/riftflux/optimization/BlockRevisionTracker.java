package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.world.World;

/**
 * Keeps path snapshots cheap to validate. A path still performs the complete
 * live collision check after any revision in its copied chunk rectangle changes.
 */
public final class BlockRevisionTracker {
    private BlockRevisionTracker() {
    }

    public static void mark(World world, int blockX, int blockZ) {
        if (!ModConfig.asyncOptimizationPathRevisionTrackingEnabled
                || world == null
                || world.isRemote
                || !(world instanceof BlockRevisionAccess)) {
            return;
        }
        ((BlockRevisionAccess) world).riftflux$incrementBlockRevision(chunkKey(blockX >> 4, blockZ >> 4));
    }

    public static RevisionSnapshot capture(World world, int minX, int minZ, int maxX, int maxZ) {
        if (!ModConfig.asyncOptimizationPathRevisionTrackingEnabled
                || world == null
                || world.isRemote
                || !(world instanceof BlockRevisionAccess)) {
            return null;
        }
        int minChunkX = minX >> 4;
        int maxChunkX = maxX >> 4;
        int minChunkZ = minZ >> 4;
        int maxChunkZ = maxZ >> 4;
        int width = maxChunkX - minChunkX + 1;
        int depth = maxChunkZ - minChunkZ + 1;
        if (width <= 0 || depth <= 0 || width > Integer.MAX_VALUE / depth) {
            return null;
        }
        long[] keys = new long[width * depth];
        int[] revisions = new int[keys.length];
        int index = 0;
        BlockRevisionAccess access = (BlockRevisionAccess) world;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                keys[index] = chunkKey(chunkX, chunkZ);
                revisions[index] = access.riftflux$registerBlockRevision(keys[index]);
                index++;
            }
        }
        return new RevisionSnapshot(keys, revisions);
    }

    public static boolean matches(World world, RevisionSnapshot snapshot) {
        if (snapshot == null
                || !snapshot.registered
                || world == null
                || !(world instanceof BlockRevisionAccess)) {
            return false;
        }
        BlockRevisionAccess access = (BlockRevisionAccess) world;
        for (int index = 0; index < snapshot.keys.length; index++) {
            long key = snapshot.keys[index];
            if (access.riftflux$getBlockRevision(key) != snapshot.revisions[index]) {
                return false;
            }
        }
        return true;
    }

    public static void release(World world, RevisionSnapshot snapshot) {
        if (snapshot == null || !snapshot.registered || !(world instanceof BlockRevisionAccess)) {
            return;
        }
        BlockRevisionAccess access = (BlockRevisionAccess) world;
        for (long key : snapshot.keys) {
            access.riftflux$unregisterBlockRevision(key);
        }
        snapshot.registered = false;
    }

    public static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) ^ (chunkZ & 0xffffffffL);
    }

    public static final class RevisionSnapshot {
        final long[] keys;
        final int[] revisions;
        private boolean registered = true;

        private RevisionSnapshot(long[] keys, int[] revisions) {
            this.keys = keys;
            this.revisions = revisions;
        }
    }
}

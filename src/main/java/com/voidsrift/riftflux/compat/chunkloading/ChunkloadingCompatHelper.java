package com.voidsrift.riftflux.compat.chunkloading;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class ChunkloadingCompatHelper {
    private ChunkloadingCompatHelper() {
    }

    public static void ensureBlockExists(World world, int x, int y, int z) {
        if (world instanceof WorldServer) {
            WorldServer worldServer = (WorldServer) world;
            ensureBlockExists(worldServer, x, y, z);
        }
    }

    public static void ensureBlockExists(WorldServer world, int x, int y, int z) {
        if (world != null && !world.blockExists(x, y, z)) {
            world.getChunkProvider().loadChunk(x >> 4, z >> 4);
        }
    }

    public static void ensureBlockExists(World world, Object pointLike) {
        if (pointLike == null) {
            return;
        }

        PointCoordinateAccess.TYPES.get(pointLike.getClass()).ensure(world, pointLike);
    }
}

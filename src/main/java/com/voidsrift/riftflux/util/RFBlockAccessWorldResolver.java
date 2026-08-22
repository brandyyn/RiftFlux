package com.voidsrift.riftflux.util;

import com.voidsrift.riftflux.mixin.accessor.ChunkCacheAccessor;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public final class RFBlockAccessWorldResolver {
    private RFBlockAccessWorldResolver() {
    }

    public static World resolve(IBlockAccess access) {
        if (access instanceof World) {
            return (World) access;
        }
        if (access instanceof RFWorldSliceAccess) {
            return ((RFWorldSliceAccess) access).riftflux$getWorld();
        }
        if (access instanceof ChunkCache) {
            return ((ChunkCacheAccessor) access).riftflux$getWorldObj();
        }
        return null;
    }
}

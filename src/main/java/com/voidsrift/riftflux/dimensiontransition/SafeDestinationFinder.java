package com.voidsrift.riftflux.dimensiontransition;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ForgeDirection;

final class SafeDestinationFinder {
    private SafeDestinationFinder() {
    }

    static Destination find(
            EntityPlayerMP player,
            DimensionTransitionRoute route,
            WorldServer destinationWorld
    ) {
        Anchor anchor = resolveAnchor(player, route, destinationWorld);
        Destination destination = findNear(route, destinationWorld, anchor);
        if (destination != null || !ModConfig.dimensionTransitionFallbackToWorldSpawn || anchor.isWorldSpawn) {
            return destination;
        }

        ChunkCoordinates spawn = destinationWorld.getSpawnPoint();
        return findNear(route, destinationWorld, new Anchor(spawn.posX, spawn.posY, spawn.posZ, true, true));
    }

    private static Anchor resolveAnchor(
            EntityPlayerMP player,
            DimensionTransitionRoute route,
            WorldServer destinationWorld
    ) {
        switch (route.coordinateMode) {
            case BED_THEN_WORLD_SPAWN:
                ChunkCoordinates bed = player.getBedLocation(route.destinationDimension);
                if (bed != null) {
                    ChunkCoordinates verified = EntityPlayer.verifyRespawnCoordinates(
                            destinationWorld,
                            bed,
                            player.isSpawnForced(route.destinationDimension)
                    );
                    if (verified != null) {
                        return new Anchor(verified.posX, verified.posY, verified.posZ, true, false);
                    }
                }
                // Missing or obstructed beds intentionally use world spawn.
            case WORLD_SPAWN:
                ChunkCoordinates spawn = destinationWorld.getSpawnPoint();
                return new Anchor(spawn.posX, spawn.posY, spawn.posZ, true, true);
            case EXACT:
                return new Anchor(
                        clampHorizontal(player.posX),
                        route.arrivalY,
                        clampHorizontal(player.posZ),
                        false,
                        false
                );
            case EQUIVALENT:
            default:
                double movementFactor = player.worldObj.provider.getMovementFactor()
                        / destinationWorld.provider.getMovementFactor();
                return new Anchor(
                        clampHorizontal(player.posX * movementFactor),
                        route.arrivalY,
                        clampHorizontal(player.posZ * movementFactor),
                        false,
                        false
                );
        }
    }

    private static int clampHorizontal(double coordinate) {
        return MathHelper.clamp_int(MathHelper.floor_double(coordinate), -29999872, 29999872);
    }

    private static Destination findNear(
            DimensionTransitionRoute route,
            WorldServer world,
            Anchor anchor
    ) {
        long cacheKey = horizontalKey(anchor.x, anchor.z);
        Destination cached = getCached(route.id, cacheKey);
        if (cached != null && isSafe(world, cached.x, cached.y, cached.z)) {
            return cached;
        }
        if (cached != null) {
            removeCached(route.id, cacheKey);
        }

        if (anchor.tryExactFirst && isSafe(world, anchor.x, anchor.y, anchor.z)) {
            Destination exact = new Destination(anchor.x, anchor.y, anchor.z);
            cache(route.id, cacheKey, exact);
            return exact;
        }

        Destination found = findInColumn(world, anchor.x, anchor.z, anchor.y);
        if (found == null) {
            int radiusLimit = ModConfig.dimensionTransitionSafeSearchRadius;
            for (int radius = 1; radius <= radiusLimit && found == null; radius++) {
                int minX = Math.max(-29999872, anchor.x - radius);
                int maxX = Math.min(29999872, anchor.x + radius);
                int minZ = Math.max(-29999872, anchor.z - radius);
                int maxZ = Math.min(29999872, anchor.z + radius);

                for (int x = minX; x <= maxX && found == null; x++) {
                    found = findInColumn(world, x, minZ, anchor.y);
                }
                for (int x = minX; x <= maxX && found == null; x++) {
                    found = findInColumn(world, x, maxZ, anchor.y);
                }
                for (int z = minZ + 1; z < maxZ && found == null; z++) {
                    found = findInColumn(world, minX, z, anchor.y);
                }
                for (int z = minZ + 1; z < maxZ && found == null; z++) {
                    found = findInColumn(world, maxX, z, anchor.y);
                }
            }
        }

        if (found != null) {
            cache(route.id, cacheKey, found);
        }
        return found;
    }

    private static Destination findInColumn(WorldServer world, int x, int z, int preferredY) {
        Chunk chunk = world.getChunkFromChunkCoords(x >> 4, z >> 4);
        int surfaceY = chunk.getHeightValue(x & 15, z & 15);
        int worldTop = world.getActualHeight();
        int preferredTop = preferredY == Integer.MAX_VALUE ? preferredY : preferredY + 1;
        int startY = Math.min(worldTop, Math.min(preferredTop, surfaceY));
        int endY = Math.max(1, startY - ModConfig.dimensionTransitionSafeSearchVerticalDepth);

        for (int y = startY; y >= endY; y--) {
            if (isSafe(world, x, y, z)) {
                return new Destination(x, y, z);
            }
        }
        return null;
    }

    private static boolean isSafe(WorldServer world, int x, int y, int z) {
        if (y < 1 || y > world.getActualHeight()) {
            return false;
        }

        Block floor = world.getBlock(x, y - 1, z);
        if (floor == Blocks.cactus
                || floor == Blocks.fire
                || floor.getMaterial().isLiquid()
                || !world.isSideSolid(x, y - 1, z, ForgeDirection.UP, false)) {
            return false;
        }
        return isClear(world, x, y, z) && isClear(world, x, y + 1, z);
    }

    private static boolean isClear(WorldServer world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        Material material = block.getMaterial();
        return !material.isLiquid()
                && block != Blocks.fire
                && block != Blocks.portal
                && block != Blocks.end_portal
                && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null;
    }

    private static Destination getCached(int routeId, long cacheKey) {
        long packed = SafeDestinationCache.get(routeId, cacheKey);
        return packed == SafeDestinationCache.NO_POSITION ? null : unpackPosition(packed);
    }

    private static void removeCached(int routeId, long cacheKey) {
        SafeDestinationCache.remove(routeId, cacheKey);
    }

    private static void cache(int routeId, long cacheKey, Destination destination) {
        SafeDestinationCache.put(
                routeId,
                cacheKey,
                packPosition(destination.x, destination.y, destination.z),
                ModConfig.dimensionTransitionSafeLocationCacheSize
        );
    }

    private static long horizontalKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private static long packPosition(int x, int y, int z) {
        return ((long) x & 0x3FFFFFFL) << 38
                | ((long) z & 0x3FFFFFFL) << 12
                | (y & 0xFFFL);
    }

    private static Destination unpackPosition(long packed) {
        int x = (int) (packed >> 38);
        int z = (int) (packed << 26 >> 38);
        int y = (int) (packed & 0xFFFL);
        return new Destination(x, y, z);
    }

    static final class Destination {
        final int x;
        final int y;
        final int z;

        Destination(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        double centerX() {
            return x + 0.5D;
        }

        double centerZ() {
            return z + 0.5D;
        }
    }

    private static final class Anchor {
        final int x;
        final int y;
        final int z;
        final boolean tryExactFirst;
        final boolean isWorldSpawn;

        Anchor(int x, int y, int z, boolean tryExactFirst, boolean isWorldSpawn) {
            this.x = MathHelper.clamp_int(x, -29999872, 29999872);
            this.y = y;
            this.z = MathHelper.clamp_int(z, -29999872, 29999872);
            this.tryExactFirst = tryExactFirst;
            this.isWorldSpawn = isWorldSpawn;
        }
    }
}

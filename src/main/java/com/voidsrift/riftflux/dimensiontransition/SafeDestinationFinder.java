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
        boolean allowMidair = (route.coordinateMode == DimensionTransitionRoute.CoordinateMode.EXACT
                || route.coordinateMode == DimensionTransitionRoute.CoordinateMode.EQUIVALENT)
                && route.allowMidairArrival;
        Destination destination = findNear(destinationWorld, anchor, allowMidair);
        if (destination != null || !ModConfig.dimensionTransitionFallbackToWorldSpawn || anchor.isWorldSpawn) {
            return destination;
        }

        ChunkCoordinates spawn = destinationWorld.getSpawnPoint();
        return findNear(destinationWorld, new Anchor(spawn.posX, spawn.posY, spawn.posZ, true, true), false);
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
            WorldServer world,
            Anchor anchor,
            boolean allowMidair
    ) {
        // Do not synchronously generate destination chunks when an already-loaded
        // safe spot exists nearby. This pass is cheap and avoids needless terrain
        // generation for normal portal-like transfers.
        if (allowMidair) {
            Destination midair = findNearPass(world, anchor, false, true);
            if (midair == null) {
                midair = findNearPass(world, anchor, true, true);
            }
            if (midair != null) {
                return midair;
            }
            // The requested Y was obstructed. Retain the normal safe-surface
            // fallback instead of teleporting the player into blocks.
        }

        Destination found = findNearPass(world, anchor, false, false);
        return found != null ? found : findNearPass(world, anchor, true, false);
    }

    private static Destination findNearPass(
            WorldServer world,
            Anchor anchor,
            boolean loadUnloadedChunks,
            boolean allowMidair
    ) {
        if (anchor.tryExactFirst
                && (loadUnloadedChunks || isChunkLoaded(world, anchor.x, anchor.z))
                && isSafe(world, anchor.x, anchor.y, anchor.z)) {
            return new Destination(anchor.x, anchor.y, anchor.z);
        }

        Destination found = findInColumn(world, anchor.x, anchor.z, anchor.y, loadUnloadedChunks, allowMidair);
        if (found == null) {
            int radiusLimit = ModConfig.dimensionTransitionSafeSearchRadius;
            for (int radius = 1; radius <= radiusLimit && found == null; radius++) {
                int minX = Math.max(-29999872, anchor.x - radius);
                int maxX = Math.min(29999872, anchor.x + radius);
                int minZ = Math.max(-29999872, anchor.z - radius);
                int maxZ = Math.min(29999872, anchor.z + radius);

                for (int x = minX; x <= maxX && found == null; x++) {
                    found = findInColumn(world, x, minZ, anchor.y, loadUnloadedChunks, allowMidair);
                }
                for (int x = minX; x <= maxX && found == null; x++) {
                    found = findInColumn(world, x, maxZ, anchor.y, loadUnloadedChunks, allowMidair);
                }
                for (int z = minZ + 1; z < maxZ && found == null; z++) {
                    found = findInColumn(world, minX, z, anchor.y, loadUnloadedChunks, allowMidair);
                }
                for (int z = minZ + 1; z < maxZ && found == null; z++) {
                    found = findInColumn(world, maxX, z, anchor.y, loadUnloadedChunks, allowMidair);
                }
            }
        }

        return found;
    }

    private static Destination findInColumn(
            WorldServer world,
            int x,
            int z,
            int preferredY,
            boolean loadUnloadedChunk,
            boolean allowMidair
    ) {
        Chunk chunk = getChunk(world, x >> 4, z >> 4, loadUnloadedChunk);
        if (chunk == null) {
            return null;
        }
        if (allowMidair) {
            return isMidairClear(world, x, preferredY, z)
                    ? new Destination(x, preferredY, z)
                    : null;
        }
        int surfaceY = chunk.getHeightValue(x & 15, z & 15);
        int worldTop = world.getActualHeight();
        int preferredTop = preferredY == Integer.MAX_VALUE ? preferredY : preferredY + 1;
        boolean arrivalHeightClear = isClear(world, x, preferredY, z);
        int startY = Math.min(worldTop, Math.min(preferredY, surfaceY));
        int endY = Math.max(1, startY - ModConfig.dimensionTransitionSafeSearchVerticalDepth);

        Destination below = null;
        for (int y = startY; y >= endY; y--) {
            if (isSafe(world, x, y, z)) {
                below = new Destination(x, y, z);
                break;
            }
        }
        if (below != null && !arrivalHeightClear) {
            // If the requested feet position is obstructed, prefer the safe side
            // below that obstruction (for example, below a bedrock ceiling).
            return below;
        }

        long maxUpwardDistance = ModConfig.dimensionTransitionSafeSearchVerticalDepth;
        if (below != null) {
            long belowDistance = verticalDistance(below.y, preferredY);
            if (belowDistance == 0L) {
                return below;
            }
            // A tie favors the downward result, so only search upward positions
            // that could actually be closer than the one already found.
            maxUpwardDistance = Math.min(maxUpwardDistance, belowDistance - 1L);
        }
        int aboveStartY = Math.max(1, preferredTop);
        int aboveEndY = (int) Math.min(
                (long) worldTop,
                (long) preferredY + maxUpwardDistance
        );
        Destination above = null;
        for (int y = aboveStartY; y <= aboveEndY; y++) {
            if (isSafe(world, x, y, z)) {
                above = new Destination(x, y, z);
                break;
            }
        }

        if (below == null) {
            return above;
        }
        if (above == null) {
            return below;
        }
        return verticalDistance(above.y, preferredY) < verticalDistance(below.y, preferredY)
                ? above
                : below;
    }

    private static long verticalDistance(int y, int preferredY) {
        return Math.abs((long) y - preferredY);
    }

    private static boolean isMidairClear(WorldServer world, int x, int y, int z) {
        if (y < 1 || y == Integer.MAX_VALUE) {
            return false;
        }
        return isClear(world, x, y, z) && isClear(world, x, y + 1, z);
    }

    private static boolean isChunkLoaded(WorldServer world, int x, int z) {
        return world.getChunkProvider().chunkExists(x >> 4, z >> 4);
    }

    private static Chunk getChunk(WorldServer world, int chunkX, int chunkZ, boolean loadUnloadedChunk) {
        if (!loadUnloadedChunk && !world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
            return null;
        }
        return world.getChunkFromChunkCoords(chunkX, chunkZ);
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
        if (y < 0 || y >= world.getActualHeight()) {
            return true;
        }
        Block block = world.getBlock(x, y, z);
        Material material = block.getMaterial();
        return !material.isLiquid()
                && block != Blocks.fire
                && block != Blocks.portal
                && block != Blocks.end_portal
                && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null;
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

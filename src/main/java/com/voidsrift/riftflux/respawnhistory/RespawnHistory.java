package com.voidsrift.riftflux.respawnhistory;

import com.voidsrift.riftflux.campfire.common.blocks.BlockCampfire;
import com.voidsrift.riftflux.wetbeds.WetBeds;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.FakePlayer;

/**
 * Server side of Respawn History. Points are recorded from {@code EntityPlayer.setSpawnChunk} (beds, campfires,
 * /spawnpoint and any mod that sets a spawn) and chosen in {@code ServerConfigurationManager.respawnPlayer}. All work
 * runs on rare events (setting a spawn, respawning); nothing ticks.
 */
public final class RespawnHistory {
    /** Set while the respawn code itself rewrites the spawn point, so that write is not recorded as a new point. */
    private static boolean suppressRecording;

    private RespawnHistory() {
    }

    public static boolean isEnabled() {
        return RespawnHistoryConfig.enableModule;
    }

    /** Called at the start of every {@code setSpawnChunk} on a player. */
    public static void onSpawnSet(EntityPlayer player, ChunkCoordinates coordinates, boolean forced, int dimension) {
        if (suppressRecording || coordinates == null || !(player instanceof EntityPlayerMP)
                || player instanceof FakePlayer || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        Block block = null;
        WorldServer world = DimensionManager.getWorld(dimension);
        if (!forced) {
            if (world != null && world.blockExists(coordinates.posX, coordinates.posY, coordinates.posZ)) {
                block = world.getBlock(coordinates.posX, coordinates.posY, coordinates.posZ);
            }
        }
        RespawnHistoryData.get().record(player.getUniqueID(), new RespawnPoint(dimension, coordinates.posX,
                coordinates.posY, coordinates.posZ, forced, block,
                world == null ? 0L : world.getTotalWorldTime()));
    }

    /**
     * Picks the dimension a dying player respawns in and sets that dimension's spawn point to the newest remembered
     * point that still works. Points whose block changed are forgotten. When none works, the target dimension's spawn
     * is cleared so vanilla falls back to the world spawn instead of a wet or blocked bed.
     */
    public static int resolve(EntityPlayerMP player, int requestedDimension) {
        RespawnHistoryData data = RespawnHistoryData.get();
        ArrayList<RespawnPoint> history = data.history(player.getUniqueID());
        if (history == null) {
            return requestedDimension;
        }
        MinecraftServer server = MinecraftServer.getServer();
        for (int i = 0; i < history.size(); i++) {
            RespawnPoint point = history.get(i);
            WorldServer world = server.worldServerForDimension(point.dimension);
            if (world == null || !world.provider.canRespawnHere()) {
                continue;
            }
            ChunkCoordinates coordinates = point.coordinates();
            if (!point.forced) {
                world.theChunkProviderServer.loadChunk(point.x >> 4, point.z >> 4);
                Block block = world.getBlock(point.x, point.y, point.z);
                if (point.block != null && !sameRespawnBlock(point.block, block)) {
                    data.remove(player.getUniqueID(), point);
                    i--;
                    continue;
                }
                if (!block.isBed(world, point.x, point.y, point.z, player)
                        || WetBeds.blocksRespawn(world, point.x, point.y, point.z, block, point.setTime, player)) {
                    continue;
                }
            }
            if (EntityPlayer.verifyRespawnCoordinates(world, coordinates, point.forced) == null) {
                continue;
            }
            setSpawnQuietly(player, coordinates, point.forced, point.dimension);
            if (!point.forced) {
                WetBeds.onRespawnedAt(world, point.x, point.y, point.z, world.getBlock(point.x, point.y, point.z));
            }
            return point.dimension;
        }
        setSpawnQuietly(player, null, false, respawnDimension(server, player, requestedDimension));
        return requestedDimension;
    }

    /**
     * Whether the block is still the one the point was set on. A campfire swaps between its lit and unlit blocks, so
     * any campfire of the same type counts: an unlit one is skipped (not a bed) but remembered until it is relit.
     */
    private static boolean sameRespawnBlock(Block recorded, Block current) {
        if (recorded == current) {
            return true;
        }
        return recorded instanceof BlockCampfire && current instanceof BlockCampfire
                && ((BlockCampfire) recorded).getTypeIndex() == ((BlockCampfire) current).getTypeIndex();
    }

    /** Vanilla's choice of respawn dimension in {@code respawnPlayer}. */
    private static int respawnDimension(MinecraftServer server, EntityPlayerMP player, int dimension) {
        WorldServer world = server.worldServerForDimension(dimension);
        if (world == null) {
            return 0;
        }
        return world.provider.canRespawnHere() ? dimension : world.provider.getRespawnDimension(player);
    }

    /** Writes the vanilla spawn point without recording it as a newly set point. */
    public static void setSpawnQuietly(EntityPlayer player, ChunkCoordinates coordinates, boolean forced, int dimension) {
        boolean previous = suppressRecording;
        suppressRecording = true;
        try {
            player.setSpawnChunk(coordinates, forced, dimension);
        } finally {
            suppressRecording = previous;
        }
    }
}

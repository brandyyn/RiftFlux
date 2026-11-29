package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Chunk-level "how close is the nearest player" map for each world, rebuilt every few ticks from player positions.
 * Lets every mob answer the question with one hash lookup instead of looping over every player, so the cost scales
 * with the number of mobs rather than mobs times players. Server thread only.
 */
public final class PlayerProximityZones {
    /** No player in the dimension. */
    public static final int NO_PLAYERS = -1;
    /** Within the despawn-protection radius of a player's chunk (see {@link #protectRadius()}). */
    public static final int NEAR = 0;
    /** Within the protection radius plus {@link #RANDOM_BAND_CHUNKS}: random despawn, as vanilla's 32-128 block band. */
    public static final int MID = 1;
    public static final int FAR = 2;

    /** Width of the random-despawn band beyond the protection radius, matching vanilla's 2-to-8-chunk band. */
    private static final int RANDOM_BAND_CHUNKS = 6;
    private static final int REBUILD_INTERVAL = 16;

    private static final Reference2ObjectOpenHashMap<World, Zones> ZONES = new Reference2ObjectOpenHashMap<World, Zones>();

    private PlayerProximityZones() {
    }

    /**
     * Whether natural spawning should skip this chunk because a player is within MobSpawnMinPlayerChunkDistance
     * chunks of it. One lookup; the blocked chunks are marked only when a player changes chunk.
     */
    public static boolean isSpawnBlocked(World world, int chunkX, int chunkZ) {
        Zones zones = current(world);
        return zones.anyPlayers && zones.spawnBlocked.contains(((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL));
    }

    public static int zoneAt(World world, int chunkX, int chunkZ) {
        Zones zones = current(world);
        if (!zones.anyPlayers) {
            return NO_PLAYERS;
        }
        long key = ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
        return zones.near.contains(key) ? NEAR : zones.mid.contains(key) ? MID : FAR;
    }

    private static Zones current(World world) {
        Zones zones = ZONES.get(world);
        if (zones == null) {
            zones = new Zones();
            ZONES.put(world, zones);
        }
        long tick = world.getTotalWorldTime();
        if (tick - zones.builtTick >= REBUILD_INTERVAL || tick < zones.builtTick) {
            zones.rebuild(world, tick);
        }
        return zones;
    }

    /**
     * Chunks around a player where mobs never despawn: MobDespawnProtectMaxChunks, lowered to the server view distance
     * when MobDespawnProtectMatchViewDistance is on (the integrated server follows the client render distance).
     */
    private static int protectRadius() {
        int radius = ModConfig.mobDespawnProtectMaxChunks;
        MinecraftServer server = MinecraftServer.getServer();
        if (ModConfig.mobDespawnProtectMatchViewDistance && server != null && server.getConfigurationManager() != null) {
            radius = Math.min(radius, server.getConfigurationManager().getViewDistance());
        }
        return Math.max(1, radius);
    }

    /** Drops a world's map when it unloads. */
    public static void forget(World world) {
        ZONES.remove(world);
    }

    private static final class Zones {
        private final LongOpenHashSet near = new LongOpenHashSet();
        private final LongOpenHashSet mid = new LongOpenHashSet();
        private final LongOpenHashSet spawnBlocked = new LongOpenHashSet();
        private final HashSet2D playerChunks = new HashSet2D();
        private long builtTick = Long.MIN_VALUE / 2;
        private boolean anyPlayers;

        /** Player chunk positions the map was last built from; unchanged positions skip the rebuild. */
        private long[] builtFrom = new long[0];

        /** Protection radius the map was last built with; a view-distance change forces a rebuild. */
        private int builtNearChunks = -1;
        private int builtBlockRadius = Integer.MIN_VALUE;

        private void rebuild(World world, long tick) {
            this.builtTick = tick;
            List<EntityPlayer> players = world.playerEntities;
            int size = players.size();
            int nearChunks = protectRadius();
            int blockRadius = ModConfig.mobSpawnMinPlayerChunkDistance;
            boolean radiusChanged = nearChunks != this.builtNearChunks || blockRadius != this.builtBlockRadius;
            this.builtNearChunks = nearChunks;
            this.builtBlockRadius = blockRadius;
            int midChunks = nearChunks + RANDOM_BAND_CHUNKS;
            if (!this.positionsChanged(players, size) && !radiusChanged) {
                return;
            }
            this.near.clear();
            this.mid.clear();
            this.spawnBlocked.clear();
            this.playerChunks.clear();
            this.anyPlayers = size > 0;
            for (int i = 0; i < size; i++) {
                long playerChunk = this.builtFrom[i];
                int cx = (int) (playerChunk >> 32);
                int cz = (int) playerChunk;
                // Every player in the same chunk contributes identical zones.
                if (!this.playerChunks.add(cx, cz)) {
                    continue;
                }
                for (int dx = -midChunks; dx <= midChunks; dx++) {
                    for (int dz = -midChunks; dz <= midChunks; dz++) {
                        long key = ((long) (cx + dx) << 32) | ((cz + dz) & 0xFFFFFFFFL);
                        this.mid.add(key);
                        if (Math.abs(dx) <= nearChunks && Math.abs(dz) <= nearChunks) {
                            this.near.add(key);
                        }
                        if (Math.abs(dx) <= blockRadius && Math.abs(dz) <= blockRadius) {
                            this.spawnBlocked.add(key);
                        }
                    }
                }
            }
        }

        /** Records the players' current chunks and reports whether any differ from the last build. */
        private boolean positionsChanged(List<EntityPlayer> players, int size) {
            boolean changed = this.builtFrom.length != size;
            if (changed) {
                this.builtFrom = new long[size];
            }
            for (int i = 0; i < size; i++) {
                EntityPlayer player = players.get(i);
                long playerChunk = ((long) (MathHelper.floor_double(player.posX) >> 4) << 32)
                        | ((MathHelper.floor_double(player.posZ) >> 4) & 0xFFFFFFFFL);
                if (this.builtFrom[i] != playerChunk) {
                    this.builtFrom[i] = playerChunk;
                    changed = true;
                }
            }
            return changed;
        }
    }
}

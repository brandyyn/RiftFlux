package com.voidsrift.riftflux.respawnhistory;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap3D;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;

/**
 * Respawn histories per player UUID, newest first, in the global map storage. Alongside them it keeps an index of
 * every non-forced point by dimension and position with the players that own it, rebuilt on load and kept in step with
 * every change, so per-dimension work (rain on beds) visits only remembered points.
 */
public final class RespawnHistoryData extends WorldSavedData {
    private static final String DATA_ID = "RiftFluxRespawnHistory";
    private static final String PLAYERS = "Players";
    private static final String UUID_MOST = "UUIDMost";
    private static final String UUID_LEAST = "UUIDLeast";
    private static final String POINTS = "Points";

    private final Map<UUID, ArrayList<RespawnPoint>> histories = new Object2ObjectOpenHashMap<UUID, ArrayList<RespawnPoint>>();
    private final Int2ObjectOpenHashMap<HashMap3D<IndexedPoint>> pointsByDimension =
            new Int2ObjectOpenHashMap<HashMap3D<IndexedPoint>>();
    /** Indexed positions per chunk, so a chunk load can be rejected with one lookup. */
    private final Int2ObjectOpenHashMap<Long2IntOpenHashMap> chunkCounts = new Int2ObjectOpenHashMap<Long2IntOpenHashMap>();

    public RespawnHistoryData() {
        super(DATA_ID);
    }

    public RespawnHistoryData(String name) {
        super(name);
    }

    public static RespawnHistoryData get() {
        WorldServer overworld = MinecraftServer.getServer().worldServerForDimension(0);
        RespawnHistoryData data = (RespawnHistoryData) overworld.mapStorage.loadData(RespawnHistoryData.class, DATA_ID);
        if (data == null) {
            data = new RespawnHistoryData();
            overworld.mapStorage.setData(DATA_ID, data);
        }
        return data;
    }

    /** Newest first; null when the player has none. Callers must not modify it. */
    ArrayList<RespawnPoint> history(UUID player) {
        return histories.get(player);
    }

    /** Remembered positions in a dimension with their owners; null when there are none. Callers must not modify it. */
    public HashMap3D<IndexedPoint> points(int dimension) {
        return pointsByDimension.get(dimension);
    }

    /** Whether any remembered position lies in this chunk. */
    public boolean hasPointsInChunk(int dimension, int chunkX, int chunkZ) {
        Long2IntOpenHashMap counts = chunkCounts.get(dimension);
        return counts != null && counts.get(chunkKey(chunkX, chunkZ)) > 0;
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    /** Moves an existing point for the same place to the front, or adds a new one and drops the oldest past the limit. */
    void record(UUID player, RespawnPoint point) {
        ArrayList<RespawnPoint> history = histories.get(player);
        if (history == null) {
            history = new ArrayList<RespawnPoint>(RespawnHistoryConfig.maxPoints + 1);
            histories.put(player, history);
        }
        for (int i = 0; i < history.size(); i++) {
            RespawnPoint existing = history.get(i);
            if (existing.samePlace(point.dimension, point.x, point.y, point.z)) {
                history.remove(i);
                unindex(player, existing);
                break;
            }
        }
        history.add(0, point);
        index(player, point);
        while (history.size() > RespawnHistoryConfig.maxPoints) {
            unindex(player, history.remove(history.size() - 1));
        }
        markDirty();
    }

    void remove(UUID player, RespawnPoint point) {
        ArrayList<RespawnPoint> history = histories.get(player);
        if (history != null && history.remove(point)) {
            unindex(player, point);
            if (history.isEmpty()) {
                histories.remove(player);
            }
            markDirty();
        }
    }

    private void index(UUID player, RespawnPoint point) {
        if (point.forced) {
            return;
        }
        HashMap3D<IndexedPoint> points = pointsByDimension.get(point.dimension);
        if (points == null) {
            points = new HashMap3D<IndexedPoint>();
            pointsByDimension.put(point.dimension, points);
        }
        IndexedPoint indexed = points.get(point.x, point.y, point.z);
        if (indexed == null) {
            indexed = new IndexedPoint();
            points.put(point.x, point.y, point.z, indexed);
            Long2IntOpenHashMap counts = chunkCounts.get(point.dimension);
            if (counts == null) {
                counts = new Long2IntOpenHashMap();
                chunkCounts.put(point.dimension, counts);
            }
            counts.addTo(chunkKey(point.x >> 4, point.z >> 4), 1);
        }
        if (!indexed.owners.contains(player)) {
            indexed.owners.add(player);
        }
        indexed.since = Math.min(indexed.since, point.setTime);
    }

    private void unindex(UUID player, RespawnPoint point) {
        if (point.forced) {
            return;
        }
        HashMap3D<IndexedPoint> points = pointsByDimension.get(point.dimension);
        IndexedPoint indexed = points == null ? null : points.get(point.x, point.y, point.z);
        if (indexed == null || !indexed.owners.remove(player)) {
            return;
        }
        if (!indexed.owners.isEmpty()) {
            return;
        }
        points.remove(point.x, point.y, point.z);
        if (points.isEmpty()) {
            pointsByDimension.remove(point.dimension);
        }
        Long2IntOpenHashMap counts = chunkCounts.get(point.dimension);
        if (counts != null) {
            long key = chunkKey(point.x >> 4, point.z >> 4);
            if (counts.addTo(key, -1) <= 1) {
                counts.remove(key);
                if (counts.isEmpty()) {
                    chunkCounts.remove(point.dimension);
                }
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        histories.clear();
        pointsByDimension.clear();
        chunkCounts.clear();
        NBTTagList players = tag.getTagList(PLAYERS, Constants.NBT.TAG_COMPOUND);
        for (int p = 0; p < players.tagCount(); p++) {
            NBTTagCompound playerTag = players.getCompoundTagAt(p);
            UUID player = new UUID(playerTag.getLong(UUID_MOST), playerTag.getLong(UUID_LEAST));
            NBTTagList points = playerTag.getTagList(POINTS, Constants.NBT.TAG_COMPOUND);
            ArrayList<RespawnPoint> history = new ArrayList<RespawnPoint>(RespawnHistoryConfig.maxPoints + 1);
            for (int i = 0; i < points.tagCount() && history.size() < RespawnHistoryConfig.maxPoints; i++) {
                RespawnPoint point = RespawnPoint.load(points.getCompoundTagAt(i));
                if (point != null) {
                    history.add(point);
                    index(player, point);
                }
            }
            if (!history.isEmpty()) {
                histories.put(player, history);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList players = new NBTTagList();
        for (Map.Entry<UUID, ArrayList<RespawnPoint>> entry : histories.entrySet()) {
            NBTTagCompound playerTag = new NBTTagCompound();
            playerTag.setLong(UUID_MOST, entry.getKey().getMostSignificantBits());
            playerTag.setLong(UUID_LEAST, entry.getKey().getLeastSignificantBits());
            NBTTagList points = new NBTTagList();
            for (RespawnPoint point : entry.getValue()) {
                points.appendTag(point.save());
            }
            playerTag.setTag(POINTS, points);
            players.appendTag(playerTag);
        }
        tag.setTag(PLAYERS, players);
    }
}

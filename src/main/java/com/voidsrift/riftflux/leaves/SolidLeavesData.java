package com.voidsrift.riftflux.leaves;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import com.gtnewhorizon.gtnhlib.space.XYZAddressable;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

import java.util.Iterator;

/**
 * Leaf blocks made solid with Magic Powder, grouped by chunk so a chunk's entries can be synced to watching clients.
 * The server copy is saved per world; the client keeps an unsaved copy filled by MsgSyncSolidLeaves.
 */
public final class SolidLeavesData extends WorldSavedData {
    private static final String DATA_NAME = "riftflux_solid_leaves";
    private static final String NBT_CHUNKS = "Chunks";
    private static final String NBT_BLOCKS = "Blocks";

    private final Long2ObjectOpenHashMap<HashSet3D> blocksByChunk = new Long2ObjectOpenHashMap<HashSet3D>();

    public SolidLeavesData() {
        super(DATA_NAME);
    }

    public SolidLeavesData(String name) {
        super(name);
    }

    static SolidLeavesData load(World world) {
        MapStorage storage = world.perWorldStorage != null ? world.perWorldStorage : world.mapStorage;
        SolidLeavesData data = (SolidLeavesData) storage.loadData(SolidLeavesData.class, DATA_NAME);
        if (data == null) {
            data = new SolidLeavesData();
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public boolean isEmpty() {
        return blocksByChunk.isEmpty();
    }

    public boolean contains(int x, int y, int z) {
        HashSet3D blocks = blocksByChunk.get(chunkKey(x >> 4, z >> 4));
        return blocks != null && blocks.contains(x, y, z);
    }

    public boolean add(int x, int y, int z) {
        long key = chunkKey(x >> 4, z >> 4);
        HashSet3D blocks = blocksByChunk.get(key);
        if (blocks == null) {
            blocks = new HashSet3D();
            blocksByChunk.put(key, blocks);
        }
        boolean changed = blocks.add(x, y, z);
        if (changed) markDirty();
        return changed;
    }

    public boolean remove(int x, int y, int z) {
        long key = chunkKey(x >> 4, z >> 4);
        HashSet3D blocks = blocksByChunk.get(key);
        if (blocks == null || !blocks.remove(x, y, z)) return false;
        if (blocks.isEmpty()) blocksByChunk.remove(key);
        markDirty();
        return true;
    }

    /** Replaces one chunk's entries (client sync). An empty array clears the chunk. */
    public void setChunk(int chunkX, int chunkZ, int[] coordinates) {
        long key = chunkKey(chunkX, chunkZ);
        if (coordinates.length < 3) {
            blocksByChunk.remove(key);
            return;
        }
        HashSet3D blocks = new HashSet3D();
        for (int i = 0; i + 2 < coordinates.length; i += 3) {
            blocks.add(coordinates[i], coordinates[i + 1], coordinates[i + 2]);
        }
        blocksByChunk.put(key, blocks);
    }

    public void clearChunk(int chunkX, int chunkZ) {
        blocksByChunk.remove(chunkKey(chunkX, chunkZ));
    }

    /** x, y, z triples for one chunk, or null when it has none. */
    public int[] chunkCoordinates(int chunkX, int chunkZ) {
        HashSet3D blocks = blocksByChunk.get(chunkKey(chunkX, chunkZ));
        return blocks == null || blocks.isEmpty() ? null : coordinates(blocks);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        blocksByChunk.clear();
        NBTTagList chunks = compound.getTagList(NBT_CHUNKS, 10);
        for (int i = 0; i < chunks.tagCount(); i++) {
            int[] values = chunks.getCompoundTagAt(i).getIntArray(NBT_BLOCKS);
            for (int j = 0; j + 2 < values.length; j += 3) {
                int x = values[j];
                int z = values[j + 2];
                long key = chunkKey(x >> 4, z >> 4);
                HashSet3D blocks = blocksByChunk.get(key);
                if (blocks == null) {
                    blocks = new HashSet3D();
                    blocksByChunk.put(key, blocks);
                }
                blocks.add(x, values[j + 1], z);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        NBTTagList chunks = new NBTTagList();
        for (Long2ObjectMap.Entry<HashSet3D> entry : Long2ObjectMaps.fastIterable(blocksByChunk)) {
            NBTTagCompound chunk = new NBTTagCompound();
            chunk.setIntArray(NBT_BLOCKS, coordinates(entry.getValue()));
            chunks.appendTag(chunk);
        }
        compound.setTag(NBT_CHUNKS, chunks);
    }

    private static int[] coordinates(HashSet3D blocks) {
        int[] result = new int[blocks.size() * 3];
        int index = 0;
        Iterator<XYZAddressable> iterator = blocks.fastIterator();
        while (iterator.hasNext()) {
            XYZAddressable position = iterator.next();
            result[index++] = position.getX();
            result[index++] = position.getY();
            result[index++] = position.getZ();
        }
        return result;
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
    }
}

package com.voidsrift.riftflux.legendgear;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import com.gtnewhorizon.gtnhlib.space.XYZAddressable;
import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

import java.util.Iterator;
import java.util.Random;

public final class StarryBlockData extends WorldSavedData {
    private static final String DATA_NAME = "riftflux_starry_blocks";
    private static final String NBT_BLOCKS = "Blocks";
    private static final String NBT_TINTS = "Tints";
    private static final String NBT_EXPIRATIONS = "Expirations";
    private static final String NBT_SPARKLE_BLOCKS = "SparkleBlocks";
    private static final String NBT_SPARKLE_TINTS = "SparkleTints";
    private static final String NBT_SPARKLE_SEEDS = "SparkleSeeds";
    public static final int NO_TINT = -1;
    public static final int NO_VISUAL_SEED = -1;
    public static final long NO_EXPIRATION = -1L;

    private final Long2ObjectOpenHashMap<HashSet3D> blocksByChunk =
            new Long2ObjectOpenHashMap<HashSet3D>();
    private final Long2ObjectOpenHashMap<Long2IntOpenHashMap> tintsByChunk =
            new Long2ObjectOpenHashMap<Long2IntOpenHashMap>();
    private final Long2ObjectOpenHashMap<Long2LongOpenHashMap> expirationsByChunk =
            new Long2ObjectOpenHashMap<Long2LongOpenHashMap>();
    private final Long2ObjectOpenHashMap<HashSet3D> sparkleBlocksByChunk =
            new Long2ObjectOpenHashMap<HashSet3D>();
    private final Long2ObjectOpenHashMap<Long2IntOpenHashMap> sparkleTintsByChunk =
            new Long2ObjectOpenHashMap<Long2IntOpenHashMap>();
    private final Long2ObjectOpenHashMap<Long2IntOpenHashMap> sparkleSeedsByChunk =
            new Long2ObjectOpenHashMap<Long2IntOpenHashMap>();

    public StarryBlockData() {
        this(DATA_NAME);
    }

    public StarryBlockData(String name) {
        super(name);
    }

    public static StarryBlockData get(World world) {
        MapStorage storage = world.perWorldStorage != null ? world.perWorldStorage : world.mapStorage;
        StarryBlockData data = (StarryBlockData) storage.loadData(StarryBlockData.class, DATA_NAME);
        if (data == null) {
            data = new StarryBlockData();
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public boolean contains(int x, int y, int z) {
        HashSet3D chunkBlocks = this.blocksByChunk.get(chunkKey(x >> 4, z >> 4));
        return chunkBlocks != null && chunkBlocks.contains(x, y, z);
    }

    public boolean add(int x, int y, int z) {
        long chunkKey = chunkKey(x >> 4, z >> 4);
        HashSet3D chunkBlocks = this.blocksByChunk.get(chunkKey);
        if (chunkBlocks == null) {
            chunkBlocks = new HashSet3D();
            this.blocksByChunk.put(chunkKey, chunkBlocks);
        }
        boolean changed = chunkBlocks.add(x, y, z);
        if (changed) {
            this.markDirty();
        }
        return changed;
    }

    public boolean remove(int x, int y, int z) {
        long chunkKey = chunkKey(x >> 4, z >> 4);
        HashSet3D chunkBlocks = this.blocksByChunk.get(chunkKey);
        boolean changed = chunkBlocks != null && chunkBlocks.remove(x, y, z);
        if (chunkBlocks != null && chunkBlocks.isEmpty()) {
            this.blocksByChunk.remove(chunkKey);
        }

        Long2IntOpenHashMap chunkTints = this.tintsByChunk.get(chunkKey);
        if (chunkTints != null && chunkTints.remove(CoordinatePacker.pack(x, y, z)) != NO_TINT) {
            changed = true;
            if (chunkTints.isEmpty()) {
                this.tintsByChunk.remove(chunkKey);
            }
        }
        Long2LongOpenHashMap chunkExpirations = this.expirationsByChunk.get(chunkKey);
        if (chunkExpirations != null
                && chunkExpirations.remove(CoordinatePacker.pack(x, y, z)) != NO_EXPIRATION) {
            changed = true;
            if (chunkExpirations.isEmpty()) {
                this.expirationsByChunk.remove(chunkKey);
            }
        }
        if (changed) {
            this.markDirty();
        }
        return changed;
    }

    public int getTint(int x, int y, int z) {
        Long2IntOpenHashMap chunkTints = this.tintsByChunk.get(chunkKey(x >> 4, z >> 4));
        return chunkTints == null ? NO_TINT : chunkTints.get(CoordinatePacker.pack(x, y, z));
    }

    public long getExpiration(int x, int y, int z) {
        Long2LongOpenHashMap chunkExpirations = this.expirationsByChunk.get(chunkKey(x >> 4, z >> 4));
        return chunkExpirations == null
                ? NO_EXPIRATION
                : chunkExpirations.get(CoordinatePacker.pack(x, y, z));
    }

    public boolean setExpiration(int x, int y, int z, long expiration) {
        long chunkKey = chunkKey(x >> 4, z >> 4);
        long position = CoordinatePacker.pack(x, y, z);
        if (expiration < 0L) {
            Long2LongOpenHashMap chunkExpirations = this.expirationsByChunk.get(chunkKey);
            if (chunkExpirations == null
                    || chunkExpirations.remove(position) == NO_EXPIRATION) {
                return false;
            }
            if (chunkExpirations.isEmpty()) {
                this.expirationsByChunk.remove(chunkKey);
            }
            this.markDirty();
            return true;
        }

        Long2LongOpenHashMap chunkExpirations = this.expirationsByChunk.get(chunkKey);
        if (chunkExpirations == null) {
            chunkExpirations = newExpirationMap();
            this.expirationsByChunk.put(chunkKey, chunkExpirations);
        }
        if (chunkExpirations.get(position) == expiration) {
            return false;
        }
        chunkExpirations.put(position, expiration);
        this.markDirty();
        return true;
    }

    public LongArrayList getExpiredBlocks(long worldTime) {
        if (this.expirationsByChunk.isEmpty()) {
            return null;
        }
        LongArrayList expired = null;
        for (Long2LongOpenHashMap chunkExpirations : this.expirationsByChunk.values()) {
            for (Long2LongMap.Entry entry : Long2LongMaps.fastIterable(chunkExpirations)) {
                if (entry.getLongValue() <= worldTime) {
                    if (expired == null) {
                        expired = new LongArrayList();
                    }
                    expired.add(entry.getLongKey());
                }
            }
        }
        return expired;
    }

    public boolean setTint(int x, int y, int z, int color) {
        color &= 0xFFFFFF;
        long chunkKey = chunkKey(x >> 4, z >> 4);
        Long2IntOpenHashMap chunkTints = this.tintsByChunk.get(chunkKey);
        if (chunkTints == null) {
            chunkTints = newTintMap();
            this.tintsByChunk.put(chunkKey, chunkTints);
        }
        long position = CoordinatePacker.pack(x, y, z);
        if (chunkTints.get(position) == color) {
            return false;
        }
        chunkTints.put(position, color);
        this.markDirty();
        return true;
    }

    public boolean clearTint(int x, int y, int z) {
        long chunkKey = chunkKey(x >> 4, z >> 4);
        Long2IntOpenHashMap chunkTints = this.tintsByChunk.get(chunkKey);
        if (chunkTints == null || chunkTints.remove(CoordinatePacker.pack(x, y, z)) == NO_TINT) {
            return false;
        }
        if (chunkTints.isEmpty()) {
            this.tintsByChunk.remove(chunkKey);
        }
        this.markDirty();
        return true;
    }

    public boolean containsSparkle(int x, int y, int z) {
        HashSet3D blocks = this.sparkleBlocksByChunk.get(chunkKey(x >> 4, z >> 4));
        return blocks != null && blocks.contains(x, y, z);
    }

    public boolean addSparkle(int x, int y, int z, int visualSeed) {
        long key = chunkKey(x >> 4, z >> 4);
        HashSet3D blocks = this.sparkleBlocksByChunk.get(key);
        if (blocks == null) {
            blocks = new HashSet3D();
            this.sparkleBlocksByChunk.put(key, blocks);
        }
        boolean changed = blocks.add(x, y, z);
        if (changed) {
            Long2IntOpenHashMap seeds = this.sparkleSeedsByChunk.get(key);
            if (seeds == null) {
                seeds = newValueMap(NO_VISUAL_SEED);
                this.sparkleSeedsByChunk.put(key, seeds);
            }
            seeds.put(CoordinatePacker.pack(x, y, z), visualSeed & 15);
            this.markDirty();
        }
        return changed;
    }

    public int getSparkleVisualSeed(int x, int y, int z) {
        Long2IntOpenHashMap seeds = this.sparkleSeedsByChunk.get(chunkKey(x >> 4, z >> 4));
        return seeds == null ? NO_VISUAL_SEED : seeds.get(CoordinatePacker.pack(x, y, z));
    }

    public boolean removeSparkle(int x, int y, int z) {
        long key = chunkKey(x >> 4, z >> 4);
        HashSet3D blocks = this.sparkleBlocksByChunk.get(key);
        boolean changed = blocks != null && blocks.remove(x, y, z);
        if (blocks != null && blocks.isEmpty()) this.sparkleBlocksByChunk.remove(key);
        Long2IntOpenHashMap tints = this.sparkleTintsByChunk.get(key);
        if (tints != null && tints.remove(CoordinatePacker.pack(x, y, z)) != NO_TINT) changed = true;
        if (tints != null && tints.isEmpty()) this.sparkleTintsByChunk.remove(key);
        Long2IntOpenHashMap seeds = this.sparkleSeedsByChunk.get(key);
        if (seeds != null && seeds.remove(CoordinatePacker.pack(x, y, z)) != NO_VISUAL_SEED) changed = true;
        if (seeds != null && seeds.isEmpty()) this.sparkleSeedsByChunk.remove(key);
        if (changed) this.markDirty();
        return changed;
    }

    public int getSparkleTint(int x, int y, int z) {
        Long2IntOpenHashMap tints = this.sparkleTintsByChunk.get(chunkKey(x >> 4, z >> 4));
        return tints == null ? NO_TINT : tints.get(CoordinatePacker.pack(x, y, z));
    }

    public boolean setSparkleTint(int x, int y, int z, int color) {
        long key = chunkKey(x >> 4, z >> 4);
        Long2IntOpenHashMap tints = this.sparkleTintsByChunk.get(key);
        if (tints == null) {
            tints = newTintMap();
            this.sparkleTintsByChunk.put(key, tints);
        }
        long position = CoordinatePacker.pack(x, y, z);
        color &= 0xFFFFFF;
        if (tints.get(position) == color) return false;
        tints.put(position, color);
        this.markDirty();
        return true;
    }

    public boolean clearSparkleTint(int x, int y, int z) {
        long key = chunkKey(x >> 4, z >> 4);
        Long2IntOpenHashMap tints = this.sparkleTintsByChunk.get(key);
        if (tints == null || tints.remove(CoordinatePacker.pack(x, y, z)) == NO_TINT) return false;
        if (tints.isEmpty()) this.sparkleTintsByChunk.remove(key);
        this.markDirty();
        return true;
    }

    public int[] getSparkleChunkCoordinates(int chunkX, int chunkZ) {
        return getCoordinates(this.sparkleBlocksByChunk.get(chunkKey(chunkX, chunkZ)));
    }

    public int[] getSparkleChunkTintCoordinates(int chunkX, int chunkZ) {
        return getTintCoordinates(this.sparkleTintsByChunk.get(chunkKey(chunkX, chunkZ)));
    }

    public int[] getSparkleChunkSeedCoordinates(int chunkX, int chunkZ) {
        return getValueCoordinates(this.sparkleSeedsByChunk.get(chunkKey(chunkX, chunkZ)));
    }

    public int[] getChunkCoordinates(int chunkX, int chunkZ) {
        HashSet3D chunkBlocks = this.blocksByChunk.get(chunkKey(chunkX, chunkZ));
        if (chunkBlocks == null || chunkBlocks.isEmpty()) {
            return new int[0];
        }
        int[] coordinates = new int[chunkBlocks.size() * 3];
        int index = 0;
        Iterator<XYZAddressable> iterator = chunkBlocks.fastIterator();
        while (iterator.hasNext()) {
            XYZAddressable position = iterator.next();
            coordinates[index++] = position.getX();
            coordinates[index++] = position.getY();
            coordinates[index++] = position.getZ();
        }
        return coordinates;
    }

    public int[] getChunkTintCoordinates(int chunkX, int chunkZ) {
        Long2IntOpenHashMap chunkTints = this.tintsByChunk.get(chunkKey(chunkX, chunkZ));
        if (chunkTints == null || chunkTints.isEmpty()) {
            return new int[0];
        }
        int[] coordinates = new int[chunkTints.size() * 4];
        int index = 0;
        for (Long2IntMap.Entry entry : Long2IntMaps.fastIterable(chunkTints)) {
            long position = entry.getLongKey();
            coordinates[index++] = CoordinatePacker.unpackX(position);
            coordinates[index++] = CoordinatePacker.unpackY(position);
            coordinates[index++] = CoordinatePacker.unpackZ(position);
            coordinates[index++] = entry.getIntValue();
        }
        return coordinates;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        this.blocksByChunk.clear();
        this.tintsByChunk.clear();
        this.expirationsByChunk.clear();
        this.sparkleBlocksByChunk.clear();
        this.sparkleTintsByChunk.clear();
        this.sparkleSeedsByChunk.clear();
        NBTTagList blocks = compound.getTagList(NBT_BLOCKS, 10);
        for (int i = 0; i < blocks.tagCount(); i++) {
            NBTTagCompound position = blocks.getCompoundTagAt(i);
            int x = position.getInteger("X");
            int y = position.getInteger("Y");
            int z = position.getInteger("Z");
            long chunkKey = chunkKey(x >> 4, z >> 4);
            HashSet3D chunkBlocks = this.blocksByChunk.get(chunkKey);
            if (chunkBlocks == null) {
                chunkBlocks = new HashSet3D();
                this.blocksByChunk.put(chunkKey, chunkBlocks);
            }
            chunkBlocks.add(x, y, z);
        }

        NBTTagList tints = compound.getTagList(NBT_TINTS, 10);
        for (int i = 0; i < tints.tagCount(); i++) {
            NBTTagCompound tint = tints.getCompoundTagAt(i);
            int x = tint.getInteger("X");
            int y = tint.getInteger("Y");
            int z = tint.getInteger("Z");
            long chunkKey = chunkKey(x >> 4, z >> 4);
            Long2IntOpenHashMap chunkTints = this.tintsByChunk.get(chunkKey);
            if (chunkTints == null) {
                chunkTints = newTintMap();
                this.tintsByChunk.put(chunkKey, chunkTints);
            }
            chunkTints.put(CoordinatePacker.pack(x, y, z), tint.getInteger("Color") & 0xFFFFFF);
        }
        readExpirations(compound.getTagList(NBT_EXPIRATIONS, 10), this.expirationsByChunk);
        readBlocks(compound.getTagList(NBT_SPARKLE_BLOCKS, 10), this.sparkleBlocksByChunk);
        readTints(compound.getTagList(NBT_SPARKLE_TINTS, 10), this.sparkleTintsByChunk);
        readValues(compound.getTagList(NBT_SPARKLE_SEEDS, 10), this.sparkleSeedsByChunk, "Seed", NO_VISUAL_SEED);
        if (this.assignMissingSparkleSeeds()) this.markDirty();
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        NBTTagList blocks = new NBTTagList();
        for (HashSet3D chunkBlocks : this.blocksByChunk.values()) {
            Iterator<XYZAddressable> iterator = chunkBlocks.fastIterator();
            while (iterator.hasNext()) {
                XYZAddressable position = iterator.next();
                NBTTagCompound block = new NBTTagCompound();
                block.setInteger("X", position.getX());
                block.setInteger("Y", position.getY());
                block.setInteger("Z", position.getZ());
                blocks.appendTag(block);
            }
        }
        compound.setTag(NBT_BLOCKS, blocks);

        NBTTagList tints = new NBTTagList();
        for (Long2IntOpenHashMap chunkTints : this.tintsByChunk.values()) {
            for (Long2IntMap.Entry entry : Long2IntMaps.fastIterable(chunkTints)) {
                long position = entry.getLongKey();
                NBTTagCompound tint = new NBTTagCompound();
                tint.setInteger("X", CoordinatePacker.unpackX(position));
                tint.setInteger("Y", CoordinatePacker.unpackY(position));
                tint.setInteger("Z", CoordinatePacker.unpackZ(position));
                tint.setInteger("Color", entry.getIntValue());
                tints.appendTag(tint);
            }
        }
        compound.setTag(NBT_TINTS, tints);
        compound.setTag(NBT_EXPIRATIONS, writeExpirations(this.expirationsByChunk));
        compound.setTag(NBT_SPARKLE_BLOCKS, writeBlocks(this.sparkleBlocksByChunk));
        compound.setTag(NBT_SPARKLE_TINTS, writeTints(this.sparkleTintsByChunk));
        compound.setTag(NBT_SPARKLE_SEEDS, writeValues(this.sparkleSeedsByChunk, "Seed"));
    }

    private static int[] getCoordinates(HashSet3D blocks) {
        if (blocks == null || blocks.isEmpty()) return new int[0];
        int[] result = new int[blocks.size() * 3];
        int index = 0;
        Iterator<XYZAddressable> iterator = blocks.fastIterator();
        while (iterator.hasNext()) {
            XYZAddressable position = iterator.next();
            result[index++] = position.getX(); result[index++] = position.getY(); result[index++] = position.getZ();
        }
        return result;
    }

    private boolean assignMissingSparkleSeeds() {
        boolean changed = false;
        Random random = new Random();
        for (HashSet3D blocks : this.sparkleBlocksByChunk.values()) {
            Iterator<XYZAddressable> iterator = blocks.fastIterator();
            while (iterator.hasNext()) {
                XYZAddressable position = iterator.next();
                int x = position.getX(), y = position.getY(), z = position.getZ();
                long key = chunkKey(x >> 4, z >> 4);
                Long2IntOpenHashMap seeds = this.sparkleSeedsByChunk.get(key);
                if (seeds == null) {
                    seeds = newValueMap(NO_VISUAL_SEED);
                    this.sparkleSeedsByChunk.put(key, seeds);
                }
                long packed = CoordinatePacker.pack(x, y, z);
                if (seeds.get(packed) == NO_VISUAL_SEED) {
                    seeds.put(packed, random.nextInt(16));
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static int[] getTintCoordinates(Long2IntOpenHashMap tints) {
        if (tints == null || tints.isEmpty()) return new int[0];
        int[] result = new int[tints.size() * 4];
        int index = 0;
        for (Long2IntMap.Entry entry : Long2IntMaps.fastIterable(tints)) {
            long position = entry.getLongKey();
            result[index++] = CoordinatePacker.unpackX(position); result[index++] = CoordinatePacker.unpackY(position);
            result[index++] = CoordinatePacker.unpackZ(position); result[index++] = entry.getIntValue();
        }
        return result;
    }

    private static int[] getValueCoordinates(Long2IntOpenHashMap values) {
        if (values == null || values.isEmpty()) return new int[0];
        int[] result = new int[values.size() * 4];
        int index = 0;
        for (Long2IntMap.Entry entry : Long2IntMaps.fastIterable(values)) {
            long position = entry.getLongKey();
            result[index++] = CoordinatePacker.unpackX(position); result[index++] = CoordinatePacker.unpackY(position);
            result[index++] = CoordinatePacker.unpackZ(position); result[index++] = entry.getIntValue();
        }
        return result;
    }

    private static void readExpirations(
            NBTTagList list,
            Long2ObjectOpenHashMap<Long2LongOpenHashMap> target
    ) {
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int x = tag.getInteger("X");
            int y = tag.getInteger("Y");
            int z = tag.getInteger("Z");
            long chunkKey = chunkKey(x >> 4, z >> 4);
            Long2LongOpenHashMap expirations = target.get(chunkKey);
            if (expirations == null) {
                expirations = newExpirationMap();
                target.put(chunkKey, expirations);
            }
            expirations.put(CoordinatePacker.pack(x, y, z), tag.getLong("ExpiresAt"));
        }
    }

    private static void readBlocks(NBTTagList list, Long2ObjectOpenHashMap<HashSet3D> target) {
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int x = tag.getInteger("X"), y = tag.getInteger("Y"), z = tag.getInteger("Z");
            long key = chunkKey(x >> 4, z >> 4);
            HashSet3D blocks = target.get(key);
            if (blocks == null) { blocks = new HashSet3D(); target.put(key, blocks); }
            blocks.add(x, y, z);
        }
    }

    private static void readTints(NBTTagList list, Long2ObjectOpenHashMap<Long2IntOpenHashMap> target) {
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int x = tag.getInteger("X"), y = tag.getInteger("Y"), z = tag.getInteger("Z");
            long key = chunkKey(x >> 4, z >> 4);
            Long2IntOpenHashMap tints = target.get(key);
            if (tints == null) { tints = newTintMap(); target.put(key, tints); }
            tints.put(CoordinatePacker.pack(x, y, z), tag.getInteger("Color") & 0xFFFFFF);
        }
    }

    private static void readValues(NBTTagList list, Long2ObjectOpenHashMap<Long2IntOpenHashMap> target,
            String valueKey, int defaultValue) {
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int x = tag.getInteger("X"), y = tag.getInteger("Y"), z = tag.getInteger("Z");
            long key = chunkKey(x >> 4, z >> 4);
            Long2IntOpenHashMap values = target.get(key);
            if (values == null) { values = newValueMap(defaultValue); target.put(key, values); }
            values.put(CoordinatePacker.pack(x, y, z), tag.getInteger(valueKey));
        }
    }

    private static NBTTagList writeBlocks(Long2ObjectOpenHashMap<HashSet3D> source) {
        NBTTagList list = new NBTTagList();
        for (HashSet3D blocks : source.values()) {
            Iterator<XYZAddressable> iterator = blocks.fastIterator();
            while (iterator.hasNext()) {
                XYZAddressable position = iterator.next(); NBTTagCompound tag = new NBTTagCompound();
                tag.setInteger("X", position.getX()); tag.setInteger("Y", position.getY()); tag.setInteger("Z", position.getZ()); list.appendTag(tag);
            }
        }
        return list;
    }

    private static NBTTagList writeTints(Long2ObjectOpenHashMap<Long2IntOpenHashMap> source) {
        NBTTagList list = new NBTTagList();
        for (Long2IntOpenHashMap tints : source.values()) for (Long2IntMap.Entry entry : Long2IntMaps.fastIterable(tints)) {
            long position = entry.getLongKey(); NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("X", CoordinatePacker.unpackX(position)); tag.setInteger("Y", CoordinatePacker.unpackY(position));
            tag.setInteger("Z", CoordinatePacker.unpackZ(position)); tag.setInteger("Color", entry.getIntValue()); list.appendTag(tag);
        }
        return list;
    }

    private static NBTTagList writeValues(Long2ObjectOpenHashMap<Long2IntOpenHashMap> source, String valueKey) {
        NBTTagList list = new NBTTagList();
        for (Long2IntOpenHashMap values : source.values()) for (Long2IntMap.Entry entry : Long2IntMaps.fastIterable(values)) {
            long position = entry.getLongKey(); NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("X", CoordinatePacker.unpackX(position)); tag.setInteger("Y", CoordinatePacker.unpackY(position));
            tag.setInteger("Z", CoordinatePacker.unpackZ(position)); tag.setInteger(valueKey, entry.getIntValue()); list.appendTag(tag);
        }
        return list;
    }

    private static NBTTagList writeExpirations(
            Long2ObjectOpenHashMap<Long2LongOpenHashMap> source
    ) {
        NBTTagList list = new NBTTagList();
        for (Long2LongOpenHashMap expirations : source.values()) {
            for (Long2LongMap.Entry entry : Long2LongMaps.fastIterable(expirations)) {
                long position = entry.getLongKey();
                NBTTagCompound tag = new NBTTagCompound();
                tag.setInteger("X", CoordinatePacker.unpackX(position));
                tag.setInteger("Y", CoordinatePacker.unpackY(position));
                tag.setInteger("Z", CoordinatePacker.unpackZ(position));
                tag.setLong("ExpiresAt", entry.getLongValue());
                list.appendTag(tag);
            }
        }
        return list;
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
    }

    private static Long2IntOpenHashMap newTintMap() {
        Long2IntOpenHashMap map = new Long2IntOpenHashMap();
        map.defaultReturnValue(NO_TINT);
        return map;
    }

    private static Long2LongOpenHashMap newExpirationMap() {
        Long2LongOpenHashMap map = new Long2LongOpenHashMap();
        map.defaultReturnValue(NO_EXPIRATION);
        return map;
    }

    private static Long2IntOpenHashMap newValueMap(int defaultValue) {
        Long2IntOpenHashMap map = new Long2IntOpenHashMap();
        map.defaultReturnValue(defaultValue);
        return map;
    }
}

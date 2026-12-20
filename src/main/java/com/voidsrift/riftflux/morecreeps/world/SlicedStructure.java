package com.voidsrift.riftflux.morecreeps.world;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.Map;
import java.util.Random;

/**
 * A structure larger than the area one populating chunk may touch, generated without cascading chunk generation.
 *
 * <p>Starts are rolled deterministically per chunk from the world seed ({@link #rollStart}), so every chunk can tell
 * which structures overlap it without reading the world. When chunk (cx, cz) populates it only writes its population
 * window, the 16 x 16 columns {@code cx*16+8 .. cx*16+23} (and likewise on Z), which vanilla guarantees are inside
 * loaded, generated chunks. The first window of a structure to populate turns its start into a {@link Plan} (for
 * example the ground height), reading only inside that window; the plan is saved per dimension, so every later window
 * builds its slice from the same plan and the structure comes out whole at the configured rarity.</p>
 *
 * <p>Implementations place blocks only inside the window they are given ({@link Window#contains}); a block attached to
 * a neighbour (torch, ladder) should be placed by the window that holds its support, which may be up to one block
 * outside the window (still inside the loaded chunks). No neighbour updates should be sent across the window edge.</p>
 */
public abstract class SlicedStructure {
    private final String id;
    private final long salt;
    /** Footprint relative to the origin, inclusive. */
    private final int minDX;
    private final int minDZ;
    private final int maxDX;
    private final int maxDZ;

    private final Random rollRandom = new Random();
    private final Window window = new Window();

    /**
     * @param id    save key of this structure's plans
     * @param salt  per-structure seed salt so different structures roll independently
     * @param minDX footprint start relative to the origin X (inclusive), and so on; together at most 8 x 8 windows
     */
    protected SlicedStructure(String id, long salt, int minDX, int minDZ, int maxDX, int maxDZ) {
        this.id = id;
        this.salt = salt;
        this.minDX = minDX;
        this.minDZ = minDZ;
        this.maxDX = maxDX;
        this.maxDZ = maxDZ;
        if (windowCount(minDX, maxDX) * windowCount(minDZ, maxDZ) > 64) {
            throw new IllegalArgumentException("Structure " + id + " footprint covers more than 64 population windows");
        }
    }

    private static int windowCount(int min, int max) {
        // An origin anywhere in a chunk shifts the footprint by up to 15 blocks.
        return Math.floorDiv(max - min + 15, 16) + 2;
    }

    /** Whether the structure may generate in this world at all (config switch, dimension rules). */
    protected abstract boolean isEnabled(World world);

    /** Chance (0..1) that a chunk holds a start. */
    protected abstract float getChancePerChunk();

    /**
     * Decides whether chunk (chunkX, chunkZ) holds a start; {@code rand} is seeded from the world seed and the chunk.
     * Must not read blocks (the chunk may not exist). The default rolls {@link #getChancePerChunk()} and puts the origin
     * at a random column of the chunk's population window; {@code out} receives origin X, origin Z. Return false when
     * there is no start (for example the biome at the origin is not allowed).
     */
    protected boolean rollStart(World world, Random rand, int chunkX, int chunkZ, int[] out) {
        if (rand.nextFloat() >= getChancePerChunk()) {
            return false;
        }
        out[0] = (chunkX << 4) + 8 + rand.nextInt(16);
        out[1] = (chunkZ << 4) + 8 + rand.nextInt(16);
        return true;
    }

    /**
     * Called once, from the first population window that overlaps the structure. Reads only inside {@code window};
     * sets {@link Plan#originY} and anything else in {@link Plan#extra}. Return false to cancel this start (no window
     * will build it).
     */
    protected abstract boolean createPlan(World world, Plan plan, Window window);

    /** Places the part of the structure inside {@code window}. */
    protected abstract void placeSlice(World world, Plan plan, Window window);

    /** Called right after a plan was created (announcements, sounds). */
    protected void onPlanCreated(World world, Plan plan) {
    }

    /** Entry point: call from the world generator for every populating chunk. */
    public final void populate(World world, int chunkX, int chunkZ) {
        if (world.isRemote || !isEnabled(world)) {
            return;
        }

        window.set(chunkX, chunkZ);

        // Start chunks whose (origin range + footprint) can reach this window.
        int startMinX = Math.floorDiv(window.minX - 23 - maxDX, 16);
        int startMaxX = Math.floorDiv(window.maxX - 8 - minDX, 16);
        int startMinZ = Math.floorDiv(window.minZ - 23 - maxDZ, 16);
        int startMaxZ = Math.floorDiv(window.maxZ - 8 - minDZ, 16);

        SlicedStructureData data = null;
        int[] origin = new int[2];
        long worldSeed = world.getSeed() ^ salt;

        for (int sx = startMinX; sx <= startMaxX; sx++) {
            for (int sz = startMinZ; sz <= startMaxZ; sz++) {
                if (data == null) {
                    data = SlicedStructureData.get(world);
                }
                long key = chunkKey(sx, sz);
                Plan plan = data.getPlan(id, key);

                if (plan == null) {
                    rollRandom.setSeed((long) sx * 341873128712L + (long) sz * 132897987541L ^ worldSeed);
                    if (!rollStart(world, rollRandom, sx, sz, origin)) {
                        continue;
                    }
                    int ox = origin[0];
                    int oz = origin[1];
                    if (!overlaps(ox, oz)) {
                        continue;
                    }
                    plan = new Plan();
                    plan.startChunkX = sx;
                    plan.startChunkZ = sz;
                    plan.originX = ox;
                    plan.originZ = oz;
                    plan.seed = rollRandom.nextLong();
                    plan.windowMinX = Math.floorDiv(ox + minDX - 8, 16);
                    plan.windowMinZ = Math.floorDiv(oz + minDZ - 8, 16);
                    plan.windowsX = Math.floorDiv(ox + maxDX - 8, 16) - plan.windowMinX + 1;
                    plan.windowsZ = Math.floorDiv(oz + maxDZ - 8, 16) - plan.windowMinZ + 1;
                    plan.cancelled = !createPlan(world, plan, window);
                    data.putPlan(id, key, plan);
                    if (!plan.cancelled) {
                        onPlanCreated(world, plan);
                    }
                } else if (!overlaps(plan.originX, plan.originZ)) {
                    continue;
                }

                if (!plan.cancelled) {
                    placeSlice(world, plan, window);
                }

                int bit = (chunkX - plan.windowMinX) + (chunkZ - plan.windowMinZ) * plan.windowsX;
                plan.placedMask |= 1L << bit;
                if (Long.bitCount(plan.placedMask) >= plan.windowsX * plan.windowsZ) {
                    data.removePlan(id, key);
                }
                data.markDirty();
            }
        }
    }

    /**
     * Builds the whole structure at once with its origin at (originX, originZ), for testing (the /rf mocreeps summon
     * commands). One window covers the entire footprint, so every chunk under it is loaded (generated if needed); the
     * plan is not saved and the configured rarity, biome and dimension rules are ignored. With {@code force} a site the
     * plan rejects (no sand under a pyramid, a castle over water) is built anyway where the plan allows it; returns
     * false when nothing was built.
     */
    public final boolean generateNow(World world, int originX, int originZ, long seed, boolean force) {
        Window full = new Window();
        full.chunkX = originX >> 4;
        full.chunkZ = originZ >> 4;
        full.minX = originX + minDX;
        full.minZ = originZ + minDZ;
        full.maxX = originX + maxDX;
        full.maxZ = originZ + maxDZ;
        for (int cx = full.minX >> 4; cx <= full.maxX >> 4; cx++) {
            for (int cz = full.minZ >> 4; cz <= full.maxZ >> 4; cz++) {
                world.getChunkFromChunkCoords(cx, cz);
            }
        }

        Plan plan = new Plan();
        plan.startChunkX = full.chunkX;
        plan.startChunkZ = full.chunkZ;
        plan.originX = originX;
        plan.originZ = originZ;
        plan.seed = seed;
        if (!createPlan(world, plan, full) && !force) {
            return false;
        }
        onPlanCreated(world, plan);
        placeSlice(world, plan, full);
        return true;
    }

    private boolean overlaps(int ox, int oz) {
        return ox + minDX <= window.maxX && ox + maxDX >= window.minX
                && oz + minDZ <= window.maxZ && oz + maxDZ >= window.minZ;
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    /** The population window of one chunk: the columns it may write. */
    public static final class Window {
        public int chunkX;
        public int chunkZ;
        public int minX;
        public int minZ;
        public int maxX;
        public int maxZ;

        void set(int cx, int cz) {
            chunkX = cx;
            chunkZ = cz;
            minX = (cx << 4) + 8;
            minZ = (cz << 4) + 8;
            maxX = minX + 15;
            maxZ = minZ + 15;
        }

        public boolean contains(int x, int z) {
            return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
        }
    }

    /** One planned structure. */
    public static final class Plan {
        public int startChunkX;
        public int startChunkZ;
        public int originX;
        public int originY;
        public int originZ;
        /** Seed for everything random inside the structure, so every slice rolls the same values. */
        public long seed;
        public boolean cancelled;
        /** Structure-specific planned values. */
        public NBTTagCompound extra = new NBTTagCompound();

        int windowMinX;
        int windowMinZ;
        int windowsX;
        int windowsZ;
        long placedMask;

        NBTTagCompound write() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("SX", startChunkX);
            tag.setInteger("SZ", startChunkZ);
            tag.setInteger("X", originX);
            tag.setInteger("Y", originY);
            tag.setInteger("Z", originZ);
            tag.setLong("Seed", seed);
            tag.setBoolean("Cancelled", cancelled);
            tag.setInteger("WX", windowMinX);
            tag.setInteger("WZ", windowMinZ);
            tag.setInteger("NX", windowsX);
            tag.setInteger("NZ", windowsZ);
            tag.setLong("Placed", placedMask);
            tag.setTag("Extra", extra);
            return tag;
        }

        static Plan read(NBTTagCompound tag) {
            Plan plan = new Plan();
            plan.startChunkX = tag.getInteger("SX");
            plan.startChunkZ = tag.getInteger("SZ");
            plan.originX = tag.getInteger("X");
            plan.originY = tag.getInteger("Y");
            plan.originZ = tag.getInteger("Z");
            plan.seed = tag.getLong("Seed");
            plan.cancelled = tag.getBoolean("Cancelled");
            plan.windowMinX = tag.getInteger("WX");
            plan.windowMinZ = tag.getInteger("WZ");
            plan.windowsX = tag.getInteger("NX");
            plan.windowsZ = tag.getInteger("NZ");
            plan.placedMask = tag.getLong("Placed");
            plan.extra = tag.getCompoundTag("Extra");
            return plan;
        }
    }

    /** Per-dimension store of plans that still have windows left to build. */
    public static final class SlicedStructureData extends WorldSavedData {
        private static final String NAME = "riftflux_morecreeps_structures";

        private final Map<String, Long2ObjectOpenHashMap<Plan>> plans = new Object2ObjectOpenHashMap<String, Long2ObjectOpenHashMap<Plan>>();

        public SlicedStructureData(String name) {
            super(name);
        }

        static SlicedStructureData get(World world) {
            SlicedStructureData data = (SlicedStructureData) world.perWorldStorage.loadData(SlicedStructureData.class, NAME);
            if (data == null) {
                data = new SlicedStructureData(NAME);
                world.perWorldStorage.setData(NAME, data);
            }
            return data;
        }

        Plan getPlan(String id, long key) {
            Long2ObjectOpenHashMap<Plan> map = plans.get(id);
            return map == null ? null : map.get(key);
        }

        void putPlan(String id, long key, Plan plan) {
            Long2ObjectOpenHashMap<Plan> map = plans.get(id);
            if (map == null) {
                map = new Long2ObjectOpenHashMap<Plan>();
                plans.put(id, map);
            }
            map.put(key, plan);
        }

        void removePlan(String id, long key) {
            Long2ObjectOpenHashMap<Plan> map = plans.get(id);
            if (map != null) {
                map.remove(key);
            }
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            plans.clear();
            for (Object name : tag.func_150296_c()) {
                String id = (String) name;
                NBTTagList list = tag.getTagList(id, 10);
                Long2ObjectOpenHashMap<Plan> map = new Long2ObjectOpenHashMap<Plan>();
                for (int i = 0; i < list.tagCount(); i++) {
                    Plan plan = Plan.read(list.getCompoundTagAt(i));
                    map.put(chunkKey(plan.startChunkX, plan.startChunkZ), plan);
                }
                plans.put(id, map);
            }
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            for (Map.Entry<String, Long2ObjectOpenHashMap<Plan>> entry : plans.entrySet()) {
                NBTTagList list = new NBTTagList();
                ObjectIterator<Long2ObjectMap.Entry<Plan>> iterator = entry.getValue().long2ObjectEntrySet().fastIterator();
                while (iterator.hasNext()) {
                    list.appendTag(iterator.next().getValue().write());
                }
                tag.setTag(entry.getKey(), list);
            }
        }
    }
}

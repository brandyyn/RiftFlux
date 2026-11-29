package com.voidsrift.riftflux.duckling;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.AsyncMobDecisionPlanning;
import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap2D;
import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap3D;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public final class SootSpriteTargetCache {
    private static final int ITEM_CACHE_TICKS = 4;
    private static final int INVENTORY_CHUNK_CACHE_TICKS = 60;
    private static final int PRUNE_INTERVAL_TICKS = 40;
    private static final int MAX_ITEM_SCAN_KEYS = 32;
    private static final int MAX_INVENTORY_CHUNK_KEYS = 128;
    private static final List<TilePos> EMPTY_TILE_POSITIONS = Collections.emptyList();
    private static final WeakHashMap<World, WorldCache> CACHES = new WeakHashMap<World, WorldCache>();

    private SootSpriteTargetCache() {
    }

    /** Remembered AI targets may outlive their chunks; validation must not load them again. */
    static TileEntity getLoadedTile(World world, int x, int y, int z) {
        return world.blockExists(x, y, z) ? world.getTileEntity(x, y, z) : null;
    }

    static EntityItem findNearestItem(EntitySootSprite sprite, double horizontalRange, double verticalRange) {
        World world = sprite.worldObj;
        if (world == null) {
            return null;
        }
        return getWorldCache(world).findNearestItem(world, sprite, horizontalRange, verticalRange);
    }

    static TileEntity findNearestTile(EntitySootSprite sprite, int horizontalRange, int verticalRange, TileValidator validator) {
        World world = sprite.worldObj;
        if (world == null || validator == null) {
            return null;
        }
        return getWorldCache(world).findNearestTile(world, sprite, horizontalRange, verticalRange, validator);
    }

    private static WorldCache getWorldCache(World world) {
        WorldCache cache = CACHES.get(world);
        if (cache == null) {
            cache = new WorldCache();
            CACHES.put(world, cache);
        }
        return cache;
    }

    public interface TileValidator {
        boolean isValid(TileEntity tile);
    }

    /**
     * Captures item candidates on the server thread for immutable worker-side nearest-target selection.
     * The returned data contains no EntityItem or ItemStack references.
     */
    public static AsyncMobDecisionPlanning.SootItemCandidate captureItemCandidates(
            EntitySootSprite sprite,
            double horizontalRange,
            double verticalRange
    ) {
        World world = sprite == null ? null : sprite.worldObj;
        if (world == null || sprite == null || world.isRemote) {
            return new AsyncMobDecisionPlanning.SootItemCandidate(
                    new int[0], new double[0], new double[0], new double[0], 0
            );
        }
        return getWorldCache(world).captureItemCandidates(world, sprite, horizontalRange, verticalRange);
    }

    /**
     * Captures inventory targets and runs the task-specific validity predicate on the server thread.
     * Workers only receive immutable coordinates for already-valid candidates.
     */
    public static AsyncMobDecisionPlanning.SootInventoryCandidate captureInventoryCandidates(
            EntitySootSprite sprite,
            int horizontalRange,
            int verticalRange,
            TileValidator validator
    ) {
        World world = sprite == null ? null : sprite.worldObj;
        if (world == null || sprite == null || world.isRemote || validator == null) {
            return new AsyncMobDecisionPlanning.SootInventoryCandidate(new int[0], new int[0], new int[0], 0);
        }
        return getWorldCache(world).captureInventoryCandidates(world, sprite, horizontalRange, verticalRange, validator);
    }

    private static final class WorldCache {
        private final HashMap3D<TimedItemRefs> itemScans = new HashMap3D<TimedItemRefs>();
        private final HashMap2D<TimedList<TilePos>> inventoryChunks = new HashMap2D<TimedList<TilePos>>();
        private long lastPruneTick;

        EntityItem findNearestItem(World world, EntitySootSprite sprite, double horizontalRange, double verticalRange) {
            int horizontal = (int)Math.ceil(horizontalRange);
            int vertical = (int)Math.ceil(verticalRange);
            int blockX = (int)Math.floor(sprite.posX);
            int blockY = (int)Math.floor(sprite.posY);
            int blockZ = (int)Math.floor(sprite.posZ);
            int chunkX = blockX >> 4;
            int chunkZ = blockZ >> 4;
            int yBucket = blockY >> 4;
            long now = world.getTotalWorldTime();
            TimedItemRefs cached = this.itemScans.get(chunkX, yBucket, chunkZ);
            if (cached == null
                    || cached.horizontalRange != horizontal
                    || cached.verticalRange != vertical
                    || now - cached.tick > ITEM_CACHE_TICKS) {
                cached = new TimedItemRefs(
                        now,
                        horizontal,
                        vertical,
                        this.collectItemRefs(world, createItemScanBounds(chunkX, yBucket, chunkZ, horizontal, vertical))
                );
                this.itemScans.put(chunkX, yBucket, chunkZ, cached);
            }

            EntityItem best = null;
            double bestDistance = Double.MAX_VALUE;
            for (int i = 0; i < cached.entries.size(); i++) {
                EntityItem item = cached.entries.get(i).get();
                if (item == null) {
                    continue;
                }

                ItemStack stack = item.getEntityItem();
                if (item.isDead || stack == null || !sprite.canAcceptItem(stack)) {
                    continue;
                }

                double dx = item.posX - sprite.posX;
                double dy = item.posY - sprite.posY;
                double dz = item.posZ - sprite.posZ;
                if (Math.abs(dx) > horizontalRange || Math.abs(dy) > verticalRange || Math.abs(dz) > horizontalRange) {
                    continue;
                }

                double distance = dx * dx + dy * dy + dz * dz;
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = item;
                }
            }
            this.pruneIfNeeded(now);
            return best;
        }

        AsyncMobDecisionPlanning.SootItemCandidate captureItemCandidates(
                World world,
                EntitySootSprite sprite,
                double horizontalRange,
                double verticalRange
        ) {
            int horizontal = (int)Math.ceil(horizontalRange);
            int vertical = (int)Math.ceil(verticalRange);
            int blockX = (int)Math.floor(sprite.posX);
            int blockY = (int)Math.floor(sprite.posY);
            int blockZ = (int)Math.floor(sprite.posZ);
            int chunkX = blockX >> 4;
            int chunkZ = blockZ >> 4;
            int yBucket = blockY >> 4;
            long now = world.getTotalWorldTime();
            TimedItemRefs cached = this.itemScans.get(chunkX, yBucket, chunkZ);
            if (cached == null
                    || cached.horizontalRange != horizontal
                    || cached.verticalRange != vertical
                    || now - cached.tick > ITEM_CACHE_TICKS) {
                cached = new TimedItemRefs(
                        now,
                        horizontal,
                        vertical,
                        this.collectItemRefs(world, createItemScanBounds(chunkX, yBucket, chunkZ, horizontal, vertical))
                );
                this.itemScans.put(chunkX, yBucket, chunkZ, cached);
            }

            int maxCandidates = Math.max(1, ModConfig.multithreadedSootTargetPlanningMaxCandidates);
            int[] entityIds = new int[maxCandidates];
            double[] xs = new double[maxCandidates];
            double[] ys = new double[maxCandidates];
            double[] zs = new double[maxCandidates];
            double[] candidateDistances = new double[maxCandidates];
            int count = 0;
            for (int i = 0; i < cached.entries.size(); i++) {
                EntityItem item = cached.entries.get(i).get();
                if (item == null || item.isDead) {
                    continue;
                }

                ItemStack stack = item.getEntityItem();
                if (stack == null || stack.stackSize <= 0 || !sprite.canAcceptItem(stack)) {
                    continue;
                }

                double dx = item.posX - sprite.posX;
                double dy = item.posY - sprite.posY;
                double dz = item.posZ - sprite.posZ;
                if (Math.abs(dx) > horizontalRange || Math.abs(dy) > verticalRange || Math.abs(dz) > horizontalRange) {
                    continue;
                }

                double distance = dx * dx + dy * dy + dz * dz;
                count = addNearestItemCandidate(
                        entityIds,
                        xs,
                        ys,
                        zs,
                        count,
                        candidateDistances,
                        maxCandidates,
                        item.getEntityId(),
                        item.posX,
                        item.posY,
                        item.posZ,
                        distance
                );
            }
            this.pruneIfNeeded(now);
            return new AsyncMobDecisionPlanning.SootItemCandidate(entityIds, xs, ys, zs, count);
        }

        TileEntity findNearestTile(World world, EntitySootSprite sprite, int horizontalRange, int verticalRange, TileValidator validator) {
            int minX = (int)Math.floor(sprite.posX - horizontalRange);
            int maxX = (int)Math.floor(sprite.posX + horizontalRange);
            int minZ = (int)Math.floor(sprite.posZ - horizontalRange);
            int maxZ = (int)Math.floor(sprite.posZ + horizontalRange);
            int minChunkX = minX >> 4;
            int maxChunkX = maxX >> 4;
            int minChunkZ = minZ >> 4;
            int maxChunkZ = maxZ >> 4;
            long now = world.getTotalWorldTime();
            TileEntity best = null;
            double bestDistance = Double.MAX_VALUE;

            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                    List<TilePos> positions = this.getInventoryChunk(world, chunkX, chunkZ, now);
                    for (int i = 0; i < positions.size(); i++) {
                        TilePos pos = positions.get(i);
                        if (!pos.isInside(sprite, horizontalRange, verticalRange)) {
                            continue;
                        }

                        TileEntity tile = pos.getTile(world);
                        if (tile == null || tile.isInvalid() || !(tile instanceof IInventory) || !validator.isValid(tile)) {
                            continue;
                        }

                        double distance = sprite.getDistanceSq(pos.x + 0.5D, pos.y + 0.5D, pos.z + 0.5D);
                        if (distance < bestDistance) {
                            bestDistance = distance;
                            best = tile;
                        }
                    }
                }
            }
            this.pruneIfNeeded(now);
            return best;
        }

        AsyncMobDecisionPlanning.SootInventoryCandidate captureInventoryCandidates(
                World world,
                EntitySootSprite sprite,
                int horizontalRange,
                int verticalRange,
                TileValidator validator
        ) {
            int minX = (int)Math.floor(sprite.posX - horizontalRange);
            int maxX = (int)Math.floor(sprite.posX + horizontalRange);
            int minZ = (int)Math.floor(sprite.posZ - horizontalRange);
            int maxZ = (int)Math.floor(sprite.posZ + horizontalRange);
            int minChunkX = minX >> 4;
            int maxChunkX = maxX >> 4;
            int minChunkZ = minZ >> 4;
            int maxChunkZ = maxZ >> 4;
            long now = world.getTotalWorldTime();
            int maxCandidates = Math.max(1, ModConfig.multithreadedSootTargetPlanningMaxCandidates);
            int[] xs = new int[maxCandidates];
            int[] ys = new int[maxCandidates];
            int[] zs = new int[maxCandidates];
            double[] candidateDistances = new double[maxCandidates];
            int count = 0;

            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                    List<TilePos> positions = this.getInventoryChunk(world, chunkX, chunkZ, now);
                    for (int i = 0; i < positions.size(); i++) {
                        TilePos pos = positions.get(i);
                        if (!pos.isInside(sprite, horizontalRange, verticalRange)) {
                            continue;
                        }

                        TileEntity tile = pos.getTile(world);
                        if (tile == null || tile.isInvalid() || !(tile instanceof IInventory) || !validator.isValid(tile)) {
                            continue;
                        }
                        double dx = pos.x + 0.5D - sprite.posX;
                        double dy = pos.y + 0.5D - sprite.posY;
                        double dz = pos.z + 0.5D - sprite.posZ;
                        double distance = dx * dx + dy * dy + dz * dz;
                        count = addNearestInventoryCandidate(
                                xs, ys, zs, count, candidateDistances, maxCandidates, pos.x, pos.y, pos.z, distance
                        );
                    }
                }
            }
            this.pruneIfNeeded(now);
            return new AsyncMobDecisionPlanning.SootInventoryCandidate(xs, ys, zs, count);
        }

        private static int addNearestItemCandidate(
                int[] entityIds,
                double[] xs,
                double[] ys,
                double[] zs,
                int count,
                double[] distances,
                int maxCandidates,
                int entityId,
                double x,
                double y,
                double z,
                double distance
        ) {
            if (count < maxCandidates) {
                distances[count] = distance;
                entityIds[count] = entityId;
                xs[count] = x;
                ys[count] = y;
                zs[count] = z;
                return count + 1;
            }
            int farthest = 0;
            for (int i = 1; i < maxCandidates; i++) {
                if (distances[i] > distances[farthest]) {
                    farthest = i;
                }
            }
            if (distance < distances[farthest]) {
                distances[farthest] = distance;
                entityIds[farthest] = entityId;
                xs[farthest] = x;
                ys[farthest] = y;
                zs[farthest] = z;
            }
            return count;
        }

        private static int addNearestInventoryCandidate(
                int[] xs,
                int[] ys,
                int[] zs,
                int count,
                double[] distances,
                int maxCandidates,
                int x,
                int y,
                int z,
                double distance
        ) {
            if (count < maxCandidates) {
                distances[count] = distance;
                xs[count] = x;
                ys[count] = y;
                zs[count] = z;
                return count + 1;
            }
            int farthest = 0;
            for (int i = 1; i < maxCandidates; i++) {
                if (distances[i] > distances[farthest]) {
                    farthest = i;
                }
            }
            if (distance < distances[farthest]) {
                distances[farthest] = distance;
                xs[farthest] = x;
                ys[farthest] = y;
                zs[farthest] = z;
            }
            return count;
        }

        private List<WeakReference<EntityItem>> collectItemRefs(World world, AxisAlignedBB bounds) {
            List rawItems = world.getEntitiesWithinAABB(EntityItem.class, bounds);
            if (rawItems == null || rawItems.isEmpty()) {
                return Collections.emptyList();
            }

            ArrayList<WeakReference<EntityItem>> result = new ArrayList<WeakReference<EntityItem>>(rawItems.size());
            for (int i = 0; i < rawItems.size(); i++) {
                Object entry = rawItems.get(i);
                if (entry instanceof EntityItem) {
                    result.add(new WeakReference<EntityItem>((EntityItem)entry));
                }
            }
            return result.isEmpty() ? Collections.<WeakReference<EntityItem>>emptyList() : result;
        }

        private static AxisAlignedBB createItemScanBounds(
                int chunkX,
                int yBucket,
                int chunkZ,
                int horizontalRange,
                int verticalRange
        ) {
            int minX = chunkX * 16 - horizontalRange;
            int maxX = chunkX * 16 + 16 + horizontalRange;
            int minY = yBucket * 16 - verticalRange;
            int maxY = yBucket * 16 + 16 + verticalRange;
            int minZ = chunkZ * 16 - horizontalRange;
            int maxZ = chunkZ * 16 + 16 + horizontalRange;
            return AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
        }

        private List<TilePos> getInventoryChunk(World world, int chunkX, int chunkZ, long now) {
            // Cached coordinates can survive an unload until expiry; reject the whole chunk before visiting them.
            if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                return EMPTY_TILE_POSITIONS;
            }
            TimedList<TilePos> cached = this.inventoryChunks.get(chunkX, chunkZ);
            if (cached == null || now - cached.tick > INVENTORY_CHUNK_CACHE_TICKS) {
                cached = new TimedList<TilePos>(now, this.collectInventoryTiles(world, chunkX, chunkZ));
                this.inventoryChunks.put(chunkX, chunkZ, cached);
            }
            return cached.entries;
        }

        private List<TilePos> collectInventoryTiles(World world, int chunkX, int chunkZ) {
            if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                return EMPTY_TILE_POSITIONS;
            }

            Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
            if (chunk == null || chunk.chunkTileEntityMap == null || chunk.chunkTileEntityMap.isEmpty()) {
                return EMPTY_TILE_POSITIONS;
            }

            ArrayList<TilePos> result = null;
            for (Object entry : chunk.chunkTileEntityMap.values()) {
                if (!(entry instanceof TileEntity)) {
                    continue;
                }

                TileEntity tile = (TileEntity)entry;
                if (tile instanceof IInventory && !tile.isInvalid()) {
                    if (result == null) {
                        result = new ArrayList<TilePos>();
                    }
                    result.add(new TilePos(tile.xCoord, tile.yCoord, tile.zCoord));
                }
            }
            return result == null ? EMPTY_TILE_POSITIONS : result;
        }

        private void pruneIfNeeded(long now) {
            if (now - this.lastPruneTick < PRUNE_INTERVAL_TICKS) {
                trimItemScans(this.itemScans, MAX_ITEM_SCAN_KEYS);
                trimTimedLists(this.inventoryChunks, MAX_INVENTORY_CHUNK_KEYS);
                return;
            }
            this.lastPruneTick = now;
            pruneItemScans(this.itemScans, now, ITEM_CACHE_TICKS + PRUNE_INTERVAL_TICKS);
            pruneTimedLists(this.inventoryChunks, now, INVENTORY_CHUNK_CACHE_TICKS + PRUNE_INTERVAL_TICKS);
            trimItemScans(this.itemScans, MAX_ITEM_SCAN_KEYS);
            trimTimedLists(this.inventoryChunks, MAX_INVENTORY_CHUNK_KEYS);
        }

        private static void pruneItemScans(HashMap3D<TimedItemRefs> scans, long now, int maxAge) {
            ObjectIterator<Long2ObjectMap.Entry<TimedItemRefs>> iterator =
                    scans.long2ObjectEntrySet().fastIterator();
            while (iterator.hasNext()) {
                Long2ObjectMap.Entry<TimedItemRefs> entry = iterator.next();
                if (now - entry.getValue().tick > maxAge) {
                    iterator.remove();
                }
            }
        }

        private static <T> void pruneTimedLists(Long2ObjectMap<TimedList<T>> scans, long now, int maxAge) {
            ObjectIterator<Long2ObjectMap.Entry<TimedList<T>>> iterator =
                    Long2ObjectMaps.fastIterator(scans);
            while (iterator.hasNext()) {
                Long2ObjectMap.Entry<TimedList<T>> entry = iterator.next();
                if (now - entry.getValue().tick > maxAge) {
                    iterator.remove();
                }
            }
        }

        private static void trimItemScans(HashMap3D<TimedItemRefs> scans, int maxSize) {
            while (scans.size() > maxSize) {
                long oldestKey = 0L;
                long oldestTick = Long.MAX_VALUE;
                boolean found = false;
                for (Long2ObjectMap.Entry<TimedItemRefs> entry : Long2ObjectMaps.fastIterable(scans)) {
                    if (entry.getValue().tick < oldestTick) {
                        oldestTick = entry.getValue().tick;
                        oldestKey = entry.getLongKey();
                        found = true;
                    }
                }
                if (!found) {
                    return;
                }
                scans.remove(oldestKey);
            }
        }

        private static <T> void trimTimedLists(Long2ObjectMap<TimedList<T>> scans, int maxSize) {
            while (scans.size() > maxSize) {
                long oldestKey = 0L;
                long oldestTick = Long.MAX_VALUE;
                boolean found = false;
                for (Long2ObjectMap.Entry<TimedList<T>> entry : Long2ObjectMaps.fastIterable(scans)) {
                    if (entry.getValue().tick < oldestTick) {
                        oldestTick = entry.getValue().tick;
                        oldestKey = entry.getLongKey();
                        found = true;
                    }
                }
                if (!found) {
                    return;
                }
                scans.remove(oldestKey);
            }
        }
    }

    private static final class TilePos {
        private final int x;
        private final int y;
        private final int z;

        private TilePos(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        private boolean isInside(EntitySootSprite sprite, int horizontalRange, int verticalRange) {
            return Math.abs(this.x + 0.5D - sprite.posX) <= horizontalRange
                    && Math.abs(this.y + 0.5D - sprite.posY) <= verticalRange
                    && Math.abs(this.z + 0.5D - sprite.posZ) <= horizontalRange;
        }

        private TileEntity getTile(World world) {
            return getLoadedTile(world, this.x, this.y, this.z);
        }
    }

    private static final class TimedItemRefs {
        private final long tick;
        private final int horizontalRange;
        private final int verticalRange;
        private final List<WeakReference<EntityItem>> entries;

        private TimedItemRefs(
                long tick,
                int horizontalRange,
                int verticalRange,
                List<WeakReference<EntityItem>> entries
        ) {
            this.tick = tick;
            this.horizontalRange = horizontalRange;
            this.verticalRange = verticalRange;
            this.entries = entries == null ? Collections.<WeakReference<EntityItem>>emptyList() : entries;
        }
    }

    private static final class TimedList<T> {
        private final long tick;
        private final List<T> entries;

        private TimedList(long tick, List<T> entries) {
            this.tick = tick;
            this.entries = entries == null ? new ArrayList<T>() : entries;
        }
    }
}

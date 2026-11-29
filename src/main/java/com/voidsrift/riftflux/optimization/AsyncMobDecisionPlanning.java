package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.duckling.EntitySootSprite;
import com.voidsrift.riftflux.duckling.SootSpriteTargetCache;
import com.voidsrift.riftflux.duckling.EntityQuackling;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2LongMap;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * Bounded worker searches for mob decisions that can be expressed as immutable snapshots.
 *
 * <p>Workers never receive a World, Entity, ItemStack, TileEntity, or AI task. Results are
 * validated and consumed by the server thread.</p>
 */
public final class AsyncMobDecisionPlanning {
    public static final int DECLINE = 0;
    public static final int PENDING = 1;
    public static final int READY = 2;
    public static final int NO_RESULT = 3;

    private static final byte AIR = 0;
    private static final byte SOLID = 1;
    private static final byte WATER = 2;
    private static final byte LIQUID = 3;
    private static final int FISHING_SEARCH_RADIUS = 10;
    private static final int MIN_ASYNC_TARGET_CANDIDATES = 8;
    private static final byte SOOT_ITEM_TARGET = 1;
    private static final byte SOOT_INVENTORY_TARGET = 2;

    private static final Int2ObjectOpenHashMap<RequestState> PENDING_REQUESTS =
            new Int2ObjectOpenHashMap<RequestState>();
    private static final Int2ObjectOpenHashMap<ReadyFishingSpot> READY_SPOTS =
            new Int2ObjectOpenHashMap<ReadyFishingSpot>();
    private static final Int2IntOpenHashMap SUBMISSIONS_BY_DIMENSION = new Int2IntOpenHashMap();
    private static final Int2LongOpenHashMap NO_RESULT_UNTIL = new Int2LongOpenHashMap();
    private static final Int2ObjectOpenHashMap<EntityQuackling> NO_RESULT_OWNERS =
            new Int2ObjectOpenHashMap<EntityQuackling>();
    private static final ConcurrentLinkedQueue<CompletedFishingSearch> COMPLETED =
            new ConcurrentLinkedQueue<CompletedFishingSearch>();
    private static final Int2ObjectOpenHashMap<SootRequestState> SOOT_PENDING_REQUESTS =
            new Int2ObjectOpenHashMap<SootRequestState>();
    private static final Int2ObjectOpenHashMap<SootReadyTarget> SOOT_READY_TARGETS =
            new Int2ObjectOpenHashMap<SootReadyTarget>();
    private static final Int2ObjectOpenHashMap<SootNoResultState> SOOT_NO_RESULTS =
            new Int2ObjectOpenHashMap<SootNoResultState>();
    private static final Int2IntOpenHashMap SOOT_SUBMISSIONS_BY_DIMENSION = new Int2IntOpenHashMap();
    private static final ConcurrentLinkedQueue<CompletedSootSearch> COMPLETED_SOOT =
            new ConcurrentLinkedQueue<CompletedSootSearch>();
    private static final IdentityHashMap<InvasionDensityHandle, InvasionDensityRequestState>
            INVASION_DENSITY_PENDING =
            new IdentityHashMap<InvasionDensityHandle, InvasionDensityRequestState>();
    private static final IdentityHashMap<InvasionDensityHandle, InvasionDensityReadyState>
            INVASION_DENSITY_READY =
            new IdentityHashMap<InvasionDensityHandle, InvasionDensityReadyState>();
    private static final ConcurrentLinkedQueue<CompletedInvasionDensitySearch> COMPLETED_INVASION_DENSITY =
            new ConcurrentLinkedQueue<CompletedInvasionDensitySearch>();
    private static final Long2ObjectOpenHashMap<InvasionDensityHandle>
            INVASION_DENSITY_HANDLES_BY_REQUEST =
            new Long2ObjectOpenHashMap<InvasionDensityHandle>();
    private static final Int2IntOpenHashMap INVASION_DENSITY_SUBMISSIONS_BY_DIMENSION =
            new Int2IntOpenHashMap();
    private static final IdentityHashMap<TargetSelectionHandle, TargetRequestState> TARGET_PENDING_REQUESTS =
            new IdentityHashMap<TargetSelectionHandle, TargetRequestState>();
    private static final IdentityHashMap<TargetSelectionHandle, TargetReadyTarget> TARGET_READY_TARGETS =
            new IdentityHashMap<TargetSelectionHandle, TargetReadyTarget>();
    private static final Reference2LongOpenHashMap<TargetSelectionHandle> TARGET_NO_RESULT_UNTIL =
            new Reference2LongOpenHashMap<TargetSelectionHandle>();
    private static final ConcurrentLinkedQueue<CompletedTargetSearch> COMPLETED_TARGETS =
            new ConcurrentLinkedQueue<CompletedTargetSearch>();
    private static final Long2ObjectOpenHashMap<TargetSelectionHandle> TARGET_HANDLES_BY_REQUEST =
            new Long2ObjectOpenHashMap<TargetSelectionHandle>();
    private static final Long2ObjectOpenHashMap<AsyncOptimizationExecutor.TaskHandle>
            TASK_HANDLES_BY_REQUEST =
            new Long2ObjectOpenHashMap<AsyncOptimizationExecutor.TaskHandle>();
    private static final Int2IntOpenHashMap TARGET_SUBMISSIONS_BY_DIMENSION = new Int2IntOpenHashMap();
    private static final int MAX_COMPLETIONS_PER_KIND_PER_TICK = 16;

    private static long nextRequestId = 1L;
    private static long serverTick;
    private static int submissionsThisTick;
    private static int sootSubmissionsThisTick;
    private static int invasionDensitySubmissionsThisTick;
    private static int targetSubmissionsThisTick;

    static {
        TARGET_NO_RESULT_UNTIL.defaultReturnValue(0L);
    }

    private AsyncMobDecisionPlanning() {
    }

    public interface TargetSelectionHandle {
    }

    public interface InvasionDensityHandle {
    }

    public static final class DispatchResult {
        public final int status;
        public final FishingSpot spot;
        public final EntityItem item;
        public final int targetX;
        public final int targetY;
        public final int targetZ;

        private DispatchResult(int status, FishingSpot spot) {
            this.status = status;
            this.spot = spot;
            this.item = null;
            this.targetX = 0;
            this.targetY = 0;
            this.targetZ = 0;
        }

        private DispatchResult(int status, EntityItem item) {
            this.status = status;
            this.spot = null;
            this.item = item;
            this.targetX = 0;
            this.targetY = 0;
            this.targetZ = 0;
        }

        private DispatchResult(int status, int targetX, int targetY, int targetZ) {
            this.status = status;
            this.spot = null;
            this.item = null;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
        }
    }

    public static final class FishingSpot {
        public final int targetX;
        public final int targetY;
        public final int targetZ;
        public final int waterX;
        public final int waterY;
        public final int waterZ;

        private FishingSpot(int targetX, int targetY, int targetZ, int waterX, int waterY, int waterZ) {
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.waterX = waterX;
            this.waterY = waterY;
            this.waterZ = waterZ;
        }
    }

    /** Immutable primitive snapshot captured on the server thread for Soot item selection. */
    public static final class SootItemCandidate {
        public final int[] entityIds;
        public final double[] x;
        public final double[] y;
        public final double[] z;
        public final int count;

        public SootItemCandidate(int[] entityIds, double[] x, double[] y, double[] z, int count) {
            this.entityIds = entityIds;
            this.x = x;
            this.y = y;
            this.z = z;
            this.count = count;
        }
    }

    /** Immutable primitive inventory-coordinate snapshot captured after validation. */
    public static final class SootInventoryCandidate {
        public final int[] x;
        public final int[] y;
        public final int[] z;
        public final int count;

        public SootInventoryCandidate(int[] x, int[] y, int[] z, int count) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.count = count;
        }
    }

    public static final class TargetDispatchResult {
        public final int status;
        public final int targetEntityId;

        private TargetDispatchResult(int status, int targetEntityId) {
            this.status = status;
            this.targetEntityId = targetEntityId;
        }
    }

    public static final class InvasionDensityDispatchResult {
        public final int status;
        public final Int2IntOpenHashMap density;

        private InvasionDensityDispatchResult(int status, Int2IntOpenHashMap density) {
            this.status = status;
            this.density = density;
        }
    }

    public static synchronized void start() {
        if ((!ModConfig.multithreadedMobDecisionPlanningEnabled
                && !ModConfig.multithreadedSootTargetPlanningEnabled
                && !ModConfig.multithreadedInvasionDensityPlanningEnabled
                && !ModConfig.multithreadedMobTargetSelectionEnabled)
                || AsyncOptimizationExecutor.isRunning()) {
            return;
        }
        AsyncOptimizationExecutor.start();
    }

    public static synchronized void stop() {
        AsyncOptimizationExecutor.stop();
        PENDING_REQUESTS.clear();
        READY_SPOTS.clear();
        SUBMISSIONS_BY_DIMENSION.clear();
        NO_RESULT_UNTIL.clear();
        NO_RESULT_OWNERS.clear();
        COMPLETED.clear();
        SOOT_PENDING_REQUESTS.clear();
        SOOT_READY_TARGETS.clear();
        SOOT_NO_RESULTS.clear();
        SOOT_SUBMISSIONS_BY_DIMENSION.clear();
        COMPLETED_SOOT.clear();
        INVASION_DENSITY_PENDING.clear();
        INVASION_DENSITY_READY.clear();
        COMPLETED_INVASION_DENSITY.clear();
        INVASION_DENSITY_HANDLES_BY_REQUEST.clear();
        INVASION_DENSITY_SUBMISSIONS_BY_DIMENSION.clear();
        TARGET_PENDING_REQUESTS.clear();
        TARGET_READY_TARGETS.clear();
        TARGET_NO_RESULT_UNTIL.clear();
        COMPLETED_TARGETS.clear();
        TARGET_HANDLES_BY_REQUEST.clear();
        TASK_HANDLES_BY_REQUEST.clear();
        TARGET_SUBMISSIONS_BY_DIMENSION.clear();
        serverTick = 0L;
        submissionsThisTick = 0;
        sootSubmissionsThisTick = 0;
        invasionDensitySubmissionsThisTick = 0;
        targetSubmissionsThisTick = 0;
    }

    private static void cancelTask(long requestId) {
        AsyncOptimizationExecutor.TaskHandle task = TASK_HANDLES_BY_REQUEST.remove(requestId);
        if (task != null) {
            task.cancel();
        }
    }

    private static void forgetTask(long requestId) {
        TASK_HANDLES_BY_REQUEST.remove(requestId);
    }

    public static DispatchResult requestFishingSpot(EntityQuackling quackling) {
        if (!ModConfig.multithreadedMobDecisionPlanningEnabled
                || !AsyncOptimizationExecutor.isRunning()
                || quackling == null
                || quackling.worldObj == null
                || quackling.worldObj.isRemote) {
            return new DispatchResult(DECLINE, (FishingSpot)null);
        }

        int entityId = quackling.getEntityId();
        ReadyFishingSpot ready = READY_SPOTS.remove(entityId);
        if (ready != null && ready.quackling == quackling) {
            return new DispatchResult(READY, ready.spot);
        }

        EntityQuackling noResultOwner = NO_RESULT_OWNERS.get(entityId);
        if (noResultOwner != null && noResultOwner != quackling) {
            NO_RESULT_OWNERS.remove(entityId);
            NO_RESULT_UNTIL.remove(entityId);
        }
        long noResultUntil = NO_RESULT_UNTIL.get(entityId);
        if (NO_RESULT_OWNERS.get(entityId) == quackling && noResultUntil > serverTick) {
            return new DispatchResult(NO_RESULT, (FishingSpot)null);
        }
        if (noResultUntil != 0L) {
            NO_RESULT_UNTIL.remove(entityId);
            NO_RESULT_OWNERS.remove(entityId);
        }

        RequestState pending = PENDING_REQUESTS.get(entityId);
        if (pending != null && pending.quackling == quackling && pending.matches(quackling)) {
            return new DispatchResult(PENDING, (FishingSpot)null);
        }
        if (pending != null) {
            cancelTask(pending.requestId);
            PENDING_REQUESTS.remove(entityId);
        }

        int dimensionId = quackling.worldObj.provider.dimensionId;
        if (submissionsThisTick >= ModConfig.multithreadedMobDecisionPlanningMaxSubmissionsPerTick
                || SUBMISSIONS_BY_DIMENSION.get(dimensionId)
                >= ModConfig.multithreadedMobDecisionPlanningMaxSubmissionsPerDimensionPerTick
                || AsyncOptimizationExecutor.remainingCapacity() == 0) {
            return new DispatchResult(PENDING, (FishingSpot)null);
        }

        long snapshotUnits = estimateFishingSnapshotBlocks(quackling);
        if (snapshotUnits <= 0L
                || snapshotUnits > ModConfig.multithreadedMobPathfindingMaxSnapshotBlocks
                || !AsyncOptimizationExecutor.tryClaimSnapshot(snapshotUnits)) {
            return new DispatchResult(PENDING, (FishingSpot)null);
        }
        FishingSnapshot snapshot = capture(quackling, quackling.worldObj);
        if (snapshot == null) {
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new DispatchResult(DECLINE, (FishingSpot)null);
        }
        submissionsThisTick++;
        SUBMISSIONS_BY_DIMENSION.put(dimensionId, SUBMISSIONS_BY_DIMENSION.get(dimensionId) + 1);

        long requestId = nextRequestId++;
        PENDING_REQUESTS.put(entityId, new RequestState(
                requestId,
                quackling,
                quackling.posX,
                quackling.posY,
                quackling.posZ,
                serverTick
        ));
        AsyncOptimizationExecutor.TaskHandle task = AsyncOptimizationExecutor.submitTask(
                new FishingSearchTask(entityId, requestId, snapshot)
        );
        if (task == null) {
            PENDING_REQUESTS.remove(entityId);
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new DispatchResult(PENDING, (FishingSpot)null);
        }
        TASK_HANDLES_BY_REQUEST.put(requestId, task);
        return new DispatchResult(PENDING, (FishingSpot)null);
    }

    public static DispatchResult requestSootItem(EntitySootSprite sprite, double horizontalRange, double verticalRange) {
        if (!ModConfig.multithreadedSootTargetPlanningEnabled
                || !AsyncOptimizationExecutor.isRunning()
                || sprite == null
                || sprite.worldObj == null
                || sprite.worldObj.isRemote) {
            return new DispatchResult(DECLINE, (EntityItem)null);
        }

        int entityId = sprite.getEntityId();
        SootReadyTarget ready = SOOT_READY_TARGETS.get(entityId);
        if (ready != null && ready.sprite != sprite) {
            SOOT_READY_TARGETS.remove(entityId);
            ready = null;
        }
        if (ready != null && ready.sprite == sprite && ready.type == SOOT_ITEM_TARGET) {
            EntityItem item = resolveSootItem(ready, sprite, horizontalRange, verticalRange);
            if (item != null) {
                SOOT_READY_TARGETS.remove(entityId);
                return new DispatchResult(READY, item);
            }
            SOOT_READY_TARGETS.remove(entityId);
        }

        SootNoResultState noResult = SOOT_NO_RESULTS.get(entityId);
        if (noResult != null && noResult.sprite != sprite) {
            SOOT_NO_RESULTS.remove(entityId);
            noResult = null;
        }
        if (noResult != null && noResult.sprite == sprite) {
            if (noResult.type == SOOT_ITEM_TARGET) {
                if (noResult.untilTick > serverTick) {
                    return new DispatchResult(NO_RESULT, (EntityItem)null);
                }
                SOOT_NO_RESULTS.remove(entityId);
            }
        }

        SootRequestState pending = SOOT_PENDING_REQUESTS.get(entityId);
        if (pending != null && pending.type != SOOT_ITEM_TARGET) {
            return new DispatchResult(PENDING, (EntityItem)null);
        }
        if (pending != null && pending.matchesItem(sprite, horizontalRange, verticalRange)) {
            return new DispatchResult(PENDING, (EntityItem)null);
        }
        if (pending != null) {
            cancelTask(pending.requestId);
            SOOT_PENDING_REQUESTS.remove(entityId);
        }

        if (!admitSootSubmission(sprite.worldObj)) {
            return new DispatchResult(PENDING, (EntityItem)null);
        }

        long snapshotUnits = Math.max(1, ModConfig.multithreadedSootTargetPlanningMaxCandidates) * 16L;
        if (!AsyncOptimizationExecutor.tryClaimSnapshot(snapshotUnits)) {
            return new DispatchResult(PENDING, (EntityItem)null);
        }
        SootItemCandidate candidates = SootSpriteTargetCache.captureItemCandidates(
                sprite, horizontalRange, verticalRange
        );
        if (candidates.count == 0) {
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new DispatchResult(NO_RESULT, (EntityItem)null);
        }
        sootSubmissionsThisTick++;
        int dimensionId = sprite.worldObj.provider.dimensionId;
        SOOT_SUBMISSIONS_BY_DIMENSION.put(
                dimensionId,
                SOOT_SUBMISSIONS_BY_DIMENSION.get(dimensionId) + 1
        );
        long requestId = nextRequestId++;
        SootRequestState state = SootRequestState.forItem(
                requestId,
                sprite,
                horizontalRange,
                verticalRange,
                serverTick
        );
        SOOT_PENDING_REQUESTS.put(entityId, state);
        AsyncOptimizationExecutor.TaskHandle task = AsyncOptimizationExecutor.submitTask(new SootItemSearchTask(
                    entityId,
                    requestId,
                    candidates,
                    sprite.posX,
                    sprite.posY,
                    sprite.posZ
            ));
        if (task == null) {
            SOOT_PENDING_REQUESTS.remove(entityId);
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new DispatchResult(PENDING, (EntityItem)null);
        }
        TASK_HANDLES_BY_REQUEST.put(requestId, task);
        return new DispatchResult(PENDING, (EntityItem)null);
    }

    public static DispatchResult requestSootInventory(
            EntitySootSprite sprite,
            int horizontalRange,
            int verticalRange,
            SootSpriteTargetCache.TileValidator validator
    ) {
        if (!ModConfig.multithreadedSootTargetPlanningEnabled
                || !AsyncOptimizationExecutor.isRunning()
                || sprite == null
                || sprite.worldObj == null
                || sprite.worldObj.isRemote
                || validator == null) {
            return new DispatchResult(DECLINE, 0, 0, 0);
        }

        int entityId = sprite.getEntityId();
        SootReadyTarget ready = SOOT_READY_TARGETS.get(entityId);
        if (ready != null && ready.sprite != sprite) {
            SOOT_READY_TARGETS.remove(entityId);
            ready = null;
        }
        if (ready != null && ready.sprite == sprite && ready.type == SOOT_INVENTORY_TARGET) {
            if (ready.world == sprite.worldObj
                    && distanceSq(sprite.posX, sprite.posY, sprite.posZ,
                    ready.startX, ready.startY, ready.startZ) <= 64.0D) {
                net.minecraft.tileentity.TileEntity tile =
                        sprite.worldObj.getTileEntity(ready.targetX, ready.targetY, ready.targetZ);
                if (tile != null && !tile.isInvalid() && validator.isValid(tile)) {
                    SOOT_READY_TARGETS.remove(entityId);
                    return new DispatchResult(READY, ready.targetX, ready.targetY, ready.targetZ);
                }
            }
            SOOT_READY_TARGETS.remove(entityId);
        }

        SootNoResultState noResult = SOOT_NO_RESULTS.get(entityId);
        if (noResult != null && noResult.sprite != sprite) {
            SOOT_NO_RESULTS.remove(entityId);
            noResult = null;
        }
        if (noResult != null && noResult.sprite == sprite) {
            if (noResult.type == SOOT_INVENTORY_TARGET) {
                if (noResult.untilTick > serverTick) {
                    return new DispatchResult(NO_RESULT, 0, 0, 0);
                }
                SOOT_NO_RESULTS.remove(entityId);
            }
        }

        SootRequestState pending = SOOT_PENDING_REQUESTS.get(entityId);
        if (pending != null && pending.type != SOOT_INVENTORY_TARGET) {
            return new DispatchResult(PENDING, 0, 0, 0);
        }
        if (pending != null && pending.matchesInventory(sprite, horizontalRange, verticalRange, validator)) {
            return new DispatchResult(PENDING, 0, 0, 0);
        }
        if (pending != null) {
            cancelTask(pending.requestId);
            SOOT_PENDING_REQUESTS.remove(entityId);
        }

        if (!admitSootSubmission(sprite.worldObj)) {
            return new DispatchResult(PENDING, 0, 0, 0);
        }

        long snapshotUnits = Math.max(1, ModConfig.multithreadedSootTargetPlanningMaxCandidates) * 16L;
        if (!AsyncOptimizationExecutor.tryClaimSnapshot(snapshotUnits)) {
            return new DispatchResult(PENDING, 0, 0, 0);
        }
        SootInventoryCandidate candidates = SootSpriteTargetCache.captureInventoryCandidates(
                sprite, horizontalRange, verticalRange, validator
        );
        if (candidates.count == 0) {
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new DispatchResult(NO_RESULT, 0, 0, 0);
        }
        sootSubmissionsThisTick++;
        int dimensionId = sprite.worldObj.provider.dimensionId;
        SOOT_SUBMISSIONS_BY_DIMENSION.put(
                dimensionId,
                SOOT_SUBMISSIONS_BY_DIMENSION.get(dimensionId) + 1
        );
        long requestId = nextRequestId++;
        SootRequestState state = SootRequestState.forInventory(
                requestId,
                sprite,
                horizontalRange,
                verticalRange,
                validator,
                serverTick
        );
        SOOT_PENDING_REQUESTS.put(entityId, state);
        AsyncOptimizationExecutor.TaskHandle task = AsyncOptimizationExecutor.submitTask(new SootInventorySearchTask(
                    entityId,
                    requestId,
                    candidates,
                    sprite.posX,
                    sprite.posY,
                    sprite.posZ
            ));
        if (task == null) {
            SOOT_PENDING_REQUESTS.remove(entityId);
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new DispatchResult(PENDING, 0, 0, 0);
        }
        TASK_HANDLES_BY_REQUEST.put(requestId, task);
        return new DispatchResult(PENDING, 0, 0, 0);
    }

    private static boolean admitSootSubmission(World world) {
        int dimensionId = world.provider.dimensionId;
        return sootSubmissionsThisTick < ModConfig.multithreadedSootTargetPlanningMaxSubmissionsPerTick
                && SOOT_SUBMISSIONS_BY_DIMENSION.get(dimensionId)
                < ModConfig.multithreadedSootTargetPlanningMaxSubmissionsPerDimensionPerTick
                && AsyncOptimizationExecutor.remainingCapacity() > 0;
    }

    /**
     * Aggregates Invasion mob coordinates without sending EntityIMLiving or World references to a worker.
     * The returned density map is consumed only on the server thread.
     */
    public static InvasionDensityDispatchResult requestInvasionDensity(
            InvasionDensityHandle handle,
            World world,
            List mobs
    ) {
        if (!ModConfig.multithreadedInvasionDensityPlanningEnabled
                || !AsyncOptimizationExecutor.isRunning()
                || handle == null
                || world == null
                || world.isRemote) {
            return new InvasionDensityDispatchResult(DECLINE, null);
        }

        InvasionDensityReadyState ready = INVASION_DENSITY_READY.get(handle);
        if (ready != null) {
            INVASION_DENSITY_READY.remove(handle);
            if (ready.world == world) {
                return new InvasionDensityDispatchResult(READY, ready.density);
            }
        }

        InvasionDensityRequestState pending = INVASION_DENSITY_PENDING.get(handle);
        if (pending != null && pending.world == world) {
            return new InvasionDensityDispatchResult(PENDING, null);
        }
        if (pending != null) {
            cancelTask(pending.requestId);
            INVASION_DENSITY_PENDING.remove(handle);
            INVASION_DENSITY_HANDLES_BY_REQUEST.remove(pending.requestId);
        }

        int dimensionId = world.provider.dimensionId;
        if (invasionDensitySubmissionsThisTick
                >= ModConfig.multithreadedInvasionDensityPlanningMaxSubmissionsPerTick
                || INVASION_DENSITY_SUBMISSIONS_BY_DIMENSION.get(dimensionId)
                >= ModConfig.multithreadedInvasionDensityPlanningMaxSubmissionsPerDimensionPerTick
                || AsyncOptimizationExecutor.remainingCapacity() == 0) {
            return new InvasionDensityDispatchResult(PENDING, null);
        }

        if (mobs == null || mobs.isEmpty()) {
            return new InvasionDensityDispatchResult(DECLINE, null);
        }
        int maxMobs = Math.max(1, ModConfig.multithreadedInvasionDensityPlanningMaxMobs);
        long snapshotUnits = Math.min(mobs.size(), maxMobs) * 8L;
        if (!AsyncOptimizationExecutor.tryClaimSnapshot(snapshotUnits)) {
            return new InvasionDensityDispatchResult(PENDING, null);
        }
        int[] coordinateHashes = captureInvasionDensityCoordinates(mobs, maxMobs);
        invasionDensitySubmissionsThisTick++;
        INVASION_DENSITY_SUBMISSIONS_BY_DIMENSION.put(
                dimensionId,
                INVASION_DENSITY_SUBMISSIONS_BY_DIMENSION.get(dimensionId) + 1
        );
        long requestId = nextRequestId++;
        INVASION_DENSITY_PENDING.put(handle, new InvasionDensityRequestState(requestId, world, serverTick));
        INVASION_DENSITY_HANDLES_BY_REQUEST.put(requestId, handle);
        AsyncOptimizationExecutor.TaskHandle task = AsyncOptimizationExecutor.submitTask(
                new InvasionDensitySearchTask(requestId, coordinateHashes)
        );
        if (task == null) {
            INVASION_DENSITY_PENDING.remove(handle);
            INVASION_DENSITY_HANDLES_BY_REQUEST.remove(requestId);
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new InvasionDensityDispatchResult(PENDING, null);
        }
        TASK_HANDLES_BY_REQUEST.put(requestId, task);
        return new InvasionDensityDispatchResult(PENDING, null);
    }

    private static int[] captureInvasionDensityCoordinates(List mobs, int maxMobs) {
        if (mobs == null || mobs.isEmpty()) {
            return new int[0];
        }
        int[] coordinateHashes = new int[Math.min(mobs.size(), Math.max(1, maxMobs))];
        int count = 0;
        for (int i = 0; i < mobs.size(); i++) {
            Object value = mobs.get(i);
            if (!(value instanceof Entity)) {
                continue;
            }
            Entity entity = (Entity)value;
            if (count >= coordinateHashes.length) {
                break;
            }
            coordinateHashes[count++] = invmod.common.entity.PathNode.makeHash(
                    MathHelper.floor_double(entity.posX),
                    MathHelper.floor_double(entity.posY),
                    MathHelper.floor_double(entity.posZ),
                    invmod.common.entity.PathAction.NONE
            );
        }
        if (count == coordinateHashes.length) {
            return coordinateHashes;
        }
        int[] compact = new int[count];
        System.arraycopy(coordinateHashes, 0, compact, 0, count);
        return compact;
    }

    private static EntityItem resolveSootItem(
            SootReadyTarget ready,
            EntitySootSprite sprite,
            double horizontalRange,
            double verticalRange
    ) {
        if (ready.sprite != sprite
                || ready.world != sprite.worldObj
                || distanceSq(sprite.posX, sprite.posY, sprite.posZ,
                ready.startX, ready.startY, ready.startZ) > 64.0D) {
            return null;
        }
        net.minecraft.entity.Entity entity = sprite.worldObj.getEntityByID(ready.targetEntityId);
        if (!(entity instanceof EntityItem)) {
            return null;
        }
        EntityItem item = (EntityItem)entity;
        ItemStack stack = item.getEntityItem();
        if (item.isDead
                || stack == null
                || stack.stackSize <= 0
                || !sprite.canAcceptItem(stack)) {
            return null;
        }
        double dx = item.posX - sprite.posX;
        double dy = item.posY - sprite.posY;
        double dz = item.posZ - sprite.posZ;
        return Math.abs(dx) <= horizontalRange
                && Math.abs(dy) <= verticalRange
                && Math.abs(dz) <= horizontalRange ? item : null;
    }

    public static TargetDispatchResult requestNearestTarget(
            TargetSelectionHandle handle,
            EntityCreature owner,
            List candidates
    ) {
        if (!ModConfig.multithreadedMobTargetSelectionEnabled
                || !AsyncOptimizationExecutor.isRunning()
                || handle == null
                || owner == null
                || owner.worldObj == null
                || owner.worldObj.isRemote) {
            return new TargetDispatchResult(DECLINE, -1);
        }

        TargetReadyTarget ready = TARGET_READY_TARGETS.get(handle);
        if (ready != null) {
            if (ready.world == owner.worldObj
                    && distanceSq(owner.posX, owner.posY, owner.posZ,
                    ready.startX, ready.startY, ready.startZ) <= 64.0D) {
                Entity entity = owner.worldObj.getEntityByID(ready.targetEntityId);
                if (entity instanceof EntityLivingBase && entity.isEntityAlive()) {
                    TARGET_READY_TARGETS.remove(handle);
                    return new TargetDispatchResult(READY, ready.targetEntityId);
                }
            }
            TARGET_READY_TARGETS.remove(handle);
        }

        long noResultUntil = TARGET_NO_RESULT_UNTIL.getLong(handle);
        if (noResultUntil > serverTick) {
            return new TargetDispatchResult(NO_RESULT, -1);
        }
        if (noResultUntil != 0L) {
            TARGET_NO_RESULT_UNTIL.removeLong(handle);
        }

        TargetRequestState pending = TARGET_PENDING_REQUESTS.get(handle);
        if (pending != null && pending.matches(owner)) {
            return new TargetDispatchResult(PENDING, -1);
        }
        if (pending != null) {
            cancelTask(pending.requestId);
            TARGET_PENDING_REQUESTS.remove(handle);
            TARGET_HANDLES_BY_REQUEST.remove(pending.requestId);
        }

        int dimensionId = owner.worldObj.provider.dimensionId;
        if (targetSubmissionsThisTick >= ModConfig.multithreadedMobTargetSelectionMaxSubmissionsPerTick
                || TARGET_SUBMISSIONS_BY_DIMENSION.get(dimensionId)
                >= ModConfig.multithreadedMobTargetSelectionMaxSubmissionsPerDimensionPerTick
                || AsyncOptimizationExecutor.remainingCapacity() == 0) {
            return new TargetDispatchResult(PENDING, -1);
        }

        if (candidates == null) {
            return new TargetDispatchResult(DECLINE, -1);
        }
        // Small candidate lists cost less to score synchronously than to allocate,
        // queue, await, and validate across a worker boundary.
        if (candidates.size() <= MIN_ASYNC_TARGET_CANDIDATES) {
            return new TargetDispatchResult(DECLINE, -1);
        }

        int maxCandidates = Math.max(1, ModConfig.multithreadedMobTargetSelectionMaxCandidates);
        long snapshotUnits = Math.min(candidates.size(), maxCandidates) * 16L;
        if (!AsyncOptimizationExecutor.tryClaimSnapshot(snapshotUnits)) {
            return new TargetDispatchResult(PENDING, -1);
        }
        TargetCandidateSnapshot snapshot = captureTargetCandidates(
                candidates, owner.posX, owner.posY, owner.posZ, maxCandidates
        );
        if (snapshot.count == 0) {
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new TargetDispatchResult(DECLINE, -1);
        }
        targetSubmissionsThisTick++;
        TARGET_SUBMISSIONS_BY_DIMENSION.put(
                dimensionId,
                TARGET_SUBMISSIONS_BY_DIMENSION.get(dimensionId) + 1
        );
        long requestId = nextRequestId++;
        TARGET_PENDING_REQUESTS.put(handle, new TargetRequestState(
                requestId,
                owner,
                owner.posX,
                owner.posY,
                owner.posZ,
                serverTick
        ));
        TARGET_HANDLES_BY_REQUEST.put(requestId, handle);
        AsyncOptimizationExecutor.TaskHandle task = AsyncOptimizationExecutor.submitTask(new TargetSearchTask(
                    requestId,
                    snapshot,
                    owner.posX,
                    owner.posY,
                    owner.posZ
            ));
        if (task == null) {
            TARGET_PENDING_REQUESTS.remove(handle);
            TARGET_HANDLES_BY_REQUEST.remove(requestId);
            AsyncOptimizationExecutor.releaseSnapshot(snapshotUnits);
            return new TargetDispatchResult(PENDING, -1);
        }
        TASK_HANDLES_BY_REQUEST.put(requestId, task);
        return new TargetDispatchResult(PENDING, -1);
    }

    public static void rejectNearestTarget(TargetSelectionHandle handle) {
        if (handle == null) {
            return;
        }
        TARGET_READY_TARGETS.remove(handle);
        TARGET_NO_RESULT_UNTIL.put(
                handle,
                serverTick + Math.max(2, ModConfig.multithreadedMobPathfindingNoPathBackoffTicks / 2)
        );
    }

    private static TargetCandidateSnapshot captureTargetCandidates(
            List candidates, double startX, double startY, double startZ, int maxCandidates) {
        if (candidates == null || candidates.isEmpty()) {
            return new TargetCandidateSnapshot(0, new int[0], new double[0], new double[0], new double[0]);
        }
        int capacity = Math.min(candidates.size(), Math.max(1, maxCandidates));
        int[] entityIds = new int[capacity];
        double[] x = new double[capacity];
        double[] y = new double[capacity];
        double[] z = new double[capacity];
        double[] distances = new double[capacity];
        int count = 0;
        for (int i = 0; i < candidates.size(); i++) {
            Object value = candidates.get(i);
            if (!(value instanceof Entity)) {
                continue;
            }
            Entity entity = (Entity)value;
            double dx = entity.posX - startX;
            double dy = entity.posY - startY;
            double dz = entity.posZ - startZ;
            double distance = dx * dx + dy * dy + dz * dz;
            if (count < capacity) {
                distances[count] = distance;
                entityIds[count] = entity.getEntityId();
                x[count] = entity.posX;
                y[count] = entity.posY;
                z[count] = entity.posZ;
                count++;
                continue;
            }
            int farthest = 0;
            for (int candidate = 1; candidate < capacity; candidate++) {
                if (distances[candidate] > distances[farthest]) {
                    farthest = candidate;
                }
            }
            if (distance < distances[farthest]) {
                distances[farthest] = distance;
                entityIds[farthest] = entity.getEntityId();
                x[farthest] = entity.posX;
                y[farthest] = entity.posY;
                z[farthest] = entity.posZ;
            }
        }
        return new TargetCandidateSnapshot(count, entityIds, x, y, z);
    }

    static void beginServerTick() {
        serverTick++;
        submissionsThisTick = 0;
        SUBMISSIONS_BY_DIMENSION.clear();
        sootSubmissionsThisTick = 0;
        SOOT_SUBMISSIONS_BY_DIMENSION.clear();
        invasionDensitySubmissionsThisTick = 0;
        INVASION_DENSITY_SUBMISSIONS_BY_DIMENSION.clear();
        targetSubmissionsThisTick = 0;
        TARGET_SUBMISSIONS_BY_DIMENSION.clear();
    }

    public static void drainCompleted() {
        drainFishingCompleted(MAX_COMPLETIONS_PER_KIND_PER_TICK);
        drainSootCompleted(MAX_COMPLETIONS_PER_KIND_PER_TICK);
        drainInvasionDensityCompleted(MAX_COMPLETIONS_PER_KIND_PER_TICK);
        drainTargetCompleted(MAX_COMPLETIONS_PER_KIND_PER_TICK);

        if (serverTick % 200L == 0L) {
            sweepExpired();
        }
    }

    private static void drainFishingCompleted(int maxCompletions) {
        CompletedFishingSearch completed;
        int completedCount = 0;
        while (completedCount < maxCompletions
                && (completed = COMPLETED.poll()) != null) {
            if (!AsyncOptimizationExecutor.tryClaimCompletion()) {
                COMPLETED.offer(completed);
                break;
            }
            completedCount++;
            forgetTask(completed.requestId);
            RequestState request = PENDING_REQUESTS.get(completed.entityId);
            if (request == null || request.requestId != completed.requestId) {
                continue;
            }
            PENDING_REQUESTS.remove(completed.entityId);

            EntityQuackling quackling = request.quackling;
            if (quackling == null
                    || quackling.isDead
                    || quackling.worldObj != request.world
                    || distanceSq(quackling.posX, quackling.posY, quackling.posZ,
                    request.startX, request.startY, request.startZ) > 64.0D) {
                continue;
            }

            if (completed.spot == null) {
                NO_RESULT_UNTIL.put(
                        completed.entityId,
                        serverTick + Math.max(5, ModConfig.multithreadedMobPathfindingNoPathBackoffTicks)
                );
                NO_RESULT_OWNERS.put(completed.entityId, request.quackling);
            } else {
                READY_SPOTS.put(
                        completed.entityId,
                        new ReadyFishingSpot(request.quackling, completed.spot)
                );
            }
        }
    }

    static boolean drainOneCompleted(int kind) {
        switch (kind) {
            case AsyncOptimizationCoordinator.FISHING:
                if (COMPLETED.isEmpty()) {
                    return false;
                }
                drainFishingCompleted(1);
                return true;
            case AsyncOptimizationCoordinator.SOOT:
                if (COMPLETED_SOOT.isEmpty()) {
                    return false;
                }
                drainSootCompleted(1);
                return true;
            case AsyncOptimizationCoordinator.INVASION:
                if (COMPLETED_INVASION_DENSITY.isEmpty()) {
                    return false;
                }
                drainInvasionDensityCompleted(1);
                return true;
            case AsyncOptimizationCoordinator.TARGET:
                if (COMPLETED_TARGETS.isEmpty()) {
                    return false;
                }
                drainTargetCompleted(1);
                return true;
            default:
                return false;
        }
    }

    private static void drainSootCompleted(int maxCompletions) {
        CompletedSootSearch completed;
        int completedCount = 0;
        while (completedCount < maxCompletions
                && (completed = COMPLETED_SOOT.poll()) != null) {
            if (!AsyncOptimizationExecutor.tryClaimCompletion()) {
                COMPLETED_SOOT.offer(completed);
                break;
            }
            completedCount++;
            forgetTask(completed.requestId);
            SootRequestState request = SOOT_PENDING_REQUESTS.get(completed.entityId);
            if (request == null || request.requestId != completed.requestId
                    || request.type != completed.type) {
                continue;
            }
            SOOT_PENDING_REQUESTS.remove(completed.entityId);

            EntitySootSprite sprite = request.sprite;
            if (sprite == null
                    || sprite.isDead
                    || sprite.worldObj != request.world
                    || distanceSq(sprite.posX, sprite.posY, sprite.posZ,
                    request.startX, request.startY, request.startZ) > 64.0D) {
                continue;
            }

            if (completed.type == SOOT_ITEM_TARGET) {
                net.minecraft.entity.Entity entity = sprite.worldObj.getEntityByID(completed.targetEntityId);
                if (!(entity instanceof EntityItem)) {
                    markSootNoResult(request.sprite, completed.type);
                    continue;
                }
                EntityItem item = (EntityItem)entity;
                ItemStack stack = item.getEntityItem();
                if (item.isDead || stack == null || stack.stackSize <= 0 || !sprite.canAcceptItem(stack)) {
                    markSootNoResult(request.sprite, completed.type);
                    continue;
                }
                double dx = item.posX - sprite.posX;
                double dy = item.posY - sprite.posY;
                double dz = item.posZ - sprite.posZ;
                if (Math.abs(dx) > request.horizontalRange
                        || Math.abs(dy) > request.verticalRange
                        || Math.abs(dz) > request.horizontalRange) {
                    markSootNoResult(request.sprite, completed.type);
                    continue;
                }
                SOOT_READY_TARGETS.put(
                        completed.entityId,
                        SootReadyTarget.forItem(
                                request.sprite,
                                request.world,
                                request.startX,
                                request.startY,
                                request.startZ,
                                completed.targetEntityId
                        )
                );
            } else {
                if (!completed.found) {
                    markSootNoResult(request.sprite, completed.type);
                    continue;
                }
                net.minecraft.tileentity.TileEntity tile = sprite.worldObj.getTileEntity(
                        completed.targetX,
                        completed.targetY,
                        completed.targetZ
                );
                if (tile == null || tile.isInvalid() || request.validator == null
                        || !request.validator.isValid(tile)) {
                    markSootNoResult(request.sprite, completed.type);
                    continue;
                }
                SOOT_READY_TARGETS.put(
                        completed.entityId,
                        SootReadyTarget.forInventory(
                                request.sprite,
                                request.world,
                                request.startX,
                                request.startY,
                                request.startZ,
                                completed.targetX,
                                completed.targetY,
                                completed.targetZ
                        )
                );
            }
        }
    }

    private static void markSootNoResult(EntitySootSprite sprite, byte type) {
        if (sprite == null) {
            return;
        }
        int entityId = sprite.getEntityId();
        SOOT_NO_RESULTS.put(
                entityId,
                new SootNoResultState(
                        sprite,
                        type,
                        serverTick + Math.max(5, ModConfig.multithreadedMobPathfindingNoPathBackoffTicks)
                )
        );
    }

    private static void drainInvasionDensityCompleted(int maxCompletions) {
        CompletedInvasionDensitySearch completed;
        int completedCount = 0;
        while (completedCount < maxCompletions
                && (completed = COMPLETED_INVASION_DENSITY.poll()) != null) {
            if (!AsyncOptimizationExecutor.tryClaimCompletion()) {
                COMPLETED_INVASION_DENSITY.offer(completed);
                break;
            }
            completedCount++;
            forgetTask(completed.requestId);
            InvasionDensityHandle handle = INVASION_DENSITY_HANDLES_BY_REQUEST.remove(completed.requestId);
            if (handle == null) {
                continue;
            }
            InvasionDensityRequestState request = INVASION_DENSITY_PENDING.get(handle);
            if (request == null || request.requestId != completed.requestId) {
                continue;
            }
            INVASION_DENSITY_PENDING.remove(handle);
            INVASION_DENSITY_READY.put(
                    handle,
                    new InvasionDensityReadyState(request.world, completed.density, serverTick)
            );
        }
    }

    private static void drainTargetCompleted(int maxCompletions) {
        CompletedTargetSearch completed;
        int completedCount = 0;
        while (completedCount < maxCompletions
                && (completed = COMPLETED_TARGETS.poll()) != null) {
            if (!AsyncOptimizationExecutor.tryClaimCompletion()) {
                COMPLETED_TARGETS.offer(completed);
                break;
            }
            completedCount++;
            forgetTask(completed.requestId);
            TargetSelectionHandle handle = TARGET_HANDLES_BY_REQUEST.remove(completed.requestId);
            if (handle == null) {
                continue;
            }
            TargetRequestState request = TARGET_PENDING_REQUESTS.get(handle);
            if (request == null || request.requestId != completed.requestId) {
                continue;
            }
            TARGET_PENDING_REQUESTS.remove(handle);

            EntityCreature owner = request.owner;
            if (owner == null
                    || owner.isDead
                    || owner.worldObj != request.world
                    || distanceSq(owner.posX, owner.posY, owner.posZ,
                    request.startX, request.startY, request.startZ) > 64.0D
                    || completed.targetEntityId < 0) {
                TARGET_NO_RESULT_UNTIL.put(
                        handle,
                        serverTick + Math.max(2, ModConfig.multithreadedMobPathfindingNoPathBackoffTicks / 2)
                );
                continue;
            }

            Entity entity = owner.worldObj.getEntityByID(completed.targetEntityId);
            if (!(entity instanceof EntityLivingBase) || !entity.isEntityAlive()) {
                TARGET_NO_RESULT_UNTIL.put(
                        handle,
                        serverTick + Math.max(2, ModConfig.multithreadedMobPathfindingNoPathBackoffTicks / 2)
                );
                continue;
            }
            TARGET_READY_TARGETS.put(
                    handle,
                    new TargetReadyTarget(
                            request.world,
                            request.startX,
                            request.startY,
                            request.startZ,
                            completed.targetEntityId,
                            serverTick
                    )
            );
        }
    }

    private static void sweepExpired() {
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = PENDING_REQUESTS.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            RequestState request = PENDING_REQUESTS.get(entityId);
            if (request.quackling == null || request.quackling.isDead || serverTick - request.submittedAtTick > 200L) {
                cancelTask(request.requestId);
                iterator.remove();
            }
        }
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = NO_RESULT_UNTIL.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            if (NO_RESULT_UNTIL.get(entityId) <= serverTick) {
                iterator.remove();
                NO_RESULT_OWNERS.remove(entityId);
            }
        }
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = SOOT_PENDING_REQUESTS.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            SootRequestState request = SOOT_PENDING_REQUESTS.get(entityId);
            if (request.sprite == null || request.sprite.isDead || serverTick - request.submittedAtTick > 200L) {
                cancelTask(request.requestId);
                iterator.remove();
            }
        }
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = SOOT_READY_TARGETS.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            SootReadyTarget target = SOOT_READY_TARGETS.get(entityId);
            if (target.world == null || serverTick - target.createdAtTick > 40L) {
                iterator.remove();
            }
        }
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = SOOT_NO_RESULTS.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            if (SOOT_NO_RESULTS.get(entityId).untilTick <= serverTick) {
                iterator.remove();
            }
        }
        for (java.util.Iterator<InvasionDensityRequestState> iterator =
                INVASION_DENSITY_PENDING.values().iterator(); iterator.hasNext();) {
            InvasionDensityRequestState request = iterator.next();
            if (request.world == null || serverTick - request.submittedAtTick > 200L) {
                cancelTask(request.requestId);
                INVASION_DENSITY_HANDLES_BY_REQUEST.remove(request.requestId);
                iterator.remove();
            }
        }
        for (java.util.Iterator<InvasionDensityReadyState> iterator =
                INVASION_DENSITY_READY.values().iterator(); iterator.hasNext();) {
            InvasionDensityReadyState ready = iterator.next();
            if (ready.world == null || serverTick - ready.createdAtTick > 40L) {
                iterator.remove();
            }
        }
        for (java.util.Iterator<TargetRequestState> iterator = TARGET_PENDING_REQUESTS.values().iterator(); iterator.hasNext();) {
            TargetRequestState request = iterator.next();
            if (request.owner == null || request.owner.isDead || serverTick - request.submittedAtTick > 200L) {
                cancelTask(request.requestId);
                TARGET_HANDLES_BY_REQUEST.remove(request.requestId);
                iterator.remove();
            }
        }
        for (java.util.Iterator<TargetReadyTarget> iterator = TARGET_READY_TARGETS.values().iterator(); iterator.hasNext();) {
            TargetReadyTarget target = iterator.next();
            if (target.world == null || serverTick - target.createdAtTick > 40L) {
                iterator.remove();
            }
        }
        for (ObjectIterator<Reference2LongMap.Entry<TargetSelectionHandle>> iterator =
                TARGET_NO_RESULT_UNTIL.reference2LongEntrySet().fastIterator(); iterator.hasNext();) {
            if (iterator.next().getLongValue() <= serverTick) {
                iterator.remove();
            }
        }
    }

    private static FishingSnapshot capture(EntityQuackling quackling, IBlockAccess blocks) {
        int baseX = MathHelper.floor_double(quackling.posX);
        int baseY = MathHelper.floor_double(quackling.boundingBox.minY);
        int baseZ = MathHelper.floor_double(quackling.posZ);
        int minX = baseX - FISHING_SEARCH_RADIUS - 1;
        int maxX = baseX + FISHING_SEARCH_RADIUS + 1;
        int minY = Math.max(0, baseY - 3);
        int maxY = Math.min(255, baseY + 3);
        int minZ = baseZ - FISHING_SEARCH_RADIUS - 1;
        int maxZ = baseZ + FISHING_SEARCH_RADIUS + 1;
        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        int depth = maxZ - minZ + 1;
        long volume = (long) width * height * depth;
        if (volume <= 0L || volume > ModConfig.multithreadedMobPathfindingMaxSnapshotBlocks) {
            return null;
        }

        byte[] blocksSnapshot = new byte[(int) volume];
        int index = 0;
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    blocksSnapshot[index++] = classify(blocks, x, y, z);
                }
            }
        }
        return new FishingSnapshot(baseX, baseY, baseZ, minX, minY, minZ, width, height, depth, blocksSnapshot);
    }

    private static long estimateFishingSnapshotBlocks(EntityQuackling quackling) {
        int baseY = MathHelper.floor_double(quackling.boundingBox.minY);
        long width = FISHING_SEARCH_RADIUS * 2L + 3L;
        long height = Math.min(255, baseY + 3) - Math.max(0, baseY - 3) + 1L;
        return width > 0L && height > 0L && width <= Long.MAX_VALUE / height
                ? width * height * width
                : 0L;
    }

    private static byte classify(IBlockAccess blocks, int x, int y, int z) {
        Block block = blocks.getBlock(x, y, z);
        if (block == null || block.getMaterial() == Material.air) {
            return AIR;
        }
        if (block == Blocks.water || block == Blocks.flowing_water || block.getMaterial() == Material.water) {
            return WATER;
        }
        if (block.getMaterial().isLiquid()) {
            return LIQUID;
        }
        return block.getMaterial().blocksMovement() ? SOLID : AIR;
    }

    private static FishingSpot findFishingSpot(FishingSnapshot snapshot) {
        for (int radius = 0; radius <= FISHING_SEARCH_RADIUS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    for (int dy = -3; dy <= 3; dy++) {
                        int x = snapshot.baseX + dx;
                        int y = snapshot.baseY + dy;
                        int z = snapshot.baseZ + dz;
                        if (!snapshot.isFishingSpot(x, y, z)) {
                            continue;
                        }
                        FishingSpot water = snapshot.adjacentWater(x, y, z);
                        if (water != null) {
                            return new FishingSpot(x, y, z, water.waterX, water.waterY, water.waterZ);
                        }
                    }
                }
            }
        }
        return null;
    }

    private static double distanceSq(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        return dx * dx + dy * dy + dz * dz;
    }

    private static final class FishingSearchTask implements Runnable {
        private final int entityId;
        private final long requestId;
        private final FishingSnapshot snapshot;

        private FishingSearchTask(int entityId, long requestId, FishingSnapshot snapshot) {
            this.entityId = entityId;
            this.requestId = requestId;
            this.snapshot = snapshot;
        }

        @Override
        public void run() {
            FishingSpot spot = null;
            try {
                spot = findFishingSpot(snapshot);
            } catch (Throwable ignored) {
                // Snapshot contains no live game state; treat malformed searches as no result.
            }
            COMPLETED.add(new CompletedFishingSearch(entityId, requestId, spot));
        }
    }

    private static final class SootItemSearchTask implements Runnable {
        private final int entityId;
        private final long requestId;
        private final SootItemCandidate candidates;
        private final double startX;
        private final double startY;
        private final double startZ;

        private SootItemSearchTask(int entityId, long requestId, SootItemCandidate candidates,
                double startX, double startY, double startZ) {
            this.entityId = entityId;
            this.requestId = requestId;
            this.candidates = candidates;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
        }

        @Override
        public void run() {
            int targetEntityId = -1;
            double bestDistance = Double.MAX_VALUE;
            try {
                for (int i = 0; i < candidates.count; i++) {
                    double distance = distanceSq(candidates.x[i], candidates.y[i], candidates.z[i], startX, startY, startZ);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        targetEntityId = candidates.entityIds[i];
                    }
                }
            } catch (RuntimeException ignored) {
                targetEntityId = -1;
            }
            COMPLETED_SOOT.add(new CompletedSootSearch(
                    entityId, requestId, SOOT_ITEM_TARGET, targetEntityId, targetEntityId >= 0, 0, 0, 0
            ));
        }
    }

    private static final class SootInventorySearchTask implements Runnable {
        private final int entityId;
        private final long requestId;
        private final SootInventoryCandidate candidates;
        private final double startX;
        private final double startY;
        private final double startZ;

        private SootInventorySearchTask(int entityId, long requestId, SootInventoryCandidate candidates,
                double startX, double startY, double startZ) {
            this.entityId = entityId;
            this.requestId = requestId;
            this.candidates = candidates;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
        }

        @Override
        public void run() {
            int targetX = 0;
            int targetY = 0;
            int targetZ = 0;
            double bestDistance = Double.MAX_VALUE;
            boolean found = false;
            try {
                for (int i = 0; i < candidates.count; i++) {
                    double distance = distanceSq(candidates.x[i] + 0.5D, candidates.y[i] + 0.5D, candidates.z[i] + 0.5D,
                            startX, startY, startZ);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        targetX = candidates.x[i];
                        targetY = candidates.y[i];
                        targetZ = candidates.z[i];
                        found = true;
                    }
                }
            } catch (RuntimeException ignored) {
                found = false;
            }
            COMPLETED_SOOT.add(new CompletedSootSearch(
                    entityId,
                    requestId,
                    SOOT_INVENTORY_TARGET,
                    -1,
                    found,
                    found ? targetX : 0,
                    found ? targetY : 0,
                    found ? targetZ : 0
            ));
        }
    }

    private static final class InvasionDensitySearchTask implements Runnable {
        private final long requestId;
        private final int[] coordinateHashes;

        private InvasionDensitySearchTask(long requestId, int[] coordinateHashes) {
            this.requestId = requestId;
            this.coordinateHashes = coordinateHashes;
        }

        @Override
        public void run() {
            Int2IntOpenHashMap density = new Int2IntOpenHashMap();
            try {
                for (int i = 0; i < coordinateHashes.length; i++) {
                    int coordinateHash = coordinateHashes[i];
                    int count = density.get(coordinateHash);
                    if (count < 7) {
                        density.put(coordinateHash, count + 1);
                    }
                }
            } catch (RuntimeException ignored) {
                density.clear();
            }
            COMPLETED_INVASION_DENSITY.add(
                    new CompletedInvasionDensitySearch(requestId, density)
            );
        }
    }

    private static final class TargetSearchTask implements Runnable {
        private final long requestId;
        private final TargetCandidateSnapshot candidates;
        private final double startX;
        private final double startY;
        private final double startZ;

        private TargetSearchTask(long requestId,
                TargetCandidateSnapshot candidates, double startX, double startY, double startZ) {
            this.requestId = requestId;
            this.candidates = candidates;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
        }

        @Override
        public void run() {
            int targetEntityId = -1;
            double bestDistance = Double.MAX_VALUE;
            try {
                for (int i = 0; i < candidates.count; i++) {
                    double distance = distanceSq(
                            candidates.x[i], candidates.y[i], candidates.z[i], startX, startY, startZ
                    );
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        targetEntityId = candidates.entityIds[i];
                    }
                }
            } catch (RuntimeException ignored) {
                targetEntityId = -1;
            }
            COMPLETED_TARGETS.add(new CompletedTargetSearch(requestId, targetEntityId));
        }
    }

    private static final class TargetCandidateSnapshot {
        final int count;
        final int[] entityIds;
        final double[] x;
        final double[] y;
        final double[] z;

        private TargetCandidateSnapshot(int count, int[] entityIds, double[] x, double[] y, double[] z) {
            this.count = count;
            this.entityIds = entityIds;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class FishingSnapshot {
        final int baseX;
        final int baseY;
        final int baseZ;
        final int minX;
        final int minY;
        final int minZ;
        final int width;
        final int height;
        final int depth;
        final byte[] blocks;

        private FishingSnapshot(int baseX, int baseY, int baseZ, int minX, int minY, int minZ,
                int width, int height, int depth, byte[] blocks) {
            this.baseX = baseX;
            this.baseY = baseY;
            this.baseZ = baseZ;
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.blocks = blocks;
        }

        byte block(int x, int y, int z) {
            int localX = x - minX;
            int localY = y - minY;
            int localZ = z - minZ;
            if (localX < 0 || localX >= width || localY < 0 || localY >= height || localZ < 0 || localZ >= depth) {
                return SOLID;
            }
            return blocks[(localY * depth + localZ) * width + localX];
        }

        boolean isFishingSpot(int x, int y, int z) {
            byte feet = block(x, y, z);
            byte head = block(x, y + 1, z);
            byte floor = block(x, y - 1, z);
            return feet == AIR && head == AIR && floor == SOLID;
        }

        FishingSpot adjacentWater(int x, int y, int z) {
            int[] offsetX = {1, -1, 0, 0};
            int[] offsetZ = {0, 0, 1, -1};
            for (int i = 0; i < offsetX.length; i++) {
                int waterX = x + offsetX[i];
                int waterZ = z + offsetZ[i];
                if (block(waterX, y, waterZ) == WATER) {
                    return new FishingSpot(x, y, z, waterX, y, waterZ);
                }
                if (block(waterX, y - 1, waterZ) == WATER) {
                    return new FishingSpot(x, y, z, waterX, y - 1, waterZ);
                }
            }
            return null;
        }
    }

    private static final class RequestState {
        final long requestId;
        final EntityQuackling quackling;
        final net.minecraft.world.World world;
        final double startX;
        final double startY;
        final double startZ;
        final long submittedAtTick;

        private RequestState(long requestId, EntityQuackling quackling, double startX, double startY,
                double startZ, long submittedAtTick) {
            this.requestId = requestId;
            this.quackling = quackling;
            this.world = quackling.worldObj;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.submittedAtTick = submittedAtTick;
        }

        boolean matches(EntityQuackling current) {
            return quackling == current
                    && world == current.worldObj
                    && distanceSq(startX, startY, startZ, current.posX, current.posY, current.posZ) <= 16.0D;
        }
    }

    private static final class ReadyFishingSpot {
        final EntityQuackling quackling;
        final FishingSpot spot;

        private ReadyFishingSpot(EntityQuackling quackling, FishingSpot spot) {
            this.quackling = quackling;
            this.spot = spot;
        }
    }

    private static final class SootRequestState {
        final long requestId;
        final byte type;
        final EntitySootSprite sprite;
        final World world;
        final double startX;
        final double startY;
        final double startZ;
        final double horizontalRange;
        final double verticalRange;
        final SootSpriteTargetCache.TileValidator validator;
        final long submittedAtTick;

        private SootRequestState(long requestId, byte type, EntitySootSprite sprite,
                double horizontalRange, double verticalRange,
                SootSpriteTargetCache.TileValidator validator, long submittedAtTick) {
            this.requestId = requestId;
            this.type = type;
            this.sprite = sprite;
            this.world = sprite.worldObj;
            this.startX = sprite.posX;
            this.startY = sprite.posY;
            this.startZ = sprite.posZ;
            this.horizontalRange = horizontalRange;
            this.verticalRange = verticalRange;
            this.validator = validator;
            this.submittedAtTick = submittedAtTick;
        }

        static SootRequestState forItem(long requestId, EntitySootSprite sprite,
                double horizontalRange, double verticalRange, long submittedAtTick) {
            return new SootRequestState(
                    requestId,
                    SOOT_ITEM_TARGET,
                    sprite,
                    horizontalRange,
                    verticalRange,
                    null,
                    submittedAtTick
            );
        }

        static SootRequestState forInventory(long requestId, EntitySootSprite sprite,
                int horizontalRange, int verticalRange,
                SootSpriteTargetCache.TileValidator validator, long submittedAtTick) {
            return new SootRequestState(
                    requestId,
                    SOOT_INVENTORY_TARGET,
                    sprite,
                    horizontalRange,
                    verticalRange,
                    validator,
                    submittedAtTick
            );
        }

        boolean matchesItem(EntitySootSprite current, double horizontal, double vertical) {
            return sprite == current
                    && type == SOOT_ITEM_TARGET
                    && world == current.worldObj
                    && horizontalRange == horizontal
                    && verticalRange == vertical
                    && distanceSq(startX, startY, startZ, current.posX, current.posY, current.posZ) <= 16.0D;
        }

        boolean matchesInventory(EntitySootSprite current, int horizontal, int vertical,
                SootSpriteTargetCache.TileValidator currentValidator) {
            return sprite == current
                    && type == SOOT_INVENTORY_TARGET
                    && world == current.worldObj
                    && horizontalRange == horizontal
                    && verticalRange == vertical
                    && validator == currentValidator
                    && distanceSq(startX, startY, startZ, current.posX, current.posY, current.posZ) <= 16.0D;
        }
    }

    private static final class SootReadyTarget {
        final EntitySootSprite sprite;
        final byte type;
        final World world;
        final double startX;
        final double startY;
        final double startZ;
        final int targetEntityId;
        final int targetX;
        final int targetY;
        final int targetZ;
        final long createdAtTick;

        private SootReadyTarget(EntitySootSprite sprite, byte type, World world, double startX, double startY, double startZ,
                int targetEntityId, int targetX, int targetY, int targetZ, long createdAtTick) {
            this.sprite = sprite;
            this.type = type;
            this.world = world;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.targetEntityId = targetEntityId;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.createdAtTick = createdAtTick;
        }

        static SootReadyTarget forItem(EntitySootSprite sprite, World world, double startX, double startY, double startZ, int targetEntityId) {
            return new SootReadyTarget(
                    sprite,
                    SOOT_ITEM_TARGET,
                    world,
                    startX,
                    startY,
                    startZ,
                    targetEntityId,
                    0,
                    0,
                    0,
                    serverTick
            );
        }

        static SootReadyTarget forInventory(EntitySootSprite sprite, World world, double startX, double startY, double startZ,
                int targetX, int targetY, int targetZ) {
            return new SootReadyTarget(
                    sprite,
                    SOOT_INVENTORY_TARGET,
                    world,
                    startX,
                    startY,
                    startZ,
                    -1,
                    targetX,
                    targetY,
                    targetZ,
                    serverTick
            );
        }
    }

    private static final class SootNoResultState {
        final EntitySootSprite sprite;
        final byte type;
        final long untilTick;

        private SootNoResultState(EntitySootSprite sprite, byte type, long untilTick) {
            this.sprite = sprite;
            this.type = type;
            this.untilTick = untilTick;
        }
    }

    private static final class InvasionDensityRequestState {
        final long requestId;
        final World world;
        final long submittedAtTick;

        private InvasionDensityRequestState(long requestId, World world, long submittedAtTick) {
            this.requestId = requestId;
            this.world = world;
            this.submittedAtTick = submittedAtTick;
        }
    }

    private static final class InvasionDensityReadyState {
        final World world;
        final Int2IntOpenHashMap density;
        final long createdAtTick;

        private InvasionDensityReadyState(World world, Int2IntOpenHashMap density, long createdAtTick) {
            this.world = world;
            this.density = density;
            this.createdAtTick = createdAtTick;
        }
    }

    private static final class TargetRequestState {
        final long requestId;
        final EntityCreature owner;
        final World world;
        final double startX;
        final double startY;
        final double startZ;
        final long submittedAtTick;

        private TargetRequestState(long requestId, EntityCreature owner,
                double startX, double startY, double startZ, long submittedAtTick) {
            this.requestId = requestId;
            this.owner = owner;
            this.world = owner.worldObj;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.submittedAtTick = submittedAtTick;
        }

        boolean matches(EntityCreature current) {
            return world == current.worldObj
                    && distanceSq(startX, startY, startZ, current.posX, current.posY, current.posZ) <= 16.0D;
        }
    }

    private static final class TargetReadyTarget {
        final World world;
        final double startX;
        final double startY;
        final double startZ;
        final int targetEntityId;
        final long createdAtTick;

        private TargetReadyTarget(World world, double startX, double startY, double startZ,
                int targetEntityId, long createdAtTick) {
            this.world = world;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.targetEntityId = targetEntityId;
            this.createdAtTick = createdAtTick;
        }
    }

    private static final class CompletedFishingSearch {
        final int entityId;
        final long requestId;
        final FishingSpot spot;

        private CompletedFishingSearch(int entityId, long requestId, FishingSpot spot) {
            this.entityId = entityId;
            this.requestId = requestId;
            this.spot = spot;
        }
    }

    private static final class CompletedSootSearch {
        final int entityId;
        final long requestId;
        final byte type;
        final int targetEntityId;
        final boolean found;
        final int targetX;
        final int targetY;
        final int targetZ;

        private CompletedSootSearch(int entityId, long requestId, byte type,
                int targetEntityId, boolean found, int targetX, int targetY, int targetZ) {
            this.entityId = entityId;
            this.requestId = requestId;
            this.type = type;
            this.targetEntityId = targetEntityId;
            this.found = found;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
        }
    }

    private static final class CompletedInvasionDensitySearch {
        final long requestId;
        final Int2IntOpenHashMap density;

        private CompletedInvasionDensitySearch(long requestId, Int2IntOpenHashMap density) {
            this.requestId = requestId;
            this.density = density;
        }
    }

    private static final class CompletedTargetSearch {
        final long requestId;
        final int targetEntityId;

        private CompletedTargetSearch(long requestId, int targetEntityId) {
            this.requestId = requestId;
            this.targetEntityId = targetEntityId;
        }
    }
}

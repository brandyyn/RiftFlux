package com.voidsrift.riftflux.optimization;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap3D;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.Loader;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

/**
 * Asynchronous vanilla-style ground path search.
 *
 * <p>Only immutable collision bytes cross the thread boundary. Snapshot creation, full live-world path
 * revalidation, and completed-path application stay on the server thread; workers never read a World or Entity.</p>
 */
public final class AsyncMobPathfinding {
    public static final int DECLINE = 0;
    public static final int READY = 1;
    public static final int PENDING = 2;

    private static final byte CLEAR = 0;
    private static final byte SOLID = 1;
    private static final byte WATER = 2;
    private static final byte LAVA = 3;
    private static final byte FENCE = 4;
    private static final byte TRAPDOOR = 5;
    private static final byte WOOD_DOOR_OPEN = 6;
    private static final byte WOOD_DOOR_CLOSED = 7;
    private static final byte SPECIAL_PASSABLE = 8;

    private static final Int2ObjectOpenHashMap<RequestState> PENDING_REQUESTS = new Int2ObjectOpenHashMap<RequestState>();
    private static final Int2ObjectOpenHashMap<CachedPath> CACHED_PATHS = new Int2ObjectOpenHashMap<CachedPath>();
    private static final Int2ObjectOpenHashMap<NoPathState> NO_PATHS = new Int2ObjectOpenHashMap<NoPathState>();
    private static final Int2DoubleOpenHashMap REQUESTED_SPEEDS = new Int2DoubleOpenHashMap();
    private static final Int2IntOpenHashMap SUBMISSIONS_BY_DIMENSION = new Int2IntOpenHashMap();
    private static final ConcurrentLinkedQueue<CompletedSearch> COMPLETED = new ConcurrentLinkedQueue<CompletedSearch>();
    private static ConcurrentLinkedQueue<Runnable> externalCompleted = new ConcurrentLinkedQueue<>();
    private static int externalOutstanding;
    private static final int MAX_COMPLETIONS_PER_TICK = 8;

    private static long nextRequestId = 1L;
    private static long serverTick;
    private static int submissionsThisTick;
    private static volatile Thread serverThread;

    static {
        REQUESTED_SPEEDS.defaultReturnValue(Double.NaN);
    }

    private AsyncMobPathfinding() {}

    public static final class DispatchResult {
        public final int status;
        public final PathEntity path;

        private DispatchResult(int status, PathEntity path) {
            this.status = status;
            this.path = path;
        }
    }

    public static synchronized void start() {
        if (!ModConfig.multithreadedMobPathfindingEnabled
                || (com.voidsrift.riftflux.util.ModPresence.isLoaded("optimizationsandtweaks")
                        && !(ModConfig.millenaireAsyncPathfindingEnabled && Loader.isModLoaded("millenaire")))
                || AsyncOptimizationExecutor.isRunning()) {
            return;
        }
        AsyncOptimizationExecutor.start();
    }

    public static synchronized void stop() {
        AsyncOptimizationExecutor.stop();
        for (RequestState request : PENDING_REQUESTS.values()) {
            if (request != null) {
                BlockRevisionTracker.release(request.world, request.snapshot.revisions);
            }
        }
        PENDING_REQUESTS.clear();
        CACHED_PATHS.clear();
        NO_PATHS.clear();
        REQUESTED_SPEEDS.clear();
        SUBMISSIONS_BY_DIMENSION.clear();
        COMPLETED.clear();
        externalCompleted = new ConcurrentLinkedQueue<>();
        externalOutstanding = 0;
        serverThread = null;
        serverTick = 0L;
        submissionsThisTick = 0;
    }

    public static void recordRequestedSpeed(EntityLiving entity, double speed) {
        if (entity != null && !entity.worldObj.isRemote && ModConfig.multithreadedMobPathfindingEnabled) {
            REQUESTED_SPEEDS.put(entity.getEntityId(), speed);
        }
    }

    public static boolean isServerThread() {
        return Thread.currentThread() == serverThread;
    }

    /** Entry point for planners that already supply integer start and goal coordinates. */
    public static boolean submitBlockPath(World world, int startX, int startY, int startZ,
                                          int targetX, int targetY, int targetZ, boolean doors,
                                          boolean swim, boolean drop, int horizontalTolerance,
                                          int verticalTolerance, Consumer<PathEntity> completion) {
        if (!isServerThread() || world.isRemote || !AsyncOptimizationExecutor.isRunning()
                || AsyncOptimizationExecutor.remainingCapacity() == 0
                || externalOutstanding >= ModConfig.multithreadedMobPathfindingQueueSize) {
            return false;
        }
        int dimensionId = world.provider.dimensionId;
        if (submissionsThisTick >= ModConfig.multithreadedMobPathfindingMaxSubmissionsPerTick
                || SUBMISSIONS_BY_DIMENSION.get(dimensionId)
                >= ModConfig.multithreadedMobPathfindingMaxSubmissionsPerDimensionPerTick) {
            return false;
        }
        if (startY < 0 || startY > 254 || targetY < 0 || targetY > 254) {
            return false;
        }
        int horizontalMargin = Math.max(8, horizontalTolerance);
        int verticalMargin = Math.max(8, verticalTolerance);
        int minX = Math.min(startX, targetX) - horizontalMargin;
        int minY = Math.max(0, Math.min(startY, targetY) - verticalMargin);
        int minZ = Math.min(startZ, targetZ) - horizontalMargin;
        int maxX = Math.max(startX, targetX) + horizontalMargin;
        int maxY = Math.min(255, Math.max(startY, targetY) + verticalMargin);
        int maxZ = Math.max(startZ, targetZ) + horizontalMargin;
        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        int depth = maxZ - minZ + 1;
        long volume = (long) width * height * depth;
        if (volume > ModConfig.multithreadedMobPathfindingMaxSnapshotBlocks
                || !world.checkChunksExist(minX - 1, minY, minZ - 1, maxX + 1, maxY, maxZ + 1)
                || !AsyncOptimizationExecutor.tryClaimSnapshot(volume)) {
            return false;
        }
        ChunkCache blocks = new ChunkCache(world, minX, minY, minZ, maxX, maxY, maxZ, 1);
        byte[] collision = captureCollision(blocks, minX, minY, minZ, maxX, maxY, maxZ, (int) volume);
        PathSnapshot snapshot = new PathSnapshot(minX, minY, minZ, width, height, depth, collision,
                startX, startY, startZ, targetX, targetY, targetZ, 1, 2, drop ? 3 : 1,
                ModConfig.multithreadedMobPathfindingMaxVisitedNodes, width + height + depth,
                doors, doors, !swim, false, false, false, null);
        ConcurrentLinkedQueue<Runnable> results = externalCompleted;
        if (!AsyncOptimizationExecutor.submit(() -> {
            PathEntity path = search(snapshot, horizontalTolerance, verticalTolerance, false);
            results.offer(() -> completion.accept(path));
        })) {
            AsyncOptimizationExecutor.releaseSnapshot(volume);
            return false;
        }
        externalOutstanding++;
        submissionsThisTick++;
        SUBMISSIONS_BY_DIMENSION.addTo(dimensionId, 1);
        return true;
    }

    static boolean drainOneExternalPath() {
        if (externalCompleted.isEmpty() || !AsyncOptimizationExecutor.tryClaimCompletion()) {
            return false;
        }
        externalOutstanding--;
        externalCompleted.remove().run();
        return true;
    }

    public static DispatchResult request(
            Entity entity,
            IBlockAccess blocks,
            double targetX,
            double targetY,
            double targetZ,
            float maxDistance,
            boolean woodenDoorAllowed,
            boolean movementBlockAllowed,
            boolean pathingInWater,
            boolean canDrown
    ) {
        if (!ModConfig.multithreadedMobPathfindingEnabled
                || !AsyncOptimizationExecutor.isRunning()
                || entity == null
                || entity.worldObj == null
                || entity.worldObj.isRemote
                || blocks == null) {
            return new DispatchResult(DECLINE, null);
        }

        int entityId = entity.getEntityId();
        double requestedSpeed = REQUESTED_SPEEDS.remove(entityId);
        if (Double.isNaN(requestedSpeed)) {
            requestedSpeed = 1.0D;
        }
        CachedPath cached = CACHED_PATHS.get(entityId);
        if (cached != null) {
            if (cached.entity == entity && cached.isValid(entity, targetX, targetY, targetZ, serverTick)) {
                CACHED_PATHS.remove(entityId);
                return new DispatchResult(READY, copyPath(cached.path));
            }
            CACHED_PATHS.remove(entityId);
        }

        RequestState pending = PENDING_REQUESTS.get(entityId);
        if (pending != null && pending.entity == entity
                && pending.matches(entity.worldObj, targetX, targetY, targetZ)) {
            return new DispatchResult(PENDING, null);
        }
        if (pending != null) {
            pending.task.cancel();
            BlockRevisionTracker.release(pending.world, pending.snapshot.revisions);
            PENDING_REQUESTS.remove(entityId);
        }

        NoPathState noPath = NO_PATHS.get(entityId);
        if (noPath != null) {
            if (noPath.entity == entity && noPath.matches(targetX, targetY, targetZ, serverTick)) {
                return new DispatchResult(PENDING, null);
            }
            NO_PATHS.remove(entityId);
        }

        // Defer instead of doing synchronous A* when this tick's snapshot budget or worker queue is saturated.
        int dimensionId = entity.worldObj.provider.dimensionId;
        if (submissionsThisTick >= ModConfig.multithreadedMobPathfindingMaxSubmissionsPerTick
                || SUBMISSIONS_BY_DIMENSION.get(dimensionId)
                >= ModConfig.multithreadedMobPathfindingMaxSubmissionsPerDimensionPerTick
                || AsyncOptimizationExecutor.remainingCapacity() == 0) {
            return new DispatchResult(PENDING, null);
        }
        SnapshotBounds bounds = calculateSnapshotBounds(entity, targetX, targetY, targetZ);
        if (bounds == null
                || bounds.volume > ModConfig.multithreadedMobPathfindingMaxSnapshotBlocks
                || !AsyncOptimizationExecutor.tryClaimSnapshot(bounds.volume)) {
            return new DispatchResult(PENDING, null);
        }
        PathSnapshot snapshot = snapshot(
                entity,
                blocks,
                bounds,
                maxDistance,
                woodenDoorAllowed,
                movementBlockAllowed,
                pathingInWater,
                canDrown
        );
        if (snapshot == null) {
            AsyncOptimizationExecutor.releaseSnapshot(bounds.volume);
            return new DispatchResult(DECLINE, null);
        }

        submissionsThisTick++;
        SUBMISSIONS_BY_DIMENSION.addTo(dimensionId, 1);

        long requestId = nextRequestId++;
        AsyncOptimizationExecutor.TaskHandle task = AsyncOptimizationExecutor.submitTask(
                new SearchTask(entityId, requestId, snapshot)
        );
        if (task == null) {
            BlockRevisionTracker.release(entity.worldObj, snapshot.revisions);
            AsyncOptimizationExecutor.releaseSnapshot(bounds.volume);
            return new DispatchResult(DECLINE, null);
        }
        PENDING_REQUESTS.put(entityId, new RequestState(
                requestId,
                entity,
                targetX,
                targetY,
                targetZ,
                requestedSpeed,
                snapshot,
                serverTick,
                task
        ));
        return new DispatchResult(PENDING, null);
    }

    static void beginServerTick() {
        serverThread = Thread.currentThread();
        serverTick++;
        submissionsThisTick = 0;
        SUBMISSIONS_BY_DIMENSION.clear();
    }

    public static void drainCompleted() {
        drainCompleted(MAX_COMPLETIONS_PER_TICK);
    }

    static boolean drainOneCompleted() {
        if (COMPLETED.isEmpty()) {
            return false;
        }
        drainCompleted(1);
        return true;
    }

    private static void drainCompleted(int maxCompletions) {
        CompletedSearch completed;
        int completedCount = 0;
        while (completedCount < maxCompletions
                && (completed = COMPLETED.poll()) != null) {
            if (!AsyncOptimizationExecutor.tryClaimCompletion()) {
                COMPLETED.offer(completed);
                break;
            }
            completedCount++;
            RequestState state = PENDING_REQUESTS.get(completed.entityId);
            if (state == null || state.requestId != completed.requestId) {
                continue;
            }
            PENDING_REQUESTS.remove(completed.entityId);

            try {
                Entity entity = state.entity;
                if (completed.path == null) {
                    if (ModConfig.multithreadedMobPathfindingNoPathBackoffTicks > 0) {
                        NO_PATHS.put(
                                completed.entityId,
                                new NoPathState(
                                        entity,
                                        state.targetX,
                                        state.targetY,
                                        state.targetZ,
                                        serverTick + ModConfig.multithreadedMobPathfindingNoPathBackoffTicks
                                )
                        );
                    }
                    continue;
                }

                if (entity == null || entity.isDead || entity.worldObj != state.world) {
                    continue;
                }
                if (distanceSq(entity.posX, entity.posY, entity.posZ, state.startX, state.startY, state.startZ) > 64.0D) {
                    continue;
                }
                if (entity instanceof EntityLiving) {
                    Entity currentTarget = ((EntityLiving) entity).getAttackTarget();
                    if (currentTarget != null
                            && distanceSq(currentTarget.posX, currentTarget.posY, currentTarget.posZ,
                            state.targetX, state.targetY, state.targetZ) > 4.0D) {
                        continue;
                    }
                }
                if (!isPathStillValid(entity, completed.path, state)) {
                    // The worker searched an older immutable collision snapshot. Do not install a
                    // path that is already blocked by a main-thread world change.
                    continue;
                }

                CACHED_PATHS.put(
                        completed.entityId,
                        new CachedPath(
                                entity,
                                copyPath(completed.path),
                                entity.posX,
                                entity.posY,
                                entity.posZ,
                                state.targetX,
                                state.targetY,
                                state.targetZ,
                                serverTick + 20L
                        )
                );
                if (entity instanceof EntityLiving) {
                    ((EntityLiving) entity).getNavigator().setPath(copyPath(completed.path), state.speed);
                }
                PathPoint finalPoint = completed.path.getFinalPathPoint();
                if (finalPoint != null
                        && distanceSq(finalPoint.xCoord + 0.5D, finalPoint.yCoord + 0.5D, finalPoint.zCoord + 0.5D,
                        state.targetX, state.targetY, state.targetZ) > 4.0D
                        && ModConfig.multithreadedMobPathfindingNoPathBackoffTicks > 0) {
                    NO_PATHS.put(
                            completed.entityId,
                            new NoPathState(
                                    entity,
                                    state.targetX,
                                    state.targetY,
                                    state.targetZ,
                                    serverTick + ModConfig.multithreadedMobPathfindingNoPathBackoffTicks
                            )
                    );
                }
            } finally {
                BlockRevisionTracker.release(state.world, state.snapshot.revisions);
            }
        }

        if (serverTick % 200L == 0L) {
            sweepExpired();
        }
    }

    private static void sweepExpired() {
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = CACHED_PATHS.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            if (CACHED_PATHS.get(entityId).expiresAtTick < serverTick) {
                iterator.remove();
            }
        }
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = NO_PATHS.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            if (NO_PATHS.get(entityId).expiresAtTick < serverTick) {
                iterator.remove();
            }
        }
        for (it.unimi.dsi.fastutil.ints.IntIterator iterator = PENDING_REQUESTS.keySet().iterator(); iterator.hasNext();) {
            int entityId = iterator.nextInt();
            RequestState request = PENDING_REQUESTS.get(entityId);
            if (request.entity == null || request.entity.isDead || serverTick - request.submittedAtTick > 200L) {
                request.task.cancel();
                BlockRevisionTracker.release(request.world, request.snapshot.revisions);
                iterator.remove();
            }
        }
    }

    private static PathSnapshot snapshot(
            Entity entity,
            IBlockAccess blocks,
            SnapshotBounds bounds,
            float maxDistance,
            boolean woodenDoorAllowed,
            boolean movementBlockAllowed,
            boolean pathingInWater,
            boolean canDrown
    ) {
        byte[] collision = captureCollision(blocks, bounds.minX, bounds.minY, bounds.minZ,
                bounds.maxX, bounds.maxY, bounds.maxZ, (int) bounds.volume);

        boolean inWater = entity.isInWater();
        boolean inLava = entity.handleLavaMovement();
        BlockRevisionTracker.RevisionSnapshot revisions = BlockRevisionTracker.capture(
                entity.worldObj, bounds.minX, bounds.minZ, bounds.maxX, bounds.maxZ
        );
        return new PathSnapshot(
                bounds.minX,
                bounds.minY,
                bounds.minZ,
                bounds.width,
                bounds.height,
                bounds.depth,
                collision,
                bounds.startX,
                bounds.startY,
                bounds.startZ,
                bounds.targetBlockX,
                bounds.targetBlockY,
                bounds.targetBlockZ,
                bounds.entityWidth,
                bounds.entityHeight,
                Math.max(1, entity.getMaxSafePointTries()),
                Math.max(1, ModConfig.multithreadedMobPathfindingMaxVisitedNodes),
                maxDistance,
                woodenDoorAllowed,
                movementBlockAllowed,
                pathingInWater,
                canDrown,
                inWater,
                inLava,
                revisions
        );
    }

    private static byte[] captureCollision(IBlockAccess blocks, int minX, int minY, int minZ,
                                           int maxX, int maxY, int maxZ, int volume) {
        byte[] collision = new byte[volume];
        int index = 0;
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    collision[index++] = classify(blocks, x, y, z);
                }
            }
        }
        return collision;
    }

    private static SnapshotBounds calculateSnapshotBounds(
            Entity entity,
            double targetX,
            double targetY,
            double targetZ
    ) {
        int startX = MathHelper.floor_double(entity.boundingBox.minX);
        int startY = MathHelper.floor_double(entity.boundingBox.minY + 0.5D);
        int startZ = MathHelper.floor_double(entity.boundingBox.minZ);
        int targetBlockX = MathHelper.floor_double(targetX - entity.width / 2.0F);
        int targetBlockY = MathHelper.floor_double(targetY);
        int targetBlockZ = MathHelper.floor_double(targetZ - entity.width / 2.0F);
        int entityWidth = MathHelper.floor_float(entity.width + 1.0F);
        int entityHeight = MathHelper.floor_float(entity.height + 1.0F);
        int horizontalMargin = 8;
        int minX = Math.min(startX, targetBlockX) - horizontalMargin;
        int maxX = Math.max(startX, targetBlockX) + horizontalMargin + entityWidth;
        int minY = Math.max(0, Math.min(startY, targetBlockY) - 8);
        int maxY = Math.min(255, Math.max(startY, targetBlockY) + 8 + entityHeight);
        int minZ = Math.min(startZ, targetBlockZ) - horizontalMargin;
        int maxZ = Math.max(startZ, targetBlockZ) + horizontalMargin + entityWidth;
        long width = (long)maxX - minX + 1L;
        long height = (long)maxY - minY + 1L;
        long depth = (long)maxZ - minZ + 1L;
        if (width <= 0L || height <= 0L || depth <= 0L) {
            return null;
        }
        if (width > Long.MAX_VALUE / height) {
            return null;
        }
        long area = width * height;
        long volume = area > Long.MAX_VALUE / depth ? Long.MAX_VALUE : area * depth;
        if (volume <= 0L || volume > Integer.MAX_VALUE) {
            return null;
        }
        return new SnapshotBounds(
                startX,
                startY,
                startZ,
                targetBlockX,
                targetBlockY,
                targetBlockZ,
                entityWidth,
                entityHeight,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                (int) width,
                (int) height,
                (int) depth,
                volume
        );
    }

    /**
     * Revalidates every returned node against the live world before the path can be installed.
     * Snapshot A* is deliberately approximate; this main-thread gate keeps a stale snapshot from
     * making a mob walk through a block placed while the worker was running.
     */
    private static boolean isPathStillValid(Entity entity, PathEntity path, RequestState state) {
        if (path == null || path.getCurrentPathLength() == 0) {
            return false;
        }
        World world = entity.worldObj;
        boolean unchangedSnapshot = BlockRevisionTracker.matches(world, state.snapshot.revisions);
        PathPoint previous = null;
        for (int i = 0; i < path.getCurrentPathLength(); i++) {
            PathPoint point = path.getPathPointFromIndex(i);
            if (point == null || !world.blockExists(point.xCoord, point.yCoord, point.zCoord)) {
                return false;
            }
            if (previous != null) {
                int stepDistance = Math.abs(point.xCoord - previous.xCoord)
                        + Math.abs(point.yCoord - previous.yCoord)
                        + Math.abs(point.zCoord - previous.zCoord);
                if (stepDistance > 2) {
                    return false;
                }
            }
            if (!unchangedSnapshot
                    && !isLiveNodeClear(world, point.xCoord, point.yCoord, point.zCoord, state)) {
                return false;
            }
            previous = point;
        }
        return true;
    }

    private static boolean isLiveNodeClear(World world, int x, int y, int z, RequestState state) {
        for (int bx = x; bx < x + state.entityWidth; bx++) {
            for (int by = y; by < y + state.entityHeight; by++) {
                for (int bz = z; bz < z + state.entityWidth; bz++) {
                    byte code = classify(world, bx, by, bz);
                    if (code == CLEAR) {
                        continue;
                    }
                    if (code == SPECIAL_PASSABLE) {
                        continue;
                    }
                    if (code == WATER) {
                        if (state.pathingInWater) {
                            return false;
                        }
                    } else if (code == LAVA) {
                        if (!state.inLava) {
                            return false;
                        }
                    } else if (code == WOOD_DOOR_OPEN) {
                        if (!state.woodenDoorAllowed) {
                            return false;
                        }
                    } else if (code == WOOD_DOOR_CLOSED) {
                        if (!state.woodenDoorAllowed || !state.movementBlockAllowed) {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static byte classify(IBlockAccess blocks, int x, int y, int z) {
        try {
            Block block = blocks.getBlock(x, y, z);
            if (block == null || block.getMaterial() == Material.air) return CLEAR;
            if (block == Blocks.flowing_water || block == Blocks.water) return WATER;
            if (block.getMaterial() == Material.lava) return LAVA;
            if (block == Blocks.trapdoor) {
                return block.getBlocksMovement(blocks, x, y, z) ? SPECIAL_PASSABLE : TRAPDOOR;
            }
            if (block == Blocks.wooden_door) {
                return block.getBlocksMovement(blocks, x, y, z) ? WOOD_DOOR_OPEN : WOOD_DOOR_CLOSED;
            }
            boolean passable = block.getBlocksMovement(blocks, x, y, z);
            if (passable) return CLEAR;
            int renderType = block.getRenderType();
            if (renderType == 9 || renderType == 11 || renderType == 32 || block == Blocks.fence_gate) return FENCE;
            return SOLID;
        } catch (Throwable ignored) {
            return SOLID;
        }
    }

    private static PathEntity copyPath(PathEntity source) {
        if (source == null) return null;
        int length = source.getCurrentPathLength();
        PathPoint[] points = new PathPoint[length];
        for (int i = 0; i < length; i++) {
            PathPoint point = source.getPathPointFromIndex(i);
            points[i] = new PathPoint(point.xCoord, point.yCoord, point.zCoord);
        }
        return new PathEntity(points);
    }

    private static double distanceSq(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        return dx * dx + dy * dy + dz * dz;
    }

    private static final class SearchTask implements Runnable {
        private final int entityId;
        private final long requestId;
        private final PathSnapshot snapshot;

        private SearchTask(int entityId, long requestId, PathSnapshot snapshot) {
            this.entityId = entityId;
            this.requestId = requestId;
            this.snapshot = snapshot;
        }

        @Override
        public void run() {
            PathEntity path = null;
            try {
                path = search(snapshot);
            } catch (Throwable ignored) {
                // Result becomes a bounded no-path response. No live game state exists on this thread.
            }
            COMPLETED.add(new CompletedSearch(entityId, requestId, path));
        }
    }

    private static PathEntity search(PathSnapshot snapshot) {
        return search(snapshot, 0, 0, true);
    }

    private static PathEntity search(PathSnapshot snapshot, int horizontalTolerance,
                                     int verticalTolerance, boolean allowPartialPath) {
        int startY = snapshot.startY;
        if (snapshot.canDrown && snapshot.inWater) {
            while (startY < 255 && snapshot.block(snapshot.startX, startY, snapshot.startZ) == WATER) {
                startY++;
            }
        }

        Node start = new Node(snapshot.startX, startY, snapshot.startZ);
        Node target = new Node(snapshot.targetX, snapshot.targetY, snapshot.targetZ);
        // Exact-coordinate node map (GTNHLib HashMap3D on packed keys): the old 32-bit PathPoint hash could
        // collide and overwrite another node. The open list is an indexed min-heap of nodes with decrease-key,
        // so no wrapper object is allocated per push and no stale entries are polled.
        HashMap3D<Node> nodes = new HashMap3D<Node>();
        nodes.put(start.x, start.y, start.z, start);
        NodeHeap open = new NodeHeap();
        start.g = 0.0F;
        start.h = distanceSq(start, target);
        start.f = start.h;
        open.add(start);
        Node closest = start;
        int visited = 0;

        while (!open.isEmpty() && visited++ < snapshot.maxVisitedNodes) {
            Node current = open.poll();
            if (current.closed) continue;
            if ((visited & 255) == 0 && Thread.currentThread().isInterrupted()) {
                return null;
            }
            if (Math.abs(current.x - target.x) <= horizontalTolerance
                    && Math.abs(current.y - target.y) <= verticalTolerance
                    && Math.abs(current.z - target.z) <= horizontalTolerance) {
                return buildPath(current);
            }
            if (current.h < closest.h) {
                closest = current;
            }
            current.closed = true;

            int stepUp = snapshot.verticalOffset(current.x, current.y + 1, current.z) == 1 ? 1 : 0;
            visitNeighbor(snapshot, nodes, open, current, target, current.x, current.y, current.z + 1, stepUp);
            visitNeighbor(snapshot, nodes, open, current, target, current.x - 1, current.y, current.z, stepUp);
            visitNeighbor(snapshot, nodes, open, current, target, current.x + 1, current.y, current.z, stepUp);
            visitNeighbor(snapshot, nodes, open, current, target, current.x, current.y, current.z - 1, stepUp);
        }

        return !allowPartialPath || closest == start ? null : buildPath(closest);
    }

    private static void visitNeighbor(
            PathSnapshot snapshot,
            HashMap3D<Node> nodes,
            NodeHeap open,
            Node current,
            Node target,
            int x,
            int y,
            int z,
            int stepUp
    ) {
        int safeY = snapshot.safeY(x, y, z, stepUp);
        if (safeY == Integer.MIN_VALUE) return;
        float targetDistanceSq = distanceSq(x, safeY, z, target.x, target.y, target.z);
        float maxDistanceSq = snapshot.maxDistance * snapshot.maxDistance;
        if (snapshot.maxDistance <= 0.0F
                || targetDistanceSq >= maxDistanceSq) return;

        Node node = nodes.get(x, safeY, z);
        if (node == null) {
            node = new Node(x, safeY, z);
            nodes.put(x, safeY, z, node);
        }
        if (node.closed) return;
        float candidate = current.g + 1.0F;
        if (!node.opened) {
            node.opened = true;
            node.previous = current;
            node.g = candidate;
            node.h = targetDistanceSq;
            node.f = node.g + node.h;
            open.add(node);
        } else if (candidate < node.g) {
            node.previous = current;
            node.g = candidate;
            node.f = node.g + node.h;
            open.decreased(node);
        }
    }

    private static PathEntity buildPath(Node end) {
        int length = 0;
        for (Node node = end; node != null; node = node.previous) {
            length++;
        }
        if (length < 2) {
            return null;
        }
        PathPoint[] points = new PathPoint[length];
        Node node = end;
        for (int i = length - 1; i >= 0; i--) {
            points[i] = new PathPoint(node.x, node.y, node.z);
            node = node.previous;
        }
        return new PathEntity(points);
    }

    private static float distanceSq(Node first, Node second) {
        return distanceSq(first.x, first.y, first.z, second.x, second.y, second.z);
    }

    private static float distanceSq(int x1, int y1, int z1, int x2, int y2, int z2) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int dz = z2 - z1;
        return dx * dx + dy * dy + dz * dz;
    }

    private static final class SnapshotBounds {
        final int startX;
        final int startY;
        final int startZ;
        final int targetBlockX;
        final int targetBlockY;
        final int targetBlockZ;
        final int entityWidth;
        final int entityHeight;
        final int minX;
        final int minY;
        final int minZ;
        final int maxX;
        final int maxY;
        final int maxZ;
        final int width;
        final int height;
        final int depth;
        final long volume;

        SnapshotBounds(int startX, int startY, int startZ, int targetBlockX, int targetBlockY, int targetBlockZ,
                int entityWidth, int entityHeight, int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
                int width, int height, int depth, long volume) {
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.targetBlockX = targetBlockX;
            this.targetBlockY = targetBlockY;
            this.targetBlockZ = targetBlockZ;
            this.entityWidth = entityWidth;
            this.entityHeight = entityHeight;
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxY = maxY;
            this.maxZ = maxZ;
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.volume = volume;
        }
    }

    private static final class PathSnapshot {
        final int offsetX;
        final int offsetY;
        final int offsetZ;
        final int width;
        final int height;
        final int depth;
        final byte[] collision;
        final int startX;
        final int startY;
        final int startZ;
        final int targetX;
        final int targetY;
        final int targetZ;
        final int entityWidth;
        final int entityHeight;
        final int maxSafePointTries;
        final int maxVisitedNodes;
        final float maxDistance;
        final boolean woodenDoorAllowed;
        final boolean movementBlockAllowed;
        final boolean pathingInWater;
        final boolean canDrown;
        final boolean inWater;
        final boolean inLava;
        final BlockRevisionTracker.RevisionSnapshot revisions;

        PathSnapshot(int offsetX, int offsetY, int offsetZ, int width, int height, int depth, byte[] collision,
                int startX, int startY, int startZ, int targetX, int targetY, int targetZ, int entityWidth,
                int entityHeight, int maxSafePointTries, int maxVisitedNodes, float maxDistance, boolean woodenDoorAllowed,
                boolean movementBlockAllowed, boolean pathingInWater, boolean canDrown, boolean inWater,
                boolean inLava, BlockRevisionTracker.RevisionSnapshot revisions) {
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.offsetZ = offsetZ;
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.collision = collision;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.entityWidth = entityWidth;
            this.entityHeight = entityHeight;
            this.maxSafePointTries = maxSafePointTries;
            this.maxVisitedNodes = maxVisitedNodes;
            this.maxDistance = maxDistance;
            this.woodenDoorAllowed = woodenDoorAllowed;
            this.movementBlockAllowed = movementBlockAllowed;
            this.pathingInWater = pathingInWater;
            this.canDrown = canDrown;
            this.inWater = inWater;
            this.inLava = inLava;
            this.revisions = revisions;
        }

        byte block(int x, int y, int z) {
            int localX = x - offsetX;
            int localY = y - offsetY;
            int localZ = z - offsetZ;
            if (localX < 0 || localX >= width || localY < 0 || localY >= height || localZ < 0 || localZ >= depth) {
                return SOLID;
            }
            return collision[(localY * depth + localZ) * width + localX];
        }

        int verticalOffset(int x, int y, int z) {
            boolean specialPassable = false;
            for (int bx = x; bx < x + entityWidth; bx++) {
                for (int by = y; by < y + entityHeight; by++) {
                    for (int bz = z; bz < z + entityWidth; bz++) {
                        byte code = block(bx, by, bz);
                        if (code == CLEAR) continue;
                        if (code == SPECIAL_PASSABLE) {
                            specialPassable = true;
                            continue;
                        }
                        if (code == WATER) {
                            if (pathingInWater) return -1;
                            specialPassable = true;
                        } else if (code == LAVA) {
                            if (!inLava) return -2;
                        } else if (code == FENCE) {
                            return -3;
                        } else if (code == TRAPDOOR) {
                            return -4;
                        } else if (code == WOOD_DOOR_OPEN) {
                            if (!woodenDoorAllowed) return 0;
                        } else if (code == WOOD_DOOR_CLOSED) {
                            if (!woodenDoorAllowed || !movementBlockAllowed) return 0;
                        } else {
                            return 0;
                        }
                    }
                }
            }
            return specialPassable ? 2 : 1;
        }

        int safeY(int x, int y, int z, int stepUp) {
            // The common walking case needs just three cells. Keep the full rules for
            // doors, liquids, drops, steps, unusual sizes and snapshot boundaries.
            if (entityWidth == 1 && entityHeight == 2 && y > 0) {
                int lx = x - offsetX, ly = y - offsetY, lz = z - offsetZ;
                if (lx >= 0 && lx < width && lz >= 0 && lz < depth && ly > 0 && ly < height - 1) {
                    int feet = (ly * depth + lz) * width + lx;
                    int stride = width * depth;
                    if (collision[feet] == CLEAR && collision[feet + stride] == CLEAR
                            && collision[feet - stride] == SOLID) return y;
                }
            }
            int offset = verticalOffset(x, y, z);
            if (offset == 2) return y;
            int resultY = offset == 1 ? y : Integer.MIN_VALUE;
            if (resultY == Integer.MIN_VALUE && stepUp > 0 && offset != -3 && offset != -4
                    && verticalOffset(x, y + stepUp, z) == 1) {
                resultY = y + stepUp;
            }
            if (resultY == Integer.MIN_VALUE) return Integer.MIN_VALUE;

            int drops = 0;
            while (resultY > 0) {
                int below = verticalOffset(x, resultY - 1, z);
                if (pathingInWater && below == -1) return Integer.MIN_VALUE;
                if (below != 1) {
                    return below == -2 ? Integer.MIN_VALUE : resultY;
                }
                if (drops++ >= maxSafePointTries) return Integer.MIN_VALUE;
                resultY--;
            }
            return resultY;
        }
    }

    private static final class Node {
        final int x;
        final int y;
        final int z;
        float g;
        float h;
        float f;
        boolean opened;
        boolean closed;
        Node previous;
        int heapIndex = -1;

        Node(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    /** Binary min-heap of nodes by f, with each node's slot stored on the node for O(log n) decrease-key. */
    private static final class NodeHeap {
        private Node[] items = new Node[64];
        private int size;

        boolean isEmpty() {
            return this.size == 0;
        }

        void add(Node node) {
            if (this.size == this.items.length) {
                this.items = java.util.Arrays.copyOf(this.items, this.size * 2);
            }
            this.items[this.size] = node;
            node.heapIndex = this.size;
            siftUp(this.size++);
        }

        /** The node's f dropped: move it toward the top. */
        void decreased(Node node) {
            siftUp(node.heapIndex);
        }

        Node poll() {
            Node top = this.items[0];
            Node last = this.items[--this.size];
            this.items[this.size] = null;
            top.heapIndex = -1;
            if (this.size > 0) {
                this.items[0] = last;
                last.heapIndex = 0;
                siftDown(0);
            }
            return top;
        }

        private void siftUp(int index) {
            Node node = this.items[index];
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                Node parentNode = this.items[parent];
                if (parentNode.f <= node.f) {
                    break;
                }
                this.items[index] = parentNode;
                parentNode.heapIndex = index;
                index = parent;
            }
            this.items[index] = node;
            node.heapIndex = index;
        }

        private void siftDown(int index) {
            Node node = this.items[index];
            int half = this.size >>> 1;
            while (index < half) {
                int child = 2 * index + 1;
                int right = child + 1;
                if (right < this.size && this.items[right].f < this.items[child].f) {
                    child = right;
                }
                if (node.f <= this.items[child].f) {
                    break;
                }
                this.items[index] = this.items[child];
                this.items[index].heapIndex = index;
                index = child;
            }
            this.items[index] = node;
            node.heapIndex = index;
        }
    }

    private static final class RequestState {
        final long requestId;
        final Entity entity;
        final World world;
        final double startX;
        final double startY;
        final double startZ;
        final double targetX;
        final double targetY;
        final double targetZ;
        final double speed;
        final int entityWidth;
        final int entityHeight;
        final boolean woodenDoorAllowed;
        final boolean movementBlockAllowed;
        final boolean pathingInWater;
        final boolean inLava;
        final PathSnapshot snapshot;
        final AsyncOptimizationExecutor.TaskHandle task;
        final long submittedAtTick;

        RequestState(long requestId, Entity entity, double targetX, double targetY, double targetZ, double speed,
                PathSnapshot snapshot, long submittedAtTick,
                AsyncOptimizationExecutor.TaskHandle task) {
            this.requestId = requestId;
            this.entity = entity;
            this.world = entity.worldObj;
            this.startX = entity.posX;
            this.startY = entity.posY;
            this.startZ = entity.posZ;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.speed = speed;
            this.entityWidth = snapshot.entityWidth;
            this.entityHeight = snapshot.entityHeight;
            this.woodenDoorAllowed = snapshot.woodenDoorAllowed;
            this.movementBlockAllowed = snapshot.movementBlockAllowed;
            this.pathingInWater = snapshot.pathingInWater;
            this.inLava = snapshot.inLava;
            this.snapshot = snapshot;
            this.submittedAtTick = submittedAtTick;
            this.task = task;
        }

        boolean matches(World currentWorld, double x, double y, double z) {
            return world == currentWorld && distanceSq(targetX, targetY, targetZ, x, y, z) <= 4.0D;
        }
    }

    private static final class CachedPath {
        final Entity entity;
        final PathEntity path;
        final double startX;
        final double startY;
        final double startZ;
        final double targetX;
        final double targetY;
        final double targetZ;
        final long expiresAtTick;

        CachedPath(Entity entity, PathEntity path, double startX, double startY, double startZ, double targetX, double targetY,
                double targetZ, long expiresAtTick) {
            this.entity = entity;
            this.path = path;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.expiresAtTick = expiresAtTick;
        }

        boolean isValid(Entity entity, double x, double y, double z, long tick) {
            return tick <= expiresAtTick
                    && distanceSq(targetX, targetY, targetZ, x, y, z) <= 4.0D
                    && distanceSq(startX, startY, startZ, entity.posX, entity.posY, entity.posZ) <= 64.0D;
        }
    }

    private static final class NoPathState {
        final Entity entity;
        final double targetX;
        final double targetY;
        final double targetZ;
        final long expiresAtTick;

        NoPathState(Entity entity, double targetX, double targetY, double targetZ, long expiresAtTick) {
            this.entity = entity;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.expiresAtTick = expiresAtTick;
        }

        boolean matches(double x, double y, double z, long tick) {
            return tick <= expiresAtTick && distanceSq(targetX, targetY, targetZ, x, y, z) <= 4.0D;
        }
    }

    private static final class CompletedSearch {
        final int entityId;
        final long requestId;
        final PathEntity path;

        CompletedSearch(int entityId, long requestId, PathEntity path) {
            this.entityId = entityId;
            this.requestId = requestId;
            this.path = path;
        }
    }
}

package com.voidsrift.riftflux.optimization;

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
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentLinkedQueue;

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
    private static final int MAX_COMPLETIONS_PER_TICK = 8;

    private static long nextRequestId = 1L;
    private static long serverTick;
    private static int submissionsThisTick;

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
                || com.voidsrift.riftflux.util.ModPresence.isLoaded("optimizationsandtweaks")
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
        serverTick = 0L;
        submissionsThisTick = 0;
    }

    public static void recordRequestedSpeed(EntityLiving entity, double speed) {
        if (entity != null && !entity.worldObj.isRemote && ModConfig.multithreadedMobPathfindingEnabled) {
            REQUESTED_SPEEDS.put(entity.getEntityId(), speed);
        }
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
        byte[] collision = new byte[(int) bounds.volume];
        int index = 0;
        for (int y = bounds.minY; y <= bounds.maxY; y++) {
            for (int z = bounds.minZ; z <= bounds.maxZ; z++) {
                for (int x = bounds.minX; x <= bounds.maxX; x++) {
                    collision[index++] = classify(blocks, x, y, z);
                }
            }
        }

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
        int startY = snapshot.startY;
        if (snapshot.canDrown && snapshot.inWater) {
            while (startY < 255 && snapshot.block(snapshot.startX, startY, snapshot.startZ) == WATER) {
                startY++;
            }
        }

        Node start = new Node(snapshot.startX, startY, snapshot.startZ);
        Node target = new Node(snapshot.targetX, snapshot.targetY, snapshot.targetZ);
        Int2ObjectOpenHashMap<Node> nodes = new Int2ObjectOpenHashMap<Node>();
        nodes.put(PathPoint.makeHash(start.x, start.y, start.z), start);
        PriorityQueue<QueueEntry> open = new PriorityQueue<QueueEntry>();
        start.g = 0.0F;
        start.h = distanceSq(start, target);
        start.f = start.h;
        open.add(new QueueEntry(start, start.f));
        Node closest = start;
        int visited = 0;

        while (!open.isEmpty() && visited++ < snapshot.maxVisitedNodes) {
            QueueEntry entry = open.poll();
            Node current = entry.node;
            if (current.closed || entry.score != current.f) continue;
            if ((visited & 255) == 0 && Thread.currentThread().isInterrupted()) {
                return null;
            }
            if (current.x == target.x && current.y == target.y && current.z == target.z) {
                return buildPath(current);
            }
            if (distanceSq(current, target) < distanceSq(closest, target)) {
                closest = current;
            }
            current.closed = true;

            int stepUp = snapshot.verticalOffset(current.x, current.y + 1, current.z) == 1 ? 1 : 0;
            visitNeighbor(snapshot, nodes, open, current, target, current.x, current.y, current.z + 1, stepUp);
            visitNeighbor(snapshot, nodes, open, current, target, current.x - 1, current.y, current.z, stepUp);
            visitNeighbor(snapshot, nodes, open, current, target, current.x + 1, current.y, current.z, stepUp);
            visitNeighbor(snapshot, nodes, open, current, target, current.x, current.y, current.z - 1, stepUp);
        }

        return closest == start ? null : buildPath(closest);
    }

    private static void visitNeighbor(
            PathSnapshot snapshot,
            Int2ObjectOpenHashMap<Node> nodes,
            PriorityQueue<QueueEntry> open,
            Node current,
            Node target,
            int x,
            int y,
            int z,
            int stepUp
    ) {
        int safeY = snapshot.safeY(x, y, z, stepUp);
        if (safeY == Integer.MIN_VALUE) return;
        float maxDistanceSq = snapshot.maxDistance * snapshot.maxDistance;
        if (snapshot.maxDistance <= 0.0F
                || distanceSq(x, safeY, z, target.x, target.y, target.z) >= maxDistanceSq) return;

        int hash = PathPoint.makeHash(x, safeY, z);
        Node node = nodes.get(hash);
        if (node == null || node.x != x || node.y != safeY || node.z != z) {
            node = new Node(x, safeY, z);
            nodes.put(hash, node);
        }
        if (node.closed) return;
        float candidate = current.g + 1.0F;
        if (!node.opened || candidate < node.g) {
            node.opened = true;
            node.previous = current;
            node.g = candidate;
            node.h = distanceSq(node, target);
            node.f = node.g + node.h;
            open.add(new QueueEntry(node, node.f));
        }
    }

    private static PathEntity buildPath(Node end) {
        List<PathPoint> reversed = new ArrayList<PathPoint>();
        for (Node node = end; node != null; node = node.previous) {
            reversed.add(new PathPoint(node.x, node.y, node.z));
        }
        if (reversed.size() < 2) return null;
        Collections.reverse(reversed);
        return new PathEntity(reversed.toArray(new PathPoint[reversed.size()]));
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

        Node(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class QueueEntry implements Comparable<QueueEntry> {
        final Node node;
        final float score;

        QueueEntry(Node node, float score) {
            this.node = node;
            this.score = score;
        }

        @Override
        public int compareTo(QueueEntry other) {
            return Float.compare(score, other.score);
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

package com.voidsrift.riftflux.client.photomode;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import java.util.concurrent.atomic.AtomicInteger;

public final class PhotoModeBlockRenderContext {

    private static final ThreadLocal<State> STATE = new ThreadLocal<State>();
    private static final AtomicInteger ACTIVE_THREADS = new AtomicInteger(0);

    private PhotoModeBlockRenderContext() {
    }

    public static void begin(int x, int y, int z, int minX, int maxXExclusive, int minZ, int maxZExclusive) {
        setState(x, y, z, minX, maxXExclusive, minZ, maxZExclusive, true, 0, 0, null);
    }

    public static void begin(
            int x,
            int y,
            int z,
            int minX,
            int maxXExclusive,
            int minZ,
            int maxZExclusive,
            int horizontalSideMask
    ) {
        begin(
                x,
                y,
                z,
                minX,
                maxXExclusive,
                minZ,
                maxZExclusive,
                horizontalSideMask,
                0
        );
    }

    public static void begin(
            int x,
            int y,
            int z,
            int minX,
            int maxXExclusive,
            int minZ,
            int maxZExclusive,
            int horizontalSideMask,
            int liquidSideMask
    ) {
        setState(
                x,
                y,
                z,
                minX,
                maxXExclusive,
                minZ,
                maxZExclusive,
                true,
                horizontalSideMask,
                liquidSideMask,
                null
        );
    }

    /**
     * Like the grid form, with the published chunk-column set: blocks in a missing column count
     * as outside the grid, so faces towards it render with their own brightness.
     */
    public static void begin(
            int x,
            int y,
            int z,
            int minX,
            int maxXExclusive,
            int minZ,
            int maxZExclusive,
            int horizontalSideMask,
            HashSet2D columns
    ) {
        setState(x, y, z, minX, maxXExclusive, minZ, maxZExclusive, true, horizontalSideMask, 0, columns);
    }

    public static void beginForcedSides(int x, int y, int z, int horizontalSideMask) {
        setState(x, y, z, 0, 0, 0, 0, false, horizontalSideMask, 0, null);
    }

    public static void end() {
        if (ACTIVE_THREADS.get() == 0) {
            return;
        }
        State state = STATE.get();
        if (state != null && state.active) {
            state.active = false;
            ACTIVE_THREADS.decrementAndGet();
        }
    }

    public static boolean isActive() {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        return state != null && state.active;
    }

    public static boolean isOwnBlock(int x, int y, int z) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        return state != null && state.active && state.x == x && state.y == y && state.z == z;
    }

    public static boolean isHorizontalNeighbor(int x, int y, int z) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        if (state == null || !state.active || state.y != y) {
            return false;
        }

        return state.x == x && Math.abs(state.z - z) == 1
                || state.z == z && Math.abs(state.x - x) == 1;
    }

    public static boolean isOutsideHorizontalRenderGrid(int x, int z) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        return state != null
                && state.active
                && state.hasRenderGrid
                && isOutsideGrid(state, x, z);
    }

    private static boolean isOutsideGrid(State state, int x, int z) {
        return x < state.minX || x >= state.maxXExclusive || z < state.minZ || z >= state.maxZExclusive
                || !AngelicaPhotoModeRenderGrid.hasColumn(state.columns, x >> 4, z >> 4);
    }

    public static boolean shouldForceHorizontalSide(int side) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        return state != null && state.active && side >= 2 && side <= 5
                && (state.horizontalSideMask & (1 << side)) != 0;
    }

    public static boolean shouldForceHorizontalLiquidSide(int side) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        return state != null && state.active && side >= 2 && side <= 5
                && (state.liquidSideMask & (1 << side)) != 0;
    }

    public static boolean shouldUseSourceBrightness(int x, int y, int z) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        if (state == null || !state.active) {
            return false;
        }

        if (state.hasRenderGrid && isOutsideGrid(state, x, z)) {
            return true;
        }

        return shouldForceHorizontalNeighbor(state, x, y, z);
    }

    public static boolean shouldForceHorizontalNeighbor(int x, int y, int z) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        return shouldForceHorizontalNeighbor(state, x, y, z);
    }

    private static boolean shouldForceHorizontalNeighbor(State state, int x, int y, int z) {
        if (state == null || !state.active) {
            return false;
        }

        if (state.y != y) {
            return false;
        }

        return (state.liquidSideMask & (1 << 2)) != 0 && state.x == x && state.z - 1 == z
                || (state.liquidSideMask & (1 << 3)) != 0 && state.x == x && state.z + 1 == z
                || (state.liquidSideMask & (1 << 4)) != 0 && state.x - 1 == x && state.z == z
                || (state.liquidSideMask & (1 << 5)) != 0 && state.x + 1 == x && state.z == z;
    }

    public static boolean shouldForceHorizontalLiquidEdge(int x, int y, int z) {
        if (ACTIVE_THREADS.get() == 0) {
            return false;
        }
        State state = STATE.get();
        if (state == null || !state.active || state.y != y) {
            return false;
        }

        return (state.liquidSideMask & (1 << 2)) != 0
                && state.z - 1 == z
                && (state.x == x || state.x + 1 == x)
                || (state.liquidSideMask & (1 << 3)) != 0
                && state.z + 1 == z
                && (state.x == x || state.x + 1 == x)
                || (state.liquidSideMask & (1 << 4)) != 0
                && state.x - 1 == x
                && (state.z == z || state.z + 1 == z)
                || (state.liquidSideMask & (1 << 5)) != 0
                && state.x + 1 == x
                && (state.z == z || state.z + 1 == z);
    }

    public static int x() {
        State state = STATE.get();
        return state == null || !state.active ? 0 : state.x;
    }

    public static int y() {
        State state = STATE.get();
        return state == null || !state.active ? 0 : state.y;
    }

    public static int z() {
        State state = STATE.get();
        return state == null || !state.active ? 0 : state.z;
    }

    private static void setState(
            int x,
            int y,
            int z,
            int minX,
            int maxXExclusive,
            int minZ,
            int maxZExclusive,
            boolean hasRenderGrid,
            int horizontalSideMask,
            int liquidSideMask,
            HashSet2D columns
    ) {
        State state = STATE.get();
        if (state == null) {
            state = new State();
            STATE.set(state);
        }
        state.x = x;
        state.y = y;
        state.z = z;
        state.minX = minX;
        state.maxXExclusive = maxXExclusive;
        state.minZ = minZ;
        state.maxZExclusive = maxZExclusive;
        state.hasRenderGrid = hasRenderGrid;
        state.horizontalSideMask = horizontalSideMask;
        state.liquidSideMask = liquidSideMask;
        state.columns = columns;
        if (!state.active) {
            state.active = true;
            ACTIVE_THREADS.incrementAndGet();
        }
    }

    private static final class State {
        private int x;
        private int y;
        private int z;
        private int minX;
        private int maxXExclusive;
        private int minZ;
        private int maxZExclusive;
        private boolean hasRenderGrid;
        private int horizontalSideMask;
        private int liquidSideMask;
        private HashSet2D columns;
        private boolean active;
    }
}

package com.voidsrift.riftflux.client.photomode;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import org.embeddedt.embeddium.impl.render.chunk.RenderSection;
import org.joml.Vector3i;
import org.joml.Vector3ic;

public final class AngelicaPhotoModeRenderGrid {

    private static volatile Bounds bounds;
    private static volatile Bounds previousBounds;
    private static volatile int changedSideMask;
    private static long nextVersion;
    private static Bounds candidateBounds;
    private static int stableCandidateFrames;
    private static final int REQUIRED_STABLE_FRAMES = 3;
    /** Immutable once published; replaced when the grid or clamped camera section changes. */
    private static volatile Vector3i graphOrigin;
    /**
     * Chunk columns that have render sections. A column inside the bounds can still be missing
     * (not loaded, or its neighbours are not), and the sections beside it need cut faces like the
     * outer edge. Immutable once published, so meshing threads can read it; null means unknown.
     */
    private static volatile HashSet2D columns;
    private static HashSet2D previousColumns;
    private static boolean columnsChanged;
    private static int lastSectionCount = -1;

    private AngelicaPhotoModeRenderGrid() {
    }

    /**
     * Celeritas searches sections outward from the camera section only, even without occlusion
     * culling. The photo camera usually sits outside the grid, which leaves the sections between
     * it and its nearest corner unreachable. While photo mode has a grid, search from the grid's
     * horizontal centre at the camera's section height clamped into the world instead; every
     * loaded section is outward from there. Returns {@code camera} otherwise. Read by the graph
     * search, which may run off the client thread.
     */
    public static Vector3ic graphOrigin(Vector3ic camera) {
        Bounds current = bounds;
        if (current == null || !IsometricPhotoModeController.instance().isActive()) {
            return camera;
        }
        World world = Minecraft.getMinecraft().theWorld;
        int topSection = ((world == null ? 256 : world.getHeight()) >> 4) - 1;
        int x = (current.minChunkX + current.maxChunkX) >> 1;
        int y = Math.max(0, Math.min(topSection, camera.y()));
        int z = (current.minChunkZ + current.maxChunkZ) >> 1;
        Vector3i origin = graphOrigin;
        if (origin == null || origin.x != x || origin.y != y || origin.z != z) {
            origin = new Vector3i(x, y, z);
            graphOrigin = origin;
        }
        return origin;
    }

    public static boolean update(Collection<RenderSection> sections, boolean photoModeActive) {
        if (!photoModeActive) {
            clear();
            return false;
        }
        if (sections == null || sections.isEmpty()) {
            if (photoModeActive && bounds != null) {
                return false;
            }

            boolean changed = bounds != null;
            previousBounds = bounds;
            bounds = null;
            changedSideMask = changed ? (1 << 2) | (1 << 3) | (1 << 4) | (1 << 5) : 0;
            candidateBounds = null;
            stableCandidateFrames = 0;
            if (changed) {
                nextVersion++;
            }
            return changed;
        }

        if (sections.size() != lastSectionCount) {
            // Sections only appear or disappear with their chunks, which changes the count.
            lastSectionCount = sections.size();
            HashSet2D observedColumns = new HashSet2D();
            for (RenderSection section : sections) {
                observedColumns.add(section.getChunkX(), section.getChunkZ());
            }
            if (!observedColumns.equals(columns)) {
                if (!columnsChanged) {
                    previousColumns = columns;
                    columnsChanged = true;
                }
                columns = observedColumns;
            }
        }

        int minChunkX = Integer.MAX_VALUE;
        int maxChunkX = Integer.MIN_VALUE;
        int minChunkZ = Integer.MAX_VALUE;
        int maxChunkZ = Integer.MIN_VALUE;
        for (RenderSection section : sections) {
            int chunkX = section.getChunkX();
            int chunkZ = section.getChunkZ();
            minChunkX = Math.min(minChunkX, chunkX);
            maxChunkX = Math.max(maxChunkX, chunkX);
            minChunkZ = Math.min(minChunkZ, chunkZ);
            maxChunkZ = Math.max(maxChunkZ, chunkZ);
        }
        Bounds observed = new Bounds(
                0L,
                minChunkX,
                maxChunkX,
                minChunkZ,
                maxChunkZ
        );
        if (sameGrid(bounds, observed)) {
            candidateBounds = null;
            stableCandidateFrames = 0;
            return false;
        }

        if (bounds != null) {
            if (sameGrid(candidateBounds, observed)) {
                stableCandidateFrames++;
            } else {
                candidateBounds = observed;
                stableCandidateFrames = 1;
            }

            if (stableCandidateFrames < REQUIRED_STABLE_FRAMES) {
                return false;
            }

            previousBounds = bounds;
            changedSideMask = (1 << 2) | (1 << 3) | (1 << 4) | (1 << 5);
            bounds = observed.withVersion(++nextVersion);
            candidateBounds = null;
            stableCandidateFrames = 0;
            return true;
        }

        if (sameGrid(candidateBounds, observed)) {
            stableCandidateFrames++;
        } else {
            candidateBounds = observed;
            stableCandidateFrames = 1;
        }

        if (stableCandidateFrames < REQUIRED_STABLE_FRAMES) {
            return false;
        }

        previousBounds = bounds;
        changedSideMask = (1 << 2) | (1 << 3) | (1 << 4) | (1 << 5);
        bounds = observed.withVersion(++nextVersion);
        candidateBounds = null;
        stableCandidateFrames = 0;
        return true;
    }

    /** Published column set, or null before the first one; see {@link #columns}. */
    public static HashSet2D columns() {
        return columns;
    }

    /** Whether a chunk column has render sections; unknown columns count as present. */
    public static boolean hasColumn(HashSet2D columnSet, int chunkX, int chunkZ) {
        return columnSet == null || columnSet.contains(chunkX, chunkZ);
    }

    /**
     * Returns true once after the column set changed, leaving the set that preceded the change
     * (possibly null) in {@link #takePreviousColumns()}.
     */
    public static boolean pollColumnChange() {
        boolean changed = columnsChanged;
        columnsChanged = false;
        return changed;
    }

    public static HashSet2D takePreviousColumns() {
        HashSet2D previous = previousColumns;
        previousColumns = null;
        return previous;
    }

    public static void clear() {
        graphOrigin = null;
        columns = null;
        previousColumns = null;
        columnsChanged = false;
        lastSectionCount = -1;
        if (bounds == null && previousBounds == null && candidateBounds == null) {
            return;
        }
        bounds = null;
        previousBounds = null;
        candidateBounds = null;
        changedSideMask = 0;
        stableCandidateFrames = 0;
        nextVersion++;
    }

    public static Bounds get() {
        return bounds;
    }

    public static long getVersion() {
        return nextVersion;
    }

    public static Bounds getPreviousBounds() {
        return previousBounds;
    }

    public static int getChangedSideMask() {
        return changedSideMask;
    }

    private static boolean sameHorizontalBounds(Bounds first, Bounds second) {
        return first != null
                && second != null
                && first.minChunkX == second.minChunkX
                && first.maxChunkX == second.maxChunkX
                && first.minChunkZ == second.minChunkZ
                && first.maxChunkZ == second.maxChunkZ;
    }

    private static boolean sameGrid(Bounds first, Bounds second) {
        return sameHorizontalBounds(first, second);
    }

    public static final class Bounds {
        public final long version;
        public final int minChunkX;
        public final int maxChunkX;
        public final int minChunkZ;
        public final int maxChunkZ;

        private Bounds(
                long version,
                int minChunkX,
                int maxChunkX,
                int minChunkZ,
                int maxChunkZ
        ) {
            this.version = version;
            this.minChunkX = minChunkX;
            this.maxChunkX = maxChunkX;
            this.minChunkZ = minChunkZ;
            this.maxChunkZ = maxChunkZ;
        }

        private Bounds withVersion(long version) {
            return new Bounds(
                    version,
                    this.minChunkX,
                    this.maxChunkX,
                    this.minChunkZ,
                    this.maxChunkZ
            );
        }
    }
}

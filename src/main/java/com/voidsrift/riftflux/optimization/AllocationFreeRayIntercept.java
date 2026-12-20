package com.voidsrift.riftflux.optimization;

import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

/**
 * Allocation-free replacement for the box/segment intercept used by
 * {@code AxisAlignedBB.calculateIntercept} and {@code Block.collisionRayTrace}.
 *
 * <p>Vanilla 1.7.10 builds up to six candidate {@link Vec3} objects (plus two translated
 * endpoints in the block version) for every test. This class evaluates the same six planes
 * with local doubles and allocates only the returned hit. The arithmetic is copied operation
 * for operation from {@code Vec3.getIntermediateWith?Value}, the private {@code isVecIn??}
 * bounds checks and {@code Vec3.squareDistanceTo}, in the same candidate order
 * (X min, X max, Y min, Y max, Z min, Z max) with the same strict {@code <} tie rule, so the
 * chosen side and hit vector are bit-identical to vanilla.</p>
 *
 * <p>Uses no shared scratch state: the client thread and the integrated server thread both
 * ray trace concurrently.</p>
 */
public final class AllocationFreeRayIntercept {
    /** Vanilla's parallel-segment threshold from Vec3.getIntermediateWith?Value. */
    private static final double PARALLEL_EPSILON = 1.0000000116860974E-7D;

    private AllocationFreeRayIntercept() {
    }

    /**
     * @param offsetX block X added back to the hit, as Block.collisionRayTrace does; 0 for AABB tests
     * @return the vanilla-equivalent hit, or null when the segment misses the box
     */
    public static MovingObjectPosition intercept(
            double sx, double sy, double sz,
            double ex, double ey, double ez,
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            int blockX, int blockY, int blockZ) {
        final double dx = ex - sx;
        final double dy = ey - sy;
        final double dz = ez - sz;

        // A ray outside a slab and moving away cannot reach any face. Pad by one part in
        // 2^52 of the motion so an extremely small negative intersection time that rounds
        // to -0.0 still goes through vanilla's inclusive test. Mods can supply inverted boxes.
        if (((dx <= 0 && sx - dx * 0x1.0p-52 < minX) || (dx >= 0 && sx - dx * 0x1.0p-52 > maxX)) && minX <= maxX
                || ((dy <= 0 && sy - dy * 0x1.0p-52 < minY) || (dy >= 0 && sy - dy * 0x1.0p-52 > maxY)) && minY <= maxY
                || ((dz <= 0 && sz - dz * 0x1.0p-52 < minZ) || (dz >= 0 && sz - dz * 0x1.0p-52 > maxZ)) && minZ <= maxZ) {
            return null;
        }

        int bestSide = -1;
        double bestDist = 0.0D;
        double bestX = 0.0D;
        double bestY = 0.0D;
        double bestZ = 0.0D;

        // Each block mirrors one getIntermediateWith?Value call, its bounds check and the
        // closest-candidate comparison, in vanilla's order.
        if (dx * dx >= PARALLEL_EPSILON) {
            for (int i = 0; i < 2; ++i) {
                double t = ((i == 0 ? minX : maxX) - sx) / dx;
                if (t >= 0.0D && t <= 1.0D) {
                    double px = sx + dx * t;
                    double py = sy + dy * t;
                    double pz = sz + dz * t;
                    if (py >= minY && py <= maxY && pz >= minZ && pz <= maxZ) {
                        double dist = squareDistance(sx, sy, sz, px, py, pz);
                        if (bestSide < 0 || dist < bestDist) {
                            bestSide = i == 0 ? 4 : 5;
                            bestDist = dist;
                            bestX = px;
                            bestY = py;
                            bestZ = pz;
                        }
                    }
                }
            }
        }

        if (dy * dy >= PARALLEL_EPSILON) {
            for (int i = 0; i < 2; ++i) {
                double t = ((i == 0 ? minY : maxY) - sy) / dy;
                if (t >= 0.0D && t <= 1.0D) {
                    double px = sx + dx * t;
                    double py = sy + dy * t;
                    double pz = sz + dz * t;
                    if (px >= minX && px <= maxX && pz >= minZ && pz <= maxZ) {
                        double dist = squareDistance(sx, sy, sz, px, py, pz);
                        if (bestSide < 0 || dist < bestDist) {
                            bestSide = i == 0 ? 0 : 1;
                            bestDist = dist;
                            bestX = px;
                            bestY = py;
                            bestZ = pz;
                        }
                    }
                }
            }
        }

        if (dz * dz >= PARALLEL_EPSILON) {
            for (int i = 0; i < 2; ++i) {
                double t = ((i == 0 ? minZ : maxZ) - sz) / dz;
                if (t >= 0.0D && t <= 1.0D) {
                    double px = sx + dx * t;
                    double py = sy + dy * t;
                    double pz = sz + dz * t;
                    if (px >= minX && px <= maxX && py >= minY && py <= maxY) {
                        double dist = squareDistance(sx, sy, sz, px, py, pz);
                        if (bestSide < 0 || dist < bestDist) {
                            bestSide = i == 0 ? 2 : 3;
                            bestDist = dist;
                            bestX = px;
                            bestY = py;
                            bestZ = pz;
                        }
                    }
                }
            }
        }

        if (bestSide < 0) {
            return null;
        }
        // Vanilla stores the candidate in a Vec3 (which folds -0.0 to 0.0) and the block version
        // then adds the block position; createVectorHelper folds -0.0 the same way.
        return new MovingObjectPosition(
                blockX, blockY, blockZ, bestSide,
                Vec3.createVectorHelper(
                        positiveZero(bestX) + blockX,
                        positiveZero(bestY) + blockY,
                        positiveZero(bestZ) + blockZ));
    }

    /** Vanilla's Vec3 constructor and addVector fold -0.0 to 0.0. */
    public static double positiveZero(double value) {
        return value == 0.0D ? 0.0D : value;
    }

    /** Same operation order as Vec3.squareDistanceTo(Vec3) called on the start vector. */
    private static double squareDistance(double sx, double sy, double sz, double px, double py, double pz) {
        double d0 = px - sx;
        double d1 = py - sy;
        double d2 = pz - sz;
        return d0 * d0 + d1 * d1 + d2 * d2;
    }
}

package com.voidsrift.riftflux.deepresonance.radiation;

/**
 * Binary space partition of the shielding blocks around a radiation source (the original's "QuadTree"). Leaves hold
 * the fraction of radiation a cell lets through (1 = open); uniform siblings collapse back into one leaf. The ray test
 * multiplies the factors of every cell a source-to-target ray crosses. Uses plain doubles, no per-query allocation.
 */
final class RadiationTree {
    private final int minX;
    private final int minY;
    private final int minZ;
    private final int maxX;
    private final int maxY;
    private final int maxZ;
    private RadiationTree child1;
    private RadiationTree child2;
    /** 0 blocks everything, 1 is transparent, -1 means "see children". */
    private float blocker = 1.0F;

    RadiationTree(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    private boolean contains(int x, int y, int z) {
        return x >= minX && x < maxX && y >= minY && y < maxY && z >= minZ && z < maxZ;
    }

    float addBlocker(int x, int y, int z, float value) {
        if (child1 != null) {
            RadiationTree hit = child1.contains(x, y, z) ? child1 : child2.contains(x, y, z) ? child2 : null;
            if (hit == null) {
                return blocker;
            }
            RadiationTree other = hit == child1 ? child2 : child1;
            float b = hit.addBlocker(x, y, z, value);
            if (b >= 0.0F && other.blocker >= 0.0F && Math.abs(b - other.blocker) < 0.01F) {
                blocker = b;
                child1 = null;
                child2 = null;
                return b;
            }
            blocker = -1.0F;
            return -1.0F;
        }
        int lx = maxX - minX;
        int ly = maxY - minY;
        int lz = maxZ - minZ;
        if (Math.max(lx, Math.max(ly, lz)) <= 1) {
            blocker = value;
            return value;
        }
        if (Math.abs(blocker - value) < 0.01F) {
            return blocker;
        }
        if (lx >= ly && lx >= lz) {
            int mid = (maxX + minX) / 2;
            child1 = new RadiationTree(minX, minY, minZ, mid, maxY, maxZ);
            child2 = new RadiationTree(mid, minY, minZ, maxX, maxY, maxZ);
        } else if (ly >= lz) {
            int mid = (maxY + minY) / 2;
            child1 = new RadiationTree(minX, minY, minZ, maxX, mid, maxZ);
            child2 = new RadiationTree(minX, mid, minZ, maxX, maxY, maxZ);
        } else {
            int mid = (maxZ + minZ) / 2;
            child1 = new RadiationTree(minX, minY, minZ, maxX, maxY, mid);
            child2 = new RadiationTree(minX, minY, mid, maxX, maxY, maxZ);
        }
        child1.blocker = blocker;
        child2.blocker = blocker;
        blocker = -1.0F;
        return addBlocker(x, y, z, value);
    }

    /** Fraction of radiation passing from block (x1,y1,z1) to block (x2,y2,z2). */
    double factor(int x1, int y1, int z1, int x2, int y2, int z2) {
        double sx = x1 + 0.5D, sy = y1 + 0.5D, sz = z1 + 0.5D;
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-6D) {
            return 1.0D;
        }
        return factor(sx, sy, sz, length / dx, length / dy, length / dz, length);
    }

    private double factor(double sx, double sy, double sz, double ix, double iy, double iz, double length) {
        if (child1 == null) {
            return blocker;
        }
        double f = 1.0D;
        if (child1.hit(sx, sy, sz, ix, iy, iz, length)) {
            f *= child1.factor(sx, sy, sz, ix, iy, iz, length);
        }
        if (child2.hit(sx, sy, sz, ix, iy, iz, length)) {
            f *= child2.factor(sx, sy, sz, ix, iy, iz, length);
        }
        return f;
    }

    /** Slab test of the segment (start, inverse direction, length) against this cell. */
    private boolean hit(double sx, double sy, double sz, double ix, double iy, double iz, double length) {
        double tmin = ((ix < 0 ? maxX : minX) - sx) * ix;
        double tmax = ((ix < 0 ? minX : maxX) - sx) * ix;
        double tymin = ((iy < 0 ? maxY : minY) - sy) * iy;
        double tymax = ((iy < 0 ? minY : maxY) - sy) * iy;
        if (tmin > tymax || tymin > tmax) {
            return false;
        }
        tmin = Math.max(tmin, tymin);
        tmax = Math.min(tmax, tymax);
        double tzmin = ((iz < 0 ? maxZ : minZ) - sz) * iz;
        double tzmax = ((iz < 0 ? minZ : maxZ) - sz) * iz;
        if (tmin > tzmax || tzmin > tmax) {
            return false;
        }
        tmin = Math.max(tmin, tzmin);
        tmax = Math.min(tmax, tzmax);
        return tmin < length && tmax > 0.01D;
    }
}

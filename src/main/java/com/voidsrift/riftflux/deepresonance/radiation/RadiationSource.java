package com.voidsrift.riftflux.deepresonance.radiation;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import net.minecraft.world.World;

/** One radiation source. Strength grows while fed, decays over time; the shielding tree is built on first use. */
public final class RadiationSource {
    public final int x;
    public final int y;
    public final int z;
    float radius;
    float maxStrength;
    float strength;
    private RadiationTree tree;

    RadiationSource(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public float getRadius() {
        return radius;
    }

    public float getStrength() {
        return strength;
    }

    /** Feeds the source for {@code ticks} ticks, approaching {@code maxStrength}. */
    public void update(float radius, float maxStrength, int ticks) {
        if (this.radius != radius) {
            tree = null;
        }
        this.radius = radius;
        this.maxStrength = maxStrength;
        float add = maxStrength * DeepResonanceConfig.strengthGrowthFactor * ticks;
        if (strength + add > maxStrength) {
            add = Math.max(0.0F, maxStrength - strength);
        }
        strength += add;
    }

    boolean inRange(int bx, int by, int bz) {
        return Math.abs(bx - x) < radius && Math.abs(by - y) < radius && Math.abs(bz - z) < radius;
    }

    /** Built tree, or null when nobody has needed it yet (block edits then need no update). */
    RadiationTree builtTree() {
        return tree;
    }

    /**
     * Shield factor from the source to a block. The tree scans the source cube once (up to radius^3 blocks, loaded
     * chunks only) the first time something inside the radius needs it; later block edits update it incrementally.
     */
    double factor(World world, int tx, int ty, int tz) {
        if (tree == null) {
            int r = (int) radius + 1;
            tree = new RadiationTree(x - r, y - r, z - r, x + r, y + r, z + r);
            for (int bx = x - r + 1; bx < x + r; bx++) {
                for (int bz = z - r + 1; bz < z + r; bz++) {
                    if (!world.blockExists(bx, 64, bz)) {
                        continue;
                    }
                    for (int by = Math.max(0, y - r + 1); by < Math.min(256, y + r); by++) {
                        float f = RadiationShields.factor(world.getBlock(bx, by, bz));
                        if (f < 0.99F) {
                            tree.addBlocker(bx, by, bz, f);
                        }
                    }
                }
            }
        }
        return tree.factor(x, y, z, tx, ty, tz);
    }

    /** Strength felt at a point (0 outside the radius). */
    public float strengthAt(World world, double px, double py, double pz) {
        double dx = px - x, dy = py - y, dz = pz - z;
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq >= radius * radius) {
            return 0.0F;
        }
        float s = (float) (strength * (radius - Math.sqrt(distSq)) / radius);
        return s * (float) factor(world, (int) Math.floor(px), (int) Math.floor(py), (int) Math.floor(pz));
    }
}

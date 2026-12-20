package com.voidsrift.riftflux.optimization;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap3D;
import net.minecraft.block.Block;
import net.minecraft.world.ChunkPosition;

/**
 * Per-explosion memo of the block, explosion resistance and ChunkPosition at each position a ray
 * visits during Explosion.doExplosionA. Rays advance 0.3 blocks per step, so a ray samples the same
 * block about three times in a row and neighbouring rays overlap near the centre; vanilla repeats the
 * block lookup and resistance call and allocates a new ChunkPosition on every step.
 *
 * <p>Valid only for the duration of one doExplosionA call: the ray loop never modifies the world.
 * The owning Explosion drops its reference when doExplosionA returns, so nothing outlives the
 * explosion. Used only on the thread running that explosion.</p>
 */
public final class ExplosionBlockCache {
    private static final float NO_RESISTANCE = Float.NaN;

    private final HashMap3D<Entry> entries = new HashMap3D<Entry>();
    /** Consecutive ray steps usually stay in the same block; avoids the map lookup for them. */
    private Entry last;
    private final boolean reserveForBlast;

    public ExplosionBlockCache(float strength) {
        reserveForBlast = strength >= 3.0F;
    }

    public Block getBlock(int x, int y, int z) {
        return this.entry(x, y, z).block;
    }

    /** Returns the cached resistance, or NaN when it has not been computed for this position. */
    public float cachedResistance(int x, int y, int z) {
        return this.entry(x, y, z).resistance;
    }

    public float storeResistance(int x, int y, int z, float resistance) {
        this.entry(x, y, z).resistance = resistance;
        return resistance;
    }

    public static boolean hasResistance(float cached) {
        return cached == cached;
    }

    /** One shared ChunkPosition per block; HashSet deduplication by equals/hashCode is unchanged. */
    public ChunkPosition position(int x, int y, int z) {
        Entry entry = this.entry(x, y, z);
        ChunkPosition position = entry.position;
        if (position == null) {
            position = new ChunkPosition(x, y, z);
            entry.position = position;
        }
        return position;
    }

    /** Must be primed by {@link #lookup}; other accessors are only called for a looked-up position. */
    private Entry entry(int x, int y, int z) {
        Entry entry = this.last;
        if (entry != null && entry.x == x && entry.y == y && entry.z == z) {
            return entry;
        }
        entry = this.entries.get(x, y, z);
        if (entry == null) {
            throw new IllegalStateException("Explosion cache read before block lookup at " + x + "," + y + "," + z);
        }
        this.last = entry;
        return entry;
    }

    /** Called in place of World.getBlock; the world supplies the block on first visit only. */
    public Entry lookup(int x, int y, int z) {
        Entry entry = this.last;
        if (entry != null && entry.x == x && entry.y == y && entry.z == z) {
            return entry;
        }
        entry = this.entries.get(x, y, z);
        if (entry == null) {
            // After the initial 24 entries fill, skip the intermediate 64-slot table on larger
            // blasts. Tiny or fully contained explosions keep FastUtil's small initial arrays.
            if (reserveForBlast && entries.size() == 24) entries.ensureCapacity(96);
            entry = new Entry(x, y, z);
            this.entries.put(x, y, z, entry);
        }
        this.last = entry;
        return entry;
    }

    public static final class Entry {
        final int x;
        final int y;
        final int z;
        public Block block;
        float resistance = NO_RESISTANCE;
        ChunkPosition position;

        Entry(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}

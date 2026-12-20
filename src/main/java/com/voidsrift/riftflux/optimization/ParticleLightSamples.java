package com.voidsrift.riftflux.optimization;

/** One direct-mapped sample per slot. Coordinate equality is checked even on a hash collision.
 * Each world owns its cache. No references to chunks, particles or worlds are retained. */
public final class ParticleLightSamples {
    private final int[] xs, ys, zs, sky, block, stamps;
    private final int mask, yStride, zStride;

    public ParticleLightSamples(int requested) {
        int size = Integer.highestOneBit(Math.max(256, Math.min(4096, requested)) - 1) << 1;
        mask = size - 1;
        // Odd strides traverse every slot on each axis. Selected by counting distinct slots
        // for dense cubes, shallow sheets and tall columns at each power-of-two capacity.
        switch (size) {
            case 256:  yStride = 115;  zStride = 17;   break;
            case 512:  yStride = 69;   zStride = 313;  break;
            case 1024: yStride = 465;  zStride = 803;  break;
            case 2048: yStride = 1393; zStride = 1427; break;
            default:   yStride = 2613; zStride = 3253; break; // 4096
        }
        xs = new int[size];
        ys = new int[size];
        zs = new int[size];
        sky = new int[size];
        block = new int[size];
        stamps = new int[size];
    }

    private int epoch;
    private int depth;
    private Thread owner;

    public void begin() {
        if (depth++ == 0) owner = Thread.currentThread();
        invalidate();
    }

    public void end() {
        if (--depth == 0) owner = null;
        else invalidate();
    }

    public boolean active() {
        return owner == Thread.currentThread();
    }

    public void invalidate() {
        if (owner != null && ++epoch == 0) {
            java.util.Arrays.fill(stamps, 0);
            epoch = 1;
        }
    }

    public int index(int x, int y, int z) {
        return (x + y * yStride + z * zStride) & mask;
    }

    // Sky and block have separate validity. Vanilla may request them in either order.
    public int read(int i, int x, int y, int z, boolean isSky) {
        if (stamps[i] != epoch || xs[i] != x || ys[i] != y || zs[i] != z) return -1;
        return isSky ? sky[i] : block[i];
    }

    public int generation() {
        return epoch;
    }

    public void store(int i, int x, int y, int z, boolean isSky, int value, int generation) {
        // A provider can invalidate light or trigger a nested pass while computing the miss.
        if (generation != epoch || owner == null) return;
        if (stamps[i] != epoch || xs[i] != x || ys[i] != y || zs[i] != z) {
            stamps[i] = epoch;
            xs[i] = x;
            ys[i] = y;
            zs[i] = z;
            sky[i] = block[i] = -1;
        }
        if (isSky) sky[i] = value;
        else block[i] = value;
    }
}

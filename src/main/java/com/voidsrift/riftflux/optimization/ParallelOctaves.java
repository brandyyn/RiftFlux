package com.voidsrift.riftflux.optimization;

import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.util.MathHelper;
import net.minecraft.world.gen.NoiseGeneratorImproved;

/** The caller owns the first octaves. Workers only read vanilla noise tables and write private buffers. */
public final class ParallelOctaves {
    private final ForkJoinPool pool;
    private final AtomicBoolean busy = new AtomicBoolean();
    private final double[][] layers = new double[32][];
    private final ForkJoinTask<?>[] jobs;

    public ParallelOctaves(int workers) {
        pool = new ForkJoinPool(workers);
        jobs = new ForkJoinTask<?>[workers];
    }

    /** Null delegates small, modded, oversized and concurrent requests to the original method. */
    public double[] generate(NoiseGeneratorImproved[] generators, int count, double[] target,
                             int x, int y, int z, int nx, int ny, int nz, double sx, double sy, double sz) {
        if (count < 4 || count > layers.length || nx <= 0 || ny <= 0 || nz <= 0
                || nx > 4096 || ny > 4096 || nz > 4096) return null;
        long volume = (long) nx * ny * nz;
        if (volume > 4096 || volume * count < (ny == 1 ? 4096 : 6000) || (target != null && target.length < volume)) return null;
        for (int i = 0; i < count; i++) {
            if (generators[i].getClass() != NoiseGeneratorImproved.class) return null;
        }
        if (!busy.compareAndSet(false, true)) return null;
        int submitted = 0;
        try {
            int size = (int) volume;
            int groups = Math.min(count, jobs.length + 1);
            int first = count / groups;
            for (int group = 1; group < groups; group++) {
                int start = group * count / groups;
                int end = (group + 1) * count / groups;
                jobs[submitted] = pool.submit(() -> {
                    for (int i = start; i < end; i++) {
                        double[] layer = layers[i];
                        if (layer == null || layer.length < size) layers[i] = layer = new double[size];
                        else Arrays.fill(layer, 0, size, 0.0);
                        populate(generators[i], i, layer, x, y, z, nx, ny, nz, sx, sy, sz);
                    }
                });
                submitted++;
            }
            if (target == null) target = new double[size];
            else Arrays.fill(target, 0.0);
            for (int i = 0; i < first; i++) {
                populate(generators[i], i, target, x, y, z, nx, ny, nz, sx, sy, sz);
            }
            // Preserve vanilla addition order even when later groups finish first.
            for (int group = 1; group < groups; group++) {
                jobs[group - 1].join();
                for (int i = group * count / groups; i < (group + 1) * count / groups; i++) {
                    double[] layer = layers[i];
                    for (int j = 0; j < size; j++) target[j] += layer[j];
                }
            }
            return target;
        } finally {
            // A failed job must not let a sibling keep writing into the next request's buffers.
            for (int i = 0; i < submitted; i++) {
                jobs[i].quietlyJoin();
                jobs[i] = null;
            }
            busy.set(false);
        }
    }

    private static void populate(NoiseGeneratorImproved generator, int index, double[] out,
                                 int x, int y, int z, int nx, int ny, int nz, double sx, double sy, double sz) {
        double scale = Math.scalb(1.0, -index);
        generator.populateNoiseArray(out, wrap(x * scale * sx), y * scale * sy, wrap(z * scale * sz),
                nx, ny, nz, sx * scale, sy * scale, sz * scale, scale);
    }

    private static double wrap(double value) {
        long whole = MathHelper.floor_double_long(value);
        return (value - whole) + whole % 16777216L;
    }
}

package com.voidsrift.riftflux.client;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Settings-specific uniform-background matching. Never reads a world or graphics state on its worker. */
final class PostProcessFogColorMatcher {
    private static final AtomicReference<Request> PENDING = new AtomicReference<>();
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static volatile Result completed;
    private static Request requested;
    private static long generation;
    private static final class Worker {
        static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "RiftFlux fog colour calibration");
            thread.setDaemon(true);
            return thread;
        });
    }

    private PostProcessFogColorMatcher() {}

    /** Client-thread consumer; unchanged inputs only read the published result. No numerical solving here. */
    static float[] request(PostProcessDimensionSettings settings, float[] sky, float visibility,
            float desaturation, float darkness, int celestialPasses, boolean linearGrade, int cacheFormat, long tick) {
        // Bloom takes a 1/2.2 power: quantize visibility in that output domain.
        // Linear quantization erased tiny sunset emission, shifting fog by several bytes.
        long key = rgb(sky) | ((long) Math.round(Math.pow(visibility, 1 / 2.2) * 1024) << 24)
                | ((long) Math.round(desaturation * 1024) << 35)
                | ((long) Math.round(darkness * 1024) << 46)
                | ((long) celestialPasses << 57) | (linearGrade ? 1L << 60 : 0);
        Request previous = requested;
        if (previous == null || previous.key != key || previous.settings != settings || previous.cacheFormat != cacheFormat) {
            requested = new Request(settings, key, generation, cacheFormat, tick);
            PENDING.set(requested); // Latest-only mailbox: camera movement cannot grow a task queue.
            startWorker();
        }
        Result result = completed;
        return result != null && (result.request.matches(requested) || result.request.nearby(requested, tick))
                ? result.input : null;
    }

    static void clear() {
        generation++;
        requested = null;
        completed = null;
        PENDING.set(null);
    }

    private static void startWorker() {
        if (!RUNNING.compareAndSet(false, true)) return;
        Worker.EXECUTOR.execute(() -> {
            try {
                Request work;
                while ((work = PENDING.getAndSet(null)) != null) {
                    Result result = solve(work);
                    completed = result;
                }
            } finally {
                RUNNING.set(false);
                if (PENDING.get() != null) startWorker();
            }
        });
    }

    private static int rgb(float[] c) {
        return byteValue(c[0]) | byteValue(c[1]) << 8 | byteValue(c[2]) << 16;
    }

    private static int byteValue(double x) { return (int) Math.round(clamp(x) * 255); }
    private static double clamp(double x) { return Math.max(0, Math.min(1, x)); }
    private static double smooth(double low, double high, double x) {
        double t = clamp((x - low) / (high - low));
        return t * t * (3 - 2 * t);
    }
    private static double luma(double[] c) { return .2126 * c[0] + .7152 * c[1] + .0722 * c[2]; }

    private static final class Request {
        final PostProcessDimensionSettings settings;
        final long key, generation, tick;
        final int cacheFormat;
        Request(PostProcessDimensionSettings settings, long key, long generation, int cacheFormat, long tick) {
            this.settings = settings; this.key = key; this.generation = generation; this.cacheFormat = cacheFormat;
            this.tick = tick;
        }
        boolean matches(Request other) {
            return other != null && settings == other.settings && key == other.key
                    && generation == other.generation && cacheFormat == other.cacheFormat;
        }
        boolean nearby(Request other, long now) {
            // At most one tick and one input byte: avoid alternating atmosphere ownership
            // for a smooth time/weather fade while its next worker result is being computed.
            if (other == null || settings != other.settings || generation != other.generation
                    || cacheFormat != other.cacheFormat || now < tick || now - tick > 1
                    || (key >>> 35) != (other.key >>> 35)) return false;
            for (int shift = 0; shift < 24; shift += 8)
                if (Math.abs(((key >>> shift) & 255) - ((other.key >>> shift) & 255)) > 1) return false;
            return Math.abs(((key >>> 24) & 2047) - ((other.key >>> 24) & 2047)) <= 2;
        }
    }

    private static final class Result {
        final Request request;
        final float[] input;
        Result(Request request, double[] rgb) {
            this.request = request;
            this.input = new float[] {(float) rgb[0], (float) rgb[1], (float) rgb[2]};
        }
    }

    private static Result solve(Request r) {
        double[] sky = {(r.key & 255) / 255.0, ((r.key >>> 8) & 255) / 255.0,
                ((r.key >>> 16) & 255) / 255.0};
        double visibility = Math.pow(((r.key >>> 24) & 2047) / 1024.0, 2.2);
        int passes = (int) ((r.key >>> 57) & 7);
        double[] processedSky = sky.clone();
        for (int pass = 0; pass < passes; pass++) {
            celestial(processedSky, r, visibility);
        }
        forwardFog(processedSky, r, true);
        double gray = .299 * processedSky[0] + .587 * processedSky[1] + .114 * processedSky[2];
        double desaturation = ((r.key >>> 35) & 2047) / 1024.0;
        double brightness = 1 - ((r.key >>> 46) & 2047) / 1024.0;
        double[] target = new double[3];
        for (int i = 0; i < 3; i++) target[i] = ((1 - desaturation) * processedSky[i] + desaturation * gray) * brightness;
        // Solve only on this worker. Damped Gauss-Newton handles cross-channel grading/shadow protection.
        double[] best = target.clone();
        double bestError = Double.POSITIVE_INFINITY;
        for (int seed = 0; seed < 5; seed++) {
            double scale = seed == 2 ? .4 : .1;
            double[] input = seed == 0 ? target.clone() : seed == 1 ? sky.clone() : seed == 4
                    ? new double[] {.5, .5, .5} : new double[] {scale * target[0], scale * target[1], scale * target[2]};
            double damping = .0001;
            for (int iteration = 0; iteration < 70; iteration++) {
                double[] value = input.clone(); forwardFog(value, r, false);
                double error = error(value, target);
                if (error < bestError) { bestError = error; best = input.clone(); }
                if (error < 1e-16) break;
                double[][] jacobian = new double[3][3];
                for (int column = 0; column < 3; column++) {
                    double[] shifted = input.clone();
                    double step = input[column] > .99999 ? -.00001 : .00001;
                    shifted[column] += step; forwardFog(shifted, r, false);
                    for (int row = 0; row < 3; row++) jacobian[row][column] = (shifted[row] - value[row]) / step;
                }
                double[][] matrix = new double[3][4];
                for (int a = 0; a < 3; a++) {
                    for (int b = 0; b < 3; b++) {
                        for (int k = 0; k < 3; k++) matrix[a][b] += jacobian[k][a] * jacobian[k][b];
                        if (a == b) matrix[a][b] += damping;
                    }
                    for (int k = 0; k < 3; k++) matrix[a][3] += jacobian[k][a] * (target[k] - value[k]);
                }
                eliminate(matrix);
                double[] trial = new double[3];
                for (int i = 0; i < 3; i++) trial[i] = clamp(input[i] + Math.max(-.2, Math.min(.2, matrix[i][3])));
                double[] output = trial.clone(); forwardFog(output, r, false);
                if (error(output, target) < error) {
                    input = trial;
                    damping = Math.max(damping * .3, 1e-10);
                    if (error(output, target) < bestError) { bestError = error(output, target); best = input.clone(); }
                } else damping = Math.min(damping * 10, 1e8);
                if (damping >= 1e8) break;
            }
        }
        // Respect actual RGB8 input/output steps, including targets with no exact preimage.
        int br = byteValue(best[0]), bg = byteValue(best[1]), bb = byteValue(best[2]);
        bestError = Double.POSITIVE_INFINITY;
        for (int red = Math.max(0, br - 4); red <= Math.min(255, br + 4); red++)
            for (int green = Math.max(0, bg - 4); green <= Math.min(255, bg + 4); green++)
                for (int blue = Math.max(0, bb - 4); blue <= Math.min(255, bb + 4); blue++) {
                    double[] input = {red / 255.0, green / 255.0, blue / 255.0};
                    double[] output = input.clone(); forwardFog(output, r, true);
                    double error = error(output, target);
                    if (error < bestError) { best = input; bestError = error; }
                }
        return new Result(r, best);
    }

    private static void eliminate(double[][] a) {
        for (int i = 0; i < 3; i++) {
            int pivot = i;
            for (int k = i + 1; k < 3; k++) if (Math.abs(a[k][i]) > Math.abs(a[pivot][i])) pivot = k;
            double[] swap = a[i]; a[i] = a[pivot]; a[pivot] = swap;
            double divisor = a[i][i];
            for (int j = i; j < 4; j++) a[i][j] /= divisor;
            for (int k = 0; k < 3; k++) if (k != i) {
                double scale = a[k][i];
                for (int j = i; j < 4; j++) a[k][j] -= scale * a[i][j];
            }
        }
    }

    private static double error(double[] a, double[] b) {
        double result = 0;
        for (int i = 0; i < 3; i++) result += (a[i] - b[i]) * (a[i] - b[i]);
        return result;
    }

    private static double cached(double x, Request r, int channel) {
        x = clamp(x);
        // Model the normalized cache exactly; packed-float conversion is backend-dependent.
        // Use nearest here, never assume the calibration machine's truncation on another driver.
        if (r.cacheFormat == 35898) {
            if (x == 0) return 0;
            double step = Math.pow(2, Math.max(-14, Math.floor(Math.log(x) / Math.log(2))) - (channel == 2 ? 5 : 6));
            return Math.rint(x / step) * step;
        }
        double levels = r.cacheFormat == 32859 ? 65535 : r.cacheFormat == 32857 ? 1023 : 255;
        return Math.rint(x * levels) / levels;
    }

    private static void celestial(double[] color, Request r, double visibility) {
        PostProcessDimensionSettings s = r.settings;
        double threshold = s.uploadCelestialBloomThreshold;
        double bright = Math.max(color[0], Math.max(color[1], color[2]));
        double warm = smooth(-.12, .18, color[0] - color[2]) * smooth(-.12, .18, color[1] - color[2]);
        double star = smooth(.006, .09, bright) * (warm * (1 - visibility) + visibility)
                * (visibility * (1 - threshold) + threshold);
        double broad = threshold == 0 ? 0 : smooth(1.05 + (.48 - 1.05) * threshold, 1, bright)
                * ((1 - smooth(.03, .18, color[2] - Math.max(color[0], color[1]))) * (1 - threshold) + threshold) * warm * threshold;
        double mask = Math.max(star, broad);
        for (int i = 0; i < 3; i++) color[i] = byteValue(color[i]
                + Math.pow(cached(color[i] * mask * s.uploadCelestialBloomStrength, r, i), 1 / 2.2) * 1.15) / 255.0;
    }

    private static void forwardFog(double[] color, Request r, boolean quantized) {
        PostProcessDimensionSettings s = r.settings;
        if (s.uploadBloomStrength > 0) {
            double threshold = s.uploadBloomThreshold;
            double bright = Math.max(color[0], Math.max(color[1], color[2]));
            double gate = bright <= threshold ? 0 : smooth(threshold, 1, bright);
            for (int i = 0; i < 3; i++) {
                double excess = Math.max(color[i] - threshold, 0) / Math.max(1 - threshold, .001);
                double emission = Math.pow(clamp(excess * excess * gate * gate), 2.2);
                if (quantized) emission = cached(emission, r, i);
                color[i] = clamp(color[i] + Math.pow(emission, 1 / 2.2) * s.uploadBloomStrength * .22);
                if (quantized) color[i] = byteValue(color[i]) / 255.0;
            }
        }
        if (s.colorGradeActive) {
            double mask = smooth(s.uploadColorGradeShadowProtection * .35,
                    Math.max(s.uploadColorGradeShadowProtection, .001), luma(color));
            double[] graded = new double[3];
            for (int i = 0; i < 3; i++) graded[i] = Math.pow(color[i], s.gradeExponent);
            if ((r.key & (1L << 60)) != 0 && s.linearGradeEligible) {
                double y = luma(graded);
                for (int i = 0; i < 3; i++) graded[i] = graded[i] * s.gradeLinearScale + y * s.gradeLinearLuma + s.gradeLinearBias;
            } else {
                for (int i = 0; i < 3; i++) graded[i] = graded[i] * s.gradeGain + s.gradeBias;
                double y = luma(graded);
                if (Math.abs(s.uploadSaturation) > .00001) for (int i = 0; i < 3; i++) graded[i] = y + (graded[i] - y) * (1 + s.uploadSaturation);
                if (Math.abs(s.uploadVibrancy) > .00001) {
                    double chroma = Math.max(graded[0], Math.max(graded[1], graded[2])) - Math.min(graded[0], Math.min(graded[1], graded[2]));
                    double scale = Math.max(0, 1 + s.uploadVibrancy * (1 - clamp(chroma)));
                    y = luma(graded);
                    for (int i = 0; i < 3; i++) graded[i] = y + (graded[i] - y) * scale;
                }
                if (Math.abs(s.uploadLuminosity) > .00001) for (int i = 0; i < 3; i++)
                    graded[i] = graded[i] * (1 - Math.abs(s.uploadLuminosity)) + Math.max(0, s.uploadLuminosity);
            }
            graded[0] *= s.uploadRedMultiplier; graded[1] *= s.uploadGreenMultiplier; graded[2] *= s.uploadBlueMultiplier;
            for (int i = 0; i < 3; i++) color[i] = clamp(color[i] + (graded[i] - color[i]) * mask);
        }
        if (quantized) for (int i = 0; i < 3; i++) color[i] = byteValue(color[i]) / 255.0;
    }
}

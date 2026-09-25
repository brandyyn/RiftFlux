package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * One bounded worker pool shared by all RiftFlux server-side snapshot planners.
 *
 * <p>Keeping one pool prevents pathfinding and decision planners from creating
 * independent worker fleets that can oversubscribe the server machine. All
 * callers still enforce their small per-kind/per-dimension fairness limits, while
 * the shared coordinator owns the weighted snapshot and completion budgets.</p>
 */
final class AsyncOptimizationExecutor {
    private static volatile ThreadPoolExecutor executor;
    private static int completionApplicationsThisTick;
    private static long snapshotUnitsThisTick;
    private static long resultDeadlineNanos;

    private AsyncOptimizationExecutor() {
    }

    static synchronized void start() {
        if (executor != null) {
            return;
        }

        final AtomicInteger threadNumber = new AtomicInteger();
        ThreadFactory factory = new ThreadFactory() {
            @Override
            public Thread newThread(Runnable runnable) {
                Thread thread = new Thread(
                        runnable,
                        "RiftFlux-AsyncOptimization-" + threadNumber.incrementAndGet()
                );
                thread.setDaemon(true);
                thread.setPriority(Thread.NORM_PRIORITY - 1);
                return thread;
            }
        };

        // Leave one logical processor for the Minecraft server thread whenever the
        // machine has more than one. Async work must reduce tick cost, not simply
        // move the contention to another runnable queue.
        int availableProcessors = Math.max(1, Runtime.getRuntime().availableProcessors());
        int maxWorkerCount = Math.max(1, Math.min(16, availableProcessors - 1));
        int workerCount = Math.max(1, Math.min(maxWorkerCount,
                ModConfig.multithreadedMobPathfindingThreads));
        int queueSize = Math.max(16, Math.min(8192, ModConfig.multithreadedMobPathfindingQueueSize));
        executor = new ThreadPoolExecutor(
                workerCount,
                workerCount,
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<Runnable>(queueSize),
                factory,
                new ThreadPoolExecutor.AbortPolicy()
        );
        executor.prestartAllCoreThreads();
    }

    static synchronized void stop() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        completionApplicationsThisTick = 0;
        snapshotUnitsThisTick = 0L;
        resultDeadlineNanos = 0L;
    }

    static synchronized void beginServerTick() {
        completionApplicationsThisTick = 0;
        snapshotUnitsThisTick = 0L;
        resultDeadlineNanos = 0L;
    }

    static synchronized boolean tryClaimSnapshot(long units) {
        long requested = Math.max(1L, units);
        long budget = Math.max(1L, ModConfig.asyncOptimizationMaxSnapshotUnitsPerTick);
        if (requested > budget - snapshotUnitsThisTick) {
            return false;
        }
        snapshotUnitsThisTick += requested;
        return true;
    }

    static synchronized void releaseSnapshot(long units) {
        snapshotUnitsThisTick = Math.max(0L, snapshotUnitsThisTick - Math.max(1L, units));
    }

    static synchronized void beginResultDrain() {
        resultDeadlineNanos = System.nanoTime()
                + TimeUnit.MILLISECONDS.toNanos(Math.max(1, ModConfig.asyncOptimizationMaxResultMillisecondsPerTick));
    }

    static synchronized boolean resultBudgetOpen() {
        if (resultDeadlineNanos == 0L) {
            beginResultDrain();
        }
        return completionApplicationsThisTick
                < Math.max(1, ModConfig.asyncOptimizationMaxResultApplicationsPerTick)
                && System.nanoTime() < resultDeadlineNanos;
    }

    static synchronized boolean tryClaimCompletion() {
        if (resultDeadlineNanos == 0L) {
            beginResultDrain();
        }
        if (System.nanoTime() >= resultDeadlineNanos) {
            return false;
        }
        if (completionApplicationsThisTick
                >= Math.max(1, ModConfig.asyncOptimizationMaxResultApplicationsPerTick)) {
            return false;
        }
        completionApplicationsThisTick++;
        return true;
    }

    static boolean isRunning() {
        ThreadPoolExecutor current = executor;
        return current != null && !current.isShutdown();
    }

    static int remainingCapacity() {
        ThreadPoolExecutor current = executor;
        return current == null || current.isShutdown() ? 0 : current.getQueue().remainingCapacity();
    }

    /**
     * Submits a cancellable immutable-snapshot task. Cancelling removes queued
     * work immediately and interrupts an in-progress worker so stale searches
     * do not consume the shared pool after a newer request supersedes them.
     */
    static TaskHandle submitTask(Runnable task) {
        ThreadPoolExecutor current = executor;
        if (current == null || current.isShutdown() || task == null) {
            return null;
        }
        TaskHandle handle = new TaskHandle(task);
        try {
            current.execute(handle);
            return handle;
        } catch (RejectedExecutionException rejected) {
            return null;
        }
    }

    static boolean submit(Runnable task) {
        return submitTask(task) != null;
    }

    static final class TaskHandle implements Runnable {
        private final Runnable task;
        private volatile boolean cancelled;
        private volatile Thread runningThread;

        private TaskHandle(Runnable task) {
            this.task = task;
        }

        void cancel() {
            cancelled = true;
            Thread running = runningThread;
            if (running != null) {
                running.interrupt();
            }
            ThreadPoolExecutor current = executor;
            if (current != null) {
                current.remove(this);
            }
        }

        @Override
        public void run() {
            if (cancelled) {
                return;
            }
            runningThread = Thread.currentThread();
            try {
                if (!cancelled) {
                    task.run();
                }
            } finally {
                runningThread = null;
                // A cancelled task may interrupt the worker while it is inside
                // a pure search. Do not leak that flag into the next task.
                Thread.interrupted();
            }
        }
    }
}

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
 * callers still enforce their own per-kind and per-dimension admission budgets.</p>
 */
final class AsyncOptimizationExecutor {
    private static ThreadPoolExecutor executor;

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

        int workerCount = Math.max(1, Math.min(16, ModConfig.multithreadedMobPathfindingThreads));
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
    }

    static synchronized boolean isRunning() {
        return executor != null && !executor.isShutdown();
    }

    static synchronized int remainingCapacity() {
        return executor == null ? 0 : executor.getQueue().remainingCapacity();
    }

    static synchronized boolean submit(Runnable task) {
        if (executor == null || executor.isShutdown()) {
            return false;
        }
        try {
            executor.execute(task);
            return true;
        } catch (RejectedExecutionException rejected) {
            return false;
        }
    }
}

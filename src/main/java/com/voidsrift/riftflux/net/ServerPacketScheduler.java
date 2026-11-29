package com.voidsrift.riftflux.net;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import com.voidsrift.riftflux.ModConfig;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/** Queues server packet work onto the logical server tick thread. */
public final class ServerPacketScheduler {
    private static final ConcurrentLinkedQueue<Runnable> PENDING = new ConcurrentLinkedQueue<>();
    private static final AtomicInteger PENDING_COUNT = new AtomicInteger();
    private static final TickHandler TICK_HANDLER = new TickHandler();
    private static boolean bootstrapped;
    private static volatile boolean accepting;

    private ServerPacketScheduler() {
    }

    public static synchronized void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        FMLCommonHandler.instance().bus().register(TICK_HANDLER);
    }

    public static synchronized void start() {
        accepting = true;
    }

    public static void enqueue(Runnable action) {
        enqueue(action, null);
    }

    /**
     * Queues work and releases any temporary payload if the server lifecycle
     * rejects or discards the work before it can run.
     */
    public static synchronized void enqueue(Runnable action, Runnable onDiscard) {
        if (action == null) {
            return;
        }
        if (!accepting) {
            if (onDiscard != null) {
                onDiscard.run();
            }
            return;
        }
        int maxQueueSize = Math.max(1, ModConfig.serverPacketSchedulerMaxQueueSize);
        int queued = PENDING_COUNT.incrementAndGet();
        if (queued > maxQueueSize) {
            PENDING_COUNT.decrementAndGet();
            if (onDiscard != null) {
                onDiscard.run();
            }
            return;
        }
        PENDING.offer(onDiscard == null ? action : new PendingAction(action, onDiscard));
    }

    public static synchronized void clear() {
        accepting = false;
        Runnable pending;
        while ((pending = PENDING.poll()) != null) {
            PENDING_COUNT.decrementAndGet();
            if (pending instanceof PendingAction) {
                ((PendingAction) pending).onDiscard.run();
            }
        }
    }

    private static void drain() {
        if (PENDING.isEmpty()) {
            return;
        }
        int maxActions = Math.max(1, ModConfig.serverPacketSchedulerMaxActionsPerTick);
        long budgetNanos = Math.max(1L, ModConfig.serverPacketSchedulerMaxMillisecondsPerTick)
                * 1_000_000L;
        long deadline = System.nanoTime() + budgetNanos;
        int processed = 0;
        Runnable pending;
        while (processed < maxActions
                && System.nanoTime() - deadline < 0L
                && (pending = PENDING.poll()) != null) {
            PENDING_COUNT.decrementAndGet();
            pending.run();
            processed++;
        }
    }

    private static final class PendingAction implements Runnable {
        private final Runnable action;
        private final Runnable onDiscard;

        private PendingAction(Runnable action, Runnable onDiscard) {
            this.action = action;
            this.onDiscard = onDiscard;
        }

        @Override
        public void run() {
            this.action.run();
        }
    }

    /**
     * Forge generates the event invoker in a separate ASM class loader. The
     * subscriber type therefore must be externally accessible even though the
     * scheduler itself remains an internal implementation detail.
     */
    public static final class TickHandler {
        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                drain();
            }
        }
    }
}

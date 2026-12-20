package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.vortex.event.PendingWorldWrites;
import net.minecraft.world.storage.ThreadedFileIOBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThreadedFileIOBase.class)
public abstract class MixinThreadedFileIOBase_FlushPriority implements PendingWorldWrites {
    @Shadow private java.util.List<?> threadedIOQueue;
    @Shadow private volatile long writeQueuedCounter;
    @Shadow private volatile long savedIOCounter;

    // The target starts its worker inside its constructor. Publish the monitor
    // from run itself, before the first idle wait, rather than at constructor exit.
    @Unique private volatile Object riftflux$signal;
    @Unique private volatile Thread riftflux$writer;
    @Unique private volatile boolean riftflux$writerIdle;
    @Unique private int riftflux$drainSleepers;
    @Unique private int riftflux$waiters;
    @Unique private int riftflux$previousPriority;

    @Override
    public boolean riftflux$hasPendingWrites() {
        return writeQueuedCounter != savedIOCounter;
    }

    @Inject(method = "run", at = @At("HEAD"), remap = false)
    private void riftflux$rememberWriter(CallbackInfo ci) {
        riftflux$signal = new Object();
        riftflux$writer = Thread.currentThread();
    }

    // Signal only a successful insertion, not every duplicate chunk submission.
    @Inject(method = "queueIO", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
            shift = At.Shift.AFTER, remap = false), require = 1)
    private void riftflux$wakeWriter(CallbackInfo ci) {
        Object signal = riftflux$signal;
        if (riftflux$writerIdle && signal != null) {
            synchronized (signal) {
                signal.notifyAll();
            }
        }
    }

    // Scope this to the empty-queue sleep. Hodgepodge owns the earlier per-write yield.
    @Redirect(method = "processQueue", slice = @Slice(from = @At(value = "INVOKE",
            target = "Ljava/util/List;isEmpty()Z", remap = false)),
            at = @At(value = "INVOKE", target = "Ljava/lang/Thread;sleep(J)V", remap = false), require = 1)
    private void riftflux$idleUntilQueued(long millis) throws InterruptedException {
        Object signal = riftflux$signal;
        if (signal == null) {
            Thread.sleep(millis);
            return;
        }
        synchronized (signal) {
            if (riftflux$drainSleepers != 0 && writeQueuedCounter == savedIOCounter) signal.notifyAll();
            // Recheck actual queue membership after taking the monitor. A producer
            // may still be between incrementing the counter and publishing its item.
            // Publish before the queue check so a concurrent insertion either
            // prevents the sleep or wakes it. Busy writers need no notification.
            riftflux$writerIdle = true;
            try {
                if (threadedIOQueue.isEmpty()) signal.wait(millis);
            } finally {
                riftflux$writerIdle = false;
            }
        }
    }
    // A notification only requests another iteration of vanilla's counter loop.
    // Keep its polling interval as a fallback, including during worker startup.
    @Redirect(method = "waitForFinish", at = @At(value = "INVOKE",
            target = "Ljava/lang/Thread;sleep(J)V", remap = false), require = 1)
    private void riftflux$awaitDrain(long millis) throws InterruptedException {
        Object signal = riftflux$signal;
        if (signal == null) {
            Thread.sleep(millis);
            return;
        }
        synchronized (signal) {
            if (writeQueuedCounter == savedIOCounter) return;
            ++riftflux$drainSleepers;
            try {
                signal.wait(millis);
            } finally {
                --riftflux$drainSleepers;
            }
        }
    }

    @WrapMethod(method = "waitForFinish")
    private void riftflux$prioritizeFlush(Operation<Void> original) throws InterruptedException {
        Thread writer = riftflux$writer;
        if (writer == null || writeQueuedCounter == savedIOCounter || !riftflux$beginFlush(writer)) {
            original.call();
            return;
        }
        try {
            original.call();
        } finally {
            riftflux$endFlush(writer);
        }
    }

    // Never hold a monitor across the vanilla wait or alter its completion condition.
    @Unique
    private synchronized boolean riftflux$beginFlush(Thread writer) {
        if (riftflux$waiters == 0) {
            int priority = writer.getPriority();
            if (priority >= Thread.NORM_PRIORITY || !writer.isAlive()) return false;
            try {
                writer.setPriority(Thread.NORM_PRIORITY);
            } catch (SecurityException denied) {
                return false;
            }
            riftflux$previousPriority = priority;
        }
        ++riftflux$waiters;
        return true;
    }

    @Unique
    private synchronized void riftflux$endFlush(Thread writer) {
        if (--riftflux$waiters == 0 && writer.getPriority() == Thread.NORM_PRIORITY) {
            try {
                writer.setPriority(riftflux$previousPriority);
            } catch (SecurityException denied) {
                // A changed security policy must not turn a successful save into an error.
            }
        }
    }
}

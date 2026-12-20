package com.voidsrift.riftflux.mixin.early;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.DataWatcher;
import net.minecraft.util.ReportedException;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caches DataWatcher WatchableObject references in a direct index array (up to 256 slots for
 * vanilla + EndlessIDs) so getWatchedObject avoids acquiring ReentrantReadWriteLock.readLock(),
 * boxing Integer keys, allocating CallbackInfoReturnable, and probing HashMap on every entity tick
 * and render read.
 */
@Mixin(DataWatcher.class)
public abstract class MixinDataWatcher_FastLookup {
    @Unique
    private static final int RIFTFLUX$INITIAL_SLOTS = 64;
    @Unique
    private static final int RIFTFLUX$MAX_SLOTS = 256;

    @Shadow
    @Final
    private Map watchedObjects;

    @Shadow
    private ReadWriteLock lock;

    @Unique
    private volatile DataWatcher.WatchableObject[] riftflux$fastSlots =
            new DataWatcher.WatchableObject[RIFTFLUX$INITIAL_SLOTS];

    /**
     * @author RiftFlux
     * @reason Eliminate per-call CallbackInfoReturnable allocation, lock acquisition, Integer
     *     boxing, and HashMap lookup on hot DataWatcher reads while preserving vanilla fallback and
     *     crash-report semantics on cache miss.
     */
    @Overwrite
    public DataWatcher.WatchableObject getWatchedObject(int id) {
        DataWatcher.WatchableObject[] slots = this.riftflux$fastSlots;
        if (id >= 0 && id < slots.length) {
            DataWatcher.WatchableObject cached = slots[id];
            if (cached != null) {
                return cached;
            }
        }
        return this.riftflux$getWatchedObjectSlow(id);
    }

    @Unique
    private DataWatcher.WatchableObject riftflux$getWatchedObjectSlow(int id) {
        this.lock.readLock().lock();
        DataWatcher.WatchableObject value;
        try {
            value = (DataWatcher.WatchableObject) this.watchedObjects.get(Integer.valueOf(id));
        } catch (Throwable t) {
            CrashReport crashReport = CrashReport.makeCrashReport(t, "Getting synched entity data");
            CrashReportCategory category = crashReport.makeCategory("Synched entity data");
            category.addCrashSection("Data ID", Integer.valueOf(id));
            throw new ReportedException(crashReport);
        } finally {
            this.lock.readLock().unlock();
        }
        if (value != null && id >= 0 && id < RIFTFLUX$MAX_SLOTS) {
            this.riftflux$cacheSlot(id, value);
        }
        return value;
    }

    @Unique
    private void riftflux$cacheSlot(int id, DataWatcher.WatchableObject value) {
        DataWatcher.WatchableObject[] slots = this.riftflux$fastSlots;
        if (id < slots.length) {
            if (slots[id] != value) {
                slots[id] = value;
            }
            return;
        }
        synchronized (this) {
            slots = this.riftflux$fastSlots;
            if (id >= slots.length) {
                int newLen = slots.length;
                while (newLen <= id) {
                    newLen <<= 1;
                }
                if (newLen > RIFTFLUX$MAX_SLOTS) {
                    newLen = RIFTFLUX$MAX_SLOTS;
                }
                slots = Arrays.copyOf(slots, newLen);
                slots[id] = value;
                this.riftflux$fastSlots = slots;
            } else {
                slots[id] = value;
            }
        }
    }

    @Inject(method = "addObject(ILjava/lang/Object;)V", at = @At("HEAD"), require = 1)
    private void riftflux$invalidateOnAddObject(int id, Object obj, CallbackInfo ci) {
        DataWatcher.WatchableObject[] slots = this.riftflux$fastSlots;
        if (id >= 0 && id < slots.length) {
            slots[id] = null;
        }
    }

    @Inject(method = "addObjectByDataType(II)V", at = @At("HEAD"), require = 1)
    private void riftflux$invalidateOnAddByType(int id, int type, CallbackInfo ci) {
        DataWatcher.WatchableObject[] slots = this.riftflux$fastSlots;
        if (id >= 0 && id < slots.length) {
            slots[id] = null;
        }
    }
}

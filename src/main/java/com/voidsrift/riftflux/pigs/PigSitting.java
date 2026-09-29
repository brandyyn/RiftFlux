package com.voidsrift.riftflux.pigs;

import net.minecraft.entity.passive.EntityPig;

/**
 * Whether a pet pig sits, shared with clients through bit 2 of the pig's own saddle byte (DataWatcher 16): RiftFlux
 * adds no DataWatcher entries, and vanilla only reads bit 1 of that byte (saddled).
 */
public final class PigSitting {
    private static final int SADDLE_WATCHER = 16;
    private static final byte SITTING_BIT = 2;

    private PigSitting() {
    }

    public static boolean isSitting(EntityPig pig) {
        return (pig.getDataWatcher().getWatchableObjectByte(SADDLE_WATCHER) & SITTING_BIT) != 0;
    }

    /** Server side. Vanilla's setSaddled rewrites the whole byte, so callers re-apply this while sitting. */
    public static void setSitting(EntityPig pig, boolean sitting) {
        byte value = pig.getDataWatcher().getWatchableObjectByte(SADDLE_WATCHER);
        byte updated = (byte) (sitting ? value | SITTING_BIT : value & ~SITTING_BIT);
        if (updated != value) {
            pig.getDataWatcher().updateObject(SADDLE_WATCHER, Byte.valueOf(updated));
        }
    }
}

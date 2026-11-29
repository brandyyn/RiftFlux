package com.voidsrift.riftflux.notenoughpets;

import net.minecraft.entity.passive.EntityWolf;

/**
 * Wolf colour / dog breed of a vanilla wolf. It lives in the unused high bits (3-7) of the wolf's existing flag byte
 * (DataWatcher 16: bit 0 sitting, bit 1 angry, bit 2 tamed), so it reaches clients with no extra DataWatcher entry.
 * Vanilla changes those flags with read-modify-write masks, which keep these bits.
 */
public final class WolfBreed {
    public static final String NBT_KEY = "RiftFluxBreed";
    private static final int FLAGS = 16;
    private static final int SHIFT = 3;
    private static final int MASK = 0x1F;

    private WolfBreed() {
    }

    public static int get(EntityWolf wolf) {
        return (wolf.getDataWatcher().getWatchableObjectByte(FLAGS) >> SHIFT) & MASK;
    }

    public static void set(EntityWolf wolf, int breed) {
        if (breed < 0 || breed > MASK) return;
        byte flags = wolf.getDataWatcher().getWatchableObjectByte(FLAGS);
        wolf.getDataWatcher().updateObject(FLAGS, Byte.valueOf((byte) ((flags & ((1 << SHIFT) - 1)) | (breed << SHIFT))));
    }
}

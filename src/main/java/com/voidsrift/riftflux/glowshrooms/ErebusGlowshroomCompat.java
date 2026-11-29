package com.voidsrift.riftflux.glowshrooms;

import cpw.mods.fml.common.Loader;
import net.minecraft.block.Block;

/**
 * Compatibility boundary for The Erebus glowshroom block. The erebus.ModBlocks
 * reference lives in a nested holder that is only initialized after
 * Loader.isModLoaded("erebus") succeeds, so it never resolves without Erebus.
 */
public final class ErebusGlowshroomCompat {
    private ErebusGlowshroomCompat() {
    }

    /** Returns the Erebus glowshroom, or null when The Erebus is not installed. Call after mods register blocks. */
    public static Block glowshroom() {
        return Loader.isModLoaded("erebus") ? Holder.GLOWSHROOM : null;
    }

    private static final class Holder {
        private static final Block GLOWSHROOM = erebus.ModBlocks.glowshroom;
    }
}

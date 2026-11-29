package com.voidsrift.riftflux.glowshrooms;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

/** Standalone surface glowshroom generation. Registers nothing when disabled or without The Erebus. */
public final class ErebusGlowshroomsContent {
    private static boolean postInitialized;

    private ErebusGlowshroomsContent() {
    }

    /** Post-init: Erebus blocks and all biomes are registered by then, so filters resolve once. */
    public static void postInit() {
        if (postInitialized) {
            return;
        }
        postInitialized = true;
        if (!ModConfig.enableErebusGlowshrooms) {
            return;
        }
        Block glowshroom = ErebusGlowshroomCompat.glowshroom();
        if (glowshroom != null) {
            GameRegistry.registerWorldGenerator(new ErebusGlowshroomWorldGenerator(glowshroom), 10);
        }
    }
}

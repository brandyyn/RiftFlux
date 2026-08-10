package com.voidsrift.riftflux.lushcaves;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.registry.GameRegistry;

public final class LushTreeCavesContent {
    private static boolean initialized;

    private LushTreeCavesContent() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (ModConfig.enableLushTreeCaves) {
            GameRegistry.registerWorldGenerator(new LushTreeCaveWorldGenerator(), 0);
        }
    }
}

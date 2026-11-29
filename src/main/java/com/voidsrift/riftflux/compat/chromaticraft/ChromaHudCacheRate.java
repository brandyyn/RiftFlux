package com.voidsrift.riftflux.compat.chromaticraft;

import com.gtnewhorizons.angelica.config.AngelicaConfig;
import com.gtnewhorizons.angelica.hudcaching.HUDCaching;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ModPresence;

/**
 * Decides where ChromatiCraft's helmet-layer HUD overlays are drawn when they follow Angelica's HUD cache rate.
 * Angelica classes are only touched behind {@link #ENABLED}, so this works without Angelica.
 */
public final class ChromaHudCacheRate {
    public static final boolean ENABLED = ModConfig.chromatiCraftHudOverlaysAtCacheRate && ModPresence.isLoaded("angelica");

    private ChromaHudCacheRate() {
    }

    /** True while the HUD cache is active, i.e. the per-frame helmet replay should not draw the overlays. */
    public static boolean cacheActive() {
        return Angelica.cacheActive();
    }

    /** True while Angelica is rendering the HUD into its cache. */
    public static boolean renderingCache() {
        return Angelica.renderingCache();
    }

    private static final class Angelica {
        static boolean cacheActive() {
            return AngelicaConfig.hudCachingActive;
        }

        static boolean renderingCache() {
            return HUDCaching.renderingCacheOverride;
        }
    }
}

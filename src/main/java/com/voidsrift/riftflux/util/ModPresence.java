package com.voidsrift.riftflux.util;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.LoaderState;
import it.unimi.dsi.fastutil.objects.Object2ByteOpenHashMap;

/** Cached optional-mod presence checks after FML finishes loading. */
public final class ModPresence {
    private static final Object CACHE_LOCK = new Object();

    private static volatile Object2ByteOpenHashMap<String> cache = new Object2ByteOpenHashMap<String>();

    private static volatile boolean cacheReady;

    private ModPresence() {
    }

    public static boolean isLoaded(String modId) {
        if (modId == null) {
            return Loader.isModLoaded(modId);
        }
        if (!cacheReady) {
            if (Loader.instance().hasReachedState(LoaderState.AVAILABLE)) {
                cacheReady = true;
            } else {
                return Loader.isModLoaded(modId);
            }
        }

        Object2ByteOpenHashMap<String> currentCache = cache;
        byte cachedState = currentCache.getByte(modId);
        if (cachedState != 0) {
            return cachedState == 2;
        }

        synchronized (CACHE_LOCK) {
            currentCache = cache;
            cachedState = currentCache.getByte(modId);
            if (cachedState == 0) {
                // FastUtil clones the backing arrays without iterating and reinserting every key.
                // Never mutate a published snapshot. Readers need only one volatile map read.
                Object2ByteOpenHashMap<String> updatedCache = currentCache.clone();
                cachedState = Loader.isModLoaded(modId) ? (byte) 2 : (byte) 1;
                updatedCache.put(modId, cachedState);
                cache = updatedCache;
            }
            return cachedState == 2;
        }
    }

    /** Clears cached results after Forge changes a mod's runtime state. */
    public static void invalidate() {
        synchronized (CACHE_LOCK) {
            cache = new Object2ByteOpenHashMap<String>();
        }
    }
}

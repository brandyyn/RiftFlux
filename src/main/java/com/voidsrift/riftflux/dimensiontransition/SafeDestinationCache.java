package com.voidsrift.riftflux.dimensiontransition;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;

/** Cache storage kept free of Minecraft classes so configuration can invalidate it during coremod bootstrap. */
final class SafeDestinationCache {
    static final long NO_POSITION = Long.MIN_VALUE;

    private static final Int2ObjectOpenHashMap<Long2LongOpenHashMap> CACHE_BY_ROUTE =
            new Int2ObjectOpenHashMap<Long2LongOpenHashMap>();

    private SafeDestinationCache() {
    }

    static synchronized void clear() {
        CACHE_BY_ROUTE.clear();
    }

    static synchronized long get(int routeId, long cacheKey) {
        Long2LongOpenHashMap cache = CACHE_BY_ROUTE.get(routeId);
        return cache == null ? NO_POSITION : cache.get(cacheKey);
    }

    static synchronized void remove(int routeId, long cacheKey) {
        Long2LongOpenHashMap cache = CACHE_BY_ROUTE.get(routeId);
        if (cache != null) {
            cache.remove(cacheKey);
        }
    }

    static synchronized void put(int routeId, long cacheKey, long packedPosition, int maxSize) {
        if (maxSize <= 0) {
            return;
        }
        Long2LongOpenHashMap cache = CACHE_BY_ROUTE.get(routeId);
        if (cache == null) {
            cache = new Long2LongOpenHashMap();
            cache.defaultReturnValue(NO_POSITION);
            CACHE_BY_ROUTE.put(routeId, cache);
        } else if (cache.size() >= maxSize && !cache.containsKey(cacheKey)) {
            cache.clear();
        }
        cache.put(cacheKey, packedPosition);
    }
}

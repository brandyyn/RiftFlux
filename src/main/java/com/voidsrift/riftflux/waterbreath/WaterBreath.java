package com.voidsrift.riftflux.waterbreath;

import com.voidsrift.riftflux.util.ConfigResolver;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.entity.Entity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Breath of water mobs out of water, in ticks, from {@link WaterBreathConfig}. Water mobs store it in their air value:
 * refilled to this while in water, counting down on land.
 */
public final class WaterBreath {
    /** Breath of mobs set to 0 seconds: they never suffocate. */
    public static final int INFINITE = -1;
    /** Longest finite breath; the air value is a short. */
    private static final int MAX_TICKS = Short.MAX_VALUE;
    private static final Logger LOG = LogManager.getLogger("RiftFlux/WaterBreath");

    private static final Reference2IntOpenHashMap<Class<?>> BY_CLASS = new Reference2IntOpenHashMap<Class<?>>();
    private static ConfigResolver.CompiledEntityFilter[] filters;
    private static int[] filterTicks;

    private WaterBreath() {
    }

    /** Breath in ticks for {@code entity}, or {@link #INFINITE}; cached per class. Server and client may both ask. */
    public static int getBreathTicks(Entity entity) {
        Class<?> entityClass = entity.getClass();
        synchronized (BY_CLASS) {
            if (BY_CLASS.containsKey(entityClass)) {
                return BY_CLASS.getInt(entityClass);
            }
            int ticks = compute(entity);
            BY_CLASS.put(entityClass, ticks);
            return ticks;
        }
    }

    private static int compute(Entity entity) {
        if (filters == null) {
            compileRules();
        }
        for (int i = 0; i < filters.length; i++) {
            if (filters[i].matches(entity)) {
                return filterTicks[i];
            }
        }
        return toTicks(WaterBreathConfig.breathSeconds);
    }

    public static boolean isInfinite(Entity entity) {
        return getBreathTicks(entity) == INFINITE;
    }

    private static void compileRules() {
        String[] entries = WaterBreathConfig.perMob;
        ConfigResolver.CompiledEntityFilter[] outFilters = new ConfigResolver.CompiledEntityFilter[entries.length];
        int[] outTicks = new int[entries.length];
        int count = 0;
        for (String raw : entries) {
            String text = raw == null ? "" : raw.trim();
            int bar = text.lastIndexOf('|');
            if (text.isEmpty() || bar <= 0) {
                if (!text.isEmpty()) {
                    LOG.warn("water mob breath.PerMob: expected mob|seconds, got \"{}\"", raw);
                }
                continue;
            }
            try {
                int seconds = Integer.parseInt(text.substring(bar + 1).trim());
                if (seconds < 0) {
                    throw new NumberFormatException();
                }
                outFilters[count] = ConfigResolver.compileEntityFilter(new String[]{text.substring(0, bar).trim()});
                outTicks[count] = toTicks(seconds);
                count++;
            } catch (NumberFormatException e) {
                LOG.warn("water mob breath.PerMob: seconds must be a whole number of 0 or more in \"{}\"", raw);
            }
        }
        filterTicks = java.util.Arrays.copyOf(outTicks, count);
        filters = java.util.Arrays.copyOf(outFilters, count);
    }

    private static int toTicks(int seconds) {
        return seconds == 0 ? INFINITE : Math.min(MAX_TICKS, seconds * 20);
    }
}

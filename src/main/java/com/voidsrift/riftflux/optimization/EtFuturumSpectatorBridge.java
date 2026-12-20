package com.voidsrift.riftflux.optimization;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * One-time lookup for Et Futurum Requiem's SpectatorMode.SPECTATING_ENTITIES static final map so
 * MixinSpectatorModeClient_FastEmpty can short-circuit empty map lookups with zero reflection in
 * the per-entity render hot path.
 */
public final class EtFuturumSpectatorBridge {
    private static final Map<?, ?> SPECTATING_ENTITIES = resolveSpectatingMap();

    private EtFuturumSpectatorBridge() {
    }

    public static boolean hasNoSpectatingEntities() {
        return SPECTATING_ENTITIES != null && SPECTATING_ENTITIES.isEmpty();
    }

    private static Map<?, ?> resolveSpectatingMap() {
        try {
            Class<?> cls = Class.forName("ganymedes01.etfuturum.spectator.SpectatorMode");
            Field f = cls.getDeclaredField("SPECTATING_ENTITIES");
            f.setAccessible(true);
            Object value = f.get(null);
            return value instanceof Map ? (Map<?, ?>) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}

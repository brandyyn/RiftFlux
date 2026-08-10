package com.voidsrift.riftflux.spawner;

import com.voidsrift.riftflux.util.CaseInsensitiveString;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MobSpawnerCapConfig {
    private static final Logger LOGGER = LogManager.getLogger("RiftFluxMobSpawners");
    private static volatile Snapshot snapshot = new Snapshot(100, new String[0], new int[0]);

    private MobSpawnerCapConfig() {
    }

    public static void configure(int globalCap, String[] configuredOverrides) {
        int safeGlobalCap = Math.max(0, globalCap);
        List<String> entityIds = new ArrayList<String>();
        IntArrayList caps = new IntArrayList();

        if (configuredOverrides != null) {
            for (String configuredOverride : configuredOverrides) {
                parseOverride(configuredOverride, entityIds, caps);
            }
        }

        String[] parsedIds = entityIds.toArray(new String[entityIds.size()]);
        int[] parsedCaps = new int[caps.size()];
        for (int i = 0; i < parsedCaps.length; i++) {
            parsedCaps[i] = caps.getInt(i);
        }
        snapshot = new Snapshot(safeGlobalCap, parsedIds, parsedCaps);
    }

    public static int getCap(String entityId) {
        Snapshot current = snapshot;
        if (entityId != null) {
            for (int i = 0; i < current.entityIds.length; i++) {
                if (CaseInsensitiveString.equals(entityId, current.entityIds[i])) {
                    return current.caps[i];
                }
            }
        }
        return current.globalCap;
    }

    private static void parseOverride(String entry, List<String> entityIds, IntArrayList caps) {
        if (entry == null) {
            return;
        }
        int separator = entry.lastIndexOf('=');
        if (separator <= 0 || separator >= entry.length() - 1) {
            LOGGER.warn("Ignoring invalid mob spawner cap override '{}'; expected registeredEntityId=cap.", entry);
            return;
        }

        String entityId = entry.substring(0, separator).trim();
        String capText = entry.substring(separator + 1).trim();
        if (entityId.isEmpty()) {
            LOGGER.warn("Ignoring mob spawner cap override with an empty entity id: '{}'.", entry);
            return;
        }

        final int cap;
        try {
            cap = Integer.parseInt(capText);
        } catch (NumberFormatException ignored) {
            LOGGER.warn("Ignoring invalid mob spawner cap override '{}'; cap must be a non-negative integer.", entry);
            return;
        }
        if (cap < 0) {
            LOGGER.warn("Ignoring invalid mob spawner cap override '{}'; cap must be non-negative.", entry);
            return;
        }

        for (int i = 0; i < entityIds.size(); i++) {
            if (CaseInsensitiveString.equals(entityId, entityIds.get(i))) {
                entityIds.set(i, entityId);
                caps.set(i, cap);
                return;
            }
        }
        entityIds.add(entityId);
        caps.add(cap);
    }

    private static final class Snapshot {
        private final int globalCap;
        private final String[] entityIds;
        private final int[] caps;

        private Snapshot(int globalCap, String[] entityIds, int[] caps) {
            this.globalCap = globalCap;
            this.entityIds = entityIds;
            this.caps = caps;
        }
    }
}

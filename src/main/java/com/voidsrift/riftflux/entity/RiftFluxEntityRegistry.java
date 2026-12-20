package com.voidsrift.riftflux.entity;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import cpw.mods.fml.common.registry.EntityRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.entity.Entity;

public final class RiftFluxEntityRegistry {
    private static final Int2ObjectOpenHashMap<String> CLAIMED_IDS = new Int2ObjectOpenHashMap<String>();
    private static final Map<String, String> CLAIMED_NAMES = new Object2ObjectOpenHashMap<String, String>();
    private static final Object2IntOpenHashMap<String> CLAIMED_CLASSES = new Object2IntOpenHashMap<String>();

    private RiftFluxEntityRegistry() {
    }

    public static synchronized int registerModEntity(
            Class<? extends Entity> entityClass,
            String entityName,
            Object owner,
            int trackingRange,
            int updateFrequency,
            boolean sendVelocityUpdates
    ) {
        int id = entityClass.getName().hashCode() & Integer.MAX_VALUE;
        return registerModEntity(entityClass, entityName, owner, trackingRange, updateFrequency, sendVelocityUpdates,
                id == 0 ? 1 : id);
    }

    public static synchronized int registerModEntity(Class<? extends Entity> entityClass, String entityName,
            Object owner, int trackingRange, int updateFrequency, boolean sendVelocityUpdates, int id) {
        claimId(entityClass, entityName, id);
        EntityRegistry.registerModEntity(
                entityClass,
                entityName,
                id,
                owner,
                trackingRange,
                updateFrequency,
                sendVelocityUpdates
        );
        return id;
    }

    private static void claimId(Class<? extends Entity> entityClass, String entityName, int id) {
        String key = entityClass.getName();
        if (CLAIMED_CLASSES.containsKey(key)) {
            throw new IllegalStateException(
                    "RiftFlux entity class '" + key + "' was registered more than once (existing id "
                            + CLAIMED_CLASSES.getInt(key) + ")"
            );
        }

        String normalizedName = entityName == null ? "" : entityName.trim().toLowerCase(Locale.ROOT);
        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException("RiftFlux entity name must not be empty for class '" + key + "'");
        }
        String namedClass = CLAIMED_NAMES.get(normalizedName);
        if (namedClass != null) {
            throw new IllegalStateException(
                    "RiftFlux entity name collision for '" + entityName + "' between '" + namedClass + "' and '" + key + "'"
            );
        }

        if (id <= 0) throw new IllegalArgumentException("RiftFlux entity ID must be positive for " + entityName);
        String existing = CLAIMED_IDS.get(id);
        if (existing != null && !existing.equals(key)) {
            throw new IllegalStateException(
                    "RiftFlux mod entity ID collision between '" + existing + "' and '" + key + "' (" + id + ")"
            );
        }
        CLAIMED_IDS.put(id, key);
        CLAIMED_NAMES.put(normalizedName, key);
        CLAIMED_CLASSES.put(key, id);
    }
}

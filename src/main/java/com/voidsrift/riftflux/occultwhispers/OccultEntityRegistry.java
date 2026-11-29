package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.util.RegistryIdGuard;
import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import java.util.Locale;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

final class OccultEntityRegistry {
    private static final Object2IntLinkedOpenHashMap<String> OVERRIDES = readOverrides();

    private OccultEntityRegistry() {}

    static void registerModEntity(Class<? extends Entity> type, String name, Object owner, int range, int interval,
            boolean velocity) {
        int id = OVERRIDES.removeInt(name);
        if (id == 0) {
            RiftFluxEntityRegistry.registerModEntity(type, name, owner, range, interval, velocity);
        } else {
            RiftFluxEntityRegistry.registerModEntity(type, name, owner, range, interval, velocity, id);
        }
        if (EntityLiving.class.isAssignableFrom(type)) {
            String key = name.substring("occultwhispers.".length());
            GameRegistry.registerItem(new OccultSpawnEgg(name, type), "occultwhispers_" + key + "_spawn_egg");
        }
    }

    static void ensureOverridesUsed() {
        if (!OVERRIDES.isEmpty()) {
            throw RegistryIdGuard.conflict("Unknown entity names in occultwhispers.EntityIdOverrides: " + OVERRIDES.keySet());
        }
    }

    private static Object2IntLinkedOpenHashMap<String> readOverrides() {
        Object2IntLinkedOpenHashMap<String> ids = new Object2IntLinkedOpenHashMap<>();
        for (String raw : OccultWhispersConfig.entityIdOverrides) {
            String row = raw.trim();
            if (row.isEmpty() || row.startsWith("#")) continue;
            int separator = row.indexOf('|');
            if (separator <= 0 || separator != row.lastIndexOf('|')) throw invalid(row);
            String name = row.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            int id;
            try {
                id = Integer.parseInt(row.substring(separator + 1).trim());
            } catch (NumberFormatException error) {
                throw invalid(row);
            }
            if (!name.startsWith("occultwhispers.") || id <= 0 || ids.putIfAbsent(name, id) != 0) throw invalid(row);
        }
        return ids;
    }

    private static IllegalStateException invalid(String row) {
        return RegistryIdGuard.conflict("Invalid occultwhispers.EntityIdOverrides row '" + row
                + "'. Use one registered Occult Whispers name and a positive ID separated by |.");
    }
}

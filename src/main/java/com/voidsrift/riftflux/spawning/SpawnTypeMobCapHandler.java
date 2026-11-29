package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Resolves which mob cap each entity class counts toward during natural spawn passes.
 *
 * <p>Answers exactly what vanilla's {@link Entity#isCreatureType} would, but once per class instead of once per
 * entity and type: classes that override isCreatureType (tamed exclusions, body parts, water mobs that extend
 * EntityCreature) are asked per entity; every other class is resolved once from its base class. A mob that
 * counts toward the wrong cap must be fixed in its own class, by overriding isCreatureType.
 *
 * <p>Lookups run on the server thread during spawn passes; {@link #prewarm()} runs once at load-complete
 * before any world ticks, so the map is never accessed concurrently.
 */
public final class SpawnTypeMobCapHandler {
    /** The class counts toward no mob cap. */
    public static final long NONE = 0L;
    /**
     * The class overrides isCreatureType; ask each entity directly. Bit 63, above every creature-type bit: masks are
     * longs so mod-added types (EnumHelper) up to ordinal 62 keep their own bit instead of wrapping onto vanilla ones.
     */
    public static final long SELF_DECIDES = 1L << 63;

    private static final long UNRESOLVED = -1L;
    private static final Reference2LongOpenHashMap<Class<?>> COUNT_TYPES = new Reference2LongOpenHashMap<Class<?>>();
    /** Creature types each class is registered under in the biome spawn lists, filled by prewarm. */
    private static final Reference2LongOpenHashMap<Class<?>> SPAWN_LIST_TYPES = new Reference2LongOpenHashMap<Class<?>>();

    static {
        COUNT_TYPES.defaultReturnValue(UNRESOLVED);
    }

    private SpawnTypeMobCapHandler() {
    }

    /**
     * @return a bit mask of every {@link EnumCreatureType} ordinal the class counts toward (vanilla counts a class
     *         toward each type whose base class it extends, so a bat that implements IMob counts as both ambient
     *         and monster), {@link #NONE}, or {@link #SELF_DECIDES}
     */
    public static long getCountType(Class<? extends Entity> entityClass) {
        long type = COUNT_TYPES.getLong(entityClass);
        if (type == UNRESOLVED) {
            type = computeCountType(entityClass);
            COUNT_TYPES.put(entityClass, type);
        }
        return type;
    }

    public static void prewarm() {
        COUNT_TYPES.clear();
        SPAWN_LIST_TYPES.clear();
        Set<Class<? extends Entity>> entityClasses = collectEntityClasses();
        for (Class<? extends Entity> entityClass : entityClasses) {
            getCountType(entityClass);
        }
        FMLLog.info("[RiftFlux] Prewarmed mob-cap types for %d entity classes.", entityClasses.size());
    }

    private static long computeCountType(Class<? extends Entity> entityClass) {
        if (overridesIsCreatureType(entityClass)) {
            return SELF_DECIDES;
        }
        long types = computeVanillaCreatureTypes(entityClass);
        // A mob spawned as a type counts toward that type's cap, whatever its base class: vanilla only counts EntityAnimal
        // subclasses as creatures, so creature-type mobs that are not animals were spawned with no cap at all.
        return ModConfig.mobCapCountsSpawnListTypes ? types | SPAWN_LIST_TYPES.getLong(entityClass) : types;
    }

    /**
     * Reflection is used once per class: there is no other way to tell whether a class overrides a method,
     * and calling the override for every entity on every pass would cost far more. isCreatureType is a
     * Forge-added method, so its name is the same in development and obfuscated environments.
     */
    private static boolean overridesIsCreatureType(Class<? extends Entity> entityClass) {
        try {
            return entityClass.getMethod("isCreatureType", EnumCreatureType.class, boolean.class)
                    .getDeclaringClass() != Entity.class;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static long computeVanillaCreatureTypes(Class<? extends Entity> entityClass) {
        long mask = NONE;
        for (EnumCreatureType creatureType : EnumCreatureType.values()) {
            if (creatureType.ordinal() < 63 && creatureType.getCreatureClass().isAssignableFrom(entityClass)) {
                mask |= 1L << creatureType.ordinal();
            }
        }
        return mask;
    }


    @SuppressWarnings("unchecked")
    private static Set<Class<? extends Entity>> collectEntityClasses() {
        Set<Class<? extends Entity>> out = new LinkedHashSet<Class<? extends Entity>>();

        for (Object value : EntityList.stringToClassMapping.values()) {
            if (value instanceof Class && Entity.class.isAssignableFrom((Class<?>) value)) {
                out.add((Class<? extends Entity>) value);
            }
        }

        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) {
            return out;
        }

        for (BiomeGenBase biome : biomes) {
            if (biome == null) {
                continue;
            }
            for (EnumCreatureType creatureType : EnumCreatureType.values()) {
                List spawnList = biome.getSpawnableList(creatureType);
                if (spawnList == null) {
                    continue;
                }
                long typeBit = creatureType.ordinal() < 63 ? 1L << creatureType.ordinal() : 0L;
                for (Object entryObj : spawnList) {
                    if (!(entryObj instanceof BiomeGenBase.SpawnListEntry)) {
                        continue;
                    }
                    Class<?> entityClass = ((BiomeGenBase.SpawnListEntry) entryObj).entityClass;
                    if (entityClass != null && Entity.class.isAssignableFrom(entityClass)) {
                        out.add((Class<? extends Entity>) entityClass);
                        SPAWN_LIST_TYPES.put(entityClass, SPAWN_LIST_TYPES.getLong(entityClass) | typeBit);
                    }
                }
            }
        }

        return out;
    }
}

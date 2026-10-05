package com.voidsrift.riftflux.spawning;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.objects.Reference2ByteOpenHashMap;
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
    public static final byte NONE = 0;
    /** The class overrides isCreatureType; ask each entity directly. */
    public static final byte SELF_DECIDES = 0x40;

    private static final byte UNRESOLVED = -1;
    private static final Reference2ByteOpenHashMap<Class<?>> COUNT_TYPES = new Reference2ByteOpenHashMap<Class<?>>();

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
    public static byte getCountType(Class<? extends Entity> entityClass) {
        byte type = COUNT_TYPES.getByte(entityClass);
        if (type == UNRESOLVED) {
            type = computeCountType(entityClass);
            COUNT_TYPES.put(entityClass, type);
        }
        return type;
    }

    public static void prewarm() {
        COUNT_TYPES.clear();
        Set<Class<? extends Entity>> entityClasses = collectEntityClasses();
        for (Class<? extends Entity> entityClass : entityClasses) {
            getCountType(entityClass);
        }
        FMLLog.info("[RiftFlux] Prewarmed mob-cap types for %d entity classes.", entityClasses.size());
    }

    private static byte computeCountType(Class<? extends Entity> entityClass) {
        if (overridesIsCreatureType(entityClass)) {
            return SELF_DECIDES;
        }
        return computeVanillaCreatureTypes(entityClass);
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

    private static byte computeVanillaCreatureTypes(Class<? extends Entity> entityClass) {
        int mask = NONE;
        for (EnumCreatureType creatureType : EnumCreatureType.values()) {
            if (creatureType.getCreatureClass().isAssignableFrom(entityClass)) {
                mask |= 1 << creatureType.ordinal();
            }
        }
        return (byte) mask;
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
                for (Object entryObj : spawnList) {
                    if (!(entryObj instanceof BiomeGenBase.SpawnListEntry)) {
                        continue;
                    }
                    Class<?> entityClass = ((BiomeGenBase.SpawnListEntry) entryObj).entityClass;
                    if (entityClass != null && Entity.class.isAssignableFrom(entityClass)) {
                        out.add((Class<? extends Entity>) entityClass);
                    }
                }
            }
        }

        return out;
    }
}

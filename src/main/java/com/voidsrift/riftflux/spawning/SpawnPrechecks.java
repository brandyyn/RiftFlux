package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.ModConfig;
import it.unimi.dsi.fastutil.objects.Reference2BooleanOpenHashMap;
import java.lang.reflect.Method;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

/**
 * Position checks the natural spawner runs before constructing a mob, so attempts that are certain to fail never
 * pay for building an entity (its AI, data watcher, and attributes). Each check only rejects a position the mob's
 * own spawn check could never accept.
 *
 * <p>Server thread only; the per-class cache is filled the first time each class is seen.
 */
public final class SpawnPrechecks {
    private static final String[] GET_CAN_SPAWN_HERE = {"getCanSpawnHere", "func_70601_bi"};
    private static final String[] IS_VALID_LIGHT_LEVEL = {"isValidLightLevel", "func_70814_o"};
    /** Whether a class spawns through EntityMob's own unmodified light rule. */
    private static final Reference2BooleanOpenHashMap<Class<?>> VANILLA_LIGHT_RULE = new Reference2BooleanOpenHashMap<Class<?>>();

    private SpawnPrechecks() {
    }

    /**
     * Light checks in cost order, one light read:
     * <ul>
     * <li>StrictMobSpawnsZeroBlockLight: any hostile mob needs block light 0, like modern Minecraft. This is the same
     * rule CheckSpawn enforces, applied before the mob is built.</li>
     * <li>Otherwise, EntityMob only spawns where its light level passes {@code light <= random(8)}, and its light
     * level is at least the block light at its feet, so block light above 7 always fails. Classes that override the
     * spawn or light check keep their own rules and are not prechecked by this part.</li>
     * </ul>
     */
    public static boolean failsMonsterLight(Class<?> entityClass, World world, int x, int y, int z) {
        boolean strict = ModConfig.strictMobSpawnsZeroBlockLight && HostileSpawnRules.isHostileClass(entityClass);
        if (!strict && !usesVanillaLightRule(entityClass)) {
            return false;
        }
        return world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > (strict ? 0 : 7);
    }

    private static boolean usesVanillaLightRule(Class<?> entityClass) {
        if (VANILLA_LIGHT_RULE.containsKey(entityClass)) {
            return VANILLA_LIGHT_RULE.getBoolean(entityClass);
        }
        boolean vanilla = EntityMob.class.isAssignableFrom(entityClass) && !overridesBelowEntityMob(entityClass);
        VANILLA_LIGHT_RULE.put(entityClass, vanilla);
        return vanilla;
    }

    /**
     * Reflection once per class: the only way to tell whether a subclass replaced EntityMob's spawn or light
     * check. Both the development and obfuscated names are checked because these are vanilla methods.
     */
    private static boolean overridesBelowEntityMob(Class<?> entityClass) {
        for (Class<?> current = entityClass; current != null && current != EntityMob.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getParameterTypes().length == 0
                        && (matches(method.getName(), GET_CAN_SPAWN_HERE) || matches(method.getName(), IS_VALID_LIGHT_LEVEL))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matches(String name, String[] names) {
        return name.equals(names[0]) || name.equals(names[1]);
    }
}

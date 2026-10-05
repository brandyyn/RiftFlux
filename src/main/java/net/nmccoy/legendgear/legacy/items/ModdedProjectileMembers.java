package net.nmccoy.legendgear.legacy.items;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.entity.Entity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Arrow-like members of modded projectiles that neither extend EntityArrow nor implement IThrowableEntity, so the
 * Aero Amulet can reflect them. Reflection is the only way to reach an unknown third-party class, so the members are
 * looked up once per class and reused; they used to be searched on every projectile, every tick the amulet worked.
 * Vanilla and typed projectiles never come here.
 */
final class ModdedProjectileMembers {
    private static final Reference2ObjectOpenHashMap<Class<?>, ModdedProjectileMembers> CACHE =
            new Reference2ObjectOpenHashMap<Class<?>, ModdedProjectileMembers>();

    final Field shootingEntity;
    final Field thrower;
    final Field inGround;
    final Field ticksInGround;
    final Field ticksInAir;
    final Field arrowShake;
    final Method setThrowableHeading;
    final Method getDamage;
    final Method setDamage;
    final Method setIsCritical;

    private ModdedProjectileMembers(Class<?> type) {
        this.shootingEntity = findField(type, "shootingEntity");
        this.thrower = findField(type, "thrower");
        this.inGround = findField(type, "inGround");
        this.ticksInGround = findField(type, "ticksInGround");
        this.ticksInAir = findField(type, "ticksInAir");
        this.arrowShake = findField(type, "arrowShake");
        this.setThrowableHeading = findMethod(type, "setThrowableHeading",
                Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE);
        this.getDamage = findMethod(type, "getDamage");
        this.setDamage = findMethod(type, "setDamage", Double.TYPE);
        this.setIsCritical = findMethod(type, "setIsCritical", Boolean.TYPE);
    }

    /** Synchronized: the amulet runs from the player tick on both the client and the integrated server thread. */
    static ModdedProjectileMembers of(Entity projectile) {
        Class<?> type = projectile.getClass();
        synchronized (CACHE) {
            ModdedProjectileMembers members = CACHE.get(type);
            if (members == null) {
                members = new ModdedProjectileMembers(type);
                CACHE.put(type, members);
            }
            return members;
        }
    }

    Entity getEntity(Field field, Entity projectile) {
        if (field == null) {
            return null;
        }
        try {
            Object value = field.get(projectile);
            return value instanceof Entity ? (Entity) value : null;
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    void set(Field field, Entity projectile, Object value) {
        if (field == null) {
            return;
        }
        try {
            field.set(projectile, value);
        } catch (IllegalAccessException | IllegalArgumentException ignored) {
            // A same-named field of another type on this modded class: not an arrow member.
        }
    }

    Object invoke(Method method, Entity projectile, Object... args) {
        if (method == null) {
            return null;
        }
        try {
            return method.invoke(projectile, args);
        } catch (ReflectiveOperationException | IllegalArgumentException e) {
            return null;
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Entity.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Declared further up the hierarchy, or not at all.
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameters) {
        try {
            return type.getMethod(name, parameters);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}

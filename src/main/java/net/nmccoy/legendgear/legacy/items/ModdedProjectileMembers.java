package net.nmccoy.legendgear.legacy.items;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;
import net.minecraft.entity.Entity;

/** Unknown third-party projectile signatures, resolved once per class on either game thread. */
final class ModdedProjectileMembers {
    private static final ClassValue<ModdedProjectileMembers> CACHE = new ClassValue<ModdedProjectileMembers>() {
        @Override protected ModdedProjectileMembers computeValue(Class<?> type) {
            return new ModdedProjectileMembers(type);
        }
    };
    final FieldAccess shootingEntity, thrower, inGround, ticksInGround, ticksInAir, arrowShake;
    final MethodHandle setThrowableHeading, getDamage, setDamage, setIsCritical;
    final boolean arrowLike;

    private ModdedProjectileMembers(Class<?> type) {
        shootingEntity = field(type, "shootingEntity", Entity.class);
        thrower = field(type, "thrower", Entity.class);
        inGround = field(type, "inGround", boolean.class);
        ticksInGround = field(type, "ticksInGround", int.class);
        ticksInAir = field(type, "ticksInAir", int.class);
        arrowShake = field(type, "arrowShake", int.class);
        setThrowableHeading = method(type, "setThrowableHeading", void.class, double.class, double.class, double.class, float.class, float.class);
        getDamage = damageGetter(type);
        setDamage = method(type, "setDamage", void.class, double.class);
        setIsCritical = method(type, "setIsCritical", void.class, boolean.class);
        String name = type.getName().toLowerCase(Locale.ROOT);
        arrowLike = name.contains("arrow") || name.contains("bolt");
    }

    static ModdedProjectileMembers of(Entity projectile) { return CACHE.get(projectile.getClass()); }

    Entity getEntity(FieldAccess field, Entity projectile) {
        if (field == null) return null;
        try {
            Object value = (Object) field.getter.invokeExact(projectile);
            return value instanceof Entity ? (Entity) value : null;
        } catch (Throwable e) { throw failure(e); }
    }

    void set(FieldAccess field, Entity projectile, Entity value) {
        if (field == null || field.setter == null || !field.type.isInstance(value)) return;
        try { field.setter.invokeExact(projectile, value); } catch (Throwable e) { throw failure(e); }
    }

    void set(FieldAccess field, Entity projectile, boolean value) {
        if (field == null || field.setter == null) return;
        try { field.setter.invokeExact(projectile, value); } catch (Throwable e) { throw failure(e); }
    }

    void set(FieldAccess field, Entity projectile, int value) {
        if (field == null || field.setter == null) return;
        try { field.setter.invokeExact(projectile, value); } catch (Throwable e) { throw failure(e); }
    }

    void heading(Entity entity, double x, double y, double z, float speed, float spread) {
        try { setThrowableHeading.invokeExact(entity, x, y, z, speed, spread); } catch (Throwable e) { throw failure(e); }
    }

    double damage(Entity entity) {
        if (getDamage == null) return 1.0D;
        try { return (double) getDamage.invokeExact(entity); } catch (Throwable e) { throw failure(e); }
    }

    void damage(Entity entity, double value) {
        if (setDamage == null) return;
        try { setDamage.invokeExact(entity, value); } catch (Throwable e) { throw failure(e); }
    }

    void critical(Entity entity, boolean value) {
        if (setIsCritical == null) return;
        try { setIsCritical.invokeExact(entity, value); } catch (Throwable e) { throw failure(e); }
    }

    private static FieldAccess field(Class<?> type, String name, Class<?> valueType) {
        for (Class<?> current = type; current != null && current != Entity.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                Class<?> actual = field.getType();
                if (Modifier.isStatic(field.getModifiers())) return null;
                if (valueType == Entity.class && actual.isPrimitive()) return null;
                if (valueType == boolean.class && actual != boolean.class && actual != Boolean.class && actual != Object.class) return null;
                if (valueType == int.class && actual != int.class && actual != long.class && actual != float.class && actual != double.class && !actual.isAssignableFrom(Integer.class)) return null;
                field.setAccessible(true);
                MethodHandle getter = valueType == Entity.class ? MethodHandles.lookup().unreflectGetter(field).asType(MethodType.methodType(Object.class, Entity.class)) : null;
                MethodHandle setter = Modifier.isFinal(field.getModifiers()) ? null : MethodHandles.lookup().unreflectSetter(field).asType(MethodType.methodType(void.class, Entity.class, valueType));
                return new FieldAccess(actual, getter, setter);
            } catch (NoSuchFieldException ignored) {
                // The member may be inherited from another third-party superclass.
            } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        }
        return null;
    }

    private static MethodHandle method(Class<?> type, String name, Class<?> result, Class<?>... parameters) {
        try {
            Method method = type.getMethod(name, parameters);
            if (Modifier.isStatic(method.getModifiers())) return null;
            method.setAccessible(true);
            Class<?>[] signature = new Class<?>[parameters.length + 1];
            signature[0] = Entity.class;
            System.arraycopy(parameters, 0, signature, 1, parameters.length);
            return MethodHandles.lookup().unreflect(method).asType(MethodType.methodType(result, signature));
        } catch (NoSuchMethodException e) { return null; }
        catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }

    private static MethodHandle damageGetter(Class<?> type) {
        try {
            Method method = type.getMethod("getDamage");
            Class<?> result = method.getReturnType();
            if (Modifier.isStatic(method.getModifiers()) || result == void.class || result == boolean.class || result == char.class) return null;
            method.setAccessible(true);
            MethodHandle handle = MethodHandles.lookup().unreflect(method);
            if (!result.isPrimitive()) {
                MethodHandle numeric = MethodHandles.lookup().findStatic(ModdedProjectileMembers.class, "numericDamage", MethodType.methodType(double.class, Object.class));
                handle = MethodHandles.filterReturnValue(handle.asType(MethodType.methodType(Object.class, Entity.class)), numeric);
            }
            return handle.asType(MethodType.methodType(double.class, Entity.class));
        } catch (NoSuchMethodException e) { return null; }
        catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }

    private static double numericDamage(Object value) { return value instanceof Number ? ((Number) value).doubleValue() : 1.0D; }

    private static RuntimeException failure(Throwable e) {
        if (e instanceof Error) throw (Error) e;
        return new IllegalStateException("Modded projectile member failed", e);
    }

    static final class FieldAccess {
        final Class<?> type;
        final MethodHandle getter, setter;
        FieldAccess(Class<?> type, MethodHandle getter, MethodHandle setter) {
            this.type = type; this.getter = getter; this.setter = setter;
        }
    }
}
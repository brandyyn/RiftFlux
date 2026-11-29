package com.voidsrift.riftflux.compat;

import de.sanandrew.mods.claysoldiers.entity.projectile.ISoldierProjectile;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;

/** Projectile extensions choose a class; each constructor signature is resolved once per class. */
public final class ClayProjectileFactories {
    private ClayProjectileFactories() {}
    private static final ClassValue<Factories> TYPES = new ClassValue<Factories>() {
        @Override protected Factories computeValue(Class<?> type) { return new Factories(type); }
    };
    private static final class Factories {
        final MethodHandle soldier, nexus;
        Factories(Class<?> type) {
            soldier = constructor(type, World.class, EntityLivingBase.class);
            nexus = constructor(type, World.class, double.class, double.class, double.class);
        }
    }
    private static MethodHandle constructor(Class<?> type, Class<?>... arguments) {
        try {
            return MethodHandles.publicLookup().unreflectConstructor(type.getConstructor(arguments))
                    .asType(MethodType.methodType(ISoldierProjectile.class, arguments));
        } catch (NoSuchMethodException | IllegalAccessException absent) { return null; }
    }
    public static ISoldierProjectile<? extends EntityThrowable> soldier(Class<?> type, World world, EntityLivingBase owner) throws NoSuchMethodException, java.lang.reflect.InvocationTargetException {
        MethodHandle factory = TYPES.get(type).soldier;
        if (factory == null) throw new NoSuchMethodException(type.getName() + "(World, EntityLivingBase)");
        try { return (ISoldierProjectile) factory.invokeExact(world, owner); }
        catch (Throwable failure) { throw new java.lang.reflect.InvocationTargetException(failure); }
    }
    public static ISoldierProjectile<? extends EntityThrowable> nexus(Class<?> type, World world, double x, double y, double z) throws NoSuchMethodException, java.lang.reflect.InvocationTargetException {
        MethodHandle factory = TYPES.get(type).nexus;
        if (factory == null) throw new NoSuchMethodException(type.getName() + "(World, double, double, double)");
        try { return (ISoldierProjectile) factory.invokeExact(world, x, y, z); }
        catch (Throwable failure) { throw new java.lang.reflect.InvocationTargetException(failure); }
    }
}

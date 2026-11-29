package com.voidsrift.riftflux.util;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.world.World;

/** Constructor metadata for externally supplied classes; no instances or worlds are retained. */
public final class CachedConstructors {
    private static final ClassValue<Factory> EMPTY = cache();
    private static final ClassValue<Factory> WORLD = cache(World.class);

    private CachedConstructors() {}

    private static ClassValue<Factory> cache(final Class<?>... parameters) {
        return new ClassValue<Factory>() {
            @Override protected Factory computeValue(Class<?> type) {
                try {
                    MethodHandle handle = MethodHandles.publicLookup().unreflectConstructor(type.getConstructor(parameters));
                    return new Factory(handle.asType(MethodType.methodType(Object.class, parameters)), null);
                } catch (ReflectiveOperationException e) {
                    return new Factory(null, e);
                }
            }
        };
    }

    public static <T> T create(Class<T> type) throws Exception {
        Factory factory = EMPTY.get(type);
        if (factory.failure != null) throw factory.failure;
        try {
            return type.cast((Object) factory.handle.invokeExact());
        } catch (Throwable failure) {
            throw propagate(failure);
        }
    }

    public static <T> T create(Class<T> type, World world) throws Exception {
        Factory factory = WORLD.get(type);
        if (factory.failure != null) throw factory.failure;
        try {
            return type.cast((Object) factory.handle.invokeExact(world));
        } catch (Throwable failure) {
            throw propagate(failure);
        }
    }

    private static Exception propagate(Throwable failure) {
        if (failure instanceof Error) throw (Error) failure;
        if (failure instanceof Exception) return (Exception) failure;
        return new IllegalStateException(failure);
    }

    private static final class Factory {
        final MethodHandle handle;
        final ReflectiveOperationException failure;
        Factory(MethodHandle handle, ReflectiveOperationException failure) {
            this.handle = handle;
            this.failure = failure;
        }
    }
}

package com.voidsrift.riftflux.compat.chunkloading;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;

/** DimDoors point implementations are optional; discovery, including absent getters, is class-scoped. */
final class PointCoordinateAccess {
    static final ClassValue<PointCoordinateAccess> TYPES = new ClassValue<PointCoordinateAccess>() {
        @Override protected PointCoordinateAccess computeValue(Class<?> type) { return new PointCoordinateAccess(type); }
    };
    final MethodHandle x, y, z;
    final boolean primitive;
    private PointCoordinateAccess(Class<?> type) {
        MethodHandle ax = null, ay = null, az = null;
        boolean ints = false;
        try {
            Method mx = type.getMethod("getX"), my = type.getMethod("getY"), mz = type.getMethod("getZ");
            ints = numeric(mx.getReturnType()) && numeric(my.getReturnType()) && numeric(mz.getReturnType());
            MethodType signature = MethodType.methodType(ints ? int.class : Object.class, Object.class);
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            ax = MethodHandles.explicitCastArguments(lookup.unreflect(mx), signature);
            ay = MethodHandles.explicitCastArguments(lookup.unreflect(my), signature);
            az = MethodHandles.explicitCastArguments(lookup.unreflect(mz), signature);
        } catch (NoSuchMethodException | IllegalAccessException absent) { ax = ay = az = null; }
        x = ax; y = ay; z = az; primitive = ints;
    }
    private static boolean numeric(Class<?> type) {
        return type.isPrimitive() && type != boolean.class && type != char.class && type != void.class;
    }
    void ensure(net.minecraft.world.World world, Object point) {
        if (x == null) return;
        try {
            if (primitive) {
                ChunkloadingCompatHelper.ensureBlockExists(world, (int) x.invokeExact(point),
                        (int) y.invokeExact(point), (int) z.invokeExact(point));
            } else {
                // Unknown external point APIs may expose Number/Object; retain their nullable contract.
                Object a = (Object) x.invokeExact(point), b = (Object) y.invokeExact(point), c = (Object) z.invokeExact(point);
                if (a instanceof Number && b instanceof Number && c instanceof Number) {
                    ChunkloadingCompatHelper.ensureBlockExists(world, ((Number) a).intValue(), ((Number) b).intValue(), ((Number) c).intValue());
                }
            }
        } catch (Throwable failure) { throw new IllegalStateException("DimDoors point coordinate read failed", failure); }
    }
}

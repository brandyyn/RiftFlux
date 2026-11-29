package com.voidsrift.riftflux.client.photomode;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import org.embeddedt.embeddium.impl.render.chunk.RenderSection;
import org.embeddedt.embeddium.impl.render.chunk.RenderSectionManager;

/** Beddium's Java 21-only types cannot enter this Java 8 compile boundary; handles are class-scoped. */
public final class BeddiumPhotoModeAccess {
    private BeddiumPhotoModeAccess() {}
    private static final MethodHandle WORLD, MANAGER;
    static {
        try {
            Class<?> type = Class.forName("com.ventooth.beddium.modules.TerrainRendering.CeleritasWorldRenderer", false, BeddiumPhotoModeAccess.class.getClassLoader());
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            WORLD = lookup.unreflect(type.getMethod("instanceNullable")).asType(MethodType.methodType(Object.class));
            MANAGER = getter(type, "renderSectionManager", RenderSectionManager.class);
        } catch (ReflectiveOperationException failure) { throw new ExceptionInInitializerError(failure); }
    }
    private static MethodHandle getter(Class<?> type, String name, Class<?> result) throws ReflectiveOperationException {
        for (Class<?> owner = type; owner != null; owner = owner.getSuperclass()) {
            try {
                Field field = owner.getDeclaredField(name);
                field.setAccessible(true);
                return MethodHandles.lookup().unreflectGetter(field).asType(MethodType.methodType(result, Object.class));
            } catch (NoSuchFieldException absent) { /* Continue through inherited Beddium task fields. */ }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }
    public static RenderSectionManager manager() {
        try {
            Object renderer = (Object) WORLD.invokeExact();
            return renderer == null ? null : (RenderSectionManager) MANAGER.invokeExact(renderer);
        } catch (Throwable failure) { throw new IllegalStateException("Beddium section-manager access failed", failure); }
    }
    public static RenderSectionManager manager(Object renderer) {
        try { return (RenderSectionManager) MANAGER.invokeExact(renderer); }
        catch (Throwable failure) { throw new IllegalStateException("Beddium section-manager access failed", failure); }
    }
    private static final ClassValue<Task> TASKS = new ClassValue<Task>() {
        @Override protected Task computeValue(Class<?> type) { return new Task(type); }
    };
    private static final class Task {
        final MethodHandle render, region;
        Task(Class<?> type) {
            try { render = getter(type, "render", RenderSection.class); region = getter(type, "region", Object.class); }
            catch (ReflectiveOperationException failure) { throw new IllegalStateException("Unsupported Beddium task", failure); }
        }
    }
    private static final ClassValue<Bounds> REGIONS = new ClassValue<Bounds>() {
        @Override protected Bounds computeValue(Class<?> type) { return new Bounds(type); }
    };
    private static final class Bounds {
        final MethodHandle minX, maxX, minZ, maxZ;
        Bounds(Class<?> type) {
            try { minX = getter(type, "minX", int.class); maxX = getter(type, "maxX", int.class);
                minZ = getter(type, "minZ", int.class); maxZ = getter(type, "maxZ", int.class); }
            catch (ReflectiveOperationException failure) { throw new IllegalStateException("Unsupported Beddium region", failure); }
        }
    }
    public static RenderSection section(Object task) {
        try { return (RenderSection) TASKS.get(task.getClass()).render.invokeExact(task); }
        catch (Throwable failure) { throw new IllegalStateException("Beddium task section access failed", failure); }
    }
    public static Object region(Object task) {
        try { return (Object) TASKS.get(task.getClass()).region.invokeExact(task); }
        catch (Throwable failure) { throw new IllegalStateException("Beddium task region access failed", failure); }
    }
    public static int bound(Object region, int side) {
        Bounds bounds = REGIONS.get(region.getClass());
        MethodHandle handle = side == 4 ? bounds.minX : side == 5 ? bounds.maxX : side == 2 ? bounds.minZ : bounds.maxZ;
        try { return (int) handle.invokeExact(region); }
        catch (Throwable failure) { throw new IllegalStateException("Beddium region bound access failed", failure); }
    }
}

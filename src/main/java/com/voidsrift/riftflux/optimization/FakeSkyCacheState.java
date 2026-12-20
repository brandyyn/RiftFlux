package com.voidsrift.riftflux.optimization;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;

/**
 * Shared O(1) emptiness probe for ChromatiCraft's BlockFakeSky$SkyCache so DragonAPI's
 * CanSeeSkyEvent.fire can bypass event allocation and bus dispatch when no fake-sky blocks exist.
 */
public final class FakeSkyCacheState {
    public static volatile boolean skyCacheMixinInstalled;
    private static volatile Object skyCacheData;
    private static volatile MethodHandle isEmptyHandle;

    private FakeSkyCacheState() {}

    public static void registerSkyCacheData(Object multiMap) {
        if (multiMap == null) {
            return;
        }
        try {
            Method method = multiMap.getClass().getMethod("isEmpty");
            MethodHandle handle = MethodHandles.lookup().unreflect(method)
                    .asType(MethodType.methodType(boolean.class, Object.class));
            isEmptyHandle = handle;
            skyCacheData = multiMap;
        } catch (Throwable ignored) {
            skyCacheData = null;
            isEmptyHandle = null;
            skyCacheMixinInstalled = false;
        }
    }

    /** Returns true only when the ChromatiCraft sky-cache mixin is active and the cache has zero entries. */
    public static boolean isSkyCacheEmpty() {
        if (!skyCacheMixinInstalled) {
            return false;
        }
        Object data = skyCacheData;
        if (data == null) {
            // BlockFakeSky has not initialized yet, so no fake-sky blocks can have been registered.
            return true;
        }
        MethodHandle handle = isEmptyHandle;
        if (handle == null) {
            return false;
        }
        try {
            return (boolean) handle.invokeExact(data);
        } catch (Throwable ignored) {
            return false;
        }
    }
}

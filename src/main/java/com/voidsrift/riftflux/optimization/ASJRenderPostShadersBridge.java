package com.voidsrift.riftflux.optimization;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;

/**
 * One-time MethodHandle bridge for ASJCore's ShadedObject.getTranslations() so
 * MixinASJRenderPostShaders_SkipEmpty can check whether any ShadedObject has queued work without
 * per-frame reflection, sorting, texture binds, or shader releases.
 */
public final class ASJRenderPostShadersBridge {
    private static final MethodHandle GET_TRANSLATIONS = resolveGetTranslations();

    private ASJRenderPostShadersBridge() {
    }

    private static MethodHandle resolveGetTranslations() {
        try {
            Class<?> cls = Class.forName("alexsocol.asjlib.render.ShadedObject");
            return MethodHandles.publicLookup()
                    .findVirtual(cls, "getTranslations", MethodType.methodType(ArrayList.class))
                    .asType(MethodType.methodType(ArrayList.class, Object.class));
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean hasAnyQueuedTranslation(ArrayList<?> shaders) {
        if (shaders == null || shaders.isEmpty()) {
            return false;
        }
        MethodHandle mh = GET_TRANSLATIONS;
        if (mh == null) {
            return true;
        }
        try {
            for (int i = 0, n = shaders.size(); i < n; i++) {
                Object obj = shaders.get(i);
                if (obj == null) {
                    continue;
                }
                ArrayList<?> translations = (ArrayList<?>) mh.invokeExact(obj);
                if (translations != null && !translations.isEmpty()) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }
}

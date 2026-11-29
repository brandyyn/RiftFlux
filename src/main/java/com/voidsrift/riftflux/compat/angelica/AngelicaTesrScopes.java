package com.voidsrift.riftflux.compat.angelica;

import com.gtnewhorizons.angelica.rendering.tesr.TesrBatchRenderer;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Typed scope API bridge for an Angelica API newer than the compile-only dependency. */
public final class AngelicaTesrScopes {
    private static final MethodHandle BEGIN = resolve("beginScope");
    private static final MethodHandle END = resolve("endScope");

    private AngelicaTesrScopes() {}

    private static MethodHandle resolve(String name) {
        try {
            return MethodHandles.publicLookup().findVirtual(TesrBatchRenderer.class, name, MethodType.methodType(void.class));
        } catch (ReflectiveOperationException error) {
            // Both signatures are checked from class resources before registering the mixin.
            throw new ExceptionInInitializerError(error);
        }
    }

    public static void begin(TesrBatchRenderer renderer) {
        try {
            BEGIN.invokeExact(renderer);
        } catch (Throwable error) {
            throw new IllegalStateException("Angelica TESR beginScope failed", error);
        }
    }

    public static void end(TesrBatchRenderer renderer) {
        try {
            END.invokeExact(renderer);
        } catch (Throwable error) {
            throw new IllegalStateException("Angelica TESR endScope failed", error);
        }
    }
}

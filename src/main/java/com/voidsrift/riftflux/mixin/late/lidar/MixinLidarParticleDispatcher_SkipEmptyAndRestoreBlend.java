package com.voidsrift.riftflux.mixin.late.lidar;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Queue;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips LIDAR's ParticleRenderDispatcher.dispatch() GL state churn and texture bind when both
 * particle queues are empty, and restores standard alpha blending (GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)
 * after dispatch() completes so its additive glBlendFunc(GL_SRC_ALPHA, GL_ONE) cannot leak into
 * subsequent blended renderers such as SkinPort's first-person arm.
 */
@Pseudo
@Mixin(targets = "com.KAIIIAK.LIDAR.ParticleRenderDispatcher", remap = false)
public abstract class MixinLidarParticleDispatcher_SkipEmptyAndRestoreBlend {
    @Unique
    private static final MethodHandle RIFTFLUX$QUEUED_RENDERS;
    @Unique
    private static final MethodHandle RIFTFLUX$QUEUED_DEPTH_IGNORING;
    @Unique
    private static final boolean RIFTFLUX$QUEUES_RESOLVED;

    static {
        MethodHandle q1 = null;
        MethodHandle q2 = null;
        boolean ok = false;
        try {
            Class<?> cls = Class.forName(
                    "com.KAIIIAK.LIDAR.ParticleCustom",
                    false,
                    MixinLidarParticleDispatcher_SkipEmptyAndRestoreBlend.class.getClassLoader()
            );
            Field f1 = cls.getField("queuedRenders");
            Field f2 = cls.getField("queuedDepthIgnoringRenders");
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            q1 = lookup.unreflectGetter(f1).asType(MethodType.methodType(Queue.class));
            q2 = lookup.unreflectGetter(f2).asType(MethodType.methodType(Queue.class));
            ok = true;
        } catch (Throwable ignored) {
            // Fall through to original dispatch if LIDAR internals differ.
        }
        RIFTFLUX$QUEUED_RENDERS = q1;
        RIFTFLUX$QUEUED_DEPTH_IGNORING = q2;
        RIFTFLUX$QUEUES_RESOLVED = ok;
    }

    @Shadow
    public static int wispFxCount;

    @Shadow
    public static int depthIgnoringWispFxCount;

    @Inject(method = "dispatch()V", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$skipEmptyLidarParticles(CallbackInfo ci) {
        if (!RIFTFLUX$QUEUES_RESOLVED) {
            return;
        }
        try {
            Queue<?> normal = (Queue<?>) RIFTFLUX$QUEUED_RENDERS.invokeExact();
            if (normal != null && !normal.isEmpty()) {
                return;
            }
            Queue<?> depthIgnoring = (Queue<?>) RIFTFLUX$QUEUED_DEPTH_IGNORING.invokeExact();
            if (depthIgnoring != null && !depthIgnoring.isEmpty()) {
                return;
            }
            wispFxCount = 0;
            depthIgnoringWispFxCount = 0;
            ci.cancel();
        } catch (Throwable ignored) {
            // Fall through to original dispatch
        }
    }

    @Inject(method = "dispatch()V", at = @At("RETURN"), require = 1)
    private static void riftflux$restoreStandardBlendFunc(CallbackInfo ci) {
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }
}

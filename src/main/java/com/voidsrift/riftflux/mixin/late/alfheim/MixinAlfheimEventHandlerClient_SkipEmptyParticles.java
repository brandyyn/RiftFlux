package com.voidsrift.riftflux.mixin.late.alfheim;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Queue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Alfheim's per-frame EventHandlerClient.renderParticles lightmap enable/disable,
 * RenderHelper lighting calls, GL state toggles, and Profiler sections when all three
 * Alfheim particle queues (feather, blood, voxel) are empty.
 */
@Pseudo
@Mixin(targets = "alfheim.client.core.handler.EventHandlerClient", remap = false)
public abstract class MixinAlfheimEventHandlerClient_SkipEmptyParticles {

    @Unique
    private static final MethodHandle RIFTFLUX$FEATHER_QUEUE = riftflux$resolveQueue(
            "alfheim.client.render.particle.EntityFeatherFx");

    @Unique
    private static final MethodHandle RIFTFLUX$BLOOD_QUEUE = riftflux$resolveQueue(
            "alfheim.client.render.particle.EntityBloodFx");

    @Unique
    private static final MethodHandle RIFTFLUX$VOXEL_QUEUE = riftflux$resolveQueue(
            "alfheim.client.render.particle.EntityVoxelFX");

    @Unique
    private static MethodHandle riftflux$resolveQueue(String className) {
        try {
            Class<?> cls = Class.forName(className);
            Field f = cls.getDeclaredField("renderQueue");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f).asType(MethodType.methodType(Queue.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(method = "renderParticles(D)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$skipEmptyAlfheimParticles(double partialTicks, CallbackInfo ci) {
        if (RIFTFLUX$FEATHER_QUEUE == null || RIFTFLUX$BLOOD_QUEUE == null || RIFTFLUX$VOXEL_QUEUE == null) {
            return;
        }
        try {
            Queue<?> q1 = (Queue<?>) RIFTFLUX$FEATHER_QUEUE.invokeExact();
            if (q1 != null && !q1.isEmpty()) {
                return;
            }
            Queue<?> q2 = (Queue<?>) RIFTFLUX$BLOOD_QUEUE.invokeExact();
            if (q2 != null && !q2.isEmpty()) {
                return;
            }
            Queue<?> q3 = (Queue<?>) RIFTFLUX$VOXEL_QUEUE.invokeExact();
            if (q3 != null && !q3.isEmpty()) {
                return;
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}

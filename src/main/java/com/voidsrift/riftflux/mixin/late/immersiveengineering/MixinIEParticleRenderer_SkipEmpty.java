package com.voidsrift.riftflux.mixin.late.immersiveengineering;

import com.google.common.collect.Multimap;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Immersive Engineering's ParticleRenderer.dispatch Profiler sections and GL state
 * toggles when both particle render queues are empty.
 */
@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.client.fx.ParticleRenderer", remap = false)
public abstract class MixinIEParticleRenderer_SkipEmpty {

    @Unique
    private static final MethodHandle RIFTFLUX$QUEUED = riftflux$resolveQueue("queuedRenders");

    @Unique
    private static final MethodHandle RIFTFLUX$DEPTH_IGNORING = riftflux$resolveQueue("queuedDepthIgnoringRenders");

    @Unique
    private static MethodHandle riftflux$resolveQueue(String fieldName) {
        try {
            Class<?> cls = Class.forName("blusunrize.immersiveengineering.client.fx.EntityFXIEBase");
            Field f = cls.getDeclaredField(fieldName);
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f).asType(MethodType.methodType(Multimap.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(method = "dispatch()V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void riftflux$skipEmptyDispatch(CallbackInfo ci) {
        if (RIFTFLUX$QUEUED == null || RIFTFLUX$DEPTH_IGNORING == null) {
            return;
        }
        try {
            Multimap<?, ?> q1 = (Multimap<?, ?>) RIFTFLUX$QUEUED.invokeExact();
            if (q1 != null && !q1.isEmpty()) {
                return;
            }
            Multimap<?, ?> q2 = (Multimap<?, ?>) RIFTFLUX$DEPTH_IGNORING.invokeExact();
            if (q2 != null && !q2.isEmpty()) {
                return;
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}

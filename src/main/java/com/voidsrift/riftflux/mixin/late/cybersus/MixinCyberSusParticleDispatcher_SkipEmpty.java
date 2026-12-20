package com.voidsrift.riftflux.mixin.late.cybersus;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips CyberSus ParticleRenderDispatcher's per-frame GL state toggles and three bindTexture calls
 * when all six static particle queues are empty.
 */
@Pseudo
@Mixin(targets = "com.suslovila.cybersus.client.particles.ParticleRenderDispatcher", remap = false)
public abstract class MixinCyberSusParticleDispatcher_SkipEmpty {
    @Unique
    private static boolean riftflux$queuesResolved;
    @Unique
    private static ArrayDeque<?>[] riftflux$queues;

    @Unique
    private static ArrayDeque<?> riftflux$resolveDeque(String className, String fieldName) {
        try {
            Class<?> cls = Class.forName(className);
            Field field = cls.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object val = field.get(null);
            return val instanceof ArrayDeque ? (ArrayDeque<?>) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(method = "dispatch()V", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$skipEmptyDispatch(CallbackInfo ci) {
        if (!riftflux$queuesResolved) {
            ArrayDeque<?>[] resolved = new ArrayDeque<?>[] {
                    riftflux$resolveDeque("com.suslovila.cybersus.client.particles.FXBrokenSoul", "queuedRenders"),
                    riftflux$resolveDeque("com.suslovila.cybersus.client.particles.FXBrokenSoul", "queuedDepthIgnoringRenders"),
                    riftflux$resolveDeque("com.suslovila.cybersus.client.particles.FXShadowDrop", "queuedRenders"),
                    riftflux$resolveDeque("com.suslovila.cybersus.client.particles.FXShadowDrop", "queuedDepthIgnoringRenders"),
                    riftflux$resolveDeque("com.suslovila.cybersus.client.particles.FXGravity", "queuedRenders"),
                    riftflux$resolveDeque("com.suslovila.cybersus.client.particles.FXGravity", "queuedDepthIgnoringRenders")
            };
            boolean allFound = true;
            for (int i = 0; i < resolved.length; i++) {
                if (resolved[i] == null) {
                    allFound = false;
                    break;
                }
            }
            riftflux$queues = allFound ? resolved : null;
            riftflux$queuesResolved = true;
        }
        ArrayDeque<?>[] queues = riftflux$queues;
        if (queues == null) {
            return;
        }
        for (int i = 0; i < queues.length; i++) {
            if (!queues[i].isEmpty()) {
                return;
            }
        }
        ci.cancel();
    }
}

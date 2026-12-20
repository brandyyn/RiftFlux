package com.voidsrift.riftflux.mixin.late.botania;

import java.lang.reflect.Field;
import java.util.Queue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Botania ParticleRenderDispatcher's per-frame glPushAttrib/glPopAttrib, GL state toggles,
 * and two texture binds (particles.png and wispLarge.png) when all four particle queues are empty.
 */
@Pseudo
@Mixin(targets = "vazkii.botania.client.fx.ParticleRenderDispatcher", remap = false)
public abstract class MixinBotaniaParticleDispatcher_SkipEmpty {
    @Shadow public static int wispFxCount;
    @Shadow public static int depthIgnoringWispFxCount;
    @Shadow public static int sparkleFxCount;
    @Shadow public static int fakeSparkleFxCount;

    @Unique private static boolean riftflux$queuesResolved;
    @Unique private static Queue<?> riftflux$sparkleQueued;
    @Unique private static Queue<?> riftflux$sparkleCorruptQueued;
    @Unique private static Queue<?> riftflux$wispQueued;
    @Unique private static Queue<?> riftflux$wispDepthQueued;

    @Unique
    private static Queue<?> riftflux$resolveQueue(String className, String fieldName) {
        try {
            Class<?> cls = Class.forName(className);
            Field f = cls.getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(null);
            return v instanceof Queue ? (Queue<?>) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(method = "dispatch()V", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$skipEmptyBotaniaParticles(CallbackInfo ci) {
        if (!riftflux$queuesResolved) {
            riftflux$sparkleQueued = riftflux$resolveQueue("vazkii.botania.client.fx.FXSparkle", "queuedRenders");
            riftflux$sparkleCorruptQueued = riftflux$resolveQueue("vazkii.botania.client.fx.FXSparkle", "queuedCorruptRenders");
            riftflux$wispQueued = riftflux$resolveQueue("vazkii.botania.client.fx.FXWisp", "queuedRenders");
            riftflux$wispDepthQueued = riftflux$resolveQueue("vazkii.botania.client.fx.FXWisp", "queuedDepthIgnoringRenders");
            riftflux$queuesResolved = true;
        }
        if (riftflux$sparkleQueued != null
                && riftflux$sparkleCorruptQueued != null
                && riftflux$wispQueued != null
                && riftflux$wispDepthQueued != null
                && riftflux$sparkleQueued.isEmpty()
                && riftflux$sparkleCorruptQueued.isEmpty()
                && riftflux$wispQueued.isEmpty()
                && riftflux$wispDepthQueued.isEmpty()) {
            sparkleFxCount = 0;
            fakeSparkleFxCount = 0;
            wispFxCount = 0;
            depthIgnoringWispFxCount = 0;
            ci.cancel();
        }
    }
}

package com.voidsrift.riftflux.mixin.late.botania;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.profiler.Profiler;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Botania LightningHandler's per-frame glPushMatrix/glTranslated, GL state toggles, two texture binds
 * (outsideResource and insideResource), and two empty Tessellator draws when no lightning bolts are active.
 */
@Pseudo
@Mixin(targets = "vazkii.botania.client.core.handler.LightningHandler", remap = false)
public abstract class MixinBotaniaLightningHandler_SkipEmpty {
    @Unique private static boolean riftflux$resolved;
    @Unique private static Collection<?> riftflux$boltList;
    @Unique private static MethodHandle riftflux$setLightningCount;
    @Unique private static boolean riftflux$lastCountZero;

    @Inject(
            method = "onRenderWorldLast",
            at = @At(
                    value = "INVOKE",
                    target = "Lvazkii/botania/client/core/handler/RedStringRenderer;renderAll()V",
                    shift = At.Shift.AFTER
            ),
            cancellable = true,
            require = 1
    )
    private void riftflux$skipEmptyLightning(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!riftflux$resolved) {
            try {
                Class<?> boltClass = Class.forName("vazkii.botania.client.core.handler.LightningHandler$LightningBolt");
                Field boltField = boltClass.getDeclaredField("boltlist");
                boltField.setAccessible(true);
                Object list = boltField.get(null);
                if (list instanceof Collection) {
                    riftflux$boltList = (Collection<?>) list;
                }
                Class<?> dispClass = Class.forName("vazkii.botania.client.fx.ParticleRenderDispatcher");
                Field countField = dispClass.getDeclaredField("lightningCount");
                countField.setAccessible(true);
                riftflux$setLightningCount = MethodHandles.lookup().unreflectSetter(countField)
                        .asType(MethodType.methodType(void.class, int.class));
            } catch (Throwable ignored) {
                riftflux$boltList = null;
            }
            riftflux$resolved = true;
        }
        if (riftflux$boltList != null && riftflux$boltList.isEmpty()) {
            if (!riftflux$lastCountZero && riftflux$setLightningCount != null) {
                try {
                    riftflux$setLightningCount.invokeExact(0);
                    riftflux$lastCountZero = true;
                } catch (Throwable ignored) {
                }
            }
            Profiler profiler = Minecraft.getMinecraft().mcProfiler;
            profiler.endSection();
            profiler.endSection();
            ci.cancel();
            return;
        }
        riftflux$lastCountZero = false;
    }
}

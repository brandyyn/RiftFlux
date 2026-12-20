package com.voidsrift.riftflux.mixin.late.mrtjp;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips MrTJPCore's FXEngine$.onRenderWorldLast GL push/pop matrix, glAlphaFunc, state toggles,
 * and Scala Range/closure allocations when all four particle layer maps are empty, tracking
 * emptiness with a single boolean fast flag updated on addEffect/onWorldUnload.
 */
@Pseudo
@Mixin(targets = "mrtjp.core.fx.FXEngine$", remap = false)
public abstract class MixinMrTJPFXEngine_SkipEmpty {

    @Unique
    private static final MethodHandle RIFTFLUX$GET_LAYERS = riftflux$resolveLayersGetter();

    @Unique
    private static final MethodHandle RIFTFLUX$MAP_IS_EMPTY = riftflux$resolveMapIsEmpty();

    @Unique
    private boolean riftflux$maybeNonEmpty;

    @Unique
    private static MethodHandle riftflux$resolveLayersGetter() {
        try {
            Class<?> cls = Class.forName("mrtjp.core.fx.FXEngine$");
            Field f = cls.getDeclaredField("layers");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f)
                    .asType(MethodType.methodType(Object[].class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static MethodHandle riftflux$resolveMapIsEmpty() {
        try {
            Class<?> mapCls = Class.forName("scala.collection.TraversableOnce");
            return MethodHandles.publicLookup()
                    .findVirtual(mapCls, "isEmpty", MethodType.methodType(boolean.class))
                    .asType(MethodType.methodType(boolean.class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(
            method = "addEffect(Lmrtjp/core/fx/particles/CoreParticle;)V",
            at = @At("HEAD"),
            remap = false,
            require = 0
    )
    private void riftflux$markNonEmpty(@Coerce Object particle, CallbackInfo ci) {
        this.riftflux$maybeNonEmpty = true;
    }

    @Inject(
            method = "onWorldUnload(Lnet/minecraftforge/event/world/WorldEvent$Unload;)V",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private void riftflux$markEmptyOnUnload(WorldEvent.Unload event, CallbackInfo ci) {
        this.riftflux$maybeNonEmpty = false;
    }

    @Inject(
            method = "onRenderWorldLast(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptyFxEngine(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!this.riftflux$maybeNonEmpty) {
            ci.cancel();
            return;
        }
        if (RIFTFLUX$GET_LAYERS == null || RIFTFLUX$MAP_IS_EMPTY == null) {
            return;
        }
        try {
            Object[] layers = (Object[]) RIFTFLUX$GET_LAYERS.invokeExact((Object) this);
            if (layers == null) {
                return;
            }
            for (int i = 0; i < layers.length; i++) {
                Object map = layers[i];
                if (map != null && !(boolean) RIFTFLUX$MAP_IS_EMPTY.invokeExact(map)) {
                    return;
                }
            }
            this.riftflux$maybeNonEmpty = false;
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}

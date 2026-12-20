package com.voidsrift.riftflux.mixin.late.ae2;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Set;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Eliminates AE2 HighlighterManager.renderHighlightedBlocks's per-frame HashSet.iterator()
 * allocation by iterating a cached array snapshot of registered IHighlighters via typed
 * MethodHandles, rebuilding only when HIGHLIGHTERS changes.
 */
@Pseudo
@Mixin(targets = "appeng.client.render.highlighter.HighlighterManager", remap = false)
public abstract class MixinAE2HighlighterManager_FastEmpty {

    @Shadow(remap = false)
    @Final
    public static Set<?> HIGHLIGHTERS;

    @Shadow(remap = false)
    static long time;

    @Unique
    private static final MethodHandle RIFTFLUX$NO_WORK;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_EXPIRE_TIME;

    @Unique
    private static final MethodHandle RIFTFLUX$CLEAR;

    @Unique
    private static final MethodHandle RIFTFLUX$RENDER;

    @Unique
    private static final boolean RIFTFLUX$HANDLES_READY;

    @Unique
    private static Object[] riftflux$snapshot = new Object[0];

    @Unique
    private static int riftflux$snapshotSize = -1;

    static {
        MethodHandle noWork = null;
        MethodHandle getExpireTime = null;
        MethodHandle clear = null;
        MethodHandle render = null;
        boolean ok = false;
        try {
            Class<?> iface = Class.forName("appeng.client.render.highlighter.IHighlighter");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            noWork = lookup.findVirtual(iface, "noWork", MethodType.methodType(boolean.class))
                    .asType(MethodType.methodType(boolean.class, Object.class));
            getExpireTime = lookup.findVirtual(iface, "getExpireTime", MethodType.methodType(long.class))
                    .asType(MethodType.methodType(long.class, Object.class));
            clear = lookup.findVirtual(iface, "clear", MethodType.methodType(void.class))
                    .asType(MethodType.methodType(void.class, Object.class));
            render = lookup.findVirtual(
                            iface,
                            "renderHighlightedBlocks",
                            MethodType.methodType(void.class, RenderWorldLastEvent.class))
                    .asType(MethodType.methodType(void.class, Object.class, RenderWorldLastEvent.class));
            ok = true;
        } catch (Throwable ignored) {
        }
        RIFTFLUX$NO_WORK = noWork;
        RIFTFLUX$GET_EXPIRE_TIME = getExpireTime;
        RIFTFLUX$CLEAR = clear;
        RIFTFLUX$RENDER = render;
        RIFTFLUX$HANDLES_READY = ok;
    }

    @Inject(
            method = "registerHighlighter(Lappeng/client/render/highlighter/IHighlighter;)V",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private static void riftflux$invalidateSnapshot(@Coerce Object highlighter, CallbackInfo ci) {
        riftflux$snapshotSize = -1;
    }

    @Inject(
            method = "renderHighlightedBlocks(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$fastRenderHighlightedBlocks(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!RIFTFLUX$HANDLES_READY) {
            return;
        }
        long now = System.currentTimeMillis();
        time = now;
        if (((now / 500L) & 1L) == 0L) {
            ci.cancel();
            return;
        }
        Set<?> set = HIGHLIGHTERS;
        if (set == null) {
            ci.cancel();
            return;
        }
        int size = set.size();
        if (size == 0) {
            ci.cancel();
            return;
        }
        Object[] snap = riftflux$snapshot;
        if (size != riftflux$snapshotSize) {
            snap = set.toArray();
            riftflux$snapshot = snap;
            riftflux$snapshotSize = size;
        }
        try {
            for (int i = 0; i < snap.length; i++) {
                Object highlighter = snap[i];
                if (highlighter == null || (boolean) RIFTFLUX$NO_WORK.invokeExact(highlighter)) {
                    continue;
                }
                if (now > (long) RIFTFLUX$GET_EXPIRE_TIME.invokeExact(highlighter)) {
                    RIFTFLUX$CLEAR.invokeExact(highlighter);
                    continue;
                }
                RIFTFLUX$RENDER.invokeExact(highlighter, event);
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}

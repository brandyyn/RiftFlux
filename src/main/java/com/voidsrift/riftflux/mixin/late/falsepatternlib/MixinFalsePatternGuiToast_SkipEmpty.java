package com.voidsrift.riftflux.mixin.late.falsepatternlib;

import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Deque;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips FalsePatternLib's per-frame Profiler section, ScaledResolution allocation, and
 * RenderHelper lighting calls in GuiToastImpl.updateToasts when no toasts are visible or queued.
 */
@Pseudo
@Mixin(targets = "com.falsepattern.lib.internal.impl.toast.GuiToastImpl", remap = false)
public abstract class MixinFalsePatternGuiToast_SkipEmpty {

    @Shadow(remap = false)
    private Deque<?> toastsQueue;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_VISIBLE = riftflux$resolveVisibleGetter();

    @Unique
    private static MethodHandle riftflux$resolveVisibleGetter() {
        try {
            Class<?> cls = Class.forName("com.falsepattern.lib.internal.impl.toast.GuiToastImpl");
            Field f = cls.getDeclaredField("visible");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f).asType(MethodType.methodType(Object[].class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(
            method = "updateToasts(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$skipEmptyToasts(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.END) {
            ci.cancel();
            return;
        }
        if (this.toastsQueue == null || !this.toastsQueue.isEmpty() || RIFTFLUX$GET_VISIBLE == null) {
            return;
        }
        try {
            Object[] slots = (Object[]) RIFTFLUX$GET_VISIBLE.invokeExact((Object) this);
            if (slots != null) {
                for (int i = 0; i < slots.length; i++) {
                    if (slots[i] != null) {
                        return;
                    }
                }
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}

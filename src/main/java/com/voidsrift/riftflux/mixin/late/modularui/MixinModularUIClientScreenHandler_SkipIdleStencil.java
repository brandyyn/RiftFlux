package com.voidsrift.riftflux.mixin.late.modularui;

import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips ModularUI2's per-frame glEnable(GL_STENCIL_TEST) and Stencil.reset() (which issues
 * glClear(GL_STENCIL_BUFFER_BIT) and 4 stencil state mutations twice every frame) when no GUI
 * screen or ModularUI overlay is open.
 */
@Pseudo
@Mixin(targets = "com.cleanroommc.modularui.screen.ClientScreenHandler", remap = false)
public abstract class MixinModularUIClientScreenHandler_SkipIdleStencil {

    @Unique
    private static final MethodHandle RIFTFLUX$GET_CURRENT_SCREEN;

    @Unique
    private static final List<?> RIFTFLUX$OVERLAY_LIST;

    @Unique
    private static final boolean RIFTFLUX$READY;

    @Unique
    private static boolean riftflux$stencilClean = true;

    static {
        MethodHandle getScreen = null;
        List<?> overlays = null;
        boolean ok = false;
        try {
            ClassLoader cl = MixinModularUIClientScreenHandler_SkipIdleStencil.class.getClassLoader();
            Class<?> handlerCls = Class.forName("com.cleanroommc.modularui.screen.ClientScreenHandler", false, cl);
            Field fScreen = handlerCls.getDeclaredField("currentScreen");
            fScreen.setAccessible(true);
            getScreen = MethodHandles.lookup().unreflectGetter(fScreen)
                    .asType(MethodType.methodType(Object.class));

            Class<?> overlayCls = Class.forName("com.cleanroommc.modularui.overlay.OverlayStack", false, cl);
            Field fOverlay = overlayCls.getDeclaredField("overlay");
            fOverlay.setAccessible(true);
            Object listObj = fOverlay.get(null);
            if (listObj instanceof List<?>) {
                overlays = (List<?>) listObj;
                ok = true;
            }
        } catch (Throwable ignored) {
            ok = false;
        }
        RIFTFLUX$GET_CURRENT_SCREEN = getScreen;
        RIFTFLUX$OVERLAY_LIST = overlays;
        RIFTFLUX$READY = ok;
    }

    @Inject(
            method = "preDraw(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipIdleStencilReset(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        if (!RIFTFLUX$READY) {
            return;
        }
        try {
            Minecraft mc = Minecraft.getMinecraft();
            boolean active = (mc != null && mc.currentScreen != null)
                    || RIFTFLUX$GET_CURRENT_SCREEN.invokeExact() != null
                    || !RIFTFLUX$OVERLAY_LIST.isEmpty();
            if (active) {
                riftflux$stencilClean = false;
                return;
            }
            if (riftflux$stencilClean) {
                ci.cancel();
                return;
            }
            if (event.phase == TickEvent.Phase.END) {
                // Allow this final END reset to run, then disable stencil test in RETURN.
                return;
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(
            method = "preDraw(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1
    )
    private void riftflux$markCleanAfterFinalReset(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        if (!RIFTFLUX$READY || riftflux$stencilClean || event.phase != TickEvent.Phase.END) {
            return;
        }
        try {
            Minecraft mc = Minecraft.getMinecraft();
            boolean active = (mc != null && mc.currentScreen != null)
                    || RIFTFLUX$GET_CURRENT_SCREEN.invokeExact() != null
                    || !RIFTFLUX$OVERLAY_LIST.isEmpty();
            if (!active) {
                GL11.glDisable(GL11.GL_STENCIL_TEST);
                riftflux$stencilClean = true;
            }
        } catch (Throwable ignored) {
        }
    }
}

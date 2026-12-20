package com.voidsrift.riftflux.mixin.late.xaero;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Xaero WorldMap's per-frame glGetError / 4x glPixelStorei / glColor4f / Math.random
 * overhead in MapProcessor.onRenderProcess when all region processing queues and texture
 * upload requests are empty.
 */
@Pseudo
@Mixin(targets = "xaero.map.MapProcessor", remap = false)
public abstract class MixinXaeroMapProcessor_SkipIdleGL {

    @Shadow(remap = false)
    private int testingFreeFrame;

    @Shadow(remap = false)
    private int pauseUploading;

    @Shadow(remap = false)
    private boolean mapWorldUsable;

    @Shadow(remap = false)
    private String currentWorldId;

    @Shadow(remap = false)
    private long lastRenderProcessTime;

    @Shadow(remap = false)
    private ArrayList<?>[] toProcessLevels;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_UPLOAD_REQUESTS = riftflux$resolveUploadRequestsGetter();

    @Unique
    private static final MethodHandle RIFTFLUX$GET_TEXTURE_UPLOADER = riftflux$resolveFieldGetter("xaero.map.MapProcessor", "textureUploader");

    @Unique
    private static final MethodHandle RIFTFLUX$GET_MAP_LIMITER = riftflux$resolveFieldGetter("xaero.map.MapProcessor", "mapLimiter");

    @Unique
    private static final MethodHandle RIFTFLUX$UPDATE_VRAM = riftflux$resolveUpdateVram();

    @Unique
    private static MethodHandle riftflux$resolveFieldGetter(String owner, String fieldName) {
        try {
            Class<?> cls = Class.forName(owner);
            Field f = cls.getDeclaredField(fieldName);
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f).asType(
                    java.lang.invoke.MethodType.methodType(Object.class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static MethodHandle riftflux$resolveUploadRequestsGetter() {
        try {
            Class<?> cls = Class.forName("xaero.map.graphics.TextureUploader");
            Field f = cls.getDeclaredField("textureUploadRequests");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f).asType(
                    java.lang.invoke.MethodType.methodType(List.class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static MethodHandle riftflux$resolveUpdateVram() {
        try {
            Class<?> cls = Class.forName("xaero.map.MapLimiter");
            return MethodHandles.publicLookup()
                    .findVirtual(cls, "updateAvailableVRAM", java.lang.invoke.MethodType.methodType(void.class))
                    .asType(java.lang.invoke.MethodType.methodType(void.class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static final long RIFTFLUX$MIN_GAMEPLAY_INTERVAL_NS = 10_000_000L;

    @Unique
    private long riftflux$lastGameplayProcessNs;

    @Inject(
            method = "onRenderProcess(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/ScaledResolution;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$throttleGameplayRenderProcess(Minecraft mc, ScaledResolution sr, CallbackInfo ci) {
        if (mc == null || mc.currentScreen != null || this.testingFreeFrame != 0
                || this.pauseUploading != 0 || !this.mapWorldUsable || this.currentWorldId == null) {
            return;
        }
        long now = System.nanoTime();
        if (now - this.riftflux$lastGameplayProcessNs < RIFTFLUX$MIN_GAMEPLAY_INTERVAL_NS) {
            ci.cancel();
            return;
        }
        this.riftflux$lastGameplayProcessNs = now;
    }

    @Inject(
            method = "onRenderProcess(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/ScaledResolution;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lxaero/map/MapWriter;onRender()V",
                    shift = At.Shift.AFTER,
                    remap = false
            ),
            cancellable = true,
            remap = false
    )
    private void riftflux$skipIdleRenderProcess(Minecraft mc, ScaledResolution sr, CallbackInfo ci) {
        if (this.testingFreeFrame != 0 || this.pauseUploading != 0
                || !this.mapWorldUsable || this.currentWorldId == null) {
            return;
        }
        ArrayList<?>[] levels = this.toProcessLevels;
        if (levels == null || RIFTFLUX$GET_UPLOAD_REQUESTS == null
                || RIFTFLUX$GET_TEXTURE_UPLOADER == null
                || RIFTFLUX$GET_MAP_LIMITER == null
                || RIFTFLUX$UPDATE_VRAM == null) {
            return;
        }
        for (int i = 0; i < levels.length; i++) {
            ArrayList<?> list = levels[i];
            if (list != null && !list.isEmpty()) {
                return;
            }
        }
        try {
            Object uploader = RIFTFLUX$GET_TEXTURE_UPLOADER.invokeExact((Object) this);
            if (uploader != null) {
                List<?> requests = (List<?>) RIFTFLUX$GET_UPLOAD_REQUESTS.invokeExact(uploader);
                if (requests != null && !requests.isEmpty()) {
                    return;
                }
            }
            Object limiter = RIFTFLUX$GET_MAP_LIMITER.invokeExact((Object) this);
            if (limiter != null) {
                RIFTFLUX$UPDATE_VRAM.invokeExact(limiter);
            }
            this.lastRenderProcessTime = System.nanoTime();
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}

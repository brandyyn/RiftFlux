package com.voidsrift.riftflux.mixin.late.xaero.worldmap;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import xaero.map.MapLimiter;
import xaero.map.gui.GuiMap;

/**
 * Xaero's World Map reads the driver's free-VRAM counter (NVX/ATI memory info) through glGetInteger on every render
 * tick, even while the map screen is closed. Profiling showed that synchronous driver round-trip as one of the largest
 * native costs on the client thread. The value is only consumed by {@code applyLimit} on Xaero's background processor
 * thread, where it caps how many region textures stay loaded; that processor keeps running while the map is closed
 * because it builds regions as the player explores, so the value cannot be dropped entirely. No event reports VRAM
 * changes, so a deadline refresh is used: once per second while the map is open (regions are loaded rapidly while
 * panning), every ten seconds otherwise. Must stay on the render thread because the query is a GL call.
 */
@Mixin(value = MapLimiter.class, remap = false)
public abstract class MixinMapLimiter_ThrottleVramQuery {
    @Unique
    private static final long riftflux$OPEN_INTERVAL_NANOS = 1_000_000_000L;

    @Unique
    private static final long riftflux$CLOSED_INTERVAL_NANOS = 10_000_000_000L;

    @Unique
    private long riftflux$nextVramQueryNanos;

    @Unique
    private boolean riftflux$vramQueried;

    @Inject(method = "updateAvailableVRAM", at = @At("HEAD"), cancellable = true)
    private void riftflux$throttleVramQuery(CallbackInfo ci) {
        long now = System.nanoTime();
        boolean mapOpen = Minecraft.getMinecraft().currentScreen instanceof GuiMap;
        if (this.riftflux$vramQueried && now - this.riftflux$nextVramQueryNanos < 0L) {
            // Opening the map shortens a pending ten-second deadline to the open-map interval.
            if (!mapOpen || this.riftflux$nextVramQueryNanos - now <= riftflux$OPEN_INTERVAL_NANOS) {
                ci.cancel();
                return;
            }
        }
        this.riftflux$vramQueried = true;
        this.riftflux$nextVramQueryNanos = now + (mapOpen ? riftflux$OPEN_INTERVAL_NANOS : riftflux$CLOSED_INTERVAL_NANOS);
    }
}

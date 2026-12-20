package com.voidsrift.riftflux.mixin.late.xaero;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Throttles Xaero WorldMap's MapWriter.onRender() monitor locks and Hashtable dimension lookups
 * to at most once every 10 ms (~100 Hz, 5x Minecraft's 20 Hz tick rate) at high framerates,
 * eliminating redundant double-synchronized no-op passes when tilesToWrite would evaluate to 0.
 */
@Pseudo
@Mixin(targets = "xaero.map.MapWriter", remap = false)
public abstract class MixinXaeroMapWriter_ThrottleIdleRender {

    @Shadow(remap = false)
    private long lastWrite;

    @Shadow(remap = false)
    private long lastWriteTry;

    @Unique
    private long riftflux$lastCheckMs;

    @Inject(method = "onRender()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$throttleHighFpsOnRender(CallbackInfo ci) {
        if (this.lastWrite != -1L && this.lastWriteTry != -1L) {
            long now = System.currentTimeMillis();
            if (now - this.riftflux$lastCheckMs < 10L) {
                ci.cancel();
                return;
            }
            this.riftflux$lastCheckMs = now;
        }
    }
}

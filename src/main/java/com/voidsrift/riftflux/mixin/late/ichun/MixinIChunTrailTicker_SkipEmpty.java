package com.voidsrift.riftflux.mixin.late.ichun;

import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.HashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips iChunUtil TrailTicker's per-frame HashMap EntrySet iterator allocation when no trails exist.
 */
@Pseudo
@Mixin(targets = "ichun.client.voxel.TrailTicker", remap = false)
public abstract class MixinIChunTrailTicker_SkipEmpty {

    @Shadow(remap = false)
    public float renderTick;

    @Shadow(remap = false)
    public HashMap<?, ?> streaks;

    @Inject(
            method = "renderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptyTrails(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.START) {
            ci.cancel();
            return;
        }
        if (this.streaks == null || this.streaks.isEmpty()) {
            this.renderTick = event.renderTickTime;
            ci.cancel();
        }
    }
}

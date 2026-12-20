package com.voidsrift.riftflux.mixin.late.ping;

import java.util.List;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips MegaPing's per-frame Frustrum + ClippingHelperImpl allocation when there are no active pings.
 */
@Pseudo
@Mixin(targets = "mega.ping.client.PingHandler", remap = false)
public abstract class MixinPingHandler_SkipEmpty {

    @Shadow(remap = false)
    private List<?> activePings;

    @Inject(
            method = "onRenderWorld(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptyPings(RenderWorldLastEvent event, CallbackInfo ci) {
        if (this.activePings == null || this.activePings.isEmpty()) {
            ci.cancel();
        }
    }
}

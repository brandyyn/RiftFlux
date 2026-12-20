package com.voidsrift.riftflux.mixin.late.nei;

import codechicken.nei.ClientHandler;
import codechicken.nei.WorldOverlayRenderer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips NEI's per-frame config lookup and WorldOverlayRenderer glPushAttrib/glPushMatrix
 * work when neither chunk boundaries nor mob spawn overlays are enabled.
 */
@Mixin(value = ClientHandler.class, remap = false)
public abstract class MixinNEIClientHandler_SkipInactiveOverlay {
    @Inject(method = "renderLastEvent", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipInactiveWorldOverlay(RenderWorldLastEvent event, CallbackInfo ci) {
        if (WorldOverlayRenderer.chunkOverlay == 0 && WorldOverlayRenderer.mobOverlay == 0) {
            ci.cancel();
        }
    }
}

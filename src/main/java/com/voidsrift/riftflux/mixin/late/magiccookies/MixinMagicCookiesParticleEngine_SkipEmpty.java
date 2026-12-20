package com.voidsrift.riftflux.mixin.late.magiccookies;

import java.util.HashMap;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips MagicCookie's ParticleEngine.onRenderWorldLast texture bind, glPushMatrix, GL state
 * toggles, and Integer boxing when both particle layer maps are empty.
 */
@Pseudo
@Mixin(targets = "tschallacka.magiccookies.client.graphics.ParticleEngine", remap = false)
public abstract class MixinMagicCookiesParticleEngine_SkipEmpty {

    @Shadow(remap = false)
    private HashMap<?, ?>[] particles;

    @Inject(
            method = "onRenderWorldLast(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$skipEmptyMagicCookieParticles(RenderWorldLastEvent event, CallbackInfo ci) {
        HashMap<?, ?>[] layers = this.particles;
        if (layers == null) {
            return;
        }
        for (int i = 0; i < layers.length; i++) {
            HashMap<?, ?> map = layers[i];
            if (map != null && !map.isEmpty()) {
                return;
            }
        }
        ci.cancel();
    }
}

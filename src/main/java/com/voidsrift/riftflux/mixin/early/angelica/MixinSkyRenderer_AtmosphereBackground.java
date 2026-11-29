package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Own the diffuse texture at its draw, before celestial points can contaminate fog. */
@Pseudo
@Mixin(targets = "com.prupe.mcpatcher.sky.SkyRenderer", remap = false)
public abstract class MixinSkyRenderer_AtmosphereBackground {
    @Shadow private static double worldTime;
    @Shadow private static float rainStrength;
    @Inject(method = "renderAll", at = @At("RETURN"), require = 1)
    private static void riftflux$captureDiffuseBackground(CallbackInfo ci) {
        // Every layer's prepare() multiplies brightness by this fade. At exact zero,
        // renderAll submitted no diffuse sky, so there is nothing to capture or repair.
        if (rainStrength > 0.0F) PostProcessRenderer.captureCustomSkyFogBackground((float) (worldTime - Math.floor(worldTime)));
    }
}

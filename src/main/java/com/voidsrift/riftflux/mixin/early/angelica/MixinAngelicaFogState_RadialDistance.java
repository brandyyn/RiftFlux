package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mist.MistRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes Angelica's generated FFP fog use Mist's radial or per-object distance mode. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.states.FogState", remap = false)
public abstract class MixinAngelicaFogState_RadialDistance {
    @Inject(method = "getFogDistanceMode()I", at = @At("HEAD"), cancellable = true)
    private void riftflux$useRadialMistDistance(CallbackInfoReturnable<Integer> cir) {
        int mode = MistRenderer.fogDistanceMode();
        if (mode >= 0) {
            cir.setReturnValue(Integer.valueOf(mode));
        }
    }
}

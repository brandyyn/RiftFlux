package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.AngelicaSkyMrt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.FragmentShaderGenerator", remap = false)
public abstract class MixinFragmentShaderGenerator_SkyMrt {
    @Inject(method = "generate", at = @At("RETURN"), cancellable = true, require = 1)
    private static void riftflux$skyOutput(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(AngelicaSkyMrt.fragment(cir.getReturnValue()));
    }
}

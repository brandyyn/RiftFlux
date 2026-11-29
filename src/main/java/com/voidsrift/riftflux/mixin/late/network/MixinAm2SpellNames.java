package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Installed only when the corresponding optional online feature is disabled. */
@Pseudo
@Mixin(targets = "am2.configuration.AMConfig", remap = false)
public abstract class MixinAm2SpellNames {
    @Inject(method = {"suggestSpellNames"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$offline(CallbackInfoReturnable<Boolean> ci) {
        ci.setReturnValue(false);
    }
}

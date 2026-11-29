package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Installed only when the corresponding optional online feature is disabled. */
@Pseudo
@Mixin(targets = "net.ilexiconn.llibrary.server.config.LLibraryConfig", remap = false)
public abstract class MixinLLibraryPatreonOption {
    @Inject(method = {"hasPatreonEffects"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$offline(CallbackInfoReturnable<Boolean> ci) {
        ci.setReturnValue(false);
    }
}

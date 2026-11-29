package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Installed only when the corresponding optional online feature is disabled. */
@Pseudo
@Mixin(targets = "net.nevermine.assist.WebRequest", remap = false)
public abstract class MixinAoaDonors {
    @Inject(method = {"getRandomDonator"}, at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$offline(CallbackInfoReturnable<String> ci) {
        ci.setReturnValue(null);
    }
}

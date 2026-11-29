package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Installed only when the corresponding optional online feature is disabled. */
@Pseudo
@Mixin(targets = "de.ellpeck.actuallyadditions.mod.misc.special.ThreadSpecialFetcher", remap = false)
public abstract class MixinActuallyAdditionsSpecial {
    @Inject(method = {"run"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$offline(CallbackInfo ci) {
        ci.cancel();
    }
}

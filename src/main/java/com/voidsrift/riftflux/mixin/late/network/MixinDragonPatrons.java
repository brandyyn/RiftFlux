package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Installed only when the corresponding optional online feature is disabled. */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Auxiliary.Trackers.PatreonController", remap = false)
public abstract class MixinDragonPatrons {
    @Inject(method = {"registerMod"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$offline(CallbackInfo ci) {
        ci.cancel();
    }
}

package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Installed only when the corresponding optional online feature is disabled. */
@Pseudo
@Mixin(targets = "evilcraft.VersionStats", remap = false)
public abstract class MixinEvilCraftVersions {
    @Inject(method = {"load", "check"}, at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$offline(CallbackInfo ci) {
        ci.cancel();
    }
}

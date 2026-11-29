package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Installed only when the corresponding optional online feature is disabled. */
@Pseudo
@Mixin(targets = "com.jadarstudios.developercapes.DevCapes", remap = false)
public abstract class MixinDeveloperCapes {
    @Inject(method = {
            "registerConfig(Ljava/lang/String;)I",
            "registerConfig(Ljava/lang/String;Ljava/lang/String;)I",
            "registerConfig(Ljava/net/URL;)I",
            "registerConfig(Ljava/net/URL;Ljava/lang/String;)I"
    }, at = @At("HEAD"), cancellable = true, require = 4)
    private void riftflux$offline(CallbackInfoReturnable<Integer> ci) {
        ci.setReturnValue(-1);
    }
}

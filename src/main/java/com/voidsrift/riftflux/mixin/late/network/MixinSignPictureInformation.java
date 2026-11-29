package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.kamesuta.mc.signpic.information.Informations", remap = false)
public abstract class MixinSignPictureInformation {
    @Shadow private long lastCheck;

    @Inject(method = "onlineCheck", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$completeOfflineCheck(Runnable callback, CallbackInfo ci) {
        lastCheck = System.currentTimeMillis();
        // Explicit/manual callers still receive completion without scheduling an HTTP task.
        if (callback != null) callback.run();
        ci.cancel();
    }

    @Inject(method = "shouldCheck", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$noScheduledChecks(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}

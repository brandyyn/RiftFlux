package com.voidsrift.riftflux.mixin.late.dragonapi;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "Reika.DragonAPI.Auxiliary.Trackers.CommandableUpdateChecker", remap = false)
public abstract class MixinCommandableUpdateChecker_DisableOnlineChecks {

    @Inject(method = "checkAll", at = @At("HEAD"), cancellable = true)
    private void riftflux$disableOnlineVersionChecks(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "notifyPlayer", at = @At("HEAD"), cancellable = true)
    private void riftflux$disableVersionNotifications(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "onClientReceiveOldModsNote", at = @At("HEAD"), cancellable = true)
    private void riftflux$disableClientVersionPopup(CallbackInfo ci) {
        ci.cancel();
    }
}

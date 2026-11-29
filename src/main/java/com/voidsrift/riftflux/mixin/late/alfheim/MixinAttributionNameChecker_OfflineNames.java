package com.voidsrift.riftflux.mixin.late.alfheim;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Uses Alfheim's existing network-failure result without opening a profile-service connection. */
@Mixin(targets = "alfheim.common.core.handler.HilarityHandler$AttributionNameChecker", remap = false)
@Pseudo
public abstract class MixinAttributionNameChecker_OfflineNames {

    @Inject(method = "getCurrentNickname(Ljava/lang/String;)Ljava/lang/String;",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$useOriginalAttributionName(String oldName, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(oldName);
    }
}

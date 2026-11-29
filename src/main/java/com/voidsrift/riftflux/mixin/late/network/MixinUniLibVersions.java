package com.voidsrift.riftflux.mixin.late.network;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.gitlab.cdagaming.unilib.core.utils.ModUpdaterUtils", remap = false)
public abstract class MixinUniLibVersions {
    @Shadow public abstract void flushData();

    @Inject(method = "checkForUpdates(Ljava/lang/Runnable;)V", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$completeWithoutRequest(Runnable callback, CallbackInfo ci) {
        if (callback == null) {
            // No callback needs its worker context, so omit scheduling altogether.
            flushData();
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "process", at = @At(value = "FIELD",
            target = "Lcom/gitlab/cdagaming/unilib/core/utils/ModUpdaterUtils;updateUrl:Ljava/lang/String;"),
            require = 1)
    private String riftflux$offlineUpdateUrl(String original) {
        // Use process()'s native empty-URL branch, preserving its worker/callback lifecycle.
        return "";
    }
}

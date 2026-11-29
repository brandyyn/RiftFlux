package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.util.RegistryIdGuard;
import net.minecraft.crash.CrashReport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrashReport.class)
public abstract class MixinCrashReport_RegistryIdFailure {
    @Inject(method = "getCauseStackTraceOrString()Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
    private void riftflux$leadWithRegistryFailure(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(RegistryIdGuard.prependConflict(cir.getReturnValue()));
    }
}

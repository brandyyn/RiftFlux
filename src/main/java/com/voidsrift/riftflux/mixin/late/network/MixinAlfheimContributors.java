package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "alfheim.common.core.helper.ContributorsPrivacyHelper", remap = false)
public abstract class MixinAlfheimContributors {
    @Shadow private void register(String name, String hash) { throw new AssertionError(); }

    @Inject(method = "download", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$offlineContributors(CallbackInfo ci) {
        // Exact built-in registrations from Alfheim's failed-download branch. Authentication stays intact.
        register("AlexSocol", "3A2DC92A7ACA6F8E94B834F6B0CF85AA0E73A01B3061EADEF061810BB1A96BD2");
        register("GedeonGrays", "B2612EA4C009B2C3FDDCAA7D6C1FFB8DD6C9C7ECFFD785DCD1A08BB41CAD47C0");
        register("KAIIIAK", "D761FAABD0C7F4042189C0CE308FDAD79566B198416BFDE23361EBA8DCB0BB96");
        ci.cancel();
    }
}

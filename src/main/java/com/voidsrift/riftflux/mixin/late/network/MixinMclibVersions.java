package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Each bundled updater copy checks this gate before submitting its version tasks. */
@Pseudo
@Mixin(targets = {
        "makamys.coretweaks.repackage.makamys.mclib.updatecheck.UpdateCheckLib",
        "makamys.dmod.lib.makamys.mclib.updatecheck.UpdateCheckLib",
        "makamys.mclib.updatecheck.UpdateCheckLib",
        "com.mr208.ExpandedArmory.repackage.makamys.mclib.updatecheck.UpdateCheckLib",
        "roadhog360.hogutils.repackaged.makamys.mclib.updatecheck.UpdateCheckLib",
        "DelirusCrux.Netherlicious.repackage.makamys.mclib.updatecheck.UpdateCheckLib",
        "ckathode.weaponmod.repackage.makamys.mclib.updatecheck.UpdateCheckLib"}, remap = false)
public abstract class MixinMclibVersions {
    @Inject(method = "isEnabled", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$offline(CallbackInfoReturnable<Boolean> ci) {
        ci.setReturnValue(false);
    }
}

package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Opt-out of this mod's dedicated online updater, leaving its gameplay registration intact. */
@Pseudo
@Mixin(targets = "jds.bibliocraft.VersionCheck", remap = false)
public abstract class MixinBiblioVersions {
    @Inject(method = {"getNetVersion", "setUpdateMessage"}, at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$offline(CallbackInfo ci) {
        ci.cancel();
    }
}

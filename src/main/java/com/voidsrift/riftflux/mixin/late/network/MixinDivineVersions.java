package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Opt-out of this mod's dedicated online updater, leaving its gameplay registration intact. */
@Pseudo
@Mixin(targets = "net.divinerpg.utils.events.UpdateChecker", remap = false)
public abstract class MixinDivineVersions {
    @Inject(method = {"isUpdateAvailable"}, at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$offline(CallbackInfoReturnable<Boolean> ci) {
        ci.setReturnValue(false);
    }
}

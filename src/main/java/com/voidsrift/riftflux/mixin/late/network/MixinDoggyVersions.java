package com.voidsrift.riftflux.mixin.late.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Opt-out of this mod's dedicated online updater, leaving its gameplay registration intact. */
@Pseudo
@Mixin(targets = "com.seiferware.minecraft.doggystyle.utils.UpdateManager$1", remap = false)
public abstract class MixinDoggyVersions {
    @Inject(method = {"run"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$offline(CallbackInfo ci) {
        ci.cancel();
    }
}

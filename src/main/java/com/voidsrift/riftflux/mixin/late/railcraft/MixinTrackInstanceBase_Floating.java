package com.voidsrift.riftflux.mixin.late.railcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * FloatingRails for Railcraft tracks: an unsupported track is no longer dropped. Tracks with their own placement
 * rules (suspended track and similar) keep them. Loaded only when the option is on.
 */
@Pseudo
@Mixin(targets = "mods.railcraft.api.tracks.TrackInstanceBase", remap = false)
public abstract class MixinTrackInstanceBase_Floating {
    @Inject(method = "isRailValid", at = @At("HEAD"), cancellable = true)
    private void riftflux$alwaysValid(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}

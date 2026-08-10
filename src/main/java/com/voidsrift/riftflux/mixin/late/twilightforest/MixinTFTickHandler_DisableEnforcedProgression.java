package com.voidsrift.riftflux.mixin.late.twilightforest;

import cpw.mods.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "twilightforest.TFTickHandler", remap = false)
public abstract class MixinTFTickHandler_DisableEnforcedProgression {
    @Inject(method = "playerTick", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipProgressionPlayerTick(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        ci.cancel();
    }
}

package com.voidsrift.riftflux.mixin.late.etfuturum;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * DisableEtFuturumElytraFireworkBoost: Et Futurum spawns its boosting rocket from a right-click-air handler only when the
 * player is elytra flying. Reporting "not flying" to that one check removes the boost and leaves fireworks otherwise
 * vanilla. Registered only when the option is on.
 */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.core.handlers.ServerEventHandler", remap = false)
public abstract class MixinServerEventHandler_NoElytraFireworkBoost {
    @ModifyExpressionValue(
            method = "onPlayerInteractNonVanilla",
            at = @At(value = "INVOKE", target = "Lganymedes01/etfuturum/elytra/IElytraPlayer;etfu$isElytraFlying()Z"),
            remap = false
    )
    private boolean riftflux$noFireworkBoost(boolean flying) {
        return false;
    }
}

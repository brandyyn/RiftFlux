package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies RiftFlux's configurable TNT-strength blast to Battlegear's explosive arrow. */
@Pseudo
@Mixin(targets = "mods.battlegear2.items.arrows.EntityExplossiveArrow", remap = false)
public abstract class MixinEntityExplossiveArrow_TntPower {
    @Inject(method = "getExplosionStrength()F", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$useTntExplosionStrength(CallbackInfoReturnable<Float> cir) {
        if (ModConfig.battlegearExplosiveArrowUsesTnt) {
            cir.setReturnValue(ModConfig.battlegearExplosiveArrowTntStrength);
        }
    }
}

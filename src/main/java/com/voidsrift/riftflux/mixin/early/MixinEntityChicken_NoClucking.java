package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.passive.EntityChicken;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityChicken.class)
public abstract class MixinEntityChicken_NoClucking {
    @Inject(method = "getLivingSound", at = @At("HEAD"), cancellable = true)
    private void riftflux$disableClucking(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(null);
    }
}

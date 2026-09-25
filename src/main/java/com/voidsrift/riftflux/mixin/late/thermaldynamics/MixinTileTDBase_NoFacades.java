package com.voidsrift.riftflux.mixin.late.thermaldynamics;

import cofh.thermaldynamics.block.TileTDBase;
import cofh.thermaldynamics.duct.attachments.cover.Cover;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileTDBase.class, remap = false)
public abstract class MixinTileTDBase_NoFacades {

    @Inject(method = "addFacade(Lcofh/thermaldynamics/duct/attachments/cover/Cover;)Z", at = @At("HEAD"), cancellable = true)
    private void riftflux$preventFacadeAttach(Cover cover, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}

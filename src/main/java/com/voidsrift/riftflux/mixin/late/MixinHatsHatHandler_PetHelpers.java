package com.voidsrift.riftflux.mixin.late;

import com.voidsrift.riftflux.compat.hats.HatsPetRenderCompat;
import hats.api.RenderOnEntityHelper;
import hats.common.core.HatHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Supplies Hats render helpers for custom RiftFlux pet models on the client. */
@Mixin(value = HatHandler.class, remap = false)
public abstract class MixinHatsHatHandler_PetHelpers {
    @Inject(method = "getRenderHelper", at = @At("HEAD"), cancellable = true)
    private static void riftflux$providePetHelper(
            Class<?> entityClass,
            CallbackInfoReturnable<RenderOnEntityHelper> cir
    ) {
        RenderOnEntityHelper helper = HatsPetRenderCompat.getHelper(entityClass);
        if (helper != null) {
            cir.setReturnValue(helper);
        }
    }
}

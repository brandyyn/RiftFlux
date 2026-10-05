package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.passive.EntityTameable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Taming and owner changes update the roster at once, instead of a periodic re-check of every pet. */
@Mixin(EntityTameable.class)
public abstract class MixinEntityTameable_PetRosterIdentity {
    @Inject(method = "setTamed(Z)V", at = @At("TAIL"))
    private void riftflux$updateRosterOnTamed(boolean tamed, CallbackInfo ci) {
        PetRosterService.onPetIdentityChanged((EntityTameable) (Object) this);
    }

    @Inject(method = "func_152115_b(Ljava/lang/String;)V", at = @At("TAIL"))
    private void riftflux$updateRosterOnOwner(String owner, CallbackInfo ci) {
        PetRosterService.onPetIdentityChanged((EntityTameable) (Object) this);
    }
}

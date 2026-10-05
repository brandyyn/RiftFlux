package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.passive.EntityHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Taming and owner changes update the roster at once, instead of a periodic re-check of every pet. */
@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse_PetRosterIdentity {
    @Inject(method = "setHorseTamed(Z)V", at = @At("TAIL"))
    private void riftflux$updateRosterOnTamed(boolean tamed, CallbackInfo ci) {
        PetRosterService.onPetIdentityChanged((EntityHorse) (Object) this);
    }

    @Inject(method = "func_152120_b(Ljava/lang/String;)V", at = @At("TAIL"))
    private void riftflux$updateRosterOnOwner(String owner, CallbackInfo ci) {
        PetRosterService.onPetIdentityChanged((EntityHorse) (Object) this);
    }
}

package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A name tag or rename updates the pet's roster entry at once, instead of a periodic re-check of every pet. */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving_PetRosterIdentity {
    @Inject(method = "setCustomNameTag(Ljava/lang/String;)V", at = @At("TAIL"))
    private void riftflux$updateRosterName(String name, CallbackInfo ci) {
        PetRosterService.onPetIdentityChanged((EntityLiving) (Object) this);
    }
}

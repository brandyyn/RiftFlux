package com.voidsrift.riftflux.mixin.late.thaumichorizons;

import com.voidsrift.riftflux.pets.EntityAIRosterSit;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.kentington.thaumichorizons.common.lib.EventHandlerEntity", remap = false)
public abstract class MixinInfusionAI_PetRoster {
    @Inject(method = "applyInfusions", at = @At("TAIL"))
    private void riftflux$restoreRosterAI(EntityLivingBase pet, CallbackInfo ci) {
        if (pet.worldObj == null || pet.worldObj.isRemote || !(pet instanceof EntityLiving)
                || !PetRosterService.isOwnedPet(pet)) return;
        PetRosterEntry entry = PetRosterService.track(pet);
        if (entry != null) {
            // Loyalty replaces the native task list. Reinstall only at that transition, never by polling.
            EntityAIRosterSit.install((EntityLiving) pet);
            PetRosterService.applyMode(pet, entry.mode);
        }
    }
}

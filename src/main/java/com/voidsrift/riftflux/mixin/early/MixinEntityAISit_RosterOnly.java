package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.ai.EntityAISit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * With the pet roster, a tamed pet's following/sitting/wandering mode is the roster's alone (crouch right-click or
 * the roster screen). Vanilla and mod code also flipped the sit command on their own triggers: any owner right-click
 * that was not food, taking damage, taming. Two controllers made pets sit or stand against their roster mode, so
 * every sit change to a tamed pet that does not come from {@link PetRosterService#applyMode} is ignored. Untamed
 * mobs are unaffected.
 */
@Mixin(EntityAISit.class)
public abstract class MixinEntityAISit_RosterOnly {
    @Shadow
    private EntityTameable theEntity;

    @Inject(method = "setSitting", at = @At("HEAD"), cancellable = true)
    private void riftflux$onlyRosterSits(boolean sitting, CallbackInfo ci) {
        if (!PetRosterService.isApplyingMode() && theEntity.isTamed()) {
            ci.cancel();
        }
    }
}

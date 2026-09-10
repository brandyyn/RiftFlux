package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityAIFollowOwner.class)
public abstract class MixinEntityAIFollowOwner_PetBehavior {
    @Shadow
    private EntityTameable thePet;

    @Inject(method = {"shouldExecute()Z", "continueExecuting()Z"}, at = @At("HEAD"), cancellable = true)
    private void riftflux$onlyFollowInFollowingMode(CallbackInfoReturnable<Boolean> cir) {
        if (this.thePet == null || this.thePet.worldObj == null || this.thePet.worldObj.isRemote) {
            return;
        }
        // Vanilla creates this AI for untamed wolves/cats too. They can never
        // be roster pets, so skip the persistent-data lookup entirely.
        if (!this.thePet.isTamed()) {
            return;
        }
        PetRosterEntry entry = PetRosterService.getOrLoadRuntimeEntry(this.thePet);
        if (entry != null && entry.mode != PetBehaviorMode.FOLLOWING) {
            cir.setReturnValue(false);
            return;
        }
        if (entry != null && entry.mode == PetBehaviorMode.FOLLOWING) {
            EntityPlayer owner = PetRosterService.getCachedOwner(this.thePet, entry);
            double radius = Math.max(1.0D, Math.min(64.0D, entry.wanderRadius));
            if (owner != null && this.thePet.getDistanceSqToEntity(owner) <= radius * radius) {
                cir.setReturnValue(false);
            }
        }
    }
}

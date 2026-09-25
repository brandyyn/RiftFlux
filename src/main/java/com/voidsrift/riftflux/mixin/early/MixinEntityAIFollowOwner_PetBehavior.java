package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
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
        // Once the roster system owns tamed pets, an unresolved entry must not
        // fall through to vanilla follow-owner AI. That fallback can perform
        // its own emergency teleport and bypass the roster mode entirely.
        if (ModConfig.enablePetRosterSystem && entry == null) {
            cir.setReturnValue(false);
            return;
        }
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

    /** Keep vanilla's emergency teleport threshold in lockstep with the roster radius. */
    @ModifyConstant(
            method = "updateTask",
            constant = @Constant(doubleValue = 144.0D),
            require = 0
    )
    private double riftflux$useRosterTeleportDistance(double vanillaDistanceSq) {
        double distance = PetRosterService.getFollowingTeleportDistance(this.thePet, 12.0D);
        return distance * distance;
    }
}

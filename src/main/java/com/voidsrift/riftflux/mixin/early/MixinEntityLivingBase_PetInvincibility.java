package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pets.PetKnockdown;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Invincibility logic for:
 *  - Rideable entities being ridden by a player (config: invincibleRideableEntities)
 *  - Redirecting damage from a player-ridden mount to its rider (config: rideableDamageTransfersToRider)
 *  - Owned mobs / pets (config: invincibleOwnedMobs, invincibleOwnedAllMobs)
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_PetInvincibility {

    @Inject(
            method = "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void rf$invincibilityHandlers(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        Entity riddenBy = self.riddenByEntity;
        boolean riddenByPlayer = riddenBy instanceof EntityPlayer;

        // Cheapest decisive reject first: most damaged entities have no rider, and pet checks are off by default.
        if (!riddenByPlayer && !ModConfig.invincibleOwnedMobs) {
            return;
        }

        // Server side only
        if (self.worldObj.isRemote) {
            return;
        }

        if (riddenByPlayer && ModConfig.rideableDamageTransfersToRider) {
            EntityPlayer rider = (EntityPlayer) riddenBy;
            // The mount never takes the hit; the rider takes it through normal damage handling,
            // which applies the rider's own hurtResistantTime (i-frames), armor and potions.
            // Hits from the rider on their own mount are just cancelled rather than reflected back.
            if (source.getEntity() != rider) {
                float transferred = amount * ModConfig.rideableDamageTransferMultiplier;
                if (transferred > 0.0F) {
                    rider.attackEntityFrom(source, transferred);
                }
            }
            cir.setReturnValue(false);
            return;
        }

        boolean ridden = riddenByPlayer && ModConfig.invincibleRideableEntities;
        boolean ownable = ModConfig.invincibleOwnedMobs && self instanceof IEntityOwnable;
        if ((!ridden && !ownable) || PetKnockdown.isProtectedPet(self)) {
            return;
        }

        if (ridden) {
            cir.setReturnValue(false);
            return;
        }

        if (!ModConfig.invincibleOwnedAllMobs) {
            boolean tameablePet = self instanceof EntityTameable && ((EntityTameable) self).isTamed();
            boolean tameHorse = !tameablePet && self instanceof EntityHorse && ((EntityHorse) self).isTame();
            if (!tameablePet && !tameHorse) {
                return;
            }
        }
        if (((IEntityOwnable) self).getOwner() instanceof EntityPlayer) {
            cir.setReturnValue(false);
        }
    }
}

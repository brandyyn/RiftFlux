package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tags new orbs with their source's experience percentage and lifespan. Orbs loaded from saves use the
 * World-only constructor and keep their stored value and age.
 */
@Mixin(EntityXPOrb.class)
public abstract class MixinEntityXPOrb_Tweaks {
    @Inject(method = "<init>(Lnet/minecraft/world/World;DDDI)V", at = @At("RETURN"))
    private void riftflux$tagNewOrb(CallbackInfo ci) {
        EntityXPOrb orb = (EntityXPOrb) (Object) this;
        if (ModConfig.experienceScalingEnabled) {
            orb.xpValue = SurvivalTweaks.scaleNewOrb(orb.xpValue, orb.worldObj.rand);
            if (orb.xpValue <= 0) {
                orb.setDead();
            }
        }
        // Orbs despawn once their age reaches the vanilla lifespan, so a new orb starts at an offset age;
        // a longer lifespan starts below zero. No per-tick cost.
        if (ModConfig.xpOrbLifespan != SurvivalTweaks.VANILLA_LIFESPAN) {
            orb.xpOrbAge = SurvivalTweaks.VANILLA_LIFESPAN - ModConfig.xpOrbLifespan;
        }
    }

    @Inject(method = "onCollideWithPlayer", at = @At("HEAD"))
    private void riftflux$beginCollect(EntityPlayer player, CallbackInfo ci) {
        SurvivalTweaks.setCollectingOrb(true);
    }

    @Inject(method = "onCollideWithPlayer", at = @At("RETURN"))
    private void riftflux$endCollect(EntityPlayer player, CallbackInfo ci) {
        SurvivalTweaks.setCollectingOrb(false);
    }
}

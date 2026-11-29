package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.drops.ConditionalDrops;
import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks server-side deaths. Experience orbs spawned while dying are tagged as mob or player experience;
 * both onDeath and onDeathUpdate are covered because Hodgepodge's dropXpImmediatelyOnDeath moves the orb
 * drop into onDeath. A dying non-player mob is also exposed so conditional drop filters can catch items it
 * spawns straight into the world.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_DeathContext {
    @Shadow
    protected int recentlyHit;

    @Unique
    private boolean riftflux$markedDying;
    @Unique
    private int riftflux$previousXpSource;

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void riftflux$beginDeath(DamageSource source, CallbackInfo ci) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self.worldObj.isRemote) {
            return;
        }
        boolean player = self instanceof EntityPlayer;
        if (ModConfig.experienceScalingEnabled) {
            this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(
                    player ? SurvivalTweaks.XP_PLAYERS : SurvivalTweaks.XP_MOBS);
        }
        if (!player) {
            this.riftflux$markedDying = ConditionalDrops.beginMobDeath(self, source, this.recentlyHit > 0);
        }
    }

    @Inject(method = "onDeath", at = @At("RETURN"))
    private void riftflux$endDeath(DamageSource source, CallbackInfo ci) {
        if (((EntityLivingBase) (Object) this).worldObj.isRemote) {
            return;
        }
        if (ModConfig.experienceScalingEnabled) {
            SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
        }
        if (this.riftflux$markedDying) {
            this.riftflux$markedDying = false;
            ConditionalDrops.endMobDeath();
        }
    }

    @Inject(method = "onDeathUpdate", at = @At("HEAD"))
    private void riftflux$beginDeathUpdate(CallbackInfo ci) {
        if (ModConfig.experienceScalingEnabled) {
            this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(
                    (Object) this instanceof EntityPlayer ? SurvivalTweaks.XP_PLAYERS : SurvivalTweaks.XP_MOBS);
        }
    }

    @Inject(method = "onDeathUpdate", at = @At("RETURN"))
    private void riftflux$endDeathUpdate(CallbackInfo ci) {
        if (ModConfig.experienceScalingEnabled) {
            SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
        }
    }
}

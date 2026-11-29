package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.drops.ConditionalDrops;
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
 * Applies conditional drop mode=xp rules. The multiplier is resolved once in onDeath, while the damage
 * source is known, and applied to orbs created during onDeath (Hodgepodge's dropXpImmediatelyOnDeath)
 * or onDeathUpdate (vanilla). Registered only when a rule uses mode=xp.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_ConditionalDropXp {
    @Shadow
    protected int recentlyHit;

    @Unique
    private float riftflux$deathXpMultiplier = 1.0F;
    @Unique
    private float riftflux$previousXpMultiplier = 1.0F;
    @Unique
    private boolean riftflux$xpScoped;

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void riftflux$beginDeathXp(DamageSource source, CallbackInfo ci) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self.worldObj.isRemote || self instanceof EntityPlayer) {
            return;
        }
        this.riftflux$deathXpMultiplier = ConditionalDrops.deathXpMultiplier(self, source, this.recentlyHit > 0);
        this.riftflux$beginScope();
    }

    @Inject(method = "onDeath", at = @At("RETURN"))
    private void riftflux$endDeathXp(DamageSource source, CallbackInfo ci) {
        this.riftflux$endScope();
    }

    @Inject(method = "onDeathUpdate", at = @At("HEAD"))
    private void riftflux$beginDeathUpdateXp(CallbackInfo ci) {
        this.riftflux$beginScope();
    }

    @Inject(method = "onDeathUpdate", at = @At("RETURN"))
    private void riftflux$endDeathUpdateXp(CallbackInfo ci) {
        this.riftflux$endScope();
    }

    /** Field read for unaffected mobs; the shared state is touched only for a scaled death. */
    @Unique
    private void riftflux$beginScope() {
        if (this.riftflux$deathXpMultiplier != 1.0F) {
            this.riftflux$previousXpMultiplier = ConditionalDrops.beginDeathXp(this.riftflux$deathXpMultiplier);
            this.riftflux$xpScoped = true;
        }
    }

    @Unique
    private void riftflux$endScope() {
        if (this.riftflux$xpScoped) {
            this.riftflux$xpScoped = false;
            ConditionalDrops.endDeathXp(this.riftflux$previousXpMultiplier);
        }
    }
}

package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.passive.EntityVillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tags experience orbs spawned by villager trades with the trading source percentage. */
@Mixin(EntityVillager.class)
public abstract class MixinEntityVillager_ExperienceSource {
    @Unique
    private int riftflux$previousXpSource;

    @Inject(method = "useRecipe", at = @At("HEAD"))
    private void riftflux$beginXpSource(net.minecraft.village.MerchantRecipe recipe, CallbackInfo ci) {
        this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(SurvivalTweaks.XP_TRADING);
    }

    @Inject(method = "useRecipe", at = @At("RETURN"))
    private void riftflux$endXpSource(net.minecraft.village.MerchantRecipe recipe, CallbackInfo ci) {
        SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
    }
}

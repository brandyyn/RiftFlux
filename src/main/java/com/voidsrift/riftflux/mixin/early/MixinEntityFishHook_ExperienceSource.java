package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.projectile.EntityFishHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tags experience orbs spawned by reeling in a catch with the fishing source percentage. */
@Mixin(EntityFishHook.class)
public abstract class MixinEntityFishHook_ExperienceSource {
    @Unique
    private int riftflux$previousXpSource;

    @Inject(method = "func_146034_e", at = @At("HEAD"))
    private void riftflux$beginXpSource(CallbackInfoReturnable<Integer> cir) {
        this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(SurvivalTweaks.XP_FISHING);
    }

    @Inject(method = "func_146034_e", at = @At("RETURN"))
    private void riftflux$endXpSource(CallbackInfoReturnable<Integer> cir) {
        SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
    }
}

package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.ai.EntityAIMate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tags experience orbs spawned by breeding animals with the breeding source percentage. */
@Mixin(EntityAIMate.class)
public abstract class MixinEntityAIMate_ExperienceSource {
    @Unique
    private int riftflux$previousXpSource;

    @Inject(method = "spawnBaby", at = @At("HEAD"))
    private void riftflux$beginXpSource(CallbackInfo ci) {
        this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(SurvivalTweaks.XP_BREEDING);
    }

    @Inject(method = "spawnBaby", at = @At("RETURN"))
    private void riftflux$endXpSource(CallbackInfo ci) {
        SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
    }
}

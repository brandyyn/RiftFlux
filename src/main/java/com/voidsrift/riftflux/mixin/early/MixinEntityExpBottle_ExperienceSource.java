package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.item.EntityExpBottle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tags experience orbs spawned by bottles o' enchanting with the bottles source percentage. */
@Mixin(EntityExpBottle.class)
public abstract class MixinEntityExpBottle_ExperienceSource {
    @Unique
    private int riftflux$previousXpSource;

    @Inject(method = "onImpact", at = @At("HEAD"))
    private void riftflux$beginXpSource(net.minecraft.util.MovingObjectPosition hit, CallbackInfo ci) {
        this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(SurvivalTweaks.XP_BOTTLES);
    }

    @Inject(method = "onImpact", at = @At("RETURN"))
    private void riftflux$endXpSource(net.minecraft.util.MovingObjectPosition hit, CallbackInfo ci) {
        SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
    }
}

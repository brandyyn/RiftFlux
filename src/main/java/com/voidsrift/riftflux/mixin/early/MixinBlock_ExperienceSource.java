package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tags experience orbs spawned by blocks broken by players with the blocks source percentage. */
@Mixin(Block.class)
public abstract class MixinBlock_ExperienceSource {
    @Unique
    private int riftflux$previousXpSource;

    @Inject(method = "dropXpOnBlockBreak", at = @At("HEAD"))
    private void riftflux$beginXpSource(net.minecraft.world.World world, int x, int y, int z, int amount, CallbackInfo ci) {
        this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(SurvivalTweaks.XP_BLOCKS);
    }

    @Inject(method = "dropXpOnBlockBreak", at = @At("RETURN"))
    private void riftflux$endXpSource(net.minecraft.world.World world, int x, int y, int z, int amount, CallbackInfo ci) {
        SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
    }
}

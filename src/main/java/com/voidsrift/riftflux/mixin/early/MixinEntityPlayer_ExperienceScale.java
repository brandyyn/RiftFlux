package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Every experience point source ends in addExperience, so the global percentage applies here to orbs from any
 * origin and to mods that grant points directly. The fractional remainder carries over so small orbs still
 * add up exactly.
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_ExperienceScale {
    @Unique
    private float riftflux$experienceRemainder;

    @ModifyVariable(method = "addExperience", at = @At("HEAD"), argsOnly = true)
    private int riftflux$scaleExperience(int amount) {
        if (amount <= 0) {
            return amount;
        }
        float scaled = amount * SurvivalTweaks.experienceFactor() + this.riftflux$experienceRemainder;
        int whole = (int) scaled;
        this.riftflux$experienceRemainder = scaled - whole;
        return whole;
    }
}

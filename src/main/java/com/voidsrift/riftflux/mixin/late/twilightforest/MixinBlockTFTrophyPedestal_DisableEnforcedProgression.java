package com.voidsrift.riftflux.mixin.late.twilightforest;

import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "twilightforest.block.BlockTFTrophyPedestal", remap = false)
public abstract class MixinBlockTFTrophyPedestal_DisableEnforcedProgression {
    @Redirect(
            method = "updateTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/GameRules;getGameRuleBooleanValue(Ljava/lang/String;)Z"
            )
    )
    private boolean riftflux$skipPedestalEligibilityChecks(GameRules gameRules, String ruleName) {
        return false;
    }
}

package com.voidsrift.riftflux.mixin.late.twilightforest;

import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "twilightforest.TFTeleporter", remap = false)
public abstract class MixinTFTeleporter_DisableEnforcedProgression {
    @Redirect(
            method = "placeInPortal",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/GameRules;getGameRuleBooleanValue(Ljava/lang/String;)Z"
            )
    )
    private boolean riftflux$skipProgressionSafeBiomeSearch(GameRules gameRules, String ruleName) {
        return false;
    }
}

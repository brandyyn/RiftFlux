package com.voidsrift.riftflux.mixin.late.twilightforest;

import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "twilightforest.client.renderer.TFWeatherRenderer", remap = false)
public abstract class MixinTFWeatherRenderer_DisableEnforcedProgression {
    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/GameRules;getGameRuleBooleanValue(Ljava/lang/String;)Z"
            )
    )
    private boolean riftflux$skipLockedBiomeAndStructureWeather(GameRules gameRules, String ruleName) {
        return false;
    }
}

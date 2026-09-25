package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearExplosiveArrowRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies RiftFlux's TNT ingredient after Battlegear has registered its recipes. */
@Pseudo
@Mixin(targets = "mods.battlegear2.utils.BattlegearConfig", remap = false)
public abstract class MixinBattlegearConfig_ExplosiveArrowRecipe {
    @Inject(method = "registerRecipes()V", at = @At("RETURN"), remap = false)
    private static void riftflux$replaceExplosiveArrowRecipe(CallbackInfo ci) {
        if (ModConfig.battlegearExplosiveArrowUsesTnt) {
            BattlegearExplosiveArrowRecipe.replaceNativeRecipe();
        }
    }
}

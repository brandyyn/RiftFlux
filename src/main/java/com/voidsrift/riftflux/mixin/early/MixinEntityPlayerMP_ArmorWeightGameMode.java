package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Creative players are exempt from armor weight, so a game mode change recalculates it. */
@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP_ArmorWeightGameMode {
    @Inject(method = "setGameType", at = @At("RETURN"))
    private void riftflux$gameModeChanged(WorldSettings.GameType gameType, CallbackInfo ci) {
        SurvivalTweaks.updateArmorWeight((EntityPlayerMP) (Object) this);
    }
}

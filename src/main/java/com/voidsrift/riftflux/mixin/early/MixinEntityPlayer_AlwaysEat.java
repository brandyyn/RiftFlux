package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_AlwaysEat {

    @ModifyVariable(
            method = "canEat(Z)Z",
            at = @At("HEAD"),
            argsOnly = true
    )
    private boolean riftflux$allowEatingAtFullHunger(boolean ignoreHunger) {
        return ignoreHunger || ModConfig.alwaysEatWhenFull;
    }
}

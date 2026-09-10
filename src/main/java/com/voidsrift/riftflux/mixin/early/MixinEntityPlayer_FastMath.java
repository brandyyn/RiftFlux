package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.FastMathApproximations;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_FastMath {
    @Redirect(
            method = "*",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;atan(D)D"),
            require = 0
    )
    private double riftflux$fastAtan(double value) {
        return FastMathApproximations.atan(value);
    }
}

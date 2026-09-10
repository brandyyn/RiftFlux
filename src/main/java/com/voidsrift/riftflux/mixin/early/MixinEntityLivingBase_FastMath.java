package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.FastMathApproximations;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_FastMath {
    @Redirect(
            method = "*",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;atan2(DD)D"),
            require = 0
    )
    private double riftflux$fastAtan2(double y, double x) {
        return FastMathApproximations.atan2(y, x);
    }
}

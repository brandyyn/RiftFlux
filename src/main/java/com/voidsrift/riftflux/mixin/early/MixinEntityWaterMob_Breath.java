package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.waterbreath.WaterBreath;
import net.minecraft.entity.passive.EntityWaterMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Vanilla water mobs refill their air to 300 ticks (15 seconds) in water and drown once it runs out on land. The
 * refill uses the configured breath ({@code water mob breath}) instead. Mobs with infinite breath are kept full, so
 * the vanilla countdown never reaches drowning.
 */
@Mixin(EntityWaterMob.class)
public abstract class MixinEntityWaterMob_Breath {
    @Inject(method = "onEntityUpdate", at = @At("HEAD"))
    private void riftflux$keepInfiniteBreath(CallbackInfo ci) {
        EntityWaterMob self = (EntityWaterMob)(Object)this;
        if (WaterBreath.isInfinite(self)) {
            self.setAir(300);
        }
    }

    @ModifyConstant(method = "onEntityUpdate", constant = @Constant(intValue = 300))
    private int riftflux$configuredBreath(int vanillaBreath) {
        int breath = WaterBreath.getBreathTicks((EntityWaterMob)(Object)this);
        return breath == WaterBreath.INFINITE ? vanillaBreath : breath;
    }
}

package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.entity.EntityAgeable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAgeable.class)
public abstract class MixinEntityAgeable_LowTpsTimers {
    @Inject(method = "onLivingUpdate()V", at = @At("TAIL"))
    private void riftflux$compensateGrowthTimer(CallbackInfo ci) {
        EntityAgeable entity = (EntityAgeable) (Object) this;
        if (!ModConfig.lowTpsMobAgeTimers || entity.worldObj.isRemote) return;
        int extra = LowTpsCompensator.extraTicks();
        int age = entity.getGrowingAge();
        if (extra == 0 || age == 0) return;
        entity.setGrowingAge(age < 0 ? Math.min(0, age + extra) : Math.max(0, age - extra));
    }
}

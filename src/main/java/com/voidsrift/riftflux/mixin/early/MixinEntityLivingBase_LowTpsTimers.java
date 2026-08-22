package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_LowTpsTimers {
    @Shadow protected abstract void updatePotionEffects();

    @Inject(
            method = "onEntityUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;updatePotionEffects()V")
    )
    private void riftflux$compensatePotionTimers(CallbackInfo ci) {
        EntityLivingBase entity = (EntityLivingBase) (Object) this;
        if (!ModConfig.lowTpsPotionTimers || entity.worldObj.isRemote) return;
        for (int i = 0, extra = LowTpsCompensator.extraTicks(); i < extra; i++) {
            updatePotionEffects();
        }
    }
}

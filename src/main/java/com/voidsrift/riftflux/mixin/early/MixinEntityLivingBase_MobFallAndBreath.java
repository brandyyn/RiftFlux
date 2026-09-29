package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_MobFallAndBreath {

    @Inject(method = "fall", at = @At("HEAD"), cancellable = true)
    private void riftflux$noMobFallDamage(float distance, CallbackInfo ci) {
        Object self = this;
        if ((ModConfig.spidersNoFallDamage && self instanceof EntitySpider)
                || (ModConfig.slimesNoFallDamage && self instanceof EntitySlime)) {
            ci.cancel();
        }
    }

    @Inject(method = "canBreatheUnderwater", at = @At("HEAD"), cancellable = true)
    private void riftflux$slimesBreatheUnderwater(CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.slimesNoDrown && (Object) this instanceof EntitySlime) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}

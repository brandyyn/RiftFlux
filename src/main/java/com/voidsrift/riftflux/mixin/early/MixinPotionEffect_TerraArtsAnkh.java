package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import terraWorld.terraArts.Utils.TAUtils;

/**
 * Keeps an Ankh-blocked PotionEffect in the active map, but prevents its
 * Potion#performEffect callback from doing anything.  PotionEffect.onUpdate
 * still decrements the duration immediately after this method returns.
 */
@Mixin(PotionEffect.class)
public abstract class MixinPotionEffect_TerraArtsAnkh {
    @Inject(
            method = "performEffect(Lnet/minecraft/entity/EntityLivingBase;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$skipAnkhBlockedEffect(EntityLivingBase entity, CallbackInfo ci) {
        if (TAUtils.shouldSuppressPotionEffect(entity, (PotionEffect) (Object) this)) {
            ci.cancel();
        }
    }
}

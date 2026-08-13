package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.entity.MobSeatDismount;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Player attacks eject mob passengers before any damage-protection mixin can cancel the hit. */
@Mixin(value = EntityLivingBase.class, priority = 2000)
public abstract class MixinEntityLivingBase_PlayerAttackDismount {
    @Inject(
            method = "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
            at = @At("HEAD")
    )
    private void riftflux$dismountMobAttackedByPlayer(
            DamageSource source,
            float amount,
        CallbackInfoReturnable<Boolean> cir
    ) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        MobSeatDismount.dismountWhenAttackedByPlayer(self, source, amount);
    }
}

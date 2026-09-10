package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.entity.MobSeatDismount;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityAnimal.class)
public abstract class MixinEntityAnimal_PetSeatDismount {

    @Inject(
            method = "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
            at = @At("HEAD")
    )
    private void riftflux$dismountTameable(
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self instanceof EntityTameable) {
            MobSeatDismount.dismountWhenAttackedByPlayer(self, source, amount);
        }
    }
}

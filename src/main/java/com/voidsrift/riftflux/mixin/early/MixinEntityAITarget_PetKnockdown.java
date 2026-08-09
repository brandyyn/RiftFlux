package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetKnockdown;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityAITarget.class)
public abstract class MixinEntityAITarget_PetKnockdown {

    @Inject(
            method = "isSuitableTarget(Lnet/minecraft/entity/EntityLivingBase;Z)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$rejectKnockedDownTarget(
            EntityLivingBase target,
            boolean includeInvincibles,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (target != null && PetKnockdown.isKnockedDown(target)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}

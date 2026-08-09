package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetKnockdown;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityCreature.class)
public abstract class MixinEntityCreature_PetKnockdownTarget {

    @ModifyVariable(
            method = "setTarget(Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private Entity riftflux$rejectKnockedDownLegacyTarget(Entity target) {
        return target instanceof EntityLivingBase
                && PetKnockdown.isKnockedDown((EntityLivingBase) target)
                ? null
                : target;
    }

    @Inject(method = "updateEntityActionState()V", at = @At("HEAD"))
    private void riftflux$clearLegacyTargetBeforeAI(CallbackInfo ci) {
        riftflux$clearLegacyKnockdownTarget();
    }

    @Inject(method = "updateEntityActionState()V", at = @At("RETURN"))
    private void riftflux$clearLegacyTargetAfterAI(CallbackInfo ci) {
        riftflux$clearLegacyKnockdownTarget();
    }

    private void riftflux$clearLegacyKnockdownTarget() {
        EntityCreature self = (EntityCreature) (Object) this;
        Entity target = self.getEntityToAttack();
        if (target instanceof EntityLivingBase
                && PetKnockdown.isKnockedDown((EntityLivingBase) target)) {
            self.setTarget(null);
            self.setPathToEntity(null);
            self.getNavigator().clearPathEntity();
        }
    }
}

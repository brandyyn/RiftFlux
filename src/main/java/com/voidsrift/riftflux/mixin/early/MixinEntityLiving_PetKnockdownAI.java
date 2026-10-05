package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetKnockdown;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving_PetKnockdownAI {

    // One check per tick, before the AI runs: the target setters below already reject knocked-down pets, so this
    // only catches a target that was knocked down after it was chosen.
    /**
     * Modern AI is frozen while knocked down, like legacy AI below. Its look and body tasks kept turning the pet's head
     * and body on the server; those rotations reached the client and fought the knockdown pose, which showed as the
     * head and body jittering.
     */
    @Inject(method = "updateAITasks()V", at = @At("HEAD"), cancellable = true)
    private void riftflux$freezeKnockedDownModernAI(CallbackInfo ci) {
        EntityLiving self = (EntityLiving) (Object) this;
        riftflux$clearKnockedDownTarget(self);
        if (PetKnockdown.isKnockedDown(self)) {
            ci.cancel();
        }
    }

    @Inject(method = "updateEntityActionState()V", at = @At("HEAD"), cancellable = true)
    private void riftflux$freezeKnockedDownAI(CallbackInfo ci) {
        EntityLiving self = (EntityLiving) (Object) this;
        riftflux$clearKnockedDownTarget(self);
        if (PetKnockdown.isKnockedDown(self)) {
            ci.cancel();
        }
    }

    @ModifyVariable(
            method = "setAttackTarget(Lnet/minecraft/entity/EntityLivingBase;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private EntityLivingBase riftflux$rejectKnockedDownAttackTarget(EntityLivingBase target) {
        return target != null && PetKnockdown.isKnockedDown(target) ? null : target;
    }

    private static void riftflux$clearKnockedDownTarget(EntityLiving self) {
        boolean cleared = false;
        EntityLivingBase target = self.getAttackTarget();
        if (target != null && PetKnockdown.isKnockedDown(target)) {
            self.setAttackTarget(null);
            cleared = true;
        }
        EntityLivingBase revengeTarget = self.getAITarget();
        if (revengeTarget != null && PetKnockdown.isKnockedDown(revengeTarget)) {
            self.setRevengeTarget(null);
            cleared = true;
        }
        if (cleared) {
            self.getNavigator().clearPathEntity();
        }
    }
}

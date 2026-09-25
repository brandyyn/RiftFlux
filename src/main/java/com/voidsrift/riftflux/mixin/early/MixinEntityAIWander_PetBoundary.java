package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIWander;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps vanilla random-wander targets inside a roster pet's configured area. */
@Mixin(EntityAIWander.class)
public abstract class MixinEntityAIWander_PetBoundary {
    @Shadow
    private EntityCreature entity;

    @Shadow
    private double xPosition;

    @Shadow
    private double zPosition;

    @Inject(method = "shouldExecute", at = @At("RETURN"), cancellable = true)
    private void riftflux$rejectTargetOutsideRosterArea(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()
                && !PetRosterService.isInsideWanderRadius(this.entity, this.xPosition, this.zPosition)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueExecuting", at = @At("HEAD"), cancellable = true)
    private void riftflux$stopAtRosterAreaBoundary(CallbackInfoReturnable<Boolean> cir) {
        if (!PetRosterService.isInsideWanderRadius(this.entity, this.entity.posX, this.entity.posZ)) {
            cir.setReturnValue(false);
        }
    }
}

package com.voidsrift.riftflux.mixin.late.thaumichorizons;

import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.kentington.thaumichorizons.common.entities.ai.EntityAIFollowOwnerTH", remap = false)
public abstract class MixinFollowOwner_PetRoster {
    @Shadow @Final private EntityLiving thePet;

    @Inject(method = {"func_75250_a()Z", "func_75253_b()Z", "shouldExecute()Z", "continueExecuting()Z"},
            at = @At("HEAD"), cancellable = true)
    private void riftflux$followMode(CallbackInfoReturnable<Boolean> cir) {
        PetRosterEntry entry = PetRosterService.getRuntimeEntry(thePet);
        if (entry != null && entry.mode != PetBehaviorMode.FOLLOWING) cir.setReturnValue(false);
    }
}

package com.voidsrift.riftflux.mixin.late.thaumichorizons;

import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.kentington.thaumichorizons.common.entities.ai.EntityAISitTH", remap = false)
public abstract class MixinSit_PetRoster {
    @Shadow @Final private EntityLiving theEntity;

    @Inject(method = {"func_75250_a()Z", "shouldExecute()Z"}, at = @At("HEAD"), cancellable = true)
    private void riftflux$useRosterSit(CallbackInfoReturnable<Boolean> cir) {
        // Native loyalty sitting treats an offline owner as a reason to sit, even in Following/Wandering mode.
        // The installed roster sit task handles the saved mode instead.
        if (PetRosterService.getRuntimeEntry(theEntity) != null) cir.setReturnValue(false);
    }
}

package com.voidsrift.riftflux.mixin.late.hee;

import net.minecraft.util.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hardcore Ender Expansion replaces the vanilla dragon with its own EntityLiving subclass whose
 * private destroyBlocksInAABB returns false when mobGriefing is off (verified in 1.8.6 and GTNH 1.9.7).
 */
@Pseudo
@Mixin(targets = "chylex.hee.entity.boss.EntityBossDragon", remap = false)
public abstract class MixinEntityBossDragon_NoBlockDestruction {
    @Inject(method = "destroyBlocksInAABB", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$skipBlockDestruction(AxisAlignedBB box, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}

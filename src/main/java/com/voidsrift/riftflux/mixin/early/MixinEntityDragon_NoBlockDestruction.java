package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Registered only when PreventDragonBlockDestruction is enabled. Returning false matches the
 * dragon's own mobGriefing-off result without touching the game rule for other mobs.
 */
@Mixin(EntityDragon.class)
public abstract class MixinEntityDragon_NoBlockDestruction {
    @Inject(method = "destroyBlocksInAABB", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipBlockDestruction(AxisAlignedBB box, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}

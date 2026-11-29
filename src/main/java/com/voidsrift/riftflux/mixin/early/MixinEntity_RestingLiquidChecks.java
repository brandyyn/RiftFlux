package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.RestingAccess;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A resting entity settled outside water and lava, and no block around it has changed since, so its per-tick
 * liquid scans would return false; skip them.
 */
@Mixin(Entity.class)
public abstract class MixinEntity_RestingLiquidChecks {
    @Inject(method = "handleWaterMovement", at = @At("HEAD"), cancellable = true)
    private void riftflux$restingWater(CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof RestingAccess && ((RestingAccess) this).riftflux$restingStill()) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "handleLavaMovement", at = @At("HEAD"), cancellable = true)
    private void riftflux$restingLava(CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof RestingAccess && ((RestingAccess) this).riftflux$restingStill()) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}

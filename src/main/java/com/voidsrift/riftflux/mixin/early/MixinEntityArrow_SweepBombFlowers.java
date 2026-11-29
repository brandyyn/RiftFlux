package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.projectiledetonation.ProjectileDetonation;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Bomb flowers have no collision box, so projectile raytraces pass through them; sweep the tick's path instead.
 * Registered only while the LegendGear module (which owns bomb flowers) is enabled.
 */
@Mixin(net.minecraft.entity.projectile.EntityArrow.class)
public abstract class MixinEntityArrow_SweepBombFlowers {

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void riftflux$sweepBombFlowers(CallbackInfo ci) {
        ProjectileDetonation.sweepBombFlowers((Entity) (Object) this);
    }
}

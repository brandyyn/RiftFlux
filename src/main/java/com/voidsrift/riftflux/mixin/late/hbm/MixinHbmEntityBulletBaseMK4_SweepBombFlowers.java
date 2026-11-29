package com.voidsrift.riftflux.mixin.late.hbm;

import com.voidsrift.riftflux.projectiledetonation.ProjectileDetonation;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Bomb flowers have no collision box, so projectile raytraces pass through them; sweep the tick's path instead.
 * Registered only while the LegendGear module (which owns bomb flowers) is enabled.
 */
@Pseudo
@Mixin(targets = "com.hbm.entity.projectile.EntityBulletBaseMK4", remap = false)
public abstract class MixinHbmEntityBulletBaseMK4_SweepBombFlowers {

    @Inject(method = {"onUpdate", "func_70071_h_"}, at = @At("RETURN"), require = 0)
    private void riftflux$sweepBombFlowers(CallbackInfo ci) {
        ProjectileDetonation.sweepBombFlowers((Entity) (Object) this);
    }
}

package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.axolotl.EntityAxolotl;
import com.voidsrift.riftflux.avatar.appa.EntityBison;
import com.voidsrift.riftflux.chester.EntityChester;
import com.voidsrift.riftflux.fishing.FishingBobberPhysics;
import com.voidsrift.riftflux.inventorypets.EntityBananaBoomerang;
import com.voidsrift.riftflux.invasion.wyrm.EntityMiniWorm;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import com.voidsrift.riftflux.avatar.glider.EntityGlider;
import com.voidsrift.riftflux.optimization.FastMathApproximations;
import com.voidsrift.riftflux.terramine.EntityDemonEye;
import com.voidsrift.riftflux.terramine.EntityDestroyerBase;
import com.voidsrift.riftflux.terramine.EntityDestroyerProbe;
import com.voidsrift.riftflux.terramine.EntityEyeOfCthulhu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * FastCraft-style atan2 redirect for RiftFlux's own server entity/physics
 * classes. Renderers and GUI code are deliberately not targets.
 */
@Mixin({
        EntityMiniWorm.class,
        EntityWormSegment.class,
        EntityDestroyerBase.class,
        EntityDestroyerProbe.class,
        EntityDemonEye.class,
        EntityEyeOfCthulhu.class,
        FishingBobberPhysics.class,
        EntityBananaBoomerang.class,
        EntityChester.class,
        EntityAxolotl.class,
        EntityBison.class,
        EntityGlider.class
})
public abstract class MixinRiftFluxEntities_FastMath {
    @Redirect(
            method = "*",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;atan2(DD)D"),
            require = 0
    )
    private static double riftflux$fastAtan2(double y, double x) {
        return FastMathApproximations.atan2(y, x);
    }
}

package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.FastMathApproximations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Optional InvMod entity/AI redirects; every target is absent on most packs. */
@Pseudo
@Mixin(targets = {
        "invmod.common.entity.EntityIMCreeper",
        "invmod.common.entity.EntityIMBird",
        "invmod.common.entity.EntityIMBolt",
        "invmod.common.entity.EntityIMBoulder",
        "invmod.common.entity.EntityIMDemonEye",
        "invmod.common.entity.EntityIMPrimedTNT",
        "invmod.common.entity.ai.EntityAIFlyingStrike",
        "invmod.common.entity.ai.EntityAIKillEntity",
        "invmod.common.entity.ai.EntityAIFollowEntity",
        "invmod.common.entity.ai.EntityAIMoveToEntity",
        "invmod.common.entity.ai.EntityAICharge",
        "invmod.common.entity.ai.EntityAISprinpigman",
        "invmod.common.entity.ai.EntityAISprint",
        "invmod.common.entity.ai.EntityAISwoop",
        "invmod.common.entity.ai.EntityAIPounce",
        "invmod.common.entity.ai.EntityAIPickUpEntity",
        "invmod.common.entity.IMMoveHelper",
        "invmod.common.entity.IMMoveHelperFlying",
        "invmod.common.entity.IMLookHelper",
        "invmod.common.entity.NavigatorFlying",
        "invmod.common.nexus.IMWaveSpawner",
        "invmod.common.nexus.TileEntityNexus"
}, remap = false)
public abstract class MixinInvModEntities_FastMath {
    @Redirect(
            method = "*",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;atan2(DD)D"),
            require = 0
    )
    private static double riftflux$fastAtan2(double y, double x) {
        return FastMathApproximations.atan2(y, x);
    }

    @Redirect(
            method = "*",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;atan(D)D"),
            require = 0
    )
    private static double riftflux$fastAtan(double value) {
        return FastMathApproximations.atan(value);
    }
}

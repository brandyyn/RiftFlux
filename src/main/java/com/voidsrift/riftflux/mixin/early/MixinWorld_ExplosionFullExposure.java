package com.voidsrift.riftflux.mixin.early;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * World.getBlockDensity is the explosion exposure check: the fraction of rays from the blast that reach an entity's
 * bounding box unobstructed. Vanilla Explosion and every mod explosion in the Void Rift pack that calls it multiply
 * damage and knockback by it, so grass, slabs or a block overhead could cut damage to almost nothing. Returning full
 * exposure makes damage depend only on distance and skips the ray traces.
 */
@Mixin(World.class)
public abstract class MixinWorld_ExplosionFullExposure {

    @Inject(method = "getBlockDensity", at = @At("HEAD"), cancellable = true)
    private void riftflux$fullExplosionExposure(Vec3 origin, AxisAlignedBB box, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(1.0F);
    }
}

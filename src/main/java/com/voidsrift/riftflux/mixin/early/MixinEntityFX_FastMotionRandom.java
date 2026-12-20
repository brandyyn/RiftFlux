package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The velocity EntityFX constructor draws five values from Math.random(), whose shared generator
 * pays an atomic compare-and-set per draw. The particle's own per-entity Random (BugTorch replaces it
 * with Xoshiro256** in this pack) gives the same uniform [0, 1) distribution without shared state.
 * Registered only when FastParticleMotionRandom is enabled.
 */
@Mixin(EntityFX.class)
public abstract class MixinEntityFX_FastMotionRandom extends Entity {
    private MixinEntityFX_FastMotionRandom(World world) {
        super(world);
    }

    @Redirect(
            method = "<init>(Lnet/minecraft/world/World;DDDDDD)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D")
    )
    private double riftflux$particleRandom() {
        return this.rand.nextDouble();
    }
}

package com.voidsrift.riftflux.mixin.early.particles;

import com.voidsrift.riftflux.optimization.ParticleLightWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.mitchej123.supernova.light.WorldLightManager", remap = false)
public abstract class MixinSupernova_ParticleLight {
    @Shadow @Final private World world;

    // Supernova publishes client light on the client thread. Its engine bypasses Chunk.setLightValue.
    @Inject(method = {"drainClientLight(Ljava/util/function/LongSupplier;)V", "registerChunk", "unregisterChunk",
            "markUsable", "markReady"}, at = {@At("HEAD"), @At("RETURN")}, require = 1)
    private void riftflux$invalidatePublishedLight(CallbackInfo ci) {
        if (world.isRemote) ((ParticleLightWorld) world).riftflux$invalidateParticleLight();
    }
}

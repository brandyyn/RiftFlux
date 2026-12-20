package com.voidsrift.riftflux.mixin.early.particles;

import com.voidsrift.riftflux.optimization.ParticleLightSamples;
import com.voidsrift.riftflux.optimization.ParticleLightWorld;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectRenderer.class)
public abstract class MixinEffectRenderer_ParticleLight {
    @Unique
    private ParticleLightSamples riftflux$activeLightSamples;

    @ModifyVariable(method = {"renderParticles", "renderLitParticles"}, at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private Entity riftflux$beginParticleLightPass(Entity camera) {
        if (camera != null && camera.worldObj != null) {
            this.riftflux$activeLightSamples = ((ParticleLightWorld) camera.worldObj).riftflux$beginParticleLight();
        } else {
            this.riftflux$activeLightSamples = null;
        }
        return camera;
    }

    @Inject(method = {"renderParticles", "renderLitParticles"}, at = @At("RETURN"))
    private void riftflux$endParticleLightPass(Entity camera, float partialTicks, CallbackInfo ci) {
        ParticleLightSamples samples = this.riftflux$activeLightSamples;
        if (samples != null) {
            this.riftflux$activeLightSamples = null;
            samples.end();
        }
    }
}

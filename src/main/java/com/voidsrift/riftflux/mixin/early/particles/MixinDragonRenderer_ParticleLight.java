package com.voidsrift.riftflux.mixin.early.particles;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.ParticleLightSamples;
import com.voidsrift.riftflux.optimization.ParticleLightWorld;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Pseudo
@Mixin(targets = "Reika.DragonAPI.Extras.ThrottleableEffectRenderer", remap = false)
public abstract class MixinDragonRenderer_ParticleLight {
    @WrapMethod(method = "doRenderParticles")
    private void riftflux$particlePass(Entity camera, float partialTicks, Operation<Void> original) {
        ParticleLightSamples samples = ((ParticleLightWorld) camera.worldObj).riftflux$beginParticleLight();
        try {
            original.call(camera, partialTicks);
        } finally {
            if (samples != null) samples.end();
        }
    }
}

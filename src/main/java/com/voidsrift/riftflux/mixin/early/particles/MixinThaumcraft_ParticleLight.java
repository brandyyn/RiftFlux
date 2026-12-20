package com.voidsrift.riftflux.mixin.early.particles;

import com.voidsrift.riftflux.optimization.ParticleLightSamples;
import com.voidsrift.riftflux.optimization.ParticleLightWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Priority 1100 runs after MixinThaumcraftParticleEngine_SkipEmpty (priority 1000) so empty
 * Thaumcraft particle passes skip beginParticleLight/end completely without WrapMethod bridging.
 */
@Pseudo
@Mixin(targets = "thaumcraft.client.fx.ParticleEngine", priority = 1100, remap = false)
public abstract class MixinThaumcraft_ParticleLight {
    @Unique
    private ParticleLightSamples riftflux$tcLightSamples;

    @Inject(method = "onRenderWorldLast", at = @At("HEAD"))
    private void riftflux$beginThaumcraftPass(RenderWorldLastEvent event, CallbackInfo ci) {
        World world = Minecraft.getMinecraft().theWorld;
        this.riftflux$tcLightSamples = world == null ? null : ((ParticleLightWorld) world).riftflux$beginParticleLight();
    }

    @Inject(method = "onRenderWorldLast", at = @At("RETURN"))
    private void riftflux$endThaumcraftPass(RenderWorldLastEvent event, CallbackInfo ci) {
        ParticleLightSamples samples = this.riftflux$tcLightSamples;
        if (samples != null) {
            this.riftflux$tcLightSamples = null;
            samples.end();
        }
    }
}

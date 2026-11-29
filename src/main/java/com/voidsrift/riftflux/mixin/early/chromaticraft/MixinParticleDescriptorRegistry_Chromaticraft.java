package com.voidsrift.riftflux.mixin.early.chromaticraft;

import com.voidsrift.riftflux.compat.angelica.ChromaticraftParticleDescriptors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.particles.ParticleDescriptorRegistry", remap = false)
public abstract class MixinParticleDescriptorRegistry_Chromaticraft {
    @Inject(method = "<clinit>", at = @At("TAIL"), require = 1)
    private static void riftflux$registerChromaticraftBillboards(CallbackInfo ci) {
        ChromaticraftParticleDescriptors.register();
    }
}

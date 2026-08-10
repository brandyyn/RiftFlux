package com.voidsrift.riftflux.mixin.early.thaumcraft;

import com.voidsrift.riftflux.client.thaumcraft.ThaumcraftBiomeAtmosphere;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "thaumcraft.common.lib.world.biomes.BiomeGenTaint", remap = false)
public abstract class MixinBiomeGenTaint_Atmosphere {
    @Inject(method = "<init>(I)V", at = @At("RETURN"))
    private void riftflux$registerTaintBiome(int biomeId, CallbackInfo ci) {
        ThaumcraftBiomeAtmosphere.registerTaintBiome(biomeId);
    }
}

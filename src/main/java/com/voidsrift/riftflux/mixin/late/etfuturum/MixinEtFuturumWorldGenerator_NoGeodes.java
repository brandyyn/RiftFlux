package com.voidsrift.riftflux.mixin.late.etfuturum;

import net.minecraft.world.gen.feature.WorldGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Amethyst DisableEtFuturumGeodes: Et Futurum builds its geode generator in postInit and skips geodes while it is null,
 * so clearing it there removes Et Futurum geodes without touching its other world generation. Registered only when the
 * option is on.
 */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.world.EtFuturumWorldGenerator", remap = false)
public abstract class MixinEtFuturumWorldGenerator_NoGeodes {
    @Shadow
    protected WorldGenerator amethystGen;

    @Inject(method = "postInit", at = @At("TAIL"), remap = false)
    private void riftflux$noGeodes(CallbackInfo ci) {
        amethystGen = null;
    }
}

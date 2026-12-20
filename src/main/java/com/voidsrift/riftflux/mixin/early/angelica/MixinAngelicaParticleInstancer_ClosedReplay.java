package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mixinhooks.AngelicaClosedParticleReplay;
import net.minecraft.client.renderer.Tessellator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fixes Angelica's undecodable single-quad particle fallback when the particle already closed its
 * own custom-texture draw (calling draw() and rebinding vanilla particles.png) before returning.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.particles.ParticleInstancer", remap = false)
public abstract class MixinAngelicaParticleInstancer_ClosedReplay {
    @Redirect(
            method = "renderActive(Lnet/minecraft/client/particle/EntityFX;Lnet/minecraft/client/renderer/Tessellator;FFFFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/gtnewhorizons/angelica/rendering/particles/ParticleCaptureTessellator;replayInto(Lnet/minecraft/client/renderer/Tessellator;)V"
            ),
            require = 1
    )
    private static void riftflux$replayUndecodableWithState(@Coerce Object capture, Tessellator runTessellator) {
        ((AngelicaClosedParticleReplay) capture).riftflux$replayUndecodable(runTessellator);
    }
}

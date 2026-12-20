package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mixinhooks.AngelicaClosedParticleReplay;
import net.minecraft.client.renderer.Tessellator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Exposes closed-state replay on Angelica's ParticleCaptureTessellator. When a particle draws a
 * single custom-textured non-billboard quad, calls draw(), and rebinds the vanilla particle sheet
 * (such as Darwin Water Ambience's ParticleWaterTail / ParticleWaterRipple), spill() restores the
 * captured custom GL state before replaying into the run tessellator.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.particles.ParticleCaptureTessellator", remap = false)
public abstract class MixinAngelicaParticleCaptureTessellator_ClosedReplay implements AngelicaClosedParticleReplay {
    @Shadow
    private boolean closed;

    @Shadow
    private void spill() {
        throw new AssertionError();
    }

    @Shadow
    public abstract void replayInto(Tessellator tessellator);

    @Override
    public void riftflux$replayUndecodable(Tessellator runTessellator) {
        if (this.closed) {
            this.spill();
        } else {
            this.replayInto(runTessellator);
        }
    }
}

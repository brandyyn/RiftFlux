package com.voidsrift.riftflux.compat.angelica;

import Reika.ChromatiCraft.Render.Particle.EntityBallLightningFX;
import com.gtnewhorizons.angelica.rendering.particles.ParticleDescriptorRegistry;
import com.gtnewhorizons.angelica.rendering.particles.ParticleParams;
import com.gtnewhorizons.angelica.rendering.particles.ParticleRenderState;
import net.minecraft.client.particle.EntityFX;

/** Exact billboard descriptors; only loaded with ChromatiCraft and the optional Angelica particle API. */
public final class ChromaticraftParticleDescriptors {
    private ChromaticraftParticleDescriptors() {}

    public static void register() {
        // EntityFlareFX's override only delegates to EntityFX.renderParticle.
        ParticleDescriptorRegistry.register("Reika.ChromatiCraft.Render.Particle.EntityFlareFX",
                ParticleDescriptorRegistry.VANILLA);
        ParticleDescriptorRegistry.register("Reika.ChromatiCraft.Render.Particle.EntitySparkleFX",
                ParticleDescriptorRegistry.VANILLA);
        ParticleDescriptorRegistry.register("Reika.ChromatiCraft.Render.Particle.EntityBallLightningFX",
                ChromaticraftParticleDescriptors::ballLightning);
    }

    private static boolean ballLightning(EntityFX fx, float partialTicks, ParticleParams out,
            ParticleRenderState state) {
        EntityBallLightningFX ball = (EntityBallLightningFX) fx;
        ParticleDescriptorRegistry.VANILLA.describe(fx, partialTicks, out, state);
        // The original temporarily adds jitter to BOTH positions before vanilla interpolation.
        // Preserve that double arithmetic and final float conversion without mutating the entity.
        double px = fx.prevPosX + ball.jitterX, x = fx.posX + ball.jitterX;
        double py = fx.prevPosY + ball.jitterY, y = fx.posY + ball.jitterY;
        double pz = fx.prevPosZ + ball.jitterZ, z = fx.posZ + ball.jitterZ;
        out.centerX = (float) (px + (x - px) * partialTicks - EntityFX.interpPosX);
        out.centerY = (float) (py + (y - py) * partialTicks - EntityFX.interpPosY);
        out.centerZ = (float) (pz + (z - pz) * partialTicks - EntityFX.interpPosZ);
        return true;
    }
}

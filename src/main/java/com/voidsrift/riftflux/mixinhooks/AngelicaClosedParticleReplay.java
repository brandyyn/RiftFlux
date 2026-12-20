package com.voidsrift.riftflux.mixinhooks;

import net.minecraft.client.renderer.Tessellator;

/** Bridge implemented on Angelica's ParticleCaptureTessellator to replay closed undecodable captures with their captured GL state. */
public interface AngelicaClosedParticleReplay {
    void riftflux$replayUndecodable(Tessellator runTessellator);
}

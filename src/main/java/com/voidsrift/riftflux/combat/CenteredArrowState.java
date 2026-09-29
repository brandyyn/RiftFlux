package com.voidsrift.riftflux.combat;

/** Per-projectile centering state captured at bow release time. */
public interface CenteredArrowState {
    boolean riftFlux$hasCenteringConfig();

    boolean riftFlux$isCenteredByConfig();

    void riftFlux$setCenteredByConfig(boolean centered, double renderDistance);

    double riftFlux$getCenteredRenderDistance();
}

package com.voidsrift.riftflux.compat;

/** Transient activity hint; no inventory polling or persisted data is required. */
public interface CQStaminaActivity {
    boolean riftflux$hasStaminaDeficit();
    void riftflux$setStaminaDeficit(boolean active);
    int riftflux$takeStaminaTicks();
}

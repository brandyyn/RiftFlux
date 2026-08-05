package com.voidsrift.riftflux.combat.volley;

/**
 * Runtime marker mixed into vanilla arrows. Only arrows explicitly marked by a
 * multi-shot weapon bypass normal hurt-resistance between volley impacts.
 */
public interface VolleyArrow {
    boolean riftFlux$isVolleyArrow();

    void riftFlux$setVolleyArrow(boolean volleyArrow);
}

package com.voidsrift.riftflux.mixinhooks;

/** Added to {@code EntityArrow}: resets its private flight state (obfuscated in the real game, so not reflectable by name). */
public interface EntityArrowFlightAccessor {
    void riftflux$setInGround(boolean inGround);

    void riftflux$setTicksInGround(int ticks);

    void riftflux$setTicksInAir(int ticks);
}

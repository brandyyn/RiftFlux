package net.nmccoy.legendgear.item;

/**
 * Per-player Dash Ring state in plain fields added by {@code MixinEntityPlayer_DashRingState},
 * replacing entity-NBT keys that the ring's worn tick read and rewrote every tick on both sides.
 * Transient by design: it describes the current jump, so nothing needs to survive a relog.
 */
public interface DashRingStateHolder {
    int riftflux$dashAirJumps();

    void riftflux$setDashAirJumps(int jumps);

    boolean riftflux$dashWasGrounded();

    void riftflux$setDashWasGrounded(boolean grounded);

    double riftflux$dashPrevMotionY();

    void riftflux$setDashPrevMotionY(double motionY);
}

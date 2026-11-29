package com.voidsrift.riftflux.mixinhooks;

/** Added to client {@code EntityMinecart}s by the Minecart module: whether the cart's rolling sound is playing. */
public interface IRollingCartSound {
    boolean riftflux$isRollingSoundPlaying();

    void riftflux$setRollingSoundPlaying(boolean playing);
}

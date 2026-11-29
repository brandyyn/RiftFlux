package com.voidsrift.riftflux.notenoughpets;

/**
 * Direct field for a player's {@link ShoulderBirds}, added by MixinEntityPlayer_ShoulderBirds so the per-tick hop-off
 * check and the shoulder renderer read one field instead of the extended-properties map.
 */
public interface ShoulderBirdsHolder {
    ShoulderBirds riftflux$getShoulderBirds();

    void riftflux$setShoulderBirds(ShoulderBirds birds);
}

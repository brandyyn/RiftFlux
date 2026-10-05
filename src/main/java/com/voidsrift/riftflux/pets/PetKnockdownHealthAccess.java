package com.voidsrift.riftflux.pets;

/**
 * Added to {@code EntityLivingBase}: whether the entity is a protected pet at knockdown health, cached when health changes
 * (setHealth on either side, data-watcher updates on the client) so per-tick knockdown checks read one field instead
 * of the data watcher on every living entity.
 */
public interface PetKnockdownHealthAccess {
    boolean riftflux$isKnockedDownPet();

    void riftflux$refreshKnockdownHealth();
}

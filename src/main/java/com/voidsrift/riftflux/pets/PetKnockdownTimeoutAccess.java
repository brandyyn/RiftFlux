package com.voidsrift.riftflux.pets;

/** Runtime-only timer flag. Avoids reading entity NBT for every living entity tick. */
public interface PetKnockdownTimeoutAccess {
    boolean riftflux$isKnockdownTimeoutActive();

    void riftflux$setKnockdownTimeoutActive(boolean active);
}

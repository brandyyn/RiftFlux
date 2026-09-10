package com.voidsrift.riftflux.pets;

/** Runtime mirror of the carry/throw state stored in entity persistent data. */
public interface PetKnockdownCarryAccess {
    byte riftflux$getCarryState();

    void riftflux$setCarryState(byte state);

    boolean riftflux$isCarryStateInitialized();

    void riftflux$setCarryStateInitialized(boolean initialized);
}

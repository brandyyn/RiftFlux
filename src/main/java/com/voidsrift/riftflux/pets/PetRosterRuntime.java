package com.voidsrift.riftflux.pets;

/** Server-side runtime link between a loaded entity and its persistent roster entry. */
public interface PetRosterRuntime {
    PetRosterEntry riftflux$getRosterEntry();

    void riftflux$setRosterEntry(PetRosterEntry entry);

    long riftflux$getRosterLookupTick();

    void riftflux$setRosterLookupTick(long tick);
}

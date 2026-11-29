package com.voidsrift.riftflux.pets;

/** Server-side runtime link between a loaded entity and its persistent roster entry. */
public interface PetRosterRuntime {
    PetLoyalty riftflux$getLoyalty();

    void riftflux$setLoyalty(PetLoyalty loyalty);

    PetRosterEntry riftflux$getRosterEntry();

    void riftflux$setRosterEntry(PetRosterEntry entry);

    long riftflux$getRosterLookupTick();

    void riftflux$setRosterLookupTick(long tick);

    /** Owner name the cached owner id below was resolved from; compared by identity. */
    String riftflux$getResolvedOwnerName();

    java.util.UUID riftflux$getResolvedOwnerUuid();

    void riftflux$setResolvedOwner(String name, java.util.UUID uuid);
}

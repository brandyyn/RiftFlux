package com.voidsrift.riftflux.pets;

/** Type-safe bridge to optional Thaumic Horizons infusion properties. */
public interface PetLoyalty {
    boolean riftflux$hasLoyalty();
    String riftflux$getLoyaltyOwner();
    java.util.UUID riftflux$getLoyaltyOwnerUuid();
    boolean riftflux$isLoyaltySitting();
    void riftflux$setLoyaltySitting(boolean sitting);
}

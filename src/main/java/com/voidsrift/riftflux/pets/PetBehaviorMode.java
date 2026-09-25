package com.voidsrift.riftflux.pets;

public enum PetBehaviorMode {
    FOLLOWING,
    SITTING,
    WANDERING;

    public PetBehaviorMode next() {
        // Keep the interaction order explicit.  Do not derive this from enum
        // ordinals: the ordinal is persisted in the roster/NBT and a future
        // declaration reorder must not silently change the right-click cycle.
        switch (this) {
            case FOLLOWING:
                return SITTING;
            case SITTING:
                return WANDERING;
            case WANDERING:
            default:
                return FOLLOWING;
        }
    }

    public static PetBehaviorMode fromOrdinal(int ordinal) {
        // These numeric ids are part of the saved roster and network payload.
        // Keep their meaning stable even if the enum declaration is reordered.
        switch (ordinal) {
            case 1:
                return SITTING;
            case 2:
                return WANDERING;
            case 0:
            default:
                return FOLLOWING;
        }
    }
}

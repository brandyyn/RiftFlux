package com.voidsrift.riftflux.pets;

public enum PetBehaviorMode {
    FOLLOWING,
    SITTING,
    WANDERING;

    public PetBehaviorMode next() {
        PetBehaviorMode[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

    public static PetBehaviorMode fromOrdinal(int ordinal) {
        PetBehaviorMode[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : FOLLOWING;
    }
}

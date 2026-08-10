package com.voidsrift.riftflux.pets;

import java.util.Comparator;

public final class PetRosterOrdering implements Comparator<PetRosterEntry> {
    public static final PetRosterOrdering INSTANCE = new PetRosterOrdering();

    private PetRosterOrdering() {
    }

    @Override
    public int compare(PetRosterEntry left, PetRosterEntry right) {
        if (left.pinned != right.pinned) {
            return left.pinned ? -1 : 1;
        }
        if (left.tameOrder != right.tameOrder) {
            return left.tameOrder < right.tameOrder ? -1 : 1;
        }
        int most = compareLong(left.petUuid.getMostSignificantBits(), right.petUuid.getMostSignificantBits());
        return most != 0
                ? most
                : compareLong(left.petUuid.getLeastSignificantBits(), right.petUuid.getLeastSignificantBits());
    }

    private static int compareLong(long left, long right) {
        return left < right ? -1 : left == right ? 0 : 1;
    }
}

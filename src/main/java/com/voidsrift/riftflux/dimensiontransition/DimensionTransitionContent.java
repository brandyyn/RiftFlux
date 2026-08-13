package com.voidsrift.riftflux.dimensiontransition;

public final class DimensionTransitionContent {
    private DimensionTransitionContent() {
    }

    public static void serverStopping() {
        DimensionTransitionEvents.clear();
    }
}

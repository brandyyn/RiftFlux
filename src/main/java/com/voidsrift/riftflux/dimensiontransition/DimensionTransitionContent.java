package com.voidsrift.riftflux.dimensiontransition;

import cpw.mods.fml.common.FMLCommonHandler;

public final class DimensionTransitionContent {
    private static DimensionTransitionEvents events;

    private DimensionTransitionContent() {
    }

    public static void init() {
        if (events != null) {
            return;
        }
        events = new DimensionTransitionEvents();
        FMLCommonHandler.instance().bus().register(events);
    }

    public static void serverStopping() {
        if (events != null) {
            events.clear();
        }
    }
}

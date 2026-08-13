package com.voidsrift.riftflux.util;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.world.WorldEvent;

@EventBusSubscriber
public final class RFPlantContextEvents {

    private RFPlantContextEvents() {
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        if (event != null) {
            RFPlantContext.clearWorld(event.world);
        }
    }
}

package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class ServerOptimizationEvents {
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            AsyncOptimizationExecutor.beginServerTick();
            AsyncOptimizationCoordinator.beginServerTick();
            if (ModConfig.lowTpsTimerCompensationEnabled) {
                LowTpsCompensator.onServerTickStart();
            }
        }
        if (event.phase == TickEvent.Phase.END) {
            AsyncOptimizationCoordinator.drainCompleted();
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world instanceof BlockRevisionAccess) {
            ((BlockRevisionAccess) event.world).riftflux$clearBlockRevisions();
        }
    }

}

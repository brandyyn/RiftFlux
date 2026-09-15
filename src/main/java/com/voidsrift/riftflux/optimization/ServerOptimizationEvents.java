package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.event.world.WorldEvent;

public final class ServerOptimizationEvents {
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            AsyncOptimizationExecutor.beginServerTick();
            if (ModConfig.lowTpsTimerCompensationEnabled) {
                LowTpsCompensator.onServerTickStart();
            }
        }
        if (event.phase == TickEvent.Phase.END) {
            if (ModConfig.multithreadedMobPathfindingEnabled) {
                AsyncMobPathfinding.drainCompleted();
            }
            if (ModConfig.multithreadedMobDecisionPlanningEnabled
                    || ModConfig.multithreadedSootTargetPlanningEnabled
                    || ModConfig.multithreadedInvasionDensityPlanningEnabled
                    || ModConfig.multithreadedMobTargetSelectionEnabled) {
                AsyncMobDecisionPlanning.drainCompleted();
            }
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !ModConfig.persistentChunkCacheEnabled
                || !(event.world instanceof WorldServer)
                || !(event.world instanceof PersistentChunkCacheAccess)) {
            return;
        }
        ((PersistentChunkCacheAccess) event.world).riftflux$refreshPersistentChunkCache();
    }

    @SubscribeEvent
    public void onForceChunk(ForgeChunkManager.ForceChunkEvent event) {
        if (ModConfig.persistentChunkCacheEnabled) {
            riftflux$invalidate(event.ticket.world);
        }
    }

    @SubscribeEvent
    public void onUnforceChunk(ForgeChunkManager.UnforceChunkEvent event) {
        if (ModConfig.persistentChunkCacheEnabled) {
            riftflux$invalidate(event.ticket.world);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (ModConfig.persistentChunkCacheEnabled && event.world instanceof PersistentChunkCacheAccess) {
            ((PersistentChunkCacheAccess) event.world).riftflux$clearPersistentChunkCache();
        }
    }

    private static void riftflux$invalidate(World world) {
        if (world instanceof PersistentChunkCacheAccess) {
            ((PersistentChunkCacheAccess) world).riftflux$invalidatePersistentChunkCache();
        }
    }
}

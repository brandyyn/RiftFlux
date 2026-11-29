package com.voidsrift.riftflux.client;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;

/** Tracks whether DivineRPG has supplied an Arcana value for the current connection. */
public final class ArcanaHudSyncState {
    private static final ArcanaHudSyncState INSTANCE = new ArcanaHudSyncState();
    private static volatile boolean synced;
    private static boolean registered;

    private ArcanaHudSyncState() {}

    public static void register() {
        if (!registered) {
            FMLCommonHandler.instance().bus().register(INSTANCE);
            registered = true;
        }
    }

    public static boolean isSynced() {
        return synced;
    }

    public static void markSynced() {
        // DivineRPG updates the renderer on the network thread. Volatile publication
        // makes that value visible before the render thread observes this flag.
        synced = true;
    }

    @SubscribeEvent
    public void onConnected(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        synced = false;
    }

    @SubscribeEvent
    public void onDisconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        synced = false;
    }
}

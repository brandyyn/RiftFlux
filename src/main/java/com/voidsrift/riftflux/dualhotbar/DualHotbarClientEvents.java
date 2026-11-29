package com.voidsrift.riftflux.dualhotbar;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import net.minecraftforge.event.world.WorldEvent;

public class DualHotbarClientEvents {
    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) {
            RenderHandler.clearWorldState();
            DualHotbarPickBlockHelper.clearPendingPickBlock();
            DualHotbarInput.reset();
        }
    }

    @SubscribeEvent
    public void onConnectedToServerEvent(ClientConnectedToServerEvent event) {
        DualHotbarState.setServerHotbarSize(9);
        DualHotbarInput.reset();
    }

    @SubscribeEvent
    public void onClientDisconnectionFromServerEvent(ClientDisconnectionFromServerEvent event) {
        DualHotbarState.setServerHotbarSize(9);
        DualHotbarPickBlockHelper.clearPendingPickBlock();
        DualHotbarInput.reset();
    }
}

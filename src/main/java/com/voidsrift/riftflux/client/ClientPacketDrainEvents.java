package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetworkManager;

/**
 * Reduces apparent hit/interaction latency by applying already-received server
 * packets sooner, without moving packet handlers off the main client thread.
 * Vanilla packet handlers mutate the client world, entities, chunks, containers,
 * and GUI state, so asynchronous draining is not safe here. This class does not
 * create, duplicate, or modify packets. It applies only queued incoming packets;
 * vanilla owns outbound flushing and network maintenance. It does not change reach, damage,
 * or server hit registration.
 */
public final class ClientPacketDrainEvents {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            drain();
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            drain();
        }
    }

    private static void drain() {
        if (!ModConfig.enableClientPacketDrain) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.theWorld == null || minecraft.thePlayer == null) {
            return;
        }
        if (minecraft.isSingleplayer()
                && minecraft.currentScreen != null
                && minecraft.currentScreen.doesGuiPauseGame()) {
            return;
        }

        NetHandlerPlayClient handler = minecraft.getNetHandler();
        if (handler == null) {
            return;
        }
        NetworkManager networkManager = handler.getNetworkManager();
        if (networkManager == null || !networkManager.isChannelOpen()) {
            return;
        }

        // Must stay on the client thread: vanilla packet handlers mutate live client state.
        ((ReceivedPacketDrain) networkManager).riftflux$drainReceivedPackets();
    }
}

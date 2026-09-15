/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.network.FMLNetworkEvent$ServerCustomPacketEvent
 */
package de.sanandrew.core.manpack.network;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import de.sanandrew.core.manpack.network.NetworkManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.NetHandlerPlayServer;

public final class ServerPacketHandler {
    private final String channel;
    private final String modId;

    public ServerPacketHandler(String modId, String modChannel) {
        this.channel = modChannel;
        this.modId = modId;
    }

    @SubscribeEvent
    public void onServerPacket(FMLNetworkEvent.ServerCustomPacketEvent event) {
        if (event == null || event.packet == null || !(event.handler instanceof NetHandlerPlayServer)
                || !event.packet.channel().equals(this.channel)) {
            return;
        }
        final NetHandlerPlayServer netHandlerPlayServer = (NetHandlerPlayServer)event.handler;
        final ByteBuf payload = event.packet.payload().copy();
        ServerPacketScheduler.enqueue(new Runnable() {
            @Override
            public void run() {
                try {
                    NetworkManager.getPacketProcessor(modId).processPacket(payload, netHandlerPlayServer);
                } finally {
                    payload.release();
                }
            }
        }, new Runnable() {
            @Override
            public void run() {
                payload.release();
            }
        });
    }
}

/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.network.FMLNetworkEvent$ClientCustomPacketEvent
 */
package de.sanandrew.core.manpack.network;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import de.sanandrew.core.manpack.network.NetworkManager;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.Minecraft;
import io.netty.buffer.ByteBuf;

public final class ClientPacketHandler {
    private final String channel;
    private final String modId;

    public ClientPacketHandler(String modId, String modChannel) {
        this.channel = modChannel;
        this.modId = modId;
    }

    @SubscribeEvent
    public void onClientPacket(FMLNetworkEvent.ClientCustomPacketEvent event) {
        final NetHandlerPlayClient netHandlerPlayClient = (NetHandlerPlayClient)event.handler;
        if (event.packet.channel().equals(this.channel)) {
            // PacketParticleFX creates and inserts particles. Both it and the other world-mutating
            // client packets must execute on the owning client thread, not Netty's event thread.
            // Copy bytes: FML releases the original payload after this callback returns.
            final ByteBuf payload = event.packet.payload().copy();
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (Minecraft.getMinecraft().getNetHandler() == netHandlerPlayClient) {
                            NetworkManager.getPacketProcessor(modId).processPacket(payload, netHandlerPlayClient);
                        }
                    } finally {
                        payload.release();
                    }
                }
            });
        }
    }
}

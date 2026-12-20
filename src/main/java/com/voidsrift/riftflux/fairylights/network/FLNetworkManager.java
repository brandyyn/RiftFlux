package com.voidsrift.riftflux.fairylights.network;

import com.voidsrift.riftflux.fairylights.network.play.server.S00FLPacketJingle;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLEventChannel;
import cpw.mods.fml.common.network.FMLNetworkEvent.ClientCustomPacketEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.CustomPacketEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.ServerCustomPacketEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.List;

public class FLNetworkManager {
    private static final Logger logger = LogManager.getLogger();

    private static final int PACKET_JINGLE_ID = 0;

    private static final Reference2IntOpenHashMap<Class<? extends FLPacket>> PACKET_IDS =
            new Reference2IntOpenHashMap<Class<? extends FLPacket>>();

    static {
        PACKET_IDS.defaultReturnValue(-1);
        PACKET_IDS.put(S00FLPacketJingle.class, PACKET_JINGLE_ID);
    }

    private final String channelName;

    private final FMLEventChannel channel;

    public FLNetworkManager(String channelName) {
        this.channelName = channelName;
        this.channel = NetworkRegistry.INSTANCE.newEventDrivenChannel(channelName);
        this.channel.register(this);
    }

    private static FLPacket createPacket(int id) {
        if (id == PACKET_JINGLE_ID) {
            return new S00FLPacketJingle();
        }
        return null;
    }

    private FMLProxyPacket getInProxy(FLPacket modPacket) {
        int id = PACKET_IDS.getInt(modPacket.getClass());
        if (id < 0) {
            throw new IllegalArgumentException("Unregistered Fairy Lights packet: " + modPacket.getClass().getName());
        }
        PacketBuffer packetBuffer = new PacketBuffer(Unpooled.buffer());
        packetBuffer.writeVarIntToBuffer(id);
        modPacket.writePacketData(packetBuffer);
        return new FMLProxyPacket(packetBuffer, channelName);
    }

    @SubscribeEvent
    public void onPacket(ClientCustomPacketEvent e) throws IOException {
        processPacket(e);
    }

    @SubscribeEvent
    public void onPacket(ServerCustomPacketEvent e) throws IOException {
        processPacket(e);
    }

    private void processPacket(CustomPacketEvent e) throws IOException {
        FMLProxyPacket proxyPacket = e.packet;
        if (channelName.equals(proxyPacket.channel())) {
            ByteBuf byteBuf = proxyPacket.payload();
            if (byteBuf.readableBytes() != 0) {
                PacketBuffer packetBuffer = new PacketBuffer(byteBuf);
                int id = packetBuffer.readVarIntFromBuffer();
                FLPacket packet = createPacket(id);
                if (packet == null) {
                    logger.warn("Bad Fairy Lights packet id " + id);
                } else {
                    packet.readPacketData(packetBuffer);
                    packet.processPacket(e.handler);
                }
            }
        }
    }

    public void sendPacketToClient(FLPacket modPacket, EntityPlayerMP player) {
        channel.sendTo(getInProxy(modPacket), player);
    }

    public void sendPacketToClientsWatchingChunk(int x, int z, World world, FLPacket packet, Entity... exceptions) {
        if (!(world instanceof WorldServer)) {
            return;
        }
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        WorldServer worldServer = (WorldServer) world;
        @SuppressWarnings("unchecked")
        List<EntityPlayerMP> players = worldServer.playerEntities;
        for (int i = 0; i < players.size(); i++) {
            EntityPlayerMP player = players.get(i);
            boolean excluded = false;
            if (exceptions != null) {
                for (int j = 0; j < exceptions.length; j++) {
                    if (exceptions[j] == player) {
                        excluded = true;
                        break;
                    }
                }
            }
            if (!excluded && worldServer.getPlayerManager().isPlayerWatchingChunk(player, chunkX, chunkZ)) {
                sendPacketToClient(packet, player);
            }
        }
    }

    public void sendPacketToServer(FLPacket modPacket) {
        channel.sendToServer(getInProxy(modPacket));
    }
}

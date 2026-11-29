/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLCommonHandler
 *  cpw.mods.fml.common.network.FMLEmbeddedChannel
 *  cpw.mods.fml.common.network.FMLOutboundHandler
 *  cpw.mods.fml.common.network.FMLOutboundHandler$OutboundTarget
 *  cpw.mods.fml.common.network.NetworkRegistry
 *  cpw.mods.fml.common.network.NetworkRegistry$TargetPoint
 *  cpw.mods.fml.common.network.internal.FMLProxyPacket
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  io.netty.channel.ChannelHandler
 *  io.netty.channel.ChannelHandler$Sharable
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.handler.codec.MessageToMessageCodec
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.network.INetHandler
 *  net.minecraft.network.NetHandlerPlayServer
 */
package zairus.worldexplorer.core.util.network;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.FMLEmbeddedChannel;
import cpw.mods.fml.common.network.FMLOutboundHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageCodec;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetHandlerPlayServer;
import zairus.worldexplorer.core.util.network.AbstractPacket;
import zairus.worldexplorer.core.util.network.GUIEquipmentPacket;
import zairus.worldexplorer.core.util.network.JournalPacket;

@ChannelHandler.Sharable
public class PacketPipeline
extends MessageToMessageCodec<FMLProxyPacket, AbstractPacket> {
    private EnumMap<Side, FMLEmbeddedChannel> channels;
    private final ArrayList<Class<? extends AbstractPacket>> packets = new ArrayList<Class<? extends AbstractPacket>>();
    private final it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<Class<?>> packetIds = new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<Class<?>>();
    private boolean isPostInitialised = false;

    public PacketPipeline() { packetIds.defaultReturnValue(-1); }

    public boolean registerPacket(Class<? extends AbstractPacket> clazz) {
        if (this.packets.size() >= 256) {
            return false;
        }
        if (this.packets.contains(clazz)) {
            return false;
        }
        if (this.isPostInitialised) {
            return false;
        }
        packetIds.put(clazz, this.packets.size());
        this.packets.add(clazz);
        return true;
    }

    protected void encode(ChannelHandlerContext ctx, AbstractPacket msg, List<Object> out) throws Exception {
        ByteBuf buffer = Unpooled.buffer();
        try {
            Class<?> clazz = msg.getClass();
            int id = packetIds.getInt(clazz);
            if (id < 0) {
                throw new NullPointerException("No Packet Registered for: " + msg.getClass().getCanonicalName());
            }
            byte discriminator = (byte) id;
            buffer.writeByte((int)discriminator);
            msg.encodeInto(ctx, buffer);
            FMLProxyPacket proxyPacket = new FMLProxyPacket(buffer.copy(), (String)ctx.channel().attr(NetworkRegistry.FML_CHANNEL).get());
            out.add(proxyPacket);
        } finally {
            buffer.release();
        }
    }

    protected void decode(ChannelHandlerContext ctx, FMLProxyPacket msg, List<Object> out) throws Exception {
        ByteBuf payload = msg.payload();
        int discriminator = payload.readUnsignedByte();
        if (discriminator >= this.packets.size()) {
            throw new IllegalArgumentException("No packet registered for discriminator: " + discriminator);
        }
        Class<? extends AbstractPacket> clazz = this.packets.get(discriminator);
        if (clazz == null) {
            throw new NullPointerException("No packet registered for discriminator: " + discriminator);
        }
        AbstractPacket pkt = com.voidsrift.riftflux.util.CachedConstructors.create(clazz);
        pkt.decodeInto(ctx, payload.slice());
        switch (FMLCommonHandler.instance().getEffectiveSide()) {
            case CLIENT: {
                EntityPlayer player = this.getClientPlayer();
                pkt.handleClientSide(player);
                break;
            }
            case SERVER: {
                INetHandler netHandler = (INetHandler)ctx.channel().attr(NetworkRegistry.NET_HANDLER).get();
                EntityPlayerMP player = ((NetHandlerPlayServer)netHandler).playerEntity;
                final AbstractPacket packet = pkt;
                final EntityPlayer serverPlayer = player;
                ServerPacketScheduler.enqueue(new Runnable() {
                    @Override
                    public void run() {
                        if (serverPlayer != null) {
                            packet.handleServerSide(serverPlayer);
                        }
                    }
                });
                break;
            }
        }
    }

    public void initalise() {
        this.channels = NetworkRegistry.INSTANCE.newChannel("ZairusWE", new ChannelHandler[]{this});
        this.registerPackets();
    }

    public void registerPackets() {
        this.registerPacket(JournalPacket.class);
        this.registerPacket(GUIEquipmentPacket.class);
    }

    public void postInitialise() {
        if (this.isPostInitialised) {
            return;
        }
        this.isPostInitialised = true;
        Collections.sort(this.packets, new Comparator<Class<? extends AbstractPacket>>(){

            @Override
            public int compare(Class<? extends AbstractPacket> clazz1, Class<? extends AbstractPacket> clazz2) {
                int com = String.CASE_INSENSITIVE_ORDER.compare(clazz1.getCanonicalName(), clazz2.getCanonicalName());
                if (com == 0) {
                    com = clazz1.getCanonicalName().compareTo(clazz2.getCanonicalName());
                }
                return com;
            }
        });
        for (int id = 0; id < packets.size(); id++) packetIds.put(packets.get(id), id);
    }

    @SideOnly(value=Side.CLIENT)
    private EntityPlayer getClientPlayer() {
        return Minecraft.getMinecraft().thePlayer;
    }

    public void sendToAll(AbstractPacket message) {
        FMLEmbeddedChannel channel = this.channels.get(Side.SERVER);
        channel.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALL);
        try {
            channel.writeAndFlush((Object)message);
        } finally {
            channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(null);
        }
    }

    public void sendTo(AbstractPacket message, EntityPlayerMP player) {
        FMLEmbeddedChannel channel = this.channels.get(Side.SERVER);
        channel.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
        channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set((Object)player);
        try {
            channel.writeAndFlush((Object)message);
        } finally {
            channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(null);
        }
    }

    public void sendToAllAround(AbstractPacket message, NetworkRegistry.TargetPoint point) {
        FMLEmbeddedChannel channel = this.channels.get(Side.SERVER);
        channel.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALLAROUNDPOINT);
        channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set((Object)point);
        try {
            channel.writeAndFlush((Object)message);
        } finally {
            channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(null);
        }
    }

    public void sendToDimension(AbstractPacket message, int dimensionId) {
        FMLEmbeddedChannel channel = this.channels.get(Side.SERVER);
        channel.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.DIMENSION);
        channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set((Object)dimensionId);
        try {
            channel.writeAndFlush((Object)message);
        } finally {
            channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(null);
        }
    }

    public void sendToServer(AbstractPacket message) {
        if (this.channels.get(Side.CLIENT) != null) {
            this.channels.get(Side.CLIENT).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.TOSERVER);
        }
        if (this.channels.get(Side.CLIENT) != null) {
            this.channels.get(Side.CLIENT).writeAndFlush((Object)message);
        }
    }
}

package com.voidsrift.riftflux.carvablepumpkins;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public final class PumpkinEditorClosePacket implements IMessage {
    private int x,y,z,side;
    public PumpkinEditorClosePacket() {}
    public PumpkinEditorClosePacket(int x,int y,int z,int side) { this.x=x;this.y=y;this.z=z;this.side=side; }
    @Override public void fromBytes(ByteBuf buf) {
        if (buf.readableBytes()!=13) throw new IllegalArgumentException("Invalid pumpkin close size");
        x=buf.readInt();y=buf.readInt();z=buf.readInt();side=buf.readUnsignedByte();
    }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(x);buf.writeInt(y);buf.writeInt(z);buf.writeByte(side); }
    public static final class Handler implements IMessageHandler<PumpkinEditorClosePacket,IMessage> {
        @Override public IMessage onMessage(final PumpkinEditorClosePacket msg,MessageContext context) {
            final EntityPlayerMP player=context.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() { @Override public void run() { CarvablePumpkinsContent.closeEditor(player,msg.x,msg.y,msg.z,msg.side); } });
            return null;
        }
    }
}

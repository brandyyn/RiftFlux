package com.voidsrift.riftflux.carvablepumpkins;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;

/** The server grants an editor for one face and supplies its authoritative preview. */
public final class PumpkinOpenPacket implements IMessage {
    public int x, y, z, side, tint;
    public boolean lit;
    public boolean orangeOutline;
    public boolean outlineDisabled;
    public final int[] rows = new int[16];
    public final List<PumpkinUserPresets.Entry> presets = new ArrayList<PumpkinUserPresets.Entry>();
    public PumpkinOpenPacket() {}
    public PumpkinOpenPacket(TileEntityCarvablePumpkin tile, int side, List<PumpkinUserPresets.Entry> presets) {
        this.presets.addAll(presets);
        x = tile.xCoord; y = tile.yCoord; z = tile.zCoord; this.side = side;
        lit = tile.data.lit; tint = tile.data.tint;
        orangeOutline = tile.data.orangeOutline;outlineDisabled=tile.data.outlineDisabled;
        System.arraycopy(tile.data.face(side), 0, rows, 0, 16);
    }
    @Override public void fromBytes(ByteBuf buf) {
        if (buf.readableBytes() < 53) throw new IllegalArgumentException("Invalid pumpkin editor size");
        x = buf.readInt(); y = buf.readInt(); z = buf.readInt(); side = buf.readUnsignedByte();
        if (side < 2 || side > 5) throw new IllegalArgumentException("Invalid pumpkin editor side");
        lit = buf.readBoolean(); tint = buf.readInt();
        int style=buf.readUnsignedByte();
        if(style>3) throw new IllegalArgumentException("Invalid pumpkin outline style");
        orangeOutline=style==1||style==3;outlineDisabled=style>=2;
        for (int i = 0; i < 16; i++) rows[i] = buf.readUnsignedShort();
        int count = buf.readUnsignedShort();
        if (count > PumpkinUserPresets.LIMIT || buf.readableBytes() != count * PumpkinUserPresets.ENTRY_BYTES) {
            throw new IllegalArgumentException("Invalid pumpkin preset list size");
        }
        presets.clear();
        for (int i = 0; i < count; i++) presets.add(PumpkinUserPresets.Entry.read(buf));
    }
    @Override public void toBytes(ByteBuf buf) {
        buf.writeInt(x); buf.writeInt(y); buf.writeInt(z); buf.writeByte(side);
        buf.writeBoolean(lit); buf.writeInt(tint);
        buf.writeByte(outlineDisabled?(orangeOutline?3:2):orangeOutline?1:0);
        for (int row : rows) buf.writeShort(row);
        buf.writeShort(presets.size());
        for (PumpkinUserPresets.Entry entry : presets) entry.write(buf);
    }
    public static final class Handler implements IMessageHandler<PumpkinOpenPacket, IMessage> {
        @Override public IMessage onMessage(final PumpkinOpenPacket msg, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override public void run() { com.voidsrift.riftflux.carvablepumpkins.client.PumpkinClient.open(msg); }
            });
            return null;
        }
    }
}

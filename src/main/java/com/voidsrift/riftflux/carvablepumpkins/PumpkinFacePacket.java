package com.voidsrift.riftflux.carvablepumpkins;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/** Fixed-size face edit; all authority is checked on the server thread. */
public final class PumpkinFacePacket implements IMessage {
    private int x, y, z, side;
    private boolean orangeOutline;
    public boolean outlineDisabled;
    private int[] rows = new int[16];
    public PumpkinFacePacket() {}
    public PumpkinFacePacket(int x, int y, int z, int side, int[] rows) {
        this(x,y,z,side,rows,false);
    }
    public PumpkinFacePacket(int x, int y, int z, int side, int[] rows, boolean orangeOutline) {
        this.x = x; this.y = y; this.z = z; this.side = side; this.rows = rows.clone();
        this.orangeOutline = orangeOutline;
    }
    @Override public void fromBytes(ByteBuf buf) {
        if (buf.readableBytes() != 46) throw new IllegalArgumentException("Invalid pumpkin edit size");
        x = buf.readInt(); y = buf.readInt(); z = buf.readInt(); side = buf.readUnsignedByte();
        int style=buf.readUnsignedByte();
        if(style>3) throw new IllegalArgumentException("Invalid pumpkin outline style");
        orangeOutline=style==1||style==3;outlineDisabled=style>=2;
        for (int i = 0; i < 16; i++) rows[i] = buf.readUnsignedShort();
    }
    @Override public void toBytes(ByteBuf buf) {
        buf.writeInt(x); buf.writeInt(y); buf.writeInt(z); buf.writeByte(side);
        buf.writeByte(outlineDisabled?(orangeOutline?3:2):orangeOutline?1:0);
        for (int row : rows) buf.writeShort(row);
    }
    public static final class Handler implements IMessageHandler<PumpkinFacePacket, IMessage> {
        @Override public IMessage onMessage(final PumpkinFacePacket msg, final MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override public void run() { msg.apply(player); }
            });
            return null;
        }
    }
    private void apply(EntityPlayerMP player) {
        World world = player.worldObj;
        if (side < 2 || side > 5 || player.isDead || !world.blockExists(x, y, z)
                || player.getDistanceSq(x + .5, y + .5, z + .5) > 64
                || !CarvablePumpkinsContent.canCarve(player.getCurrentEquippedItem())
                || !CarvablePumpkinsContent.isPumpkin(world.getBlock(x, y, z))
                || !world.canMineBlock(player, x, y, z)
                || !player.canPlayerEdit(x, y, z, side, player.getCurrentEquippedItem())) return;
        TileEntityCarvablePumpkin tile = CarvablePumpkinsContent.tile(world, x, y, z);
        if (tile == null || (Arrays.equals(tile.data.face(side), rows) && tile.data.orangeOutline == orangeOutline && tile.data.outlineDisabled == outlineDisabled)) return;
        if (!CarvablePumpkinsContent.updateEditor(player, x, y, z, side, tile)) return;
        tile.data.setFace(side, rows);
        tile.data.orangeOutline = orangeOutline;tile.data.outlineDisabled=outlineDisabled;
        tile.changed();
    }
}

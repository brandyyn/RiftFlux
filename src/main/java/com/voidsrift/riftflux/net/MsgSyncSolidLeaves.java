package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Syncs Magic Powder solid leaves: a whole chunk when a player starts watching it, or one block when toggled. */
public final class MsgSyncSolidLeaves implements IMessage {
    private boolean fullChunk, solid;
    private int dimensionId, chunkX, chunkZ;
    private int[] coordinates;

    public MsgSyncSolidLeaves() {}

    private MsgSyncSolidLeaves(boolean fullChunk, boolean solid, int dimensionId, int chunkX, int chunkZ,
            int[] coordinates) {
        this.fullChunk = fullChunk;
        this.solid = solid;
        this.dimensionId = dimensionId;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.coordinates = coordinates;
    }

    public static MsgSyncSolidLeaves chunk(int dimension, int chunkX, int chunkZ, int[] coordinates) {
        return new MsgSyncSolidLeaves(true, true, dimension, chunkX, chunkZ, coordinates);
    }

    public static MsgSyncSolidLeaves delta(int dimension, int x, int y, int z, boolean solid) {
        return new MsgSyncSolidLeaves(false, solid, dimension, x >> 4, z >> 4, new int[]{x, y, z});
    }

    @Override public void fromBytes(ByteBuf buffer) {
        fullChunk = buffer.readBoolean();
        solid = buffer.readBoolean();
        dimensionId = buffer.readInt();
        chunkX = buffer.readInt();
        chunkZ = buffer.readInt();
        // Bounded by the readable bytes so a malformed length cannot allocate a huge array.
        int length = Math.min(Math.max(0, buffer.readInt()), buffer.readableBytes() / 4);
        coordinates = new int[length];
        for (int i = 0; i < length; i++) coordinates[i] = buffer.readInt();
    }

    @Override public void toBytes(ByteBuf buffer) {
        buffer.writeBoolean(fullChunk);
        buffer.writeBoolean(solid);
        buffer.writeInt(dimensionId);
        buffer.writeInt(chunkX);
        buffer.writeInt(chunkZ);
        buffer.writeInt(coordinates.length);
        for (int value : coordinates) buffer.writeInt(value);
    }

    public static final class Handler implements IMessageHandler<MsgSyncSolidLeaves, IMessage> {
        @Override public IMessage onMessage(MsgSyncSolidLeaves message, MessageContext context) {
            riftflux.proxy.applySolidLeavesSync(message.fullChunk, message.solid, message.dimensionId,
                    message.chunkX, message.chunkZ, message.coordinates);
            return null;
        }
    }
}

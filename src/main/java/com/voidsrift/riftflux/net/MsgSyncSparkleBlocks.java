package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class MsgSyncSparkleBlocks implements IMessage {
    private boolean fullChunk, enabled;
    private int dimensionId, chunkX, chunkZ;
    private int[] coordinates, tintCoordinates, seedCoordinates;

    public MsgSyncSparkleBlocks() {}

    private MsgSyncSparkleBlocks(boolean fullChunk, boolean enabled, int dimensionId, int chunkX, int chunkZ,
            int[] coordinates, int[] tintCoordinates, int[] seedCoordinates) {
        this.fullChunk = fullChunk; this.enabled = enabled; this.dimensionId = dimensionId;
        this.chunkX = chunkX; this.chunkZ = chunkZ;
        this.coordinates = coordinates == null ? new int[0] : coordinates;
        this.tintCoordinates = tintCoordinates == null ? new int[0] : tintCoordinates;
        this.seedCoordinates = seedCoordinates == null ? new int[0] : seedCoordinates;
    }

    public static MsgSyncSparkleBlocks chunk(int dimension, int chunkX, int chunkZ, int[] blocks, int[] tints,
            int[] seeds) {
        return new MsgSyncSparkleBlocks(true, true, dimension, chunkX, chunkZ, blocks, tints, seeds);
    }

    public static MsgSyncSparkleBlocks delta(int dimension, int x, int y, int z, boolean enabled, int visualSeed) {
        return new MsgSyncSparkleBlocks(false, enabled, dimension, x >> 4, z >> 4,
                new int[]{x, y, z}, null, new int[]{x, y, z, visualSeed});
    }

    public static MsgSyncSparkleBlocks tint(int dimension, int x, int y, int z, int color) {
        return new MsgSyncSparkleBlocks(false, true, dimension, x >> 4, z >> 4,
                null, new int[]{x, y, z, color}, null);
    }

    @Override public void fromBytes(ByteBuf buffer) {
        fullChunk = buffer.readBoolean(); enabled = buffer.readBoolean(); dimensionId = buffer.readInt();
        chunkX = buffer.readInt(); chunkZ = buffer.readInt(); coordinates = read(buffer);
        tintCoordinates = read(buffer); seedCoordinates = read(buffer);
    }

    @Override public void toBytes(ByteBuf buffer) {
        buffer.writeBoolean(fullChunk); buffer.writeBoolean(enabled); buffer.writeInt(dimensionId);
        buffer.writeInt(chunkX); buffer.writeInt(chunkZ); write(buffer, coordinates);
        write(buffer, tintCoordinates); write(buffer, seedCoordinates);
    }

    private static int[] read(ByteBuf buffer) {
        int length = Math.min(Math.max(0, buffer.readInt()), Math.min(buffer.readableBytes() / 4, 262144));
        int[] values = new int[length]; for (int i = 0; i < length; i++) values[i] = buffer.readInt(); return values;
    }

    private static void write(ByteBuf buffer, int[] values) {
        int length = values == null ? 0 : values.length; buffer.writeInt(length);
        for (int i = 0; i < length; i++) buffer.writeInt(values[i]);
    }

    public static final class Handler implements IMessageHandler<MsgSyncSparkleBlocks, IMessage> {
        @Override public IMessage onMessage(MsgSyncSparkleBlocks message, MessageContext context) {
            if (riftflux.proxy != null) riftflux.proxy.applySparkleBlockSync(message.fullChunk, message.dimensionId,
                    message.chunkX, message.chunkZ, message.enabled, message.coordinates,
                    message.tintCoordinates, message.seedCoordinates);
            return null;
        }
    }
}

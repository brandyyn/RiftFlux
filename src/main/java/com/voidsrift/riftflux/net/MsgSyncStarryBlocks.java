package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class MsgSyncStarryBlocks implements IMessage {
    private static final int MAX_COORDINATE_INTS = 16 * 16 * 256 * 4;

    private boolean fullChunk;
    private boolean enabled;
    private int dimensionId;
    private int chunkX;
    private int chunkZ;
    private int[] coordinates;
    private int[] tintCoordinates;

    public MsgSyncStarryBlocks() {
    }

    private MsgSyncStarryBlocks(
            boolean fullChunk,
            boolean enabled,
            int dimensionId,
            int chunkX,
            int chunkZ,
            int[] coordinates,
            int[] tintCoordinates
    ) {
        this.fullChunk = fullChunk;
        this.enabled = enabled;
        this.dimensionId = dimensionId;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.coordinates = coordinates == null ? new int[0] : coordinates;
        this.tintCoordinates = tintCoordinates == null ? new int[0] : tintCoordinates;
    }

    public static MsgSyncStarryBlocks chunk(
            int dimensionId,
            int chunkX,
            int chunkZ,
            int[] coordinates,
            int[] tintCoordinates
    ) {
        return new MsgSyncStarryBlocks(
                true, true, dimensionId, chunkX, chunkZ, coordinates, tintCoordinates
        );
    }

    public static MsgSyncStarryBlocks delta(int dimensionId, int x, int y, int z, boolean enabled) {
        return new MsgSyncStarryBlocks(
                false, enabled, dimensionId, x >> 4, z >> 4, new int[]{x, y, z}, new int[0]
        );
    }

    public static MsgSyncStarryBlocks tint(int dimensionId, int x, int y, int z, int color) {
        return new MsgSyncStarryBlocks(
                false, true, dimensionId, x >> 4, z >> 4, new int[0], new int[]{x, y, z, color}
        );
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.fullChunk = buffer.readBoolean();
        this.enabled = buffer.readBoolean();
        this.dimensionId = buffer.readInt();
        this.chunkX = buffer.readInt();
        this.chunkZ = buffer.readInt();
        int declaredLength = Math.max(0, buffer.readInt());
        int readableLength = Math.min(declaredLength, buffer.readableBytes() / 4);
        int storedLength = Math.min(readableLength, MAX_COORDINATE_INTS);
        this.coordinates = new int[storedLength];
        for (int i = 0; i < readableLength; i++) {
            int coordinate = buffer.readInt();
            if (i < storedLength) {
                this.coordinates[i] = coordinate;
            }
        }
        this.tintCoordinates = readIntArray(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeBoolean(this.fullChunk);
        buffer.writeBoolean(this.enabled);
        buffer.writeInt(this.dimensionId);
        buffer.writeInt(this.chunkX);
        buffer.writeInt(this.chunkZ);
        int length = this.coordinates == null ? 0 : this.coordinates.length;
        buffer.writeInt(length);
        for (int i = 0; i < length; i++) {
            buffer.writeInt(this.coordinates[i]);
        }
        writeIntArray(buffer, this.tintCoordinates);
    }

    public static final class Handler implements IMessageHandler<MsgSyncStarryBlocks, IMessage> {
        @Override
        public IMessage onMessage(MsgSyncStarryBlocks message, MessageContext context) {
            if (riftflux.proxy != null) {
                riftflux.proxy.applyStarryBlockSync(
                        message.fullChunk,
                        message.dimensionId,
                        message.chunkX,
                        message.chunkZ,
                        message.enabled,
                        message.coordinates,
                        message.tintCoordinates
                );
            }
            return null;
        }
    }

    private static int[] readIntArray(ByteBuf buffer) {
        if (buffer.readableBytes() < 4) {
            return new int[0];
        }
        int declaredLength = Math.max(0, buffer.readInt());
        int readableLength = Math.min(declaredLength, buffer.readableBytes() / 4);
        int storedLength = Math.min(readableLength, MAX_COORDINATE_INTS);
        int[] values = new int[storedLength];
        for (int i = 0; i < readableLength; i++) {
            int value = buffer.readInt();
            if (i < storedLength) {
                values[i] = value;
            }
        }
        return values;
    }

    private static void writeIntArray(ByteBuf buffer, int[] values) {
        int length = values == null ? 0 : values.length;
        buffer.writeInt(length);
        for (int i = 0; i < length; i++) {
            buffer.writeInt(values[i]);
        }
    }
}

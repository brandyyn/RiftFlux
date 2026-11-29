package com.voidsrift.riftflux.wetbeds;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to client: wet bed head positions (packed) and the world total time each dries at, for the receiver's current
 * dimension. {@code replace} sends the whole dimension (join, dimension change); otherwise entries are added or
 * extended.
 */
public final class MsgWetBeds implements IMessage {
    private static final int MAX_ENTRIES = 4096;

    boolean replace;
    long[] keys;
    long[] until;

    public MsgWetBeds() {
    }

    MsgWetBeds(boolean replace, long[] keys, long[] until) {
        this.replace = replace;
        this.keys = keys;
        this.until = until;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        int count = Math.min(keys.length, MAX_ENTRIES);
        buf.writeBoolean(replace);
        buf.writeShort(count);
        for (int i = 0; i < count; i++) {
            buf.writeLong(keys[i]);
            buf.writeLong(until[i]);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        replace = buf.readBoolean();
        int count = buf.readUnsignedShort();
        if (count > MAX_ENTRIES) {
            throw new IllegalArgumentException("Too many wet beds: " + count);
        }
        keys = new long[count];
        until = new long[count];
        for (int i = 0; i < count; i++) {
            keys[i] = buf.readLong();
            until[i] = buf.readLong();
        }
    }

    public static final class Handler implements IMessageHandler<MsgWetBeds, IMessage> {
        @Override
        public IMessage onMessage(final MsgWetBeds message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    com.voidsrift.riftflux.wetbeds.client.WetBedsClient.apply(message.replace, message.keys, message.until);
                }
            });
            return null;
        }
    }
}

package com.voidsrift.riftflux.starsofdeath;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import com.voidsrift.riftflux.starsofdeath.client.StarsOfDeathClientState;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

/**
 * Server to client: the receiving player's complete death histories per dimension, newest first. Replaces the
 * client's copy.
 */
public final class MsgSyncDeathStars implements IMessage {
    /** Matches the MaxOldStars range plus the latest star. */
    private static final int MAX_STARS = 33;
    private static final int MAX_DIMENSIONS = 1024;

    private Int2ObjectOpenHashMap<DeathStar[]> stars;

    public MsgSyncDeathStars() {
    }

    MsgSyncDeathStars(Int2ObjectOpenHashMap<DeathStar[]> stars) {
        this.stars = stars;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        if (stars.size() > MAX_DIMENSIONS) {
            throw new IllegalStateException("Too many death star dimensions: " + stars.size());
        }
        buf.writeShort(stars.size());
        ObjectIterator<Int2ObjectMap.Entry<DeathStar[]>> iterator = stars.int2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Int2ObjectMap.Entry<DeathStar[]> entry = iterator.next();
            DeathStar[] dimensionStars = entry.getValue();
            int count = Math.min(dimensionStars.length, MAX_STARS);
            buf.writeInt(entry.getIntKey());
            buf.writeByte(count);
            for (int i = 0; i < count; i++) {
                dimensionStars[i].write(buf);
            }
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int dimensions = buf.readUnsignedShort();
        if (dimensions > MAX_DIMENSIONS) {
            throw new IllegalArgumentException("Too many death star dimensions: " + dimensions);
        }
        stars = new Int2ObjectOpenHashMap<DeathStar[]>(dimensions);
        for (int d = 0; d < dimensions; d++) {
            int dimension = buf.readInt();
            int count = buf.readUnsignedByte();
            if (count > MAX_STARS) {
                throw new IllegalArgumentException("Too many death stars: " + count);
            }
            DeathStar[] dimensionStars = new DeathStar[count];
            for (int i = 0; i < count; i++) {
                dimensionStars[i] = DeathStar.read(buf);
            }
            stars.put(dimension, dimensionStars);
        }
    }

    public static final class Handler implements IMessageHandler<MsgSyncDeathStars, IMessage> {
        @Override
        public IMessage onMessage(MsgSyncDeathStars message, MessageContext context) {
            final Int2ObjectOpenHashMap<DeathStar[]> stars = message.stars;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    StarsOfDeathClientState.set(stars);
                }
            });
            return null;
        }
    }
}

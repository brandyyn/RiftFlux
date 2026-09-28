package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: one burst of a 1.2.5 More Creeps particle effect (see {@link CreepsEffects}). */
public class MessageCreepsEffect implements IMessage {
    private int effect;
    private double x;
    private double y;
    private double z;
    private float vx;
    private float vy;
    private float vz;
    private int part;
    private float scale;
    private int count;
    private float spread;
    private float jitter;

    public MessageCreepsEffect() {
    }

    public MessageCreepsEffect(CreepsEffects.Effect effect, double x, double y, double z, double vx, double vy, double vz,
                               int part, float scale, int count, float spread, float jitter) {
        this.effect = effect.ordinal();
        this.x = x;
        this.y = y;
        this.z = z;
        this.vx = (float) vx;
        this.vy = (float) vy;
        this.vz = (float) vz;
        this.part = part;
        this.scale = scale;
        this.count = count;
        this.spread = spread;
        this.jitter = jitter;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        effect = buf.readUnsignedByte();
        x = buf.readDouble();
        y = buf.readDouble();
        z = buf.readDouble();
        vx = buf.readFloat();
        vy = buf.readFloat();
        vz = buf.readFloat();
        part = buf.readShort();
        scale = buf.readFloat();
        count = buf.readUnsignedShort();
        spread = buf.readFloat();
        jitter = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(effect);
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeFloat(vx);
        buf.writeFloat(vy);
        buf.writeFloat(vz);
        buf.writeShort(part);
        buf.writeFloat(scale);
        buf.writeShort(Math.min(count, 0xFFFF));
        buf.writeFloat(spread);
        buf.writeFloat(jitter);
    }

    public static class Handler implements IMessageHandler<MessageCreepsEffect, IMessage> {
        @Override
        public IMessage onMessage(final MessageCreepsEffect message, MessageContext ctx) {
            final CreepsEffects.Effect effect = CreepsEffects.Effect.byId(message.effect);
            if (effect == null) {
                return null;
            }
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.spawnEffectInClientWorld(effect, message.x, message.y, message.z,
                            message.vx, message.vy, message.vz, message.part, message.scale,
                            message.count, message.spread, message.jitter);
                }
            });
            return null;
        }
    }
}

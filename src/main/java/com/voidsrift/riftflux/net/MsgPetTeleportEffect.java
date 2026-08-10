package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.client.PetTeleportEffectRenderer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;

public final class MsgPetTeleportEffect implements IMessage {
    private int entityId;
    private int dimension;
    private double x;
    private double y;
    private double z;
    private float width;
    private float height;

    public MsgPetTeleportEffect() {
    }

    public MsgPetTeleportEffect(int entityId, int dimension, double x, double y, double z, float width, float height) {
        this.entityId = entityId;
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.width = width;
        this.height = height;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.dimension = buf.readInt();
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.width = buf.readFloat();
        this.height = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.dimension);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeFloat(this.width);
        buf.writeFloat(this.height);
    }

    public static final class Handler implements IMessageHandler<MsgPetTeleportEffect, IMessage> {
        @Override
        public IMessage onMessage(final MsgPetTeleportEffect message, MessageContext context) {
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    PetTeleportEffectRenderer.start(
                            message.entityId,
                            message.dimension,
                            message.x,
                            message.y,
                            message.z,
                            message.width,
                            message.height
                    );
                }
            });
            return null;
        }
    }
}

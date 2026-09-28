package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: sprays blood particles from an entity. */
public class MessageSendBloodEffect implements IMessage {
    private int entityId;

    public MessageSendBloodEffect() {
    }

    public MessageSendBloodEffect(int entityIdIn) {
        entityId = entityIdIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
    }

    public static class Handler implements IMessageHandler<MessageSendBloodEffect, IMessage> {
        @Override
        public IMessage onMessage(MessageSendBloodEffect message, MessageContext context) {
            final int entityId = message.entityId;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.spawnBlood(entityId);
                }
            });
            return null;
        }
    }
}

package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: opens the "name your creature" screen. */
public class MessageOpenGuiTamableEntityName implements IMessage {
    private int entityId;

    public MessageOpenGuiTamableEntityName() {
    }

    public MessageOpenGuiTamableEntityName(int entityIdIn) {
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

    public static class Handler implements IMessageHandler<MessageOpenGuiTamableEntityName, IMessage> {
        @Override
        public IMessage onMessage(MessageOpenGuiTamableEntityName message, MessageContext context) {
            final int entityId = message.entityId;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.openGuiTamableEntityName(entityId);
                }
            });
            return null;
        }
    }
}

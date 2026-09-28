package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: opens the tamed creature training screen. */
public class MessageOpenGuiTamableEntityTraining implements IMessage {
    private int entityId;

    public MessageOpenGuiTamableEntityTraining() {
    }

    public MessageOpenGuiTamableEntityTraining(int entityIdIn) {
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

    public static class Handler implements IMessageHandler<MessageOpenGuiTamableEntityTraining, IMessage> {
        @Override
        public IMessage onMessage(MessageOpenGuiTamableEntityTraining message, MessageContext context) {
            final int entityId = message.entityId;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.openGuiTamableEntityTraining(entityId);
                }
            });
            return null;
        }
    }
}

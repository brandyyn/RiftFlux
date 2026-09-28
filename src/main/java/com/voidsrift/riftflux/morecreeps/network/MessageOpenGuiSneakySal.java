package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: opens Sneaky Sal's shop and plays his greeting. */
public class MessageOpenGuiSneakySal implements IMessage {
    private int salEntityId;

    public MessageOpenGuiSneakySal() {
    }

    public MessageOpenGuiSneakySal(int salEntityIdIn) {
        salEntityId = salEntityIdIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(salEntityId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        salEntityId = buf.readInt();
    }

    public static class Handler implements IMessageHandler<MessageOpenGuiSneakySal, IMessage> {
        @Override
        public IMessage onMessage(MessageOpenGuiSneakySal message, MessageContext context) {
            final int entityId = message.salEntityId;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.openGuiSneakySal(entityId);
                }
            });
            return null;
        }
    }
}

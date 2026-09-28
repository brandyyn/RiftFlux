package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: mirrors the player's Lawyer From Hell fine. */
public class MessageSetLawyerFine implements IMessage {
    private int fineAmt;

    public MessageSetLawyerFine() {
    }

    public MessageSetLawyerFine(int fineAmtIn) {
        fineAmt = fineAmtIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(fineAmt);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        fineAmt = buf.readInt();
    }

    public static class Handler implements IMessageHandler<MessageSetLawyerFine, IMessage> {
        @Override
        public IMessage onMessage(MessageSetLawyerFine message, MessageContext context) {
            final int fine = message.fineAmt;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.setLawyerFine(fine);
                }
            });
            return null;
        }
    }
}

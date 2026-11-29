package com.voidsrift.riftflux.drawncarts.net;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: a cart was attached to an entity ({@code pullingId}) or detached ({@code -1}). */
public final class MsgUpdateDrawn implements IMessage {
    int pullingId;
    int cartId;

    public MsgUpdateDrawn() {
    }

    public MsgUpdateDrawn(int pullingId, int cartId) {
        this.pullingId = pullingId;
        this.cartId = cartId;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.pullingId);
        buf.writeInt(this.cartId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.pullingId = buf.readInt();
        this.cartId = buf.readInt();
    }

    public static final class Handler implements IMessageHandler<MsgUpdateDrawn, IMessage> {
        @Override
        public IMessage onMessage(final MsgUpdateDrawn message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    com.voidsrift.riftflux.drawncarts.client.DrawnCartsClient.applyUpdateDrawn(message.cartId, message.pullingId);
                }
            });
            return null;
        }
    }
}

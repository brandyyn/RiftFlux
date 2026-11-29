package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client opened the mirror's trophy list; the server replies with the collection. */
public final class MsgRequestLocalLooksTrophies implements IMessage {
    private boolean offhand;

    public MsgRequestLocalLooksTrophies() {
    }

    public MsgRequestLocalLooksTrophies(boolean offhand) {
        this.offhand = offhand;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.offhand = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.offhand);
    }

    public static final class Handler implements IMessageHandler<MsgRequestLocalLooksTrophies, IMessage> {
        @Override
        public IMessage onMessage(final MsgRequestLocalLooksTrophies message, MessageContext ctx) {
            if (message == null || ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    LocalLooksContent.sendTrophiesTo(player, message.offhand);
                }
            });
            return null;
        }
    }
}

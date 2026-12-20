package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.avatar.glider.GliderState;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class MsgGliderHover implements IMessage {
    private boolean hovering;

    public MsgGliderHover() {
    }

    public MsgGliderHover(boolean hovering) {
        this.hovering = hovering;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.hovering = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.hovering);
    }

    public static class Handler implements IMessageHandler<MsgGliderHover, IMessage> {
        @Override
        public IMessage onMessage(MsgGliderHover msg, MessageContext ctx) {
            if (msg == null || ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            final boolean hovering = msg.hovering;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    GliderState.setPlayerHovering(player.getCommandSenderName(), hovering);
                }
            });
            return null;
        }
    }
}

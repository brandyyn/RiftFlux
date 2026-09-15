package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.chatbubbles.ChatBubbleColorManager;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class MsgSetChatBubbleTextColor implements IMessage {
    private boolean hasColor;
    private int color;

    public MsgSetChatBubbleTextColor() {
    }

    public MsgSetChatBubbleTextColor(boolean hasColor, int color) {
        this.hasColor = hasColor;
        this.color = color & 0xFFFFFF;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        hasColor = buf.readBoolean();
        color = buf.readInt() & 0xFFFFFF;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(hasColor);
        buf.writeInt(color & 0xFFFFFF);
    }

    public static class Handler implements IMessageHandler<MsgSetChatBubbleTextColor, IMessage> {
        @Override
        public IMessage onMessage(MsgSetChatBubbleTextColor message, MessageContext ctx) {
            if (message == null || ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            final boolean hasColor = message.hasColor;
            final int color = message.color;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (hasColor) {
                        ChatBubbleColorManager.setServerTextColor(player, color);
                    } else {
                        ChatBubbleColorManager.clearServerTextColor(player);
                    }
                }
            });
            return null;
        }
    }
}

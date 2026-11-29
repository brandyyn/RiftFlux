package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.minecart.pattern.ContainerPatternPress;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client to server: the pattern chosen in the Pattern Press screen. */
public class MsgPatternChoice implements IMessage {
    private String pattern;

    public MsgPatternChoice() {
    }

    public MsgPatternChoice(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, pattern == null ? "" : pattern);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        pattern = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<MsgPatternChoice, IMessage> {
        @Override
        public IMessage onMessage(MsgPatternChoice message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            // Patterns come from the client's resource packs, so the server can only check the name is sane.
            final String pattern = ContainerPatternPress.sanitizePattern(message.pattern);
            if (player == null || pattern == null) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (player.openContainer instanceof ContainerPatternPress) {
                        ((ContainerPatternPress) player.openContainer).setPattern(pattern);
                    }
                }
            });
            return null;
        }
    }
}

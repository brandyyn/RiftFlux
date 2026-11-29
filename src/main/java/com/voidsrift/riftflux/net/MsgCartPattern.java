package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.mixinhooks.ICartPattern;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/** Server to client: a cart's pattern and paint, sent when a player starts tracking a painted cart and when it changes. */
public class MsgCartPattern implements IMessage {
    private int entityId;
    private int base;
    private int patternColor;
    private String pattern;

    public MsgCartPattern() {
    }

    public MsgCartPattern(int entityId, ICartPattern cartPattern) {
        this.entityId = entityId;
        this.base = cartPattern.riftflux$getPaint();
        this.patternColor = cartPattern.riftflux$getPatternColor();
        this.pattern = cartPattern.riftflux$getPattern();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeByte(base);
        buf.writeByte(patternColor);
        ByteBufUtils.writeUTF8String(buf, pattern == null ? "" : pattern);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        base = buf.readByte();
        patternColor = buf.readByte();
        pattern = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<MsgCartPattern, IMessage> {
        @Override
        public IMessage onMessage(final MsgCartPattern message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Minecraft mc = Minecraft.getMinecraft();
                    Entity entity = mc.theWorld == null ? null : mc.theWorld.getEntityByID(message.entityId);
                    if (entity instanceof ICartPattern) {
                        ((ICartPattern) entity).riftflux$setPattern(message.base, message.patternColor, message.pattern);
                    }
                }
            });
            return null;
        }
    }
}

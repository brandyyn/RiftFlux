package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.gui.PonyScreens;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: opens a pony screen ({@code EntityPony.SCREEN_COMMAND}, {@code SCREEN_TRAINING} or {@code SCREEN_NAME}). */
public class MessageOpenGuiPony implements IMessage {
    private int entityId;
    private int screen;

    public MessageOpenGuiPony() {
    }

    public MessageOpenGuiPony(int entityIdIn, int screenIn) {
        entityId = entityIdIn;
        screen = screenIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeByte(screen);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        screen = buf.readUnsignedByte();
    }

    public static class Handler implements IMessageHandler<MessageOpenGuiPony, IMessage> {
        @Override
        public IMessage onMessage(MessageOpenGuiPony message, MessageContext context) {
            final int entityId = message.entityId;
            final int screen = message.screen;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    PonyScreens.open(entityId, screen);
                }
            });
            return null;
        }
    }
}

package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.fishing.FishingServerController;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client request to retract; GUI requests remain subject to server config. */
public final class MsgFishingRetract implements IMessage {
    private boolean guiOpen;

    public MsgFishingRetract() {
        this(true);
    }

    public MsgFishingRetract(boolean guiOpen) {
        this.guiOpen = guiOpen;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.guiOpen = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.guiOpen);
    }

    public static final class Handler implements IMessageHandler<MsgFishingRetract, IMessage> {
        @Override
        public IMessage onMessage(MsgFishingRetract message, MessageContext context) {
            if (context != null && context.getServerHandler() != null) {
                EntityPlayerMP player = context.getServerHandler().playerEntity;
                if (message != null && message.guiOpen) {
                    FishingServerController.retract(player);
                } else {
                    FishingServerController.retractAll(player);
                }
            }
            return null;
        }
    }
}

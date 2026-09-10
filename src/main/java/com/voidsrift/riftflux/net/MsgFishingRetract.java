package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.fishing.FishingServerController;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client report that a GUI opened; the server decides whether the hook retracts. */
public final class MsgFishingRetract implements IMessage {
    public MsgFishingRetract() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static final class Handler implements IMessageHandler<MsgFishingRetract, IMessage> {
        @Override
        public IMessage onMessage(MsgFishingRetract message, MessageContext context) {
            if (context != null && context.getServerHandler() != null) {
                EntityPlayerMP player = context.getServerHandler().playerEntity;
                FishingServerController.retract(player);
            }
            return null;
        }
    }
}

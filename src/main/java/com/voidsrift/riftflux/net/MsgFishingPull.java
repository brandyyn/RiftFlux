package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.fishing.FishingServerController;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client release of the charge bar while one or more hooks are attached. */
public final class MsgFishingPull implements IMessage {
    private float charge;

    public MsgFishingPull() {
    }

    public MsgFishingPull(float charge) {
        this.charge = charge;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.charge = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(this.charge);
    }

    public static final class Handler implements IMessageHandler<MsgFishingPull, IMessage> {
        @Override
        public IMessage onMessage(MsgFishingPull message, MessageContext context) {
            if (message != null && context != null && context.getServerHandler() != null) {
                EntityPlayerMP player = context.getServerHandler().playerEntity;
                FishingServerController.queuePull(player, message.charge);
            }
            return null;
        }
    }
}

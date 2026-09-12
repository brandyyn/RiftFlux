package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.fishing.FishingServerController;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client release of the charge-cast bar, expressed as a normalized close-to-far value. */
public final class MsgFishingCast implements IMessage {
    private float charge;

    public MsgFishingCast() {
    }

    public MsgFishingCast(float charge) {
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

    public static final class Handler implements IMessageHandler<MsgFishingCast, IMessage> {
        @Override
        public IMessage onMessage(MsgFishingCast message, MessageContext context) {
            if (message != null && context != null && context.getServerHandler() != null) {
                EntityPlayerMP player = context.getServerHandler().playerEntity;
                FishingServerController.queueCast(player, message.charge);
            }
            return null;
        }
    }
}

package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.CreepsPlayerData;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client to server: the player's jump key state, used to steer jumping mounts. */
public class MessageSetJumping implements IMessage {
    private boolean jumping;

    public MessageSetJumping() {
    }

    public MessageSetJumping(boolean jumpingIn) {
        jumping = jumpingIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(jumping);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        jumping = buf.readBoolean();
    }

    public static class Handler implements IMessageHandler<MessageSetJumping, IMessage> {
        @Override
        public IMessage onMessage(MessageSetJumping message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final boolean jumping = message.jumping;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsPlayerData.get(player).setJumping(jumping);
                }
            });
            return null;
        }
    }
}

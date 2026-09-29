package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.CreepsPlayerData;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client to server: the player's jump and sprint key states, used to steer mounts. */
public class MessageSetJumping implements IMessage {
    private boolean jumping;
    private boolean sprinting;

    public MessageSetJumping() {
    }

    public MessageSetJumping(boolean jumpingIn, boolean sprintingIn) {
        jumping = jumpingIn;
        sprinting = sprintingIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(jumping);
        buf.writeBoolean(sprinting);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        jumping = buf.readBoolean();
        sprinting = buf.readBoolean();
    }

    public static class Handler implements IMessageHandler<MessageSetJumping, IMessage> {
        @Override
        public IMessage onMessage(MessageSetJumping message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final boolean jumping = message.jumping;
            final boolean sprinting = message.sprinting;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsPlayerData data = CreepsPlayerData.get(player);
                    data.setJumping(jumping);
                    data.setSprinting(sprinting);
                }
            });
            return null;
        }
    }
}

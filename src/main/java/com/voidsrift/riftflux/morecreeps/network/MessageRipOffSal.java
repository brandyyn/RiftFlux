package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntitySneakySal;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client to server: the player tries to rip off Sneaky Sal from his shop screen. */
public class MessageRipOffSal implements IMessage {
    private int entityId;

    public MessageRipOffSal() {
    }

    public MessageRipOffSal(int entityIdIn) {
        entityId = entityIdIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
    }

    public static class Handler implements IMessageHandler<MessageRipOffSal, IMessage> {
        @Override
        public IMessage onMessage(MessageRipOffSal message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntitySneakySal && MessageBuyItemFromSal.isNearSal(player, entity)) {
                        ((EntitySneakySal) entity).ripOff(player);
                    }
                }
            });
            return null;
        }
    }
}

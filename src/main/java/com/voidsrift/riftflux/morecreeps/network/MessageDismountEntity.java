package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Both directions: a creep riding a player gets off. The client asks the server when the player shakes off a
 * Bubble Scum; the server tells clients whenever a creep dismounts so the local rider state follows.
 */
public class MessageDismountEntity implements IMessage {
    private int entityId;

    public MessageDismountEntity() {
    }

    public MessageDismountEntity(int entityIdIn) {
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

    public static class ServerHandler implements IMessageHandler<MessageDismountEntity, IMessage> {
        @Override
        public IMessage onMessage(MessageDismountEntity message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    // 1.12.2 checked player.isPassenger(creep); stacked riders sit on the player's rider chain.
                    if (entity instanceof EntityCreepBase && ((EntityCreepBase) entity).isRidingStackOf(player)) {
                        ((EntityCreepBase) entity).dismountRidingEntity();
                    }
                }
            });
            return null;
        }
    }

    public static class ClientHandler implements IMessageHandler<MessageDismountEntity, IMessage> {
        @Override
        public IMessage onMessage(MessageDismountEntity message, MessageContext context) {
            final int entityId = message.entityId;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.dismountFromLocalPlayer(entityId);
                }
            });
            return null;
        }
    }
}

package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

/** Client to server: switches an owned creature between stay (0), wander (1) and follow/fight (2). */
public class MessageSetEntityWanderState implements IMessage {
    private int entityId;
    private int wanderState;

    public MessageSetEntityWanderState() {
    }

    public MessageSetEntityWanderState(int entityIdIn, int wanderStateIn) {
        entityId = entityIdIn;
        wanderState = wanderStateIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeShort(wanderState);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        wanderState = buf.readShort();
    }

    public static class Handler implements IMessageHandler<MessageSetEntityWanderState, IMessage> {
        @Override
        public IMessage onMessage(MessageSetEntityWanderState message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            final int wanderState = message.wanderState;
            // Only the three states the AI understands; 1.12.2 stored any value it received.
            if (wanderState < 0 || wanderState > 2) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntityCreepBaseOwnable) {
                        EntityCreepBaseOwnable creep = (EntityCreepBaseOwnable) entity;
                        if (creep.isPlayerOwner(player) && wanderState >= 0 && wanderState <= 2
                                && player.getDistanceSqToEntity(creep) < 64.0D * 64.0D) {
                            creep.setWanderState(wanderState);
                            player.addChatMessage(new ChatComponentTranslation(
                                    "entity.morecreeps.wanderstate." + wanderState, creep.getCommandSenderName()));
                        }
                    }
                }
            });
            return null;
        }
    }
}

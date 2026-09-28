package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntityPony;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Client to server: one Pony training lesson ({@code EntityPony.SKILL_*}). The server checks ownership, distance,
 * the pony level requirement and the two experience levels the lesson costs.
 */
public class MessagePonyTrain implements IMessage {
    private int entityId;
    private int skill;

    public MessagePonyTrain() {
    }

    public MessagePonyTrain(int entityIdIn, int skillIn) {
        entityId = entityIdIn;
        skill = skillIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeByte(skill);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        skill = buf.readUnsignedByte();
    }

    public static class Handler implements IMessageHandler<MessagePonyTrain, IMessage> {
        @Override
        public IMessage onMessage(MessagePonyTrain message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            final int skill = message.skill;
            if (skill < EntityPony.SKILL_ATTACK || skill > EntityPony.SKILL_SPEED) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntityPony && ((EntityPony) entity).canPlayerCommand(player)) {
                        ((EntityPony) entity).train(player, skill);
                    }
                }
            });
            return null;
        }
    }
}

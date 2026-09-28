package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client to server: renames a tamed creature the sender owns. */
public class MessageChangeTamedEntityName implements IMessage {
    /** The name screens cap input at 31 characters; longer packets are rejected. */
    public static final int MAX_NAME_LENGTH = 31;

    private int entityId;
    private String name;

    public MessageChangeTamedEntityName() {
    }

    public MessageChangeTamedEntityName(int entityIdIn, String nameIn) {
        entityId = entityIdIn;
        name = nameIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        ByteBufUtils.writeUTF8String(buf, name == null ? "" : name);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        name = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<MessageChangeTamedEntityName, IMessage> {
        @Override
        public IMessage onMessage(MessageChangeTamedEntityName message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            final String name = message.name;
            if (name == null || name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntityCreepBaseOwnable) {
                        EntityCreepBaseOwnable creep = (EntityCreepBaseOwnable) entity;
                        if (creep.isPlayerOwner(player)) {
                            creep.setCustomNameTag(name);
                        }
                    }
                }
            });
            return null;
        }
    }
}

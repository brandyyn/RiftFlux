package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.command.MoreCreepsCommand;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Client to server: levels an owned tamed creature to its maximum level. Operator-only (permission level 2),
 * as in 1.12.2 where the client {@code /levelupcreature} command sent it; the RiftFlux port also offers the
 * server-side {@code /riftflux morecreeps levelup} command.
 */
public class MessageLevelUpTamedEntity implements IMessage {
    private int entityId;

    public MessageLevelUpTamedEntity() {
    }

    public MessageLevelUpTamedEntity(int entityIdIn) {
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

    public static class Handler implements IMessageHandler<MessageLevelUpTamedEntity, IMessage> {
        @Override
        public IMessage onMessage(MessageLevelUpTamedEntity message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (!player.canCommandSenderUseCommand(2, "levelupcreature")) {
                        return;
                    }
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntityCreepBaseOwnable) {
                        EntityCreepBaseOwnable creep = (EntityCreepBaseOwnable) entity;
                        if (creep.isPlayerOwner(player)) {
                            MoreCreepsCommand.levelUpToMax(creep);
                        }
                    }
                }
            });
            return null;
        }
    }
}

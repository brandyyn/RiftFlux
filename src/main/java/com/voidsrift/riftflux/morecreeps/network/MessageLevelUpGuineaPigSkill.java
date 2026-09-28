package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntityGuineaPig;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;

/** Client to server: trains one guinea pig skill for five wheat. */
public class MessageLevelUpGuineaPigSkill implements IMessage {
    private int entityId;
    private String skill;

    public MessageLevelUpGuineaPigSkill() {
    }

    public MessageLevelUpGuineaPigSkill(int entityIdIn, String skillIn) {
        entityId = entityIdIn;
        skill = skillIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        ByteBufUtils.writeUTF8String(buf, skill);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        skill = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<MessageLevelUpGuineaPigSkill, IMessage> {
        @Override
        public IMessage onMessage(MessageLevelUpGuineaPigSkill message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            final String skill = message.skill;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntityGuineaPig) {
                        EntityGuineaPig guineaPig = (EntityGuineaPig) entity;
                        if (guineaPig.isPlayerOwner(player) && guineaPig.canLevelSkill(skill)
                                && InventoryHelper.takeItem(player.inventory, Items.wheat, 5)) {
                            guineaPig.levelUpSkill(skill);
                        }
                    }
                }
            });
            return null;
        }
    }
}

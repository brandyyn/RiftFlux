package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntityHotdog;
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

/** Client to server: trains one hotdog skill for five bones. */
public class MessageLevelUpHotdogSkill implements IMessage {
    private int entityId;
    private String skill;

    public MessageLevelUpHotdogSkill() {
    }

    public MessageLevelUpHotdogSkill(int entityIdIn, String skillIn) {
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

    public static class Handler implements IMessageHandler<MessageLevelUpHotdogSkill, IMessage> {
        @Override
        public IMessage onMessage(MessageLevelUpHotdogSkill message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            final String skill = message.skill;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntityHotdog) {
                        EntityHotdog hotdog = (EntityHotdog) entity;
                        if (hotdog.isPlayerOwner(player) && hotdog.canLevelSkill(skill)
                                && InventoryHelper.takeItem(player.inventory, Items.bone, 5)) {
                            hotdog.levelUpSkill(skill);
                        }
                    }
                }
            });
            return null;
        }
    }
}

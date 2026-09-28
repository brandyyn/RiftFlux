package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntityPony;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Client to server: a Pony command center or name screen button (save name, fight, stay, wander; see
 * {@code EntityPony.COMMAND_*}). Only the owner within 32 blocks may command the pony.
 */
public class MessagePonyCommand implements IMessage {
    private int entityId;
    private int command;
    private String name;

    public MessagePonyCommand() {
    }

    public MessagePonyCommand(int entityIdIn, int commandIn, String nameIn) {
        entityId = entityIdIn;
        command = commandIn;
        name = nameIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeByte(command);
        ByteBufUtils.writeUTF8String(buf, name == null ? "" : name);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        command = buf.readUnsignedByte();
        name = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<MessagePonyCommand, IMessage> {
        @Override
        public IMessage onMessage(MessagePonyCommand message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            final int command = message.command;
            final String name = message.name;
            if (command < EntityPony.COMMAND_SAVE || command > EntityPony.COMMAND_WANDER
                    || name == null || name.length() > MessageChangeTamedEntityName.MAX_NAME_LENGTH) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntityPony && ((EntityPony) entity).canPlayerCommand(player)) {
                        ((EntityPony) entity).applyCommand(player, command, name);
                    }
                }
            });
            return null;
        }
    }
}

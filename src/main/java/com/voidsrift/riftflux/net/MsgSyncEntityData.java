package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class MsgSyncEntityData implements IMessage {
    private int entityId;
    private NBTTagCompound tag;

    public MsgSyncEntityData() {
    }

    public MsgSyncEntityData(int entityId, NBTTagCompound tag) {
        this.entityId = entityId;
        this.tag = tag;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.tag = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        ByteBufUtils.writeTag(buf, this.tag);
    }

    public static class Handler implements IMessageHandler<MsgSyncEntityData, IMessage> {
        @Override
        public IMessage onMessage(MsgSyncEntityData message, MessageContext ctx) {
            final int entityId = message.entityId;
            final NBTTagCompound tag = message.tag == null
                    ? null
                    : (NBTTagCompound) message.tag.copy();
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc == null || mc.theWorld == null || tag == null) {
                        return;
                    }
                    World world = mc.theWorld;
                    Entity entity = world.getEntityByID(entityId);
                    if (entity instanceof IEntitySyncData) {
                        ((IEntitySyncData) entity).rf$readSyncData(tag);
                    }
                }
            });
            return null;
        }
    }
}

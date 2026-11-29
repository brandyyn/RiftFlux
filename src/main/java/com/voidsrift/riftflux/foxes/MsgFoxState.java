package com.voidsrift.riftflux.foxes;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/** Fox type, pose flags and experience; sent to trackers at most once per tick, and only after a change. */
public final class MsgFoxState implements IMessage {
    private int entityId;
    private int type;
    private int flags;
    private float experience;

    public MsgFoxState() {
    }

    MsgFoxState(EntityFox fox) {
        this.entityId = fox.getEntityId();
        this.type = fox.getFoxType();
        this.flags = fox.getFoxFlags();
        this.experience = fox.getExperience();
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.type = buf.readUnsignedByte();
        this.flags = buf.readUnsignedByte();
        this.experience = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeByte(this.type);
        buf.writeByte(this.flags);
        buf.writeFloat(this.experience);
    }

    public static final class Handler implements IMessageHandler<MsgFoxState, IMessage> {
        @Override
        public IMessage onMessage(final MsgFoxState message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (Minecraft.getMinecraft().theWorld == null) {
                        return;
                    }
                    Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(message.entityId);
                    if (entity instanceof EntityFox) {
                        ((EntityFox) entity).applyState(message.type, message.flags, message.experience);
                    }
                }
            });
            return null;
        }
    }
}

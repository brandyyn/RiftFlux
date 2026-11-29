package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/**
 * Appearance values that vanilla entities have no DataWatcher slot for: a mooshroom's colour and a cat's collar
 * colour. Sent when a player starts tracking the entity and whenever the value changes.
 */
public final class MsgPetAppearance implements IMessage {
    public static final int MOOSHROOM = 0;
    public static final int CAT_COLLAR = 1;

    private int entityId;
    private int kind;
    private int value;

    public MsgPetAppearance() {
    }

    public MsgPetAppearance(int entityId, int kind, int value) {
        this.entityId = entityId;
        this.kind = kind;
        this.value = value;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        kind = buf.readUnsignedByte();
        value = buf.readUnsignedByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeByte(kind);
        buf.writeByte(value);
    }

    public static final class Handler implements IMessageHandler<MsgPetAppearance, IMessage> {
        @Override
        public IMessage onMessage(final MsgPetAppearance message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (Minecraft.getMinecraft().theWorld == null) return;
                    Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(message.entityId);
                    if (message.kind == MOOSHROOM && entity instanceof MooshroomVariant) {
                        ((MooshroomVariant) entity).riftflux$setMooshroomType(message.value);
                    } else if (message.kind == CAT_COLLAR && entity instanceof CatCollar) {
                        ((CatCollar) entity).riftflux$setCollarColor(message.value);
                    }
                }
            });
            return null;
        }
    }
}

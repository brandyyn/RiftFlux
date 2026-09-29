package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/** Server to client: the size scale of a living entity (shrink/grow rays, mob sizes); see {@code EntityScale}. */
public class MsgEntityScale implements IMessage {
    private int entityId;
    private float scale;

    public MsgEntityScale() {
    }

    public MsgEntityScale(int entityIdIn, float scaleIn) {
        entityId = entityIdIn;
        scale = scaleIn;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeFloat(scale);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        scale = buf.readFloat();
    }

    public static class Handler implements IMessageHandler<MsgEntityScale, IMessage> {
        @Override
        public IMessage onMessage(MsgEntityScale message, MessageContext context) {
            final int entityId = message.entityId;
            final float scale = message.scale;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Minecraft mc = Minecraft.getMinecraft();
                    Entity entity = mc.theWorld == null ? null : mc.theWorld.getEntityByID(entityId);
                    if (entity instanceof ICreepsScalable) {
                        ((ICreepsScalable) entity).riftflux$setCreepsScale(scale);
                    }
                }
            });
            return null;
        }
    }
}

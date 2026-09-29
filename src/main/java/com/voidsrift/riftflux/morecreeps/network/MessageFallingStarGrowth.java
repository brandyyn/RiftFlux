package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.nmccoy.legendgear.entity.EntityFallingStar;

/** Server to client: a LegendGear falling star grown by the grow ray (new size and restarted fade timer). */
public class MessageFallingStarGrowth implements IMessage {
    private int entityId;
    private float growth;
    private int dwindleTimer;

    public MessageFallingStarGrowth() {
    }

    public MessageFallingStarGrowth(EntityFallingStar star) {
        entityId = star.getEntityId();
        growth = star.getRiftFluxGrowth();
        dwindleTimer = star.dwindle_timer;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeFloat(growth);
        buf.writeInt(dwindleTimer);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        growth = buf.readFloat();
        dwindleTimer = buf.readInt();
    }

    public static class Handler implements IMessageHandler<MessageFallingStarGrowth, IMessage> {
        @Override
        public IMessage onMessage(MessageFallingStarGrowth message, MessageContext context) {
            final int entityId = message.entityId;
            final float growth = message.growth;
            final int dwindleTimer = message.dwindleTimer;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Minecraft mc = Minecraft.getMinecraft();
                    Entity entity = mc.theWorld == null ? null : mc.theWorld.getEntityByID(entityId);
                    if (entity instanceof EntityFallingStar) {
                        EntityFallingStar star = (EntityFallingStar) entity;
                        star.setRiftFluxGrowth(growth);
                        star.dwindle_timer = dwindleTimer;
                    }
                }
            });
            return null;
        }
    }
}

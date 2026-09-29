package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.combat.CenteredArrowState;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/** Sends the release-time centering settings to the client that fired an arrow. */
public final class MsgSyncArrowCentering implements IMessage {
    private int dimensionId;
    private int entityId;
    private boolean centered;
    private double renderDistance;

    public MsgSyncArrowCentering() {
    }

    public MsgSyncArrowCentering(int dimensionId, int entityId, boolean centered, double renderDistance) {
        this.dimensionId = dimensionId;
        this.entityId = entityId;
        this.centered = centered;
        this.renderDistance = renderDistance;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.dimensionId = buffer.readInt();
        this.entityId = buffer.readInt();
        this.centered = buffer.readBoolean();
        this.renderDistance = buffer.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.dimensionId);
        buffer.writeInt(this.entityId);
        buffer.writeBoolean(this.centered);
        buffer.writeDouble(this.renderDistance);
    }

    public static final class Handler implements IMessageHandler<MsgSyncArrowCentering, IMessage> {
        @Override
        public IMessage onMessage(final MsgSyncArrowCentering message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Minecraft minecraft = Minecraft.getMinecraft();
                    if (minecraft.theWorld == null
                            || minecraft.theWorld.provider.dimensionId != message.dimensionId) {
                        return;
                    }

                    Entity entity = minecraft.theWorld.getEntityByID(message.entityId);
                    if (entity instanceof CenteredArrowState) {
                        ((CenteredArrowState) entity).riftFlux$setCenteredByConfig(
                                message.centered,
                                message.renderDistance);
                    }
                }
            });
            return null;
        }
    }
}

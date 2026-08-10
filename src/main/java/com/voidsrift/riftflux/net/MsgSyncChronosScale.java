package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.chronos.ChronosClock;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

public final class MsgSyncChronosScale implements IMessage {
    private int dimensionId;
    private double effectiveScale;

    public MsgSyncChronosScale() {
    }

    public MsgSyncChronosScale(int dimensionId, double effectiveScale) {
        this.dimensionId = dimensionId;
        this.effectiveScale = effectiveScale;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        dimensionId = buf.readInt();
        effectiveScale = buf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(dimensionId);
        buf.writeDouble(effectiveScale);
    }

    public static final class Handler implements IMessageHandler<MsgSyncChronosScale, IMessage> {
        @Override
        public IMessage onMessage(final MsgSyncChronosScale message, MessageContext context) {
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    World world = Minecraft.getMinecraft().theWorld;
                    if (world != null && world.provider.dimensionId == message.dimensionId) {
                        ChronosClock.syncClientScale(world, message.effectiveScale);
                    }
                }
            });
            return null;
        }
    }
}

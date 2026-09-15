package com.voidsrift.riftflux.vortex.hexxitgear.network;

import com.voidsrift.riftflux.vortex.hexxitgear.HexxitGearContent;
import com.voidsrift.riftflux.vortex.hexxitgear.event.HexxitGearEvents;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public final class PacketActivateHexxitArmor implements IMessage,
        IMessageHandler<PacketActivateHexxitArmor, IMessage> {
    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    @Override
    public IMessage onMessage(PacketActivateHexxitArmor message, MessageContext ctx) {
        if (!HexxitGearContent.isEnabled() || ctx == null || ctx.getServerHandler() == null) {
            return null;
        }
        final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
        if (player != null) {
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (HexxitGearContent.isEnabled()) {
                        HexxitGearEvents.activateAbility(player);
                    }
                }
            });
        }
        return null;
    }
}

package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.compat.hats.HatsPetService;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public final class MsgPetRosterRequest implements IMessage {
    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static final class Handler implements IMessageHandler<MsgPetRosterRequest, IMessage> {
        @Override
        public IMessage onMessage(MsgPetRosterRequest message, MessageContext context) {
            if (context == null || context.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (RFNetwork.CH != null) {
                        RFNetwork.CH.sendTo(MsgPetRosterSync.forPlayer(player), player);
                    }
                    if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats")) {
                        HatsPetService.syncLoadedPets(player);
                    }
                }
            });
            return null;
        }
    }
}

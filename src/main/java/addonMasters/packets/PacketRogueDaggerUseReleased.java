package addonMasters.packets;

import addonMasters.RogueDaggerLunge;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Re-arms the next crouch-right-click after the client releases the button. */
public final class PacketRogueDaggerUseReleased implements IMessage {
    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static final class Handler implements IMessageHandler<PacketRogueDaggerUseReleased, IMessage> {
        @Override
        public IMessage onMessage(PacketRogueDaggerUseReleased message, MessageContext context) {
            if (context == null || !context.side.isServer()
                    || context.getServerHandler() == null
                    || context.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    RogueDaggerLunge.releaseSneakClick(player);
                }
            });
            return null;
        }
    }
}

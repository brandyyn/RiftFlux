/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 */
package rpgInventory.handlers.packets;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class PacketSyncBlockShield
implements IMessage {
    public boolean b;

    public PacketSyncBlockShield() {
    }

    public PacketSyncBlockShield(boolean b) {
        this.b = b;
    }

    public void fromBytes(ByteBuf buf) {
        this.b = buf.readBoolean();
    }

    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.b);
    }

    public static class HandlerSyncBlockShield
    implements IMessageHandler<PacketSyncBlockShield, IMessage> {
        public IMessage onMessage(PacketSyncBlockShield message, MessageContext ctx) {
            if (message == null || ctx == null || ctx.side == null || !ctx.side.isServer()
                    || ctx.getServerHandler() == null || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            final boolean blocking = message.b;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    PlayerRpgInventory inventory = PlayerRpgInventory.get((EntityPlayer) p);
                    if (inventory != null) {
                        inventory.setBlocking(blocking);
                    }
                }
            });
            return null;
        }
    }
}

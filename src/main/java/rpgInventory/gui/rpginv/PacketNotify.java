/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.ByteBufUtils
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 */
package rpgInventory.gui.rpginv;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class PacketNotify
implements IMessage {
    public String message;

    public PacketNotify() {
    }

    public PacketNotify(String message) {
        this.message = message;
    }

    public void fromBytes(ByteBuf buf) {
        this.message = ByteBufUtils.readUTF8String((ByteBuf)buf);
    }

    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String((ByteBuf)buf, (String)this.message);
    }

    public static class HandlerPacketNotify
    implements IMessageHandler<PacketNotify, IMessage> {
        public IMessage onMessage(PacketNotify message, MessageContext ctx) {
            if (message == null || ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
                    || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            final String text = message.message;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (p.worldObj != null && !p.worldObj.isRemote) {
                        p.addChatComponentMessage((IChatComponent)new ChatComponentText(text));
                    }
                }
            });
            return null;
        }
    }
}

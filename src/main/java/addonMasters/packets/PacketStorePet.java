/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 */
package addonMasters.packets;

import addonMasters.entity.IPet;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.packets.PacketHelper;

public class PacketStorePet
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerPacketStorePet
    implements IMessageHandler<PacketStorePet, IMessage> {
        public IMessage onMessage(PacketStorePet message, MessageContext ctx) {
            if (ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
                    || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    store(p);
                }
            });
            return null;
        }

        private static void store(EntityPlayerMP p) {
            IPet pet;
            PlayerRpgInventory inv = PlayerRpgInventory.get((EntityPlayer)p);
            if (IPet.playersWithActivePets.containsKey(p.getDisplayName()) && (pet = IPet.playersWithActivePets.get(p.getDisplayName()).getPet()) != null && !((EntityLiving)pet).isDead) {
                inv.setInventorySlotContents(6, pet.writePetToItemStack());
                IPet.playersWithActivePets.remove(p.getDisplayName());
                ((EntityLiving)pet).setDead();
                PacketHelper.syncOwnInventory(p, inv);
            }
        }
    }
}

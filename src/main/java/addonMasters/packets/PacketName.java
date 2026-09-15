/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.ByteBufUtils
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 */
package addonMasters.packets;

import addonMasters.entity.BeastMasterPet;
import addonMasters.entity.IPet;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class PacketName
implements IMessage {
    public String newName;

    public PacketName() {
    }

    public PacketName(String newName) {
        this.newName = newName;
    }

    public void fromBytes(ByteBuf buf) {
        this.newName = ByteBufUtils.readUTF8String((ByteBuf)buf);
    }

    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String((ByteBuf)buf, (String)this.newName);
    }

    public static class HandlerPacketName
    implements IMessageHandler<PacketName, IMessage> {
        public IMessage onMessage(PacketName message, MessageContext ctx) {
            if (message == null || ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
                    || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            final String newName = message.newName;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    rename(p, newName);
                }
            });
            return null;
        }

        private static void rename(EntityPlayerMP p, String newName) {
            ItemStack petCrystal = PlayerRpgInventory.get((EntityPlayer)p).getCrystal();
            BeastMasterPet thePet = null;
            if (IPet.playersWithActivePets.containsKey(p.getDisplayName())) {
                thePet = (BeastMasterPet)IPet.playersWithActivePets.get(p.getDisplayName()).getPet();
            }
            if (thePet != null && !((EntityLiving)thePet).isDead) {
                thePet.setName(newName);
            }
            petCrystal.getTagCompound().setString("PetName", newName);
            ((NBTTagCompound)petCrystal.getTagCompound().getTag("RPGPetInfo")).setString("Name", newName);
        }
    }
}

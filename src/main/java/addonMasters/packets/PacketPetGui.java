/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.ByteBufUtils
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 */
package addonMasters.packets;

import addonMasters.RpgMastersAddon;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class PacketPetGui
implements IMessage {
    public String name;
    public short level;
    public short hp;
    public short hpMax;
    public short atk;
    public int levelsLost;

    public PacketPetGui() {
    }

    public PacketPetGui(String petName, short petLevel, short currentHp, short hpmax, short atk, int playerLevelsLost) {
        this.name = petName;
        this.level = petLevel;
        this.hp = currentHp;
        this.hpMax = hpmax;
        this.atk = atk;
        this.levelsLost = playerLevelsLost;
    }

    public void fromBytes(ByteBuf buf) {
        this.level = buf.readShort();
        this.hp = buf.readShort();
        this.hpMax = buf.readShort();
        this.atk = buf.readShort();
        this.levelsLost = buf.readInt();
        this.name = ByteBufUtils.readUTF8String((ByteBuf)buf);
    }

    public void toBytes(ByteBuf buf) {
        buf.writeShort((int)this.level);
        buf.writeShort((int)this.hp);
        buf.writeShort((int)this.hpMax);
        buf.writeShort((int)this.atk);
        buf.writeInt(this.levelsLost);
        ByteBufUtils.writeUTF8String((ByteBuf)buf, (String)this.name);
    }

    public static class HandlerPacketPetGui
    implements IMessageHandler<PacketPetGui, IMessage> {
        public IMessage onMessage(PacketPetGui message, MessageContext ctx) {
            if (message == null || ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
                    || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            final String name = message.name;
            final short level = message.level;
            final short hp = message.hp;
            final short hpMax = message.hpMax;
            final short atk = message.atk;
            final int levelsLost = message.levelsLost;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    updatePet(p, name, level, hp, hpMax, atk, levelsLost);
                }
            });
            return null;
        }

        private static void updatePet(EntityPlayerMP p, String name, short level, short hp,
                                       short hpMax, short atk, int levelsLost) {
            PlayerRpgInventory inv = PlayerRpgInventory.get((EntityPlayer)p);
            if (inv == null) {
                return;
            }
            ItemStack crystal = inv.getCrystal();
            if (crystal == null || crystal.getTagCompound() == null) {
                return;
            }
            NBTTagCompound nbtCrystal = (NBTTagCompound)crystal.getTagCompound().copy();
            NBTTagCompound nbtPet = (NBTTagCompound)nbtCrystal.getCompoundTag("RPGPetInfo").copy();
            nbtCrystal.setString("PetName", name);
            nbtPet.setString("Name", name);
            crystal.setStackDisplayName(name);
            nbtCrystal.setInteger("PetLevel", (int)level);
            nbtPet.setInteger("XpLevel", (int)level);
            nbtCrystal.setFloat("PetHealth", (float)hp);
            nbtPet.setShort("Health", hp);
            nbtCrystal.setFloat("PetMaxHealth", (float)hpMax);
            nbtCrystal.setInteger("PetAttack", (int)atk);
            nbtCrystal.setTag("RPGPetInfo", (NBTBase)nbtPet);
            p.addExperienceLevel(-levelsLost);
            ItemStack newcrystal = new ItemStack(RpgMastersAddon.crystal, 1, crystal.getItemDamage());
            newcrystal.setTagCompound(nbtCrystal);
            newcrystal.setStackDisplayName(name);
            inv.setInventorySlotContents(6, newcrystal);
        }
    }
}

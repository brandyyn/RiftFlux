/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package addonBasic.packets;

import addonBasic.EntityHellArrow;
import addonBasic.RpgBaseAddon;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.handlers.ServerTickHandler;

public class PacketArcher
implements IMessage {
    public double xx;
    public double yy;
    public double zz;

    public PacketArcher() {
    }

    public PacketArcher(double x, double y, double z) {
        this.xx = x;
        this.yy = y;
        this.zz = z;
    }

    public void fromBytes(ByteBuf buf) {
        this.xx = buf.readDouble();
        this.yy = buf.readDouble();
        this.zz = buf.readDouble();
    }

    public void toBytes(ByteBuf buf) {
        buf.writeDouble(this.xx);
        buf.writeDouble(this.yy);
        buf.writeDouble(this.zz);
    }

    public static class HandlerPacketArcher
    implements IMessageHandler<PacketArcher, IMessage> {
        public IMessage onMessage(PacketArcher message, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            World world = p.worldObj;
            if (!world.isRemote) {
                ItemStack bow = p.getCurrentEquippedItem();
                ItemStack top = p.inventory.armorItemInSlot(3);
                ItemStack middle = p.inventory.armorItemInSlot(2);
                ItemStack middle2 = p.inventory.armorItemInSlot(1);
                ItemStack bottom = p.inventory.armorItemInSlot(0);
                if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                    if (bow == null || top == null || middle == null || middle2 == null || bottom == null) {
                        return null;
                    }
                    if (bow.getItem() != RpgBaseAddon.elfbow || top.getItem() != RpgBaseAddon.archerhood || middle.getItem() != RpgBaseAddon.archerchest || middle2.getItem() != RpgBaseAddon.archerpants || bottom.getItem() != RpgBaseAddon.archerboots) {
                        return null;
                    }
                }
                if (!ServerTickHandler.globalCooldownMap.containsKey(p.getDisplayName())) {
                    ServerTickHandler.globalCooldownMap.put(p.getDisplayName(), 0);
                }
                if (ServerTickHandler.globalCooldownMap.get(p.getDisplayName()) <= 0) {
                    ServerTickHandler.globalCooldownMap.put(p.getDisplayName(), 600);
                    if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                        bow.damageItem(10, (EntityLivingBase)p);
                    }
                    for (int x1 = -10; x1 < 10; ++x1) {
                        for (int z1 = -10; z1 < 10; ++z1) {
                            Vec3 posArrow;
                            Vec3 posStart = Vec3.createVectorHelper((double)message.xx, (double)message.yy, (double)message.zz);
                            Double dist = posStart.distanceTo(posArrow = posStart.addVector((double)x1, 0.0, (double)z1));
                            if (!(dist < 10.0) || !(dist < 15.0)) continue;
                            EntityHellArrow var8 = new EntityHellArrow(p.worldObj, message.xx + (double)x1, message.yy + 100.0, message.zz + (double)z1);
                            var8.setIsCritical(true);
                            var8.setDamage(10.0);
                            var8.setKnockbackStrength(5);
                            var8.setFire(20);
                            var8.canBePickedUp = 2;
                            new Random();
                            if (p.worldObj.isRemote) continue;
                            p.worldObj.spawnEntityInWorld((Entity)var8);
                        }
                    }
                } else {
                    p.addChatMessage((IChatComponent)new ChatComponentText("You must wait for energy to replenish, left: " + Math.floor(1 + ServerTickHandler.globalCooldownMap.get(p.getDisplayName()) / 20) + " seconds"));
                }
            }
            return null;
        }
    }
}

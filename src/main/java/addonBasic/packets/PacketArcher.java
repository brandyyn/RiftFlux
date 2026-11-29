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
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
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
            if (message == null || ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
                    || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            final double x = message.xx;
            final double y = message.yy;
            final double z = message.zz;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    activate(p, x, y, z);
                }
            });
            return null;
        }

        private static void activate(EntityPlayerMP p, double x, double y, double z) {
            World world = p.worldObj;
            if (!world.isRemote) {
                ItemStack bow = p.getCurrentEquippedItem();
                ItemStack top = p.inventory.armorItemInSlot(3);
                ItemStack middle = p.inventory.armorItemInSlot(2);
                ItemStack middle2 = p.inventory.armorItemInSlot(1);
                ItemStack bottom = p.inventory.armorItemInSlot(0);
                if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                    if (bow == null || top == null || middle == null || middle2 == null || bottom == null) {
                        return;
                    }
                    if (bow.getItem() != RpgBaseAddon.elfbow || top.getItem() != RpgBaseAddon.archerhood || middle.getItem() != RpgBaseAddon.archerchest || middle2.getItem() != RpgBaseAddon.archerpants || bottom.getItem() != RpgBaseAddon.archerboots) {
                        return;
                    }
                }
                if (ServerTickHandler.tryStartGlobalCooldown(p,
                        ModConfig.rpgInventoryArcherAbilityDurationSeconds * 20)) {
                    if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                        bow.damageItem(10, (EntityLivingBase)p);
                    }
                    for (int x1 = -10; x1 < 10; ++x1) {
                        for (int z1 = -10; z1 < 10; ++z1) {
                            Vec3 posArrow;
                            Vec3 posStart = Vec3.createVectorHelper(x, y, z);
                            Double dist = posStart.distanceTo(posArrow = posStart.addVector((double)x1, 0.0, (double)z1));
                            if (!(dist < 10.0) || !(dist < 15.0)) continue;
                            EntityHellArrow var8 = new EntityHellArrow(p.worldObj, x + (double)x1, y + 100.0, z + (double)z1);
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
                    p.addChatMessage((IChatComponent)new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_must_wait_for_energy_to_replenish_left_s_sec", Math.floor(1 + ServerTickHandler.getGlobalCooldown(p) / 20)));
                }
            }
        }
    }
}

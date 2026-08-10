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
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.IChatComponent
 */
package addonBasic.packets;

import addonBasic.RpgBaseAddon;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import rpgInventory.RpgInventoryMod;
import rpgInventory.handlers.ServerTickHandler;

public class PacketBerserker
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerPacketBerserker
    implements IMessageHandler<PacketBerserker, IMessage> {
        public IMessage onMessage(PacketBerserker message, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            ItemStack item1 = p.getCurrentEquippedItem();
            ItemStack var31 = p.inventory.armorItemInSlot(3);
            ItemStack var21 = p.inventory.armorItemInSlot(2);
            ItemStack var11 = p.inventory.armorItemInSlot(1);
            ItemStack var01 = p.inventory.armorItemInSlot(0);
            if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                if (item1 == null || var31 == null || var21 == null || var11 == null || var01 == null) {
                    return null;
                }
                if (item1.getItem() != RpgBaseAddon.hammer || var31.getItem() != RpgBaseAddon.berserkerHood || var21.getItem() != RpgBaseAddon.berserkerChest || var11.getItem() != RpgBaseAddon.berserkerLegs || var01.getItem() != RpgBaseAddon.berserkerBoots) {
                    return null;
                }
            }
            if (!ServerTickHandler.globalCooldownMap.containsKey(p.getDisplayName())) {
                ServerTickHandler.globalCooldownMap.put(p.getDisplayName(), 0);
            }
            if (ServerTickHandler.globalCooldownMap.get(p.getDisplayName()) <= 0) {
                ServerTickHandler.globalCooldownMap.put(p.getDisplayName(), 140);
                if (item1.getMaxDamage() > 0 && item1.getItemDamage() + 3 >= item1.getMaxDamage()) {
                    if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                        item1.damageItem(item1.getMaxDamage() - item1.getItemDamage(), (EntityLivingBase)p);
                    }
                    p.renderBrokenItemStack(item1);
                    p.setCurrentItemOrArmor(0, (ItemStack)null);
                } else if (item1.getMaxDamage() > 0 && !RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                    item1.damageItem(3, (EntityLivingBase)p);
                }
                float range = 4.0f;
                range = RpgInventoryMod.isDeveloper(p.getDisplayName()) ? 8.0f : 4.0f;
                AxisAlignedBB pool = AxisAlignedBB.getBoundingBox((double)(p.posX - (double)range), (double)(p.posY - (double)range), (double)(p.posZ - (double)range), (double)(p.posX + (double)range), (double)(p.posY + (double)range), (double)(p.posZ + (double)range));
                List<EntityLivingBase> entl = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, pool);
                if (entl != null && entl.size() > 0) {
                    for (EntityLivingBase el : entl) {
                        if (el == null || el == p) continue;
                        try {
                            double xdir = el.posX - p.posX;
                            double zdir = el.posZ - p.posZ;
                            if (RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                                el.motionX = xdir * 3.0;
                                el.motionY = 3.0;
                                el.motionZ = zdir * 3.0;
                            } else {
                                el.motionX = xdir * 1.5;
                                el.motionY = 3.0;
                                el.motionZ = zdir * 3.0;
                            }
                        }
                        catch (Throwable ex) {
                            // empty catch block
                        }
                        el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)p), 8.0f);
                        p.worldObj.playSoundAtEntity((Entity)p, "random.explode", 1.0f, 1.0f);
                    }
                }
            } else {
                p.addChatMessage((IChatComponent)new ChatComponentText("You must wait for energy to replenish, left: " + Math.floor(1 + ServerTickHandler.globalCooldownMap.get(p.getDisplayName()) / 20) + " seconds"));
            }
            return null;
        }
    }
}

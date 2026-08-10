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
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.world.World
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
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.handlers.ServerTickHandler;

public class PacketMageHeal
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerPacketMageHeal
    implements IMessageHandler<PacketMageHeal, IMessage> {
        public IMessage onMessage(PacketMageHeal message, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            World world = p.worldObj;
            if (!world.isRemote) {
                ItemStack item = p.getCurrentEquippedItem();
                if (item == null || item.getItem() != RpgBaseAddon.lunarStaff) {
                    return null;
                }
                if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                    if (!RpgInventoryMod.playerHasClass(p, RpgBaseAddon.CLASSALCHEMIST)) {
                        return null;
                    }
                }
                if (!ServerTickHandler.globalCooldownMap.containsKey(p.getDisplayName())) {
                    ServerTickHandler.globalCooldownMap.put(p.getDisplayName(), 0);
                }
                if (ServerTickHandler.globalCooldownMap.get(p.getDisplayName()) <= 0) {
                    ServerTickHandler.globalCooldownMap.put(p.getDisplayName(), 100);
                    if (item.getMaxDamage() > 0 && item.getItemDamage() + 3 >= item.getMaxDamage()) {
                        item.damageItem(item.getMaxDamage() - item.getItemDamage() + 1, (EntityLivingBase)p);
                        p.renderBrokenItemStack(item);
                        p.setCurrentItemOrArmor(0, (ItemStack)null);
                    } else if (item.getMaxDamage() > 0 && !RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                        item.damageItem(3, (EntityLivingBase)p);
                    }
                    AxisAlignedBB pool = AxisAlignedBB.getBoundingBox((double)(p.posX - 4.0), (double)(p.posY - 4.0), (double)(p.posZ - 4.0), (double)(p.posX + 4.0), (double)(p.posY + 4.0), (double)(p.posZ + 4.0));
                    List<EntityLivingBase> entl = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, pool);
                    if (entl != null && entl.size() > 0) {
                        for (EntityLivingBase el : entl) {
                            if (el == null) continue;
                            double dist = p.getDistanceSqToEntity((Entity)el);
                            double potstrength = 1.0 - Math.sqrt(dist) / 4.0;
                            Potion.heal.affectEntity((EntityLivingBase)p, el, 2, potstrength);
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

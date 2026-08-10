/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package addonBasic.packets;

import addonBasic.RpgBaseAddon;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.handlers.ServerTickHandler;

public class PacketMageVortex
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerPacketMageVortex
    implements IMessageHandler<PacketMageVortex, IMessage> {
        public IMessage onMessage(PacketMageVortex message, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            World world = p.worldObj;
            if (!world.isRemote) {
                ItemStack wand = p.getCurrentEquippedItem();
                if (wand == null || wand.getItem() != RpgBaseAddon.soulSphere) {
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
                    ServerTickHandler.globalCooldownMap.put(p.getDisplayName(), 140);
                    if (wand.getMaxDamage() > 0 && wand.getItemDamage() + 3 >= wand.getMaxDamage()) {
                        wand.damageItem(wand.getMaxDamage() - wand.getItemDamage(), (EntityLivingBase)p);
                        p.renderBrokenItemStack(wand);
                        p.setCurrentItemOrArmor(0, (ItemStack)null);
                    } else if (wand.getMaxDamage() > 0 && !RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                        wand.damageItem(3, (EntityLivingBase)p);
                    }
                    float f = 10.0f;
                    AxisAlignedBB pool = AxisAlignedBB.getBoundingBox((double)(p.posX - (double)f), (double)(p.posY - (double)f), (double)(p.posZ - (double)f), (double)(p.posX + (double)f), (double)(p.posY + (double)f), (double)(p.posZ + (double)f));
                    List<Entity> entl = p.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)p, pool);
                    if (entl != null && entl.size() > 0) {
                        for (Entity el : entl) {
                            if (el == null || el == p) continue;
                            int var4 = 10;
                            if (entl instanceof EntityLivingBase) {
                                var4 += EnchantmentHelper.getKnockbackModifier((EntityLivingBase)p, (EntityLivingBase)((EntityLivingBase)el));
                            }
                            if (var4 <= 0) continue;
                            try {
                                Vec3 posPlayer = Vec3.createVectorHelper((double)el.posX, (double)el.posY, (double)el.posZ);
                                Vec3 posEntity = Vec3.createVectorHelper((double)p.posX, (double)p.posY, (double)p.posZ);
                                Vec3 posFinal = Vec3.createVectorHelper((double)(posEntity.xCoord - posPlayer.xCoord), (double)(posEntity.yCoord - posPlayer.yCoord), (double)(posEntity.zCoord - posPlayer.zCoord)).normalize();
                                el.setVelocity(posFinal.xCoord * 4.0, posFinal.yCoord * 4.0, posFinal.zCoord * 4.0);
                                el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)p), 1.0f);
                            }
                            catch (Throwable ex) {}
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

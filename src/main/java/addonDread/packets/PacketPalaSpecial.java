/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.monster.IMob
 *  net.minecraft.entity.passive.IAnimals
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 */
package addonDread.packets;

import addonDread.RpgDreadAddon;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.ServerTickHandler;

public class PacketPalaSpecial
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerPacketPalaSpecial
    implements IMessageHandler<PacketPalaSpecial, IMessage> {
        public IMessage onMessage(PacketPalaSpecial message, MessageContext ctx) {
            if (ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
                    || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    activate(p);
                }
            });
            return null;
        }

        private static void activate(EntityPlayerMP p) {
            PlayerRpgInventory inv = PlayerRpgInventory.get((EntityPlayer)p);
            ItemStack weapon = p.getCurrentEquippedItem();
            inv.markDirty();
            if (weapon == null || weapon.getItem() != RpgDreadAddon.paladinSword
                    || !RpgInventoryMod.isDeveloper(p.getDisplayName())
                    && !RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSPALADIN)) {
                return;
            }
            if (ServerTickHandler.tryStartGlobalCooldown(p,
                    ModConfig.rpgInventoryPaladinAbilityDurationSeconds * 20)) {
                if (weapon.getMaxDamage() > 0 && weapon.getItemDamage() + 3 >= weapon.getMaxDamage()) {
                    weapon.damageItem(weapon.getMaxDamage() - weapon.getItemDamage() + 1, (EntityLivingBase)p);
                    p.renderBrokenItemStack(weapon);
                    p.setCurrentItemOrArmor(0, (ItemStack)null);
                } else if (weapon.getMaxDamage() > 0 && !RpgInventoryMod.developers.contains(p.getDisplayName().toLowerCase())) {
                    weapon.damageItem(5, (EntityLivingBase)p);
                }
                float rad = 6.0f;
                AxisAlignedBB pool = AxisAlignedBB.getBoundingBox((double)(p.posX - (double)rad), (double)(p.posY - (double)rad), (double)(p.posZ - (double)rad), (double)(p.posX + (double)rad), (double)(p.posY + (double)rad), (double)(p.posZ + (double)rad));
                List<EntityLivingBase> entl = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, pool);
                if (entl != null && entl.size() > 0) {
                    for (EntityLivingBase el : entl) {
                        if (el == null) continue;
                        double dist = p.getDistanceSqToEntity((Entity)el);
                        double potstrength = 1.0 - Math.sqrt(dist) / 4.0;
                        if (el.isEntityUndead()) {
                            Potion.heal.affectEntity((EntityLivingBase)p, el, 2, potstrength * 2.0);
                            p.worldObj.playSoundAtEntity((Entity)el, "mob.zombie.remedy", 0.5f, 1.0f);
                        }
                        if (el instanceof EntityPlayer) {
                            Potion.heal.affectEntity((EntityLivingBase)p, el, 2, potstrength * 2.0);
                            p.worldObj.playSoundAtEntity((Entity)el, "random.orb", 1.0f, 1.0f);
                        }
                        if (!(el instanceof IAnimals) || el instanceof IMob) continue;
                        el.heal(5.0f);
                        p.worldObj.playSoundAtEntity((Entity)el, "random.levelup", 1.0f, 1.0f);
                    }
                }
            } else {
                p.addChatMessage((IChatComponent)new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_must_wait_for_energy_to_replenish_left_s_sec", Math.floor(1 + ServerTickHandler.getGlobalCooldown(p) / 20)));
            }
        }
    }
}

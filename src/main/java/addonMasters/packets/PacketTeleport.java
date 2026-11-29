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
 *  net.minecraft.world.World
 */
package addonMasters.packets;

import addonMasters.RpgMastersAddon;
import addonMasters.entity.EntityTeleportStone;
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
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.handlers.ServerTickHandler;

public class PacketTeleport
implements IMessage {
    static Random rand = new Random();

    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerPacketTeleport
    implements IMessageHandler<PacketTeleport, IMessage> {
        public IMessage onMessage(PacketTeleport message, MessageContext ctx) {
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
            World world = p.worldObj;
            if (!world.isRemote) {
                ItemStack dagger = p.getCurrentEquippedItem();
                if (dagger == null || dagger.getItem() != RpgMastersAddon.daggers
                        || !RpgInventoryMod.isDeveloper(p.getDisplayName())
                        && !RpgInventoryMod.playerHasClass(p, RpgMastersAddon.CLASSROGUE)) {
                    return;
                }
                if (ServerTickHandler.tryStartGlobalCooldown(p,
                        ModConfig.rpgInventoryRogueAbilityDurationSeconds * 20)) {
                    if (dagger.getMaxDamage() > 0 && dagger.getItemDamage() + 3 >= dagger.getMaxDamage()) {
                        dagger.damageItem(dagger.getMaxDamage() - dagger.getItemDamage(), (EntityLivingBase)p);
                        p.renderBrokenItemStack(dagger);
                        p.setCurrentItemOrArmor(0, (ItemStack)null);
                    } else if (dagger.getMaxDamage() > 0 && !RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                        dagger.damageItem(3, (EntityLivingBase)p);
                    }
                    p.worldObj.spawnEntityInWorld((Entity)new EntityTeleportStone(p.worldObj, (EntityLivingBase)p));
                    double d0 = rand.nextGaussian() * 0.02;
                    double d1 = rand.nextGaussian() * 0.02;
                    double d2 = rand.nextGaussian() * 0.02;
                    p.worldObj.spawnParticle("largesmoke", p.posX + (double)(rand.nextFloat() * p.width * 2.0f) - (double)p.width, p.posY + 0.5 + (double)(rand.nextFloat() * p.height), p.posZ + (double)(rand.nextFloat() * p.width * 2.0f) - (double)p.width, d0, d1, d2);
                } else {
                    p.addChatMessage((IChatComponent)new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_must_wait_for_energy_to_replenish_left_s_sec", Math.floor(1 + ServerTickHandler.getGlobalCooldown(p) / 20)));
                }
            }
        }
    }
}

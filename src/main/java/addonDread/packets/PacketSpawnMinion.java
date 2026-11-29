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
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.world.World
 */
package addonDread.packets;

import addonDread.CommonTickHandlerRpgPlus;
import addonDread.RpgDreadAddon;
import addonDread.minions.EntityMinionS;
import addonDread.minions.EntityMinionZ;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class PacketSpawnMinion
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerPacketSpawnMinion
    implements IMessageHandler<PacketSpawnMinion, IMessage> {
        public IMessage onMessage(PacketSpawnMinion message, MessageContext ctx) {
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
            if (weapon != null && weapon.getItem().equals(RpgDreadAddon.necroSkull)
                    && RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSNECRO)) {
                if (CommonTickHandlerRpgPlus.tryStartCooldown(p, 40)) {
                    if (weapon.getMaxDamage() > 0 && weapon.getItemDamage() + 2 >= weapon.getMaxDamage()) {
                        weapon.damageItem(weapon.getMaxDamage() - weapon.getItemDamage() + 1, (EntityLivingBase)p);
                        p.renderBrokenItemStack(weapon);
                        p.setCurrentItemOrArmor(0, (ItemStack)null);
                    } else if (weapon.getMaxDamage() > 0) {
                        weapon.damageItem(2, (EntityLivingBase)p);
                    }
                    World world = p.worldObj;
                    int randomSkeleton = 20;
                    if (RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSNECROSHIELD)) {
                        randomSkeleton = 7;
                    }
                    if (new Random().nextInt(randomSkeleton) == 0) {
                        EntityMinionS var4 = new EntityMinionS(world, (EntityPlayer)p);
                        if (var4 != null) {
                            var4.setPosition(p.posX, p.posY, p.posZ);
                            var4.setTamed(true);
                            var4.func_152115_b(p.getDisplayName());
                            if (!world.isRemote) {
                                world.spawnEntityInWorld((Entity)var4);
                            }
                        }
                    } else {
                        EntityMinionZ var4 = new EntityMinionZ(world, (EntityPlayer)p);
                        if (var4 != null) {
                            var4.setPosition(p.posX, p.posY, p.posZ);
                            var4.setTamed(true);
                            var4.func_152115_b(p.getDisplayName());
                            if (!world.isRemote) {
                                world.spawnEntityInWorld((Entity)var4);
                            }
                        }
                    }
                } else {
                    p.addChatMessage((IChatComponent)new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_must_wait_for_energy_to_replenish_left_s_sec", Math.floor(1 + CommonTickHandlerRpgPlus.getCooldown(p) / 20)));
                }
            }
        }
    }
}

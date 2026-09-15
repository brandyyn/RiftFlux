/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.monster.EntityCaveSpider
 *  net.minecraft.entity.monster.EntitySpider
 *  net.minecraft.entity.passive.EntityChicken
 *  net.minecraft.entity.passive.EntityCow
 *  net.minecraft.entity.passive.EntityPig
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 */
package addonMasters.packets;

import addonMasters.RpgMastersAddon;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public class PacketCrystal
implements IMessage {
    public int entityID;

    public PacketCrystal() {
    }

    public PacketCrystal(int entityID) {
        this.entityID = entityID;
    }

    public void fromBytes(ByteBuf buf) {
        this.entityID = buf.readInt();
    }

    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityID);
    }

    public static class HandlerPacketCrystal
    implements IMessageHandler<PacketCrystal, IMessage> {
        public IMessage onMessage(PacketCrystal message, MessageContext ctx) {
            if (message == null || ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
                    || ctx.getServerHandler().playerEntity == null) {
                return null;
            }
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            final int entityId = message.entityID;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    activate(p, entityId);
                }
            });
            return null;
        }

        private static void activate(EntityPlayerMP p, int entityId) {
            if (entityId == 0) {
                p.attackEntityFrom(DamageSource.magic, 1.0f);
            } else {
                Entity e = p.worldObj.getEntityByID(entityId);
                if (e != null) {
                    if (e instanceof EntityPig) {
                        ItemStack is = new ItemStack(RpgMastersAddon.crystal, 1, 1);
                        e.entityDropItem(is, 0.5f);
                        e.setDead();
                    } else if (e instanceof EntitySpider || e instanceof EntityCaveSpider) {
                        ItemStack is = new ItemStack(RpgMastersAddon.crystal, 1, 2);
                        e.entityDropItem(is, 0.5f);
                        e.setDead();
                    } else if (e instanceof EntityCow) {
                        ItemStack is = new ItemStack(RpgMastersAddon.crystal, 1, 3);
                        e.entityDropItem(is, 0.5f);
                        e.setDead();
                    } else if (e instanceof EntityChicken) {
                        ItemStack is = new ItemStack(RpgMastersAddon.crystal, 1, 4);
                        e.entityDropItem(is, 0.5f);
                        e.setDead();
                    }
                }
            }
        }
    }
}

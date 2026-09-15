/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 */
package addonDread.packets;

import addonDread.RpgDreadAddon;
import addonDread.minions.IMinion;
import addonDread.minions.MinionRegistry;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import rpgInventory.RpgInventoryMod;
import rpgInventory.handlers.ServerTickHandler;

public class PacketNecroSpecial
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerNecroSpecial
    implements IMessageHandler<PacketNecroSpecial, IMessage> {
        public IMessage onMessage(PacketNecroSpecial message, MessageContext ctx) {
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
            ItemStack weapon = p.getCurrentEquippedItem();
            if (weapon != null && weapon.getItem().equals(RpgDreadAddon.necroSkull)
                    && RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSNECRO)
                    && MinionRegistry.playerMinions.containsKey(p.getDisplayName())) {
                if (ServerTickHandler.tryStartGlobalCooldown(p,
                        ModConfig.rpgInventoryNecromancerAbilityDurationSeconds * 20)) {
                    List<IMinion> list = MinionRegistry.playerMinions.get(p.getDisplayName());
                    for (IMinion minion : list) {
                        minion.Harvest();
                    }
                }
            }
        }
    }
}

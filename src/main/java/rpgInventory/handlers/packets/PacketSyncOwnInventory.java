/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.ByteBufUtils
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package rpgInventory.handlers.packets;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class PacketSyncOwnInventory
implements IMessage {
    public ItemStack[] stack = new ItemStack[7];
    public boolean blocking;

    public PacketSyncOwnInventory() {
    }

    public PacketSyncOwnInventory(EntityPlayer player) {
        PlayerRpgInventory inv = PlayerRpgInventory.get(player);
        this.blocking = inv.isBlocking();
        for (int i = 0; i < 7; ++i) {
            this.stack[i] = inv.getJewelFromStack(i);
        }
    }

    public void fromBytes(ByteBuf buf) {
        this.blocking = buf.readBoolean();
        for (int i = 0; i < 7; ++i) {
            this.stack[i] = ByteBufUtils.readItemStack((ByteBuf)buf);
        }
    }

    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.blocking);
        for (int i = 0; i < 7; ++i) {
            ByteBufUtils.writeItemStack((ByteBuf)buf, (ItemStack)this.stack[i]);
        }
    }

    public static class HandlerSyncOwnInventory
    implements IMessageHandler<PacketSyncOwnInventory, IMessage> {
        public IMessage onMessage(PacketSyncOwnInventory message, MessageContext ctx) {
            final ItemStack[] stacks = new ItemStack[7];
            for (int i = 0; i < stacks.length; ++i) {
                stacks[i] = message.stack[i] == null ? null : message.stack[i].copy();
            }
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (RpgInventoryMod.proxy == null || RpgInventoryMod.proxy.getClientPlayer() == null) {
                        return;
                    }
                    PlayerRpgInventory rpg = PlayerRpgInventory.get(RpgInventoryMod.proxy.getClientPlayer());
                    if (rpg == null) {
                        return;
                    }
                    for (int i = 0; i < 7; ++i) {
                        rpg.setInventorySlotContents(i, stacks[i]);
                    }
                }
            });
            return null;
        }
    }
}

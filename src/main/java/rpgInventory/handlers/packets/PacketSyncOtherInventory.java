/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLLog
 *  cpw.mods.fml.common.network.ByteBufUtils
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package rpgInventory.handlers.packets;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class PacketSyncOtherInventory
implements IMessage {
    public int otherUser;
    public ItemStack[] stack = new ItemStack[7];
    public boolean blocking;

    public PacketSyncOtherInventory() {
    }

    public PacketSyncOtherInventory(EntityPlayer player) {
        PlayerRpgInventory inv = PlayerRpgInventory.get(player);
        this.otherUser = player.getEntityId();
        this.blocking = inv.isBlocking();
        for (int i = 0; i < 7; ++i) {
            this.stack[i] = inv.getJewelInSlot(i);
        }
    }

    public void fromBytes(ByteBuf buf) {
        this.otherUser = buf.readInt();
        this.blocking = buf.readBoolean();
        for (int i = 0; i < 7; ++i) {
            this.stack[i] = ByteBufUtils.readItemStack((ByteBuf)buf);
        }
    }

    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.otherUser);
        buf.writeBoolean(this.blocking);
        for (int i = 0; i < this.stack.length; ++i) {
            ByteBufUtils.writeItemStack((ByteBuf)buf, (ItemStack)this.stack[i]);
        }
    }

    public static class HandlerSyncOtherInventory
    implements IMessageHandler<PacketSyncOtherInventory, IMessage> {
        public IMessage onMessage(PacketSyncOtherInventory message, MessageContext ctx) {
            final int otherUser = message.otherUser;
            final boolean blocking = message.blocking;
            final ItemStack[] stacks = new ItemStack[7];
            for (int i = 0; i < stacks.length; ++i) {
                stacks[i] = message.stack[i] == null ? null : message.stack[i].copy();
            }
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (Minecraft.getMinecraft().theWorld == null) {
                        return;
                    }
                    net.minecraft.entity.Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(otherUser);
                    if (entity instanceof EntityPlayer) {
                        EntityPlayer other = (EntityPlayer) entity;
                        PlayerRpgInventory rpg = PlayerRpgInventory.get(other);
                        if (rpg != null) {
                            rpg.setBlocking(blocking);
                            for (int i = 0; i < 7; ++i) {
                                rpg.setInventorySlotContents(i, stacks[i]);
                            }
                        } else {
                            FMLLog.getLogger().info("packet info. 'inventory' was null. dropping packet");
                        }
                    } else {
                        FMLLog.getLogger().info("packet info. 'other' was null. dropping packet");
                    }
                }
            });
            return null;
        }
    }
}

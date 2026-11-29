package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.client.PickupNotifierHud;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;

/**
 * Server to client: one pickup for the notifier HUD. The stack is the collected item itself (item, metadata and NBT,
 * so renames and carved pumpkin drawings show as picked up); {@code count} is the amount actually taken.
 */
public final class MsgPickup implements IMessage {

    public ItemStack stack;
    public int count;

    public MsgPickup() {
    }

    public MsgPickup(ItemStack stack, int count) {
        this.stack = (stack == null ? null : stack.copy());
        this.count = count;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeItemStack(buf, stack);
        buf.writeInt(count);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        stack = ByteBufUtils.readItemStack(buf);
        count = buf.readInt();
    }

    public static final class ClientHandler implements IMessageHandler<MsgPickup, IMessage> {
        @Override
        public IMessage onMessage(MsgPickup msg, MessageContext ctx) {
            final ItemStack display = msg.stack;
            final int count = msg.count;
            if (display == null || display.getItem() == null || count <= 0) {
                return null;
            }
            display.stackSize = count;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    PickupNotifierHud.enqueue(display, count);
                }
            });
            return null;
        }
    }
}

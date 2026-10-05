package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.client.PickupStarClientTracker;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Server to client: pickup star input. Either the main inventory slots the server just added items to (with the item
 * now in each), or an item the player just picked up. The star itself lives only on the client
 * ({@link PickupStarClientTracker}); nothing is written to the items.
 */
public class MsgPickupStar implements IMessage {
    private int[] slots;
    private int[] itemIds;
    private ItemStack pickedUp;

    public MsgPickupStar() {
    }

    public static MsgPickupStar slots(int[] slots, int[] itemIds) {
        MsgPickupStar msg = new MsgPickupStar();
        msg.slots = slots;
        msg.itemIds = itemIds;
        return msg;
    }

    public static MsgPickupStar pickedUp(ItemStack stack) {
        MsgPickupStar msg = new MsgPickupStar();
        msg.pickedUp = stack.copy();
        return msg;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        int count = this.slots == null ? 0 : this.slots.length;
        buf.writeByte(count);
        for (int i = 0; i < count; i++) {
            buf.writeByte(this.slots[i]);
            buf.writeShort(this.itemIds[i]);
        }
        buf.writeBoolean(this.pickedUp != null);
        if (this.pickedUp != null) {
            ByteBufUtils.writeItemStack(buf, this.pickedUp);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int count = buf.readUnsignedByte();
        this.slots = new int[count];
        this.itemIds = new int[count];
        for (int i = 0; i < count; i++) {
            this.slots[i] = buf.readUnsignedByte();
            this.itemIds[i] = buf.readShort();
        }
        if (buf.readBoolean()) {
            this.pickedUp = ByteBufUtils.readItemStack(buf);
        }
    }

    public static class Handler implements IMessageHandler<MsgPickupStar, IMessage> {
        @Override
        public IMessage onMessage(final MsgPickupStar msg, MessageContext ctx) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (msg.slots.length > 0) {
                        Item[] items = new Item[msg.slots.length];
                        for (int i = 0; i < items.length; i++) {
                            items[i] = Item.getItemById(msg.itemIds[i]);
                        }
                        PickupStarClientTracker.starMainSlots(msg.slots, items);
                    }
                    if (msg.pickedUp != null) {
                        PickupStarClientTracker.enqueue(msg.pickedUp);
                    }
                }
            });
            return null;
        }
    }
}

package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.client.PickupStarClientTracker;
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
public class MsgPickupStar implements IMessage, Runnable {
    private static final int[] NO_SLOTS = new int[0];

    private int[] slots = NO_SLOTS;
    private int[] itemIds = NO_SLOTS;
    /** Used entries of slots/itemIds; the server passes reused scratch arrays (encoded synchronously by sendTo). */
    private int count;
    /** Picked-up item id, or -1. The star matches on item and metadata only, so the stack's NBT is never sent. */
    private int pickedId = -1;
    private int pickedMeta;
    private boolean pickedAnyMeta;

    public MsgPickupStar() {
    }

    public static MsgPickupStar slots(int[] slots, int[] itemIds, int count) {
        MsgPickupStar msg = new MsgPickupStar();
        msg.slots = slots;
        msg.itemIds = itemIds;
        msg.count = count;
        return msg;
    }

    public static MsgPickupStar pickedUp(ItemStack stack) {
        MsgPickupStar msg = new MsgPickupStar();
        msg.pickedId = Item.getIdFromItem(stack.getItem());
        msg.pickedMeta = stack.getItemDamage();
        msg.pickedAnyMeta = stack.isItemStackDamageable();
        return msg;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        int count = this.count;
        buf.writeByte(count);
        for (int i = 0; i < count; i++) {
            buf.writeByte(this.slots[i]);
            buf.writeShort(this.itemIds[i]);
        }
        buf.writeShort(this.pickedId);
        if (this.pickedId >= 0) {
            buf.writeShort(this.pickedMeta);
            buf.writeBoolean(this.pickedAnyMeta);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int count = buf.readUnsignedByte();
        this.count = count;
        this.slots = count == 0 ? NO_SLOTS : new int[count];
        this.itemIds = count == 0 ? NO_SLOTS : new int[count];
        for (int i = 0; i < count; i++) {
            this.slots[i] = buf.readUnsignedByte();
            this.itemIds[i] = buf.readShort();
        }
        this.pickedId = buf.readShort();
        if (this.pickedId >= 0) {
            this.pickedMeta = buf.readShort();
            this.pickedAnyMeta = buf.readBoolean();
        }
    }

    /** Client main thread (ClientPacketScheduler). */
    @Override
    public void run() {
        if (this.count > 0) {
            PickupStarClientTracker.starMainSlots(this.slots, this.itemIds, this.count);
        }
        if (this.pickedId >= 0) {
            Item item = Item.getItemById(this.pickedId);
            if (item != null) {
                PickupStarClientTracker.enqueue(item, this.pickedMeta, this.pickedAnyMeta);
            }
        }
    }

    public static class Handler implements IMessageHandler<MsgPickupStar, IMessage> {
        @Override
        public IMessage onMessage(final MsgPickupStar msg, MessageContext ctx) {
            // The decoded message is its own main-thread task: no per-packet wrapper allocation.
            ClientPacketScheduler.enqueue(msg);
            return null;
        }
    }
}

package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.baubles.RiftFluxBaubleSlot;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Creative catalogue cursors must accompany clicks in the real accessory container. */
public final class MsgCreativeAccessoryClick implements IMessage {
    private int slot, button, mode;
    private ItemStack cursor;

    public MsgCreativeAccessoryClick() { }
    public MsgCreativeAccessoryClick(int slot, int button, int mode, ItemStack cursor) {
        this.slot = slot;
        this.button = button;
        this.mode = mode;
        this.cursor = cursor;
    }
    public void fromBytes(ByteBuf buf) {
        slot = buf.readInt();
        button = buf.readInt();
        mode = buf.readInt();
        cursor = ByteBufUtils.readItemStack(buf);
    }
    public void toBytes(ByteBuf buf) {
        buf.writeInt(slot);
        buf.writeInt(button);
        buf.writeInt(mode);
        ByteBufUtils.writeItemStack(buf, cursor);
    }
    public static final class Handler implements IMessageHandler<MsgCreativeAccessoryClick, IMessage> {
        public IMessage onMessage(final MsgCreativeAccessoryClick message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() {
                public void run() {
                    Container container = player.inventoryContainer;
                    // Only Creative players may supply a client-created cursor.
                    // Restrict this packet to the real accessory slots and supported click modes.
                    if (!player.capabilities.isCreativeMode || player.openContainer != container
                            || message.slot < 0 || message.slot >= container.inventorySlots.size()
                            || message.mode < 0 || message.mode > 2 || message.button < 0
                            || message.button > (message.mode == 2 ? 8 : 1)) return;
                    Slot target = (Slot) container.inventorySlots.get(message.slot);
                    if (!(target instanceof RiftFluxBaubleSlot)
                            && !(target.inventory == player.inventory
                            && BattlegearInventoryBridge.isBattlegearIndex(target.getSlotIndex()))) return;
                    if (message.cursor != null && (message.cursor.stackSize <= 0
                            || message.cursor.stackSize > message.cursor.getMaxStackSize())) return;
                    player.inventory.setItemStack(message.cursor);
                    container.slotClick(message.slot, message.button, message.mode, player);
                    container.detectAndSendChanges();
                    player.sendContainerAndContentsToPlayer(container, container.getInventory());
                }
            });
            return null;
        }
    }
}

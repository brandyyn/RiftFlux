package com.voidsrift.riftflux.net;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Client->Server: clear riftflux_new on exact slot and mark riftflux_seen. */
public class MsgClearPickupTag implements IMessage {

    private int windowId;
    private int slotIndex;

    public MsgClearPickupTag() {}

    public MsgClearPickupTag(int windowId, int slotIndex) {
        this.windowId = windowId;
        this.slotIndex = slotIndex;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.windowId = buf.readInt();
        this.slotIndex = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.windowId);
        buf.writeInt(this.slotIndex);
    }

    public static class Handler implements IMessageHandler<MsgClearPickupTag, IMessage> {

        @Override
        public IMessage onMessage(MsgClearPickupTag msg, MessageContext ctx) {
            if (msg == null || ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            final int windowId = msg.windowId;
            final int slotIndex = msg.slotIndex;

            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    clearTag(player, windowId, slotIndex);
                }
            });
            return null;
        }

        private void clearTag(EntityPlayerMP player, int windowId, int slotIndex) {

            // Sanity: window id must match
            if (player == null || player.openContainer == null) {
                return;
            }

            final Container c = player.openContainer;
            if (c.windowId != windowId) {
                return;
            }

            // Sanity: slot index must be in bounds
            if (slotIndex < 0 || slotIndex >= c.inventorySlots.size()) {
                return;
            }

            final Slot s = (Slot) c.inventorySlots.get(slotIndex);
            if (s == null) {
                return;
            }

            final ItemStack st = s.getStack();
            if (st == null) {
                return;
            }

            NBTTagCompound tag = st.getTagCompound();
            // If there is no tag at all, don't create an empty one – that would leave
            // items as <item>.withTag({}), which breaks very strict NBT mods.
            if (tag == null) {
                return;
            }

            NBTTagCompound copy = (NBTTagCompound) tag.copy();
            copy.removeTag("riftflux_new");

            // If removing our key leaves the compound empty, strip NBT entirely.
            if (copy.hasNoTags()) {
                st.setTagCompound(null);
            } else {
                st.setTagCompound(copy);
            }

            s.onSlotChanged();
            c.detectAndSendChanges();
        }
    }
}

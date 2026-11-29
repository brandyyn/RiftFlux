package com.voidsrift.riftflux.carvablepumpkins;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;

/** A single save or delete in the sending player's personal library. */
public final class PumpkinPresetEditPacket implements IMessage {
    private int index;
    private PumpkinUserPresets.Entry entry;

    public PumpkinPresetEditPacket() {}

    public PumpkinPresetEditPacket(int index, PumpkinUserPresets.Entry entry) {
        this.index = index;
        this.entry = entry;
    }

    @Override public void fromBytes(ByteBuf buf) {
        int length = buf.readableBytes();
        if (length != 2 && length != 2 + PumpkinUserPresets.ENTRY_BYTES) {
            throw new IllegalArgumentException("Invalid pumpkin preset edit size");
        }
        index = buf.readUnsignedShort();
        if (index >= PumpkinUserPresets.LIMIT) throw new IllegalArgumentException("Invalid pumpkin preset index");
        entry = length == 2 ? null : PumpkinUserPresets.Entry.read(buf);
    }

    @Override public void toBytes(ByteBuf buf) {
        buf.writeShort(index);
        if (entry != null) entry.write(buf);
    }

    public static final class Handler implements IMessageHandler<PumpkinPresetEditPacket, IMessage> {
        @Override public IMessage onMessage(final PumpkinPresetEditPacket message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(() -> message.apply(player));
            return null;
        }
    }

    private void apply(EntityPlayerMP player) {
        List<PumpkinUserPresets.Entry> entries = PumpkinUserPresets.load(player);
        if (entry == null) {
            if (index >= entries.size()) return;
            entries.remove(index);
        } else {
            if (index != entries.size() || entries.size() >= PumpkinUserPresets.LIMIT) return;
            entries.add(entry);
        }
        PumpkinUserPresets.store(player, entries);
    }
}

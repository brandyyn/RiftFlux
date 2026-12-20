package com.voidsrift.riftflux.fairylights.network;

import net.minecraft.network.INetHandler;
import net.minecraft.network.PacketBuffer;

public abstract class FLPacket {
    public abstract void processPacket(INetHandler netHandler);

    public abstract void readPacketData(PacketBuffer buffer);

    public abstract void writePacketData(PacketBuffer buffer);
}

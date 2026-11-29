package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.ReceivedPacketDrain;
import java.util.Queue;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(NetworkManager.class)
public abstract class MixinNetworkManager_ClientPacketDrain implements ReceivedPacketDrain {
    // Exact vanilla queue type at a mixin-shadow boundary; producer/consumer semantics must remain unchanged.
    @Shadow private Queue<Packet> receivedPacketsQueue;
    @Shadow private INetHandler netHandler;

    @Override
    public void riftflux$drainReceivedPackets() {
        if (netHandler == null || receivedPacketsQueue.isEmpty()) return;
        // Match vanilla's inclusive 1,000 countdown. Only packet application is accelerated;
        // connection transitions, outbound flushing and handler ticks stay on vanilla's schedule.
        for (int remaining = 1000; remaining >= 0; remaining--) {
            Packet packet = receivedPacketsQueue.poll();
            if (packet == null) return;
            packet.processPacket(netHandler);
        }
    }
}

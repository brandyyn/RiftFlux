package com.voidsrift.riftflux.client;

/** Implemented by the optional client packet-drain mixin; called only on the client thread. */
public interface ReceivedPacketDrain {
    void riftflux$drainReceivedPackets();
}

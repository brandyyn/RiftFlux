package com.voidsrift.riftflux.net;

import net.minecraft.client.Minecraft;

/** Queues client packet work onto Minecraft's main client thread. */
public final class ClientPacketScheduler {
    private ClientPacketScheduler() {
    }

    public static void enqueue(Runnable action) {
        Minecraft.getMinecraft().func_152344_a(action);
    }
}

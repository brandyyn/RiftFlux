package com.voidsrift.riftflux.world;

import com.voidsrift.riftflux.riftflux;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Forge keeps one chunk-loading callback per mod. Every Rift Flux feature that holds tickets registers here instead;
 * each callback receives all saved tickets and must only act on the tickets it marked as its own.
 */
public final class RiftFluxChunkTickets implements ForgeChunkManager.LoadingCallback {
    private static final RiftFluxChunkTickets INSTANCE = new RiftFluxChunkTickets();
    private static final List<ForgeChunkManager.LoadingCallback> CALLBACKS = new ArrayList<ForgeChunkManager.LoadingCallback>();
    private static boolean registered;

    private RiftFluxChunkTickets() {
    }

    public static synchronized void register(ForgeChunkManager.LoadingCallback callback) {
        if (CALLBACKS.contains(callback)) {
            return;
        }
        CALLBACKS.add(callback);
        if (!registered) {
            registered = true;
            ForgeChunkManager.setForcedChunkLoadingCallback(riftflux.instance, INSTANCE);
        }
    }

    @Override
    public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
        for (ForgeChunkManager.LoadingCallback callback : CALLBACKS) {
            callback.ticketsLoaded(tickets, world);
        }
    }
}

package com.voidsrift.riftflux.minecart.client;

import com.voidsrift.riftflux.mixinhooks.IRollingCartSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecart;
import net.minecraft.entity.item.EntityMinecart;

/**
 * Starts a cart's rolling sound when it starts moving instead of when it spawns. Vanilla starts one sound per cart as
 * it loads, each at full volume for its first tick, which is the burst heard when joining near many carts, and keeps
 * every parked cart holding a sound channel.
 */
public final class CartRollingSounds {
    private static boolean starting;

    private CartRollingSounds() {
    }

    /** True only while this class starts a sound; any other rolling sound start is the spawn-time one. */
    public static boolean isStarting() {
        return starting;
    }

    /** Called from the client cart's movement packets; cheap unless the cart is moving with no sound yet. */
    public static void onMovementUpdate(EntityMinecart cart, double dx, double dz) {
        IRollingCartSound state = (IRollingCartSound) cart;
        if (state.riftflux$isRollingSoundPlaying() || dx * dx + dz * dz < 1.0E-4D || cart.isDead) {
            return;
        }
        state.riftflux$setRollingSoundPlaying(true);
        starting = true;
        try {
            Minecraft.getMinecraft().getSoundHandler().playSound(new MovingSoundMinecart(cart));
        } finally {
            starting = false;
        }
    }
}

package com.voidsrift.riftflux.mixinhooks;

/**
 * Added to {@code EntityMinecart} by the Minecart module: true while {@code killMinecart} drops this cart as one
 * combined item, so the subclass skips its separate block drop.
 */
public interface ICombinedCartDrop {
    boolean riftflux$droppedCombined();
}

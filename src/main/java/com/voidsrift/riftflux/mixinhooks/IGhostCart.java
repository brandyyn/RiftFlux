package com.voidsrift.riftflux.mixinhooks;

/** Added to {@code EntityMinecart} by the Minecart module: the ghostly look magic powder gives a cart. */
public interface IGhostCart {
    /** On the client this is the state last synced through the ghost pet message. */
    boolean riftflux$isGhost();

    /** Glint rune colour (0-15) of a ghost cart, or -1 for the default glow. */
    int riftflux$getGhostColor();

    /** Server: sets the look and, once the cart is in the world, tells nearby players. */
    void riftflux$setGhost(boolean ghost, int color);
}

package com.voidsrift.riftflux.optimization;

/** Implemented on EntityMinecart by {@code MixinEntityMinecart_Resting}. */
public interface CartRestingAccess {
    /**
     * Called where the cart would run its rail or off-rail movement this tick. True when the cart is resting and
     * nothing changed, in which case the movement must be skipped (vertical motion has been restored to its settled
     * value). False wakes the cart.
     */
    boolean riftflux$skipMovement();
}

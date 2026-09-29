package com.voidsrift.riftflux.mixinhooks;

import java.util.UUID;

/** Added to {@code EntityPig} by the Pigs module: ownership of a tamed pig. */
public interface IPetPig {
    boolean riftflux$isTamed();

    void riftflux$setOwner(UUID owner);
}

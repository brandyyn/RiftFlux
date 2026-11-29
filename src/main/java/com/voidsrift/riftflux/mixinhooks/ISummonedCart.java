package com.voidsrift.riftflux.mixinhooks;

/**
 * Added to {@code EntityMinecart} by the Minecart module. A summoned cart belongs to its rider: it vanishes without
 * drops when the rider gets off or it is broken, because the item it came from stays equipped.
 */
public interface ISummonedCart {
    boolean riftflux$isSummoned();

    void riftflux$setSummoned(boolean summoned);

    /** The player who summoned the cart; its looks are saved back to their equipped cart when it vanishes. */
    void riftflux$setOwner(net.minecraft.entity.player.EntityPlayer owner);
}

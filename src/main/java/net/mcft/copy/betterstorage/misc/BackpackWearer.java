package net.mcft.copy.betterstorage.misc;

/**
 * Added to {@code EntityLiving} by RiftFlux: whether the mob has anything backpack-related to update (a worn backpack,
 * a pending spawn backpack, leftover contents, a lid animation). Only flagged mobs run the backpack update; it used to
 * run from a LivingUpdateEvent handler for every living entity every tick. Players are ticked through
 * {@code PlayerTicks} instead.
 */
public interface BackpackWearer {
	boolean riftflux$isBackpackTracked();

	void riftflux$setBackpackTracked(boolean tracked);
}

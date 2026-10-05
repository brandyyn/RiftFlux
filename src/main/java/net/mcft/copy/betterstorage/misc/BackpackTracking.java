package net.mcft.copy.betterstorage.misc;

import net.minecraft.entity.Entity;

/** Entry points that start backpack updates for a mob (see {@link BackpackWearer}). */
public final class BackpackTracking {
	private BackpackTracking() {
	}

	/** Players are always updated through PlayerTicks, so only mobs carry the flag. */
	public static void track(Entity entity) {
		if (entity instanceof BackpackWearer) ((BackpackWearer)entity).riftflux$setBackpackTracked(true);
	}
}

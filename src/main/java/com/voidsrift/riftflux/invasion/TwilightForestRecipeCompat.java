package com.voidsrift.riftflux.invasion;

import net.minecraft.item.Item;
import twilightforest.item.TFItems;

/**
 * Loaded only when Twilight Forest is present, keeping the Invasion module's
 * main classes free of mandatory Twilight Forest runtime links.
 */
public final class TwilightForestRecipeCompat {
	private TwilightForestRecipeCompat() {
	}

	public static Item getTripleBow() {
		return TFItems.tripleBow;
	}
}

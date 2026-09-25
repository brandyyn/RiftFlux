package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.item.EntityItem;

/**
 * Shared, allocation-free policy for making item drops less scattered.
 *
 * <p>The random value is compressed around its midpoint, rather than merely
 * multiplying it, so the center of a vanilla drop remains unchanged.</p>
 */
public final class ItemDropSpreadController {
    private static final float MIDPOINT = 0.5F;

    private ItemDropSpreadController() {
    }

    public static float compressHorizontalRandom(float unitRandom) {
        return compress(unitRandom, ModConfig.itemDropHorizontalSpreadMultiplier);
    }

    public static float compressVerticalRandom(float unitRandom) {
        return compress(unitRandom, ModConfig.itemDropVerticalSpreadMultiplier);
    }

    /** Applies launch spread to an item produced by a block-break path. */
    public static void applyBlockDropMotion(EntityItem item) {
        if (item == null) {
            return;
        }
        float horizontal = ModConfig.itemDropHorizontalSpreadMultiplier;
        if (horizontal != 1.0F) {
            item.motionX *= horizontal;
            item.motionZ *= horizontal;
        }
        float vertical = ModConfig.itemDropVerticalSpreadMultiplier;
        if (vertical != 1.0F) {
            item.motionY *= vertical;
        }
    }

    private static float compress(float unitRandom, float multiplier) {
        if (multiplier == 1.0F) {
            return unitRandom;
        }
        return MIDPOINT + (unitRandom - MIDPOINT) * multiplier;
    }
}

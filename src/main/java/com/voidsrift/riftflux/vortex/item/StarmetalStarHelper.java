package com.voidsrift.riftflux.vortex.item;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.item.ItemStack;
import net.nmccoy.legendgear.entity.EntityFallingStar;

/** Marks grounded natural stars and supplies their Vortex pickup item. */
public final class StarmetalStarHelper {
    private StarmetalStarHelper() {
    }

    public static boolean canConvert(EntityFallingStar star) {
        return star != null
                && star.impact
                && !star.isDead
                && (!star.special
                || (star.isRiftFluxStarShower() && ModConfig.celestialFallingStarsAllowMagicPowderConversion));
    }

    public static boolean isMarked(EntityFallingStar star) {
        return star != null && star.isRiftFluxStarmetal();
    }

    public static void mark(EntityFallingStar star) {
        star.markRiftFluxStarmetal();
    }

    public static ItemStack getPickupStack(EntityFallingStar star) {
        return isMarked(star) && ModItems.starmetalLumps != null
                ? new ItemStack(ModItems.starmetalLumps)
                : null;
    }
}

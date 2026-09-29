package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * "mocreeps.pony" options for the Pony, Pony Girl and Pony Cloud. Read once on first use so entity code never touches
 * the Configuration afterwards.
 */
public final class PonyConfig {
    public static final String CATEGORY = "mocreeps.pony";

    /** Multiplier on how fast stored food turns into baby pony growth. */
    public static final float GROWTH_RATE = MoreCreepsConfig.floating(CATEGORY, "GrowthRate", 1.0F, 0.0F, 100.0F,
            "Multiplier on how fast a fed baby Pony grows; 2 halves the time to adulthood. 1.2.5 default: 1.");

    /** One in this many ticks a healthy, unmounted baby pony falls sick. 0 disables sickness. */
    public static final int SICKNESS_CHANCE = MoreCreepsConfig.integer(CATEGORY, "SicknessChance", 14000, 0, Integer.MAX_VALUE,
            "A healthy baby Pony that is not being carried falls sick with a chance of one in this many ticks; 0 disables sickness. 1.2.5 default: 14000.");

    /** Dollars the Pony Girl charges for one delivered baby pony. */
    public static final int PONY_GIRL_PRICE = MoreCreepsConfig.integer(CATEGORY, "PonyGirlPrice", 50, 0, 10000,
            "Money the Pony Girl charges for one baby Pony. 1.2.5 default: 50.");

    /** Whether the ninth breed (the winged unicorn) flies when ridden and ignores fall damage. */
    public static final boolean FLYING_BREED = MoreCreepsConfig.bool(CATEGORY, "FlyingBreed", true,
            "Lets the winged ninth Pony breed rise while its rider holds jump, glide down slowly and ignore fall damage. 1.2.5 default: true.");

    /** Explosion strength of the rare Pony Cloud burst; 1.2.5 declared 13.5 but always exploded with strength 0. */
    public static final float CLOUD_EXPLOSION_POWER = MoreCreepsConfig.floating(CATEGORY, "PonyCloudExplosionPower", 0.0F, 0.0F, 20.0F,
            "Strength of the rare Pony Cloud explosion (one in 1500 ticks). 1.2.5 default: 0, a harmless bang.");

    private PonyConfig() {
    }

    /** Loads this class, which reads (and registers) all of its options; called before the module saves the config. */
    public static void load() {
    }
}

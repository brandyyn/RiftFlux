package com.voidsrift.riftflux.waterbreath;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for how fast a player's air bubbles drain underwater and refill afterwards. Read while the
 * coremod loads the config, so this class must not touch Minecraft classes.
 */
public final class PlayerAirConfig {
    public static final String CATEGORY = "player air";

    public static boolean enabled = true;
    public static double drainRate = 1.0D;
    public static double refillRate = 4.0D;

    private PlayerAirConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Vanilla 1.7.10 refills a player's air instantly on surfacing. With this "
                + "enabled the bubbles come back gradually like modern Minecraft, and both rates are adjustable. "
                + "A full bar is 300 air (10 bubbles, 30 per bubble). Requires a restart to enable or disable.");
        enabled = config.getBoolean("Enabled", CATEGORY, true,
                "Use the drain and refill rates below. false = vanilla (instant refill, 1 air per tick drain).");
        drainRate = config.get(CATEGORY, "DrainRate", 1.0D,
                "Air lost per tick underwater. 1.0 = vanilla (15 seconds), 0.5 = twice as long. Respiration still applies per step.",
                0.0D, 300.0D).getDouble();
        refillRate = config.get(CATEGORY, "RefillRate", 4.0D,
                "Air regained per tick out of water. 4.0 = modern Minecraft (~3.75 seconds for a full bar), 300 = vanilla instant.",
                0.01D, 300.0D).getDouble();
    }

    /** Vanilla-equivalent rates (1 per tick drain, full-bar refill) need no mixin. */
    public static boolean isActive() {
        return enabled && (drainRate != 1.0D || refillRate < 300.0D);
    }

    /** Whole air units to apply this tick for a fractional per-tick rate, without per-entity state. */
    public static int stepsForTick(int ticksExisted, double rate) {
        return (int) (Math.floor((ticksExisted + 1) * rate) - Math.floor(ticksExisted * rate));
    }
}

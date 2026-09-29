package com.voidsrift.riftflux.waterbreath;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for how long water mobs survive out of water. Read while the coremod loads the config, so this
 * class must not touch Minecraft classes; {@link WaterBreath} resolves the per-mob list on first use.
 */
public final class WaterBreathConfig {
    public static final String CATEGORY = "water mob breath";

    public static int breathSeconds = 180;
    public static String[] perMob = new String[0];

    private WaterBreathConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "How long water mobs (squid, Aquatic Abyss creatures and every other "
                + "EntityWaterMob) can stay out of water before they start to suffocate. Once out of breath they take "
                + "1 heart of drowning damage every second until they are back in water, which refills their breath.");
        breathSeconds = config.getInt("BreathSeconds", CATEGORY, 180, 0, 1600,
                "Seconds a water mob survives out of water (vanilla squid: 15). 0 = water mobs never suffocate.");
        perMob = config.getStringList("PerMob", CATEGORY, new String[0],
                "Per-mob breath: mob|seconds, overriding BreathSeconds (0-1600; 0 = never suffocates). Entries are entity "
                        + "ids (Squid, riftflux.aquaticabyss.seahorse) or class names.");
    }
}

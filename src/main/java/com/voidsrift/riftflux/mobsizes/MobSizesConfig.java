package com.voidsrift.riftflux.mobsizes;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for {@link MobSizes}. Read while the coremod loads the config, so this class must not touch
 * Minecraft classes; the entity filters are compiled later by {@link MobSizes#postInit()}.
 */
public final class MobSizesConfig {
    public static final String CATEGORY = "mobsizes";

    public static boolean enabled;
    public static boolean affectBosses = true;
    public static float defaultMin;
    public static float defaultMax;
    public static String[] whitelist = new String[0];
    public static String[] blacklist = new String[0];

    private MobSizesConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Random mob sizes. Every newly spawned mob (natural spawns, spawners, eggs, "
                + "commands, breeding) rolls a size between its minimum and maximum, as a multiple of its normal size: "
                + "0.85-1.15 means anywhere from 15% smaller to 15% bigger. The size scales the hitbox and model, is saved "
                + "with the mob, and only the shrink and grow rays change it afterwards. Mobs already in the world keep their size.");
        enabled = config.getBoolean("Enable", CATEGORY, true, "Enables random mob sizes.");
        affectBosses = config.getBoolean("AffectBosses", CATEGORY, true,
                "Bosses (the Wither and other boss-bar mobs) also roll random sizes, including sizes from the Sizes list.");
        defaultMin = config.getFloat("DefaultMinSize", CATEGORY, 0.85F, 0.05F, 10.0F,
                "Smallest size for mobs without an entry in Sizes (1 = normal size).");
        defaultMax = config.getFloat("DefaultMaxSize", CATEGORY, 1.15F, 0.05F, 10.0F,
                "Largest size for mobs without an entry in Sizes (1 = normal size).");
        whitelist = config.getStringList("Whitelist", CATEGORY, new String[0],
                "Only these mobs get random sizes. Empty = every mob. Entries are entity ids (riftflux.aquaticabyss.seahorse, "
                        + "Pig) or class names. The Blacklist takes precedence.");
        blacklist = config.getStringList("Blacklist", CATEGORY, new String[0],
                "These mobs never get random sizes. Takes precedence over the Whitelist and Sizes.");
    }
}

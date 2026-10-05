package com.voidsrift.riftflux.waterbreath;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for how long mobs can be stuck inside solid blocks before suffocation damage starts. Read while
 * the coremod loads the config, so this class must not touch Minecraft classes.
 */
public final class SuffocationConfig {
    public static final String CATEGORY = "suffocation breath";

    public static int petSeconds = 10;
    public static int globalSeconds = 10;
    public static boolean bossesImmune = true;
    public static String[] whitelist = new String[0];
    public static String[] blacklist = new String[0];

    private SuffocationConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Vanilla mobs take suffocation damage every tick they are inside a solid "
                + "block. With a breath time they hold their breath first, like drowning: damage starts only after being "
                + "stuck that long, and the time refills as soon as they are out. Players are not affected.");
        petSeconds = config.getInt("PetSeconds", CATEGORY, 10, 0, 1600,
                "Seconds a player's pet can be stuck inside blocks before suffocating. 0 = vanilla (immediate damage).");
        globalSeconds = config.getInt("GlobalSeconds", CATEGORY, 10, 0, 1600,
                "Seconds every other mob can be stuck inside blocks before suffocating. 0 = vanilla (immediate damage).");
        bossesImmune = config.getBoolean("BossesImmune", CATEGORY, true,
                "Bosses (the Wither, Ender Dragon and other boss-bar mobs) never take suffocation damage.");
        whitelist = config.getStringList("Whitelist", CATEGORY, new String[0],
                "Only these mobs use GlobalSeconds. Empty = every mob. Entity ids or class names; the Blacklist takes precedence. Pets always use PetSeconds.");
        blacklist = config.getStringList("Blacklist", CATEGORY, new String[0],
                "These mobs never use GlobalSeconds (vanilla suffocation). Takes precedence over the Whitelist. Pets always use PetSeconds.");
    }
}

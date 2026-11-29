package com.voidsrift.riftflux.amplified;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for Amplified Biomes. Read while the coremod loads the config (they decide whether the terrain
 * mixin loads), so this class must not touch Minecraft classes.
 */
public final class AmplifiedBiomesConfig {
    public static final String CATEGORY = "amplifiedbiomes";

    public static boolean enabled = true;
    public static int defaultChance = 33;
    public static int edgeFade = 32;
    public static int regionSize = 384;
    public static String[] whitelist = {};
    public static String[] blacklist = {};

    private AmplifiedBiomesConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Amplified Biomes: land biomes in the Overworld may generate with "
                + "amplified-world terrain (much taller, steeper hills and mountains) while the rest of the world stays "
                + "normal. Each patch of a biome decides separately, fixed per world seed; amplified patches rise "
                + "gradually from their edges instead of starting at a wall. Rivers, oceans and other biomes below sea level are never amplified, as in amplified worlds. "
                + "Only affects Overworlds created while Enabled is true (the choice is saved in the world), so older "
                + "worlds never get seams. Applies to the standard Overworld terrain generator (vanilla, Biomes O' "
                + "Plenty, CARDINAL and Climate Control worlds); worlds of the AMPLIFIED type are already amplified.");
        enabled = config.getBoolean("Enabled", CATEGORY, true,
                "Off: new worlds generate normal terrain and the terrain hook is not loaded. Worlds created while "
                        + "this was on generate amplified areas only while it is on. Requires restart.");
        defaultChance = config.getInt("DefaultChance", CATEGORY, 33, 0, 100,
                "Percent chance that each separate patch of a biome is amplified, for biomes without their own "
                        + "chance. Every patch rolls on its own, so one jungle can be amplified and the next normal.");
        edgeFade = config.getInt("EdgeFade", CATEGORY, 32, 0, 64,
                "Distance in blocks over which amplified terrain rises from the edge of an amplified patch. 0 starts "
                        + "it at the biome border, leaving only the vanilla terrain blending as a slope.");
        regionSize = config.getInt("RegionSize", CATEGORY, 384, 64, 4096,
                "Patches wider than 1024 blocks are too large to decide as one; they are split into areas about this "
                        + "size that each roll the biome's chance, with amplification fading between them.");
        whitelist = config.getStringList("Whitelist", CATEGORY, new String[0],
                "When not empty, only these biomes can be amplified. Format: biome or biome|chance, where chance is a "
                        + "percent (for example Tainted Land|11); entries without a chance use DefaultChance. Biomes "
                        + "accept names, numeric ids, id:123, name:Biome Name, or type:TAG for every biome with that Forge "
                        + "biome dictionary tag. When a biome matches several entries, the first one wins. Unknown "
                        + "entries match nothing.");
        blacklist = config.getStringList("Blacklist", CATEGORY, new String[0],
                "Biomes that are never amplified, even when whitelisted. Same biome formats as Whitelist, without "
                        + "chances.");
    }
}

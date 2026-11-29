package com.voidsrift.riftflux.cardinal;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for the experimental Cardinal Biomes module. Read while the coremod loads the config (they
 * decide which mixins load), so this class must not touch Minecraft classes.
 */
public final class CardinalBiomesConfig {
    public static final String CATEGORY = "cardinalbiomes";
    public static final String WORLD_TYPE_NAME = "CARDINAL";
    private static final String[] DEFAULT_GROUPS = {
            "Mystic=MAGICAL,MUSHROOM",
            "Frozen=SNOWY,FROZEN,COLD+WASTELAND",
            "Badlands=MESA,SANDY+!LUSH,DESERT+!LUSH,WASTELAND+!COLD+!SNOWY+!WET,DEAD+!COLD+!SNOWY+!WET+!SWAMP",
            "Tropical=JUNGLE,HOT+WET,HOT+LUSH",
            "Wetland=SWAMP,WATER+WET",
            "Lush=FOREST,CONIFEROUS,DENSE,LUSH,PLAINS,SAVANNA",
            "Highland=MOUNTAIN,HILLS"
    };

    public static boolean enableModule;
    public static boolean enableWorldType = true;
    public static String[] worldTypes = {WORLD_TYPE_NAME};
    public static String[] groups = DEFAULT_GROUPS;
    public static String[] laneLocks = {};
    public static int randomStrips = 1;
    public static int centerRadius = 512;
    public static int boundaryWarp = 192;
    public static int blendWidth = 512;
    public static int minBiomesPerGroup = 3;
    public static String[] excludedBiomes = {};
    public static String[] excludedTypes = {"OCEAN", "RIVER", "NETHER", "END"};

    private CardinalBiomesConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "EXPERIMENTAL. Cardinal Biomes: splits the Overworld into compass sectors "
                + "radiating from 0,0, one per biome group plus the random lanes. Each group sector only contains that "
                + "group's biomes (for example walking north-east finds only Mystic biomes); which group lands in which "
                + "direction is random per world seed unless locked. Random lanes keep the generator's normal mix. "
                + "CARDINAL supports vanilla, Biomes O' Plenty, and Climate Control biome generation. "
                + "Other world types use Climate Control for cardinal distribution. The layout limits base land "
                + "biome choices using the generator's own biome pools. Changing these settings on an existing "
                + "world creates seams in newly generated "
                + "chunks.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, false,
                "Master switch for Cardinal Biomes. Off: nothing registers. Requires restart.");
        enableWorldType = config.getBoolean("EnableWorldType", CATEGORY, true,
                "Registers the CARDINAL world type: the Biomes O' Plenty world type (vanilla generation when Biomes O' Plenty "
                        + "is absent) with Climate Control applied as it is to Biomes O' Plenty worlds. Requires restart.");
        worldTypes = config.getStringList("WorldTypes", CATEGORY, new String[]{WORLD_TYPE_NAME},
                "World type names (case-insensitive) whose Overworld uses cardinal distribution, for example CARDINAL, "
                        + "default, BIOMESOP. World types other than CARDINAL require Climate Control to generate "
                        + "the Overworld. Use * for every supported world type. Unknown names match nothing.");
        groups = config.getStringList("Groups", CATEGORY, DEFAULT_GROUPS,
                "Biome groups, one sector each. Format: Name=TAG,TAG,TAG+TAG. A biome matches an entry when it carries "
                        + "any listed tag; TAG+TAG requires all joined tags (HOT+WET = hot and wet); !TAG "
                        + "requires a tag to be absent (WASTELAND+!SNOWY = a wasteland that is not snowy). A biome joins every "
                        + "group it matches, so a snowy forest spawns in both the Frozen and Lush directions. Biomes "
                        + "matching no group only appear in random lanes and the centre (the log lists them). "
                        + "Tags are Forge biome dictionary types; unknown tags match nothing.");
        laneLocks = config.getStringList("LaneLocks", CATEGORY, new String[0],
                "Optional direction-to-lane assignments, one per line, such as N=Frozen or S=Badlands. "
                        + "Use N, NE, E, SE, S, SW, W, NW to lock the nearest lane, or a lane number starting at 1 "
                        + "for north and increasing clockwise. Use an eligible group name or Random. "
                        + "Each group can be locked once; Random locks use the available RandomStrips. "
                        + "If locks target the same lane, the first valid entry wins. Unlocked lanes shuffle by seed.");
        randomStrips = config.getInt("RandomStrips", CATEGORY, 1, 0, 16,
                "Extra sectors that keep the generator's normal biome mix. Total sectors = groups with enough biomes + "
                        + "this.");
        centerRadius = config.getInt("CenterRadius", CATEGORY, 512, 0, 100000,
                "Radius in blocks around 0,0 that keeps normal distribution, so spawn is unaffected and sectors are not "
                        + "slivers near the origin.");
        boundaryWarp = config.getInt("BoundaryWarp", CATEGORY, 192, 0, 2048,
                "Maximum distance in blocks sector boundaries wander from straight lines. 0 gives straight boundaries.");
        blendWidth = config.getInt("BlendWidth", CATEGORY, 512, 0, 4096,
                "Distance in blocks on each side of a lane border (and around the centre's edge) where neighbouring "
                        + "lanes mix: right at the border a biome is equally likely to come from either lane, fading to "
                        + "only the lane's own biomes this far in. Avoids a hard cutoff line. 0 gives hard borders. "
                        + "Lane borders blend over at most a quarter of the lane's width, so the middle half of every "
                        + "lane is always pure.");
        minBiomesPerGroup = config.getInt("MinBiomesPerGroup", CATEGORY, 3, 1, 64,
                "A group only gets a sector when at least this many land biomes in the active generator's biome pools join it.");
        excludedBiomes = config.getStringList("ExcludedBiomes", CATEGORY, new String[0],
                "Biomes that join no group (they still appear in random lanes and the centre), for example Tainted Land. "
                        + "Accepts biome names, numeric ids, id:123, name:Biome Name, or type:MAGICAL. Unknown entries "
                        + "match nothing.");
        excludedTypes = config.getStringList("ExcludedTypes", CATEGORY,
                new String[]{"OCEAN", "RIVER", "NETHER", "END"},
                "Biomes carrying any of these tags join no group. Oceans are never restricted by sectors anyway.");
    }

    public static boolean worldTypeEnabled() {
        return enableModule && enableWorldType;
    }
}

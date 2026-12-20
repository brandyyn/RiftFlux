package gravestone.config;

/** Safe during early mixin selection. No renderer or mod initialization. */
public final class CatacombsDefaults {
   private CatacombsDefaults() {}

   // Catacombs placement keys, shared with ModConfig.registerGravestoneConfigSchema so both passes write the same
   // defaults and comments: a pass that registers a key without its comment drops that comment from the file.
   public static final String CATACOMBS_CHANCE_KEY = "CatacombsGenerationChance";
   public static final double CATACOMBS_CHANCE_DEFAULT = 0.033D;
   public static final String CATACOMBS_CHANCE_COMMENT = "Default percent chance per newly generated chunk to try generating catacombs, for dimensions whose whitelist entry has no percent. 0.033 is about 1 roll per 3,030 chunks. Range 0 to 100.";
   public static final String CATACOMBS_DIM_WHITELIST_KEY = "CatacombsDimensionWhitelist";
   public static final String[] CATACOMBS_DIM_WHITELIST_DEFAULT = {"0|0.033"};
   public static final String CATACOMBS_DIM_WHITELIST_COMMENT = "Dimensions where catacombs may generate. Entries are dimensionId or dimensionId|percent; a percent overrides CatacombsGenerationChance for that dimension (0|0.033 is about 1 roll per 3,030 chunks). Empty allows every dimension at CatacombsGenerationChance. The dimension blacklist takes precedence.";
   public static final String CATACOMBS_DIM_BLACKLIST_KEY = "CatacombsDimensionBlacklist";
   public static final String[] CATACOMBS_DIM_BLACKLIST_DEFAULT = {};
   public static final String CATACOMBS_DIM_BLACKLIST_COMMENT = "Dimension IDs where catacombs must never generate. Takes precedence over the dimension whitelist.";
   public static final String CATACOMBS_BIOME_WHITELIST_KEY = "CatacombsBiomeWhitelist";
   public static final String[] CATACOMBS_BIOME_WHITELIST_DEFAULT = {};
   public static final String CATACOMBS_BIOME_WHITELIST_COMMENT = "Biomes where catacombs may generate. Empty allows every biome. Entries may be biome IDs, exact names, name:<name>, or dictionary types such as type:FOREST. The biome blacklist takes precedence.";
   public static final String CATACOMBS_BIOME_BLACKLIST_KEY = "CatacombsBiomeBlacklist";
   public static final String[] CATACOMBS_BIOME_BLACKLIST_DEFAULT = {"type:WATER", "type:BEACH"};
   public static final String CATACOMBS_BIOME_BLACKLIST_COMMENT = "Biomes where catacombs must never generate. Same format as CatacombsBiomeWhitelist; takes precedence over it. Catacombs also never generate where any surface block of the chunk is liquid.";
}

package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;

/**
 * "mocreeps.loot" options: the Battle Castle and Pyramid chest contents. Defaults are the loot the module used before
 * (the 1.12.2 castle loot tables and the 1.2.5 pyramid chest). Read once on first use; restart to apply changes.
 */
public final class LootConfig {
    public static final String CATEGORY = MoreCreepsConfig.CATEGORY + ".loot";

    private static final String FORMAT = " Format: modid:item[@meta]|weight|min-max (higher weight = more likely; "
            + "min-max is the stack size).";

    public static final CreepsLootList CASTLE_CHEST = MoreCreepsConfig.lootList(CATEGORY, "CastleChestLoot",
            new String[]{
                    "riftflux:money|25|1-6", "minecraft:arrow|20|1-3", "minecraft:wheat|15|1-3",
                    "riftflux:blorp_cola|12|1-2", "riftflux:evil_egg|12|1-3", "minecraft:cookie|12|1-3",
                    "minecraft:reeds|12|1-3", "riftflux:bandaid|8|1-2", "riftflux:lolly|8|1",
                    "minecraft:golden_boots|2|1", "minecraft:golden_helmet|2|1", "minecraft:milk_bucket|1|1",
                    "minecraft:bucket|1|1", "minecraft:iron_shovel|1|1", "minecraft:iron_pickaxe|1|1",
                    "minecraft:iron_axe|1|1", "minecraft:wooden_axe|2|1", "minecraft:bow|2|1",
                    "riftflux:goo_donut|10|1"
            },
            "What every Battle Castle chest rolls CastleChestRollsMin-Max times." + FORMAT);
    public static final int CASTLE_CHEST_ROLLS_MIN = MoreCreepsConfig.integer(CATEGORY, "CastleChestRollsMin", 4, 0, 64,
            "Fewest CastleChestLoot rolls per castle chest.");
    public static final int CASTLE_CHEST_ROLLS_MAX = MoreCreepsConfig.integer(CATEGORY, "CastleChestRollsMax", 8, 0, 64,
            "Most CastleChestLoot rolls per castle chest.");

    public static final CreepsLootList CASTLE_GEM_CHEST = MoreCreepsConfig.lootList(CATEGORY, "CastleGemChestLoot",
            new String[]{
                    "riftflux:horse_head_gem|4|1", "riftflux:shrink_ray|5|1", "riftflux:frisbee|8|1",
                    "minecraft:apple|10|2", "minecraft:sign|10|2", "minecraft:leather|10|2",
                    "minecraft:diamond_helmet|2|1", "minecraft:diamond|5|1", "minecraft:emerald|8|1-3",
                    "minecraft:cake|4|1", "minecraft:paper|10|1-5"
            },
            "Extra loot of the five castle gem chests (each also holds its gem and the CastleChestLoot rolls), rolled "
                    + "CastleGemChestRollsMin-Max times." + FORMAT);
    public static final int CASTLE_GEM_CHEST_ROLLS_MIN = MoreCreepsConfig.integer(CATEGORY, "CastleGemChestRollsMin", 2, 0, 64,
            "Fewest CastleGemChestLoot rolls per gem chest.");
    public static final int CASTLE_GEM_CHEST_ROLLS_MAX = MoreCreepsConfig.integer(CATEGORY, "CastleGemChestRollsMax", 6, 0, 64,
            "Most CastleGemChestLoot rolls per gem chest.");

    public static final CreepsLootList PYRAMID_CHEST = MoreCreepsConfig.lootList(CATEGORY, "PyramidChestLoot",
            new String[]{
                    "riftflux:goo_donut|1|1-15", "riftflux:bandaid|1|1-15", "riftflux:raygun|1|1",
                    "riftflux:money|1|1-15", "riftflux:blorp_cola|1|5-14", "minecraft:bread|1|1",
                    "minecraft:golden_apple|1|1", "minecraft:gold_ingot|1|2-4", "minecraft:iron_ingot|1|2-6",
                    "minecraft:gunpowder|1|2-5", "minecraft:egg|1|1-3", "minecraft:wheat|1|2-13",
                    "riftflux:evil_egg|1|1-15", "minecraft:diamond|1|1-2", "minecraft:iron_sword|1|1",
                    "minecraft:diamond_sword|1|1", "minecraft:bone|1|1", "minecraft:arrow|1|10-39",
                    "minecraft:stick|1|1", "minecraft:milk_bucket|1|1", "minecraft:wheat_seeds|1|6-11",
                    "minecraft:paper|1|6-21", "minecraft:book|1|1", "minecraft:cookie|1|6-11", "minecraft:cake|1|1",
                    "minecraft:bucket|1|6-11", "riftflux:evil_egg|1|1-40"
            },
            "What each slot of the Pyramid chest may hold; every slot but the first rolls once." + FORMAT);
    public static final int PYRAMID_CHEST_EMPTY_WEIGHT = MoreCreepsConfig.integer(CATEGORY, "PyramidChestEmptyWeight", 23, 0, 100000,
            "Weight of a Pyramid chest slot staying empty, against the PyramidChestLoot weights (1.2.5: 23 of 50).");

    public static final boolean CASTLE_VOICE_LINE = MoreCreepsConfig.bool(MoreCreepsConfig.WORLD_GEN_CATEGORY, "CastleVoiceLine", true,
            "Plays the \"battle castle\" voice line to nearby players when a Battle Castle generates.");
    public static final boolean PYRAMID_VOICE_LINE = MoreCreepsConfig.bool(MoreCreepsConfig.WORLD_GEN_CATEGORY, "PyramidVoiceLine", true,
            "Plays the \"pyramid discovered\" voice line to nearby players when a Pyramid generates.");

    private LootConfig() {
    }

    /** Loads this class, which reads (and registers) all of its options; called before the module saves the config. */
    public static void load() {
    }
}

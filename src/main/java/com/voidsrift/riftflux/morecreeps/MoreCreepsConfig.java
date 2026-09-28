package com.voidsrift.riftflux.morecreeps;

import com.voidsrift.riftflux.util.ConfigResolver;
import com.voidsrift.riftflux.util.RiftFluxConfigSafety;
import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg settings for the native More Creeps and Weirdos port. Option names follow the 1.12.2 revival's
 * {@code MoreCreepsConfig} where an equivalent exists. Natural spawning is configured through the shared
 * "mob spawning" Whitelist/Blacklist like every other RiftFlux mob.
 */
public final class MoreCreepsConfig {
    public static final String CATEGORY = "mocreeps";
    public static final String WORLD_GEN_CATEGORY = "mocreeps.worldgen";
    public static final String MISC_CATEGORY = "mocreeps.misc";
    public static final String TAMED_NAMES_CATEGORY = "mocreeps.tamed_names";
    public static final String MOBS_CATEGORY = "mocreeps.mobs";
    public static final String ITEMS_CATEGORY = "mocreeps.items";

    /** riftflux.cfg, kept for the lazily read per-mob, per-item and per-feature options below. */
    private static Configuration config;

    public static boolean enableModule;
    public static boolean playWelcomeSound;

    public static boolean pyramidGen;
    public static float pyramidRarityChance;
    public static String[] pyramidBiomeWhitelist;
    public static String[] pyramidBiomeBlacklist;
    public static int[] pyramidDimensionWhitelist;
    public static int[] pyramidDimensionBlacklist;
    public static boolean castleGen;
    public static float castleRarityChance;
    public static String[] castleBiomeWhitelist;
    public static String[] castleBiomeBlacklist;
    public static int[] castleDimensionWhitelist;
    public static int[] castleDimensionBlacklist;
    public static boolean jailActive;

    public static boolean blood;
    public static boolean rayGunFire;
    public static boolean rayGunMelt;
    public static boolean floobTargetVillagers;
    public static boolean floobShipExplode;
    public static boolean publicUrination;

    public static String[] guineaPigNames;
    public static String[] hotdogNames;
    public static String[] zebraNames;
    public static String[] camelNames;
    public static String[] snowDevilNames;
    public static String[] ponyNames;
    public static String[] rocketGiraffeNames;

    private static final String BIOME_FORMAT =
            "Entries may be biome IDs, exact names, name:<name>, or dictionary types such as type:SANDY. ";

    private MoreCreepsConfig() {
    }

    public static void sync(Configuration config) {
        MoreCreepsConfig.config = config;
        config.addCustomCategoryComment(MOBS_CATEGORY, "Per-creature switches. A disabled creature never enters the world: no natural spawns, structure spawns or spawn egg. Requires restart.");
        config.addCustomCategoryComment(ITEMS_CATEGORY, "Durability and attack damage of More Creeps items. Requires restart.");
        enableModule = config.getBoolean(
                "EnableModule", CATEGORY, true,
                "Enables RiftFlux's native More Creeps and Weirdos module (port of the 1.12.2 revival). "
                        + "Natural spawns are set in the \"mob spawning\" Whitelist and Blacklist using ids such as riftflux.morecreeps.guineapig. Requires restart."
        );
        playWelcomeSound = config.getBoolean(
                "PlayWelcomeSound", CATEGORY, true,
                "Plays the More Creeps welcome sound when a player joins."
        );

        pyramidGen = config.getBoolean(
                "PyramidGen", WORLD_GEN_CATEGORY, true,
                "Generates the bedrock Pyramid."
        );
        pyramidRarityChance = config.getFloat(
                "PyramidRarityChance", WORLD_GEN_CATEGORY, 1.0F, 0.0F, 100.0F,
                "Percent chance per allowed chunk for a Pyramid, so 1 = 1%."
        );
        pyramidBiomeWhitelist = config.getStringList(
                "PyramidBiomeWhitelist", WORLD_GEN_CATEGORY, new String[0],
                "Biomes where Pyramids may generate (they also need sand where they start, as in 1.2.5). Leave empty to allow every biome in an allowed dimension. "
                        + BIOME_FORMAT + "The biome blacklist takes precedence."
        );
        pyramidBiomeBlacklist = config.getStringList(
                "PyramidBiomeBlacklist", WORLD_GEN_CATEGORY, new String[]{"type:NETHER", "type:END"},
                "Biomes where Pyramids must never generate. Uses the same entry format as PyramidBiomeWhitelist and takes precedence over it."
        );
        pyramidDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "PyramidDimensionWhitelist", WORLD_GEN_CATEGORY, new String[]{"0"},
                "Dimension IDs where Pyramids may generate. Defaults to the overworld (0). Leave empty for every dimension. The dimension blacklist takes precedence."
        ));
        pyramidDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "PyramidDimensionBlacklist", WORLD_GEN_CATEGORY, new String[0],
                "Dimension IDs where Pyramids must never generate. Takes precedence over PyramidDimensionWhitelist."
        ));

        castleGen = config.getBoolean(
                "CastleGen", WORLD_GEN_CATEGORY, true,
                "Generates the Battle Castle."
        );
        castleRarityChance = config.getFloat(
                "CastleRarityChance", WORLD_GEN_CATEGORY, 0.1F, 0.0F, 100.0F,
                "Percent chance per allowed chunk for a Battle Castle, so 0.1 = 0.1%."
        );
        castleBiomeWhitelist = config.getStringList(
                "CastleBiomeWhitelist", WORLD_GEN_CATEGORY, new String[0],
                "Biomes where Battle Castles may generate. Leave empty to allow every biome in an allowed dimension. "
                        + BIOME_FORMAT + "The biome blacklist takes precedence."
        );
        castleBiomeBlacklist = config.getStringList(
                "CastleBiomeBlacklist", WORLD_GEN_CATEGORY, new String[]{"type:NETHER", "type:END"},
                "Biomes where Battle Castles must never generate. Uses the same entry format as CastleBiomeWhitelist and takes precedence over it."
        );
        castleDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "CastleDimensionWhitelist", WORLD_GEN_CATEGORY, new String[]{"0"},
                "Dimension IDs where Battle Castles may generate. Defaults to the overworld (0). Leave empty for every dimension. The dimension blacklist takes precedence."
        ));
        castleDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "CastleDimensionBlacklist", WORLD_GEN_CATEGORY, new String[0],
                "Dimension IDs where Battle Castles must never generate. Takes precedence over CastleDimensionWhitelist."
        ));

        jailActive = config.getBoolean(
                "JailActive", WORLD_GEN_CATEGORY, true,
                "Lets the Lawyer From Hell send players with large fines to jail."
        );

        blood = config.getBoolean("Blood", MISC_CATEGORY, true, "Shows blood effects.");
        rayGunFire = config.getBoolean("RayGunFire", MISC_CATEGORY, true, "Lets ray gun shots set blocks on fire.");
        rayGunMelt = config.getBoolean("RayGunMelt", MISC_CATEGORY, true, "Lets ray gun shots melt and destroy blocks.");
        floobTargetVillagers = config.getBoolean("FloobTargetVillagers", MISC_CATEGORY, true, "Lets Floobs target villagers.");
        floobShipExplode = config.getBoolean("FloobShipExplode", MISC_CATEGORY, false, "Lets Floob Ships explode when destroyed.");
        publicUrination = config.getBoolean("PublicUrination", MISC_CATEGORY, true, "Lets Bums urinate in public.");

        guineaPigNames = config.getStringList("GuineaPigNames", TAMED_NAMES_CATEGORY, MoreCreepsDefaultNames.GUINEA_PIG,
                "Names randomly given to a Guinea Pig when it is tamed.");
        hotdogNames = config.getStringList("HotdogNames", TAMED_NAMES_CATEGORY, MoreCreepsDefaultNames.HOTDOG,
                "Names randomly given to a Hotdog when it is tamed.");
        zebraNames = config.getStringList("ZebraNames", TAMED_NAMES_CATEGORY, MoreCreepsDefaultNames.ZEBRA,
                "Names randomly given to a Zebra when it is tamed.");
        camelNames = config.getStringList("CamelNames", TAMED_NAMES_CATEGORY, MoreCreepsDefaultNames.CAMEL,
                "Names randomly given to a Camel when it is tamed.");
        snowDevilNames = config.getStringList("SnowDevilNames", TAMED_NAMES_CATEGORY, MoreCreepsDefaultNames.SNOW_DEVIL,
                "Names randomly given to a Snow Devil when it is tamed.");
        ponyNames = config.getStringList("PonyNames", TAMED_NAMES_CATEGORY, MoreCreepsDefaultNames.PONY,
                "Names randomly given to a Pony when it is tamed.");
        rocketGiraffeNames = config.getStringList("RocketGiraffeNames", TAMED_NAMES_CATEGORY, MoreCreepsDefaultNames.ROCKET_GIRAFFE,
                "Names randomly given to a Rocket Giraffe when it is tamed.");
    }

    /** Whether the creature registered as {@code riftflux.morecreeps.<name>} may exist. */
    public static boolean isMobEnabled(String name, String displayName) {
        return bool(MOBS_CATEGORY, name, true, "Enables the " + displayName + ".");
    }

    /** Max durability for an item; 0 keeps the item unbreakable. */
    public static int itemDurability(String itemName, int defaultValue) {
        return integer(ITEMS_CATEGORY, itemName + "Durability", defaultValue, 0, 100000, "Durability (uses) of the " + itemName + ".");
    }

    /** Attack damage for a weapon or projectile, in half-hearts. */
    public static float itemDamage(String itemName, float defaultValue) {
        return floating(ITEMS_CATEGORY, itemName + "AttackDamage", defaultValue, 0.0F, 1000.0F, "Attack damage of the " + itemName + " in half-hearts.");
    }

    /**
     * Feature options read on first use by the module's classes (after riftflux.cfg has loaded). Categories should
     * be children of {@link #CATEGORY}, e.g. "mocreeps.pets". The file is saved at the end of module start-up.
     */
    public static boolean bool(String category, String key, boolean defaultValue, String comment) {
        return config.getBoolean(key, category, defaultValue, comment);
    }

    public static int integer(String category, String key, int defaultValue, int min, int max, String comment) {
        return config.getInt(key, category, defaultValue, min, max, comment);
    }

    public static float floating(String category, String key, float defaultValue, float min, float max, String comment) {
        return config.getFloat(key, category, defaultValue, min, max, comment);
    }

    /** Writes options added through the lazy accessors. */
    static void saveIfChanged() {
        if (config != null && config.hasChanged()) {
            RiftFluxConfigSafety.save(config);
        }
    }
}

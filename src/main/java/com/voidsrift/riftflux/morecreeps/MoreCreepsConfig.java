package com.voidsrift.riftflux.morecreeps;

import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.common.config.Property;
import com.voidsrift.riftflux.morecreeps.util.CreepsItemList;
import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;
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
    public static final String DROPS_CATEGORY = "mocreeps.drops";
    public static final String TAMED_NAMES_CATEGORY = "mocreeps.tamed_names";
    public static final String MOBS_CATEGORY = "mocreeps.mobs";
    public static final String ITEMS_CATEGORY = "mocreeps.items";

    /** riftflux.cfg, kept for the lazily read per-mob, per-item and per-feature options below. */
    private static Configuration config;

    public static boolean enableModule;
    public static boolean playWelcomeSound;
    public static float welcomeSoundChance;

    public static boolean pyramidGen;
    public static float pyramidRarityChance;
    public static String[] pyramidBiomeWhitelist;
    public static String[] pyramidBiomeBlacklist;
    public static int[] pyramidDimensionWhitelist;
    public static int[] pyramidDimensionBlacklist;
    public static boolean castleGen;
    public static float castleRarityChance;
    public static String[] castleBiomeWhitelist;
    public static String[] castlePreferredBiomes;
    public static float castleOtherBiomeChance;
    public static String[] castleBiomeBlacklist;
    public static int[] castleDimensionWhitelist;
    public static int[] castleDimensionBlacklist;
    public static boolean jailActive;

    public static boolean blood;
    public static boolean rayGunFire;
    public static boolean rayGunMelt;
    public static boolean rayGunDropsBlocks;
    public static CreepsItemList bumPayments;
    public static CreepsItemList bumGifts;
    public static CreepsItemList rockMonsterDrops;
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
        welcomeSoundChance = config.getFloat(
                "WelcomeSoundChance", CATEGORY, 1.0F, 0.0F, 100.0F,
                "Client-side percent chance to play the welcome sound per login when PlayWelcomeSound is enabled. "
                        + "1 = 1%, 0 disables it, and 100 always plays it."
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
                "PyramidBiomeWhitelist", WORLD_GEN_CATEGORY, new String[]{"type:SANDY"},
                "Biomes where Pyramids may generate (they also need sand where they start, as in 1.2.5). Leave empty to allow every biome in an allowed dimension. "
                        + BIOME_FORMAT + "The biome blacklist takes precedence."
        );
        pyramidBiomeBlacklist = config.getStringList(
                "PyramidBiomeBlacklist", WORLD_GEN_CATEGORY, new String[]{"type:BEACH", "type:MESA"},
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
        castlePreferredBiomes = config.getStringList(
                "CastlePreferredBiomes", WORLD_GEN_CATEGORY,
                new String[]{"type:MOUNTAIN"},
                "Biomes where Battle Castles mostly generate; elsewhere (still within CastleBiomeWhitelist) they are "
                        + "CastleOtherBiomeChance times as common. Empty: every allowed biome is equal. " + BIOME_FORMAT
        );
        castleOtherBiomeChance = config.getFloat(
                "CastleOtherBiomeChance", WORLD_GEN_CATEGORY, 0.1F, 0.0F, 1.0F,
                "How common Battle Castles are outside CastlePreferredBiomes compared to inside them (0 = never, 1 = equally)."
        );
        castleBiomeBlacklist = config.getStringList(
                "CastleBiomeBlacklist", WORLD_GEN_CATEGORY, new String[0],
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
        rayGunDropsBlocks = config.getBoolean("RayGunDropsBlocks", MISC_CATEGORY, true,
                "Blocks destroyed by ray gun shots drop as items (1.2.5 default: false).");
        bumPayments = new CreepsItemList("BumPayments", config.getStringList("BumPayments", MISC_CATEGORY,
                new String[]{"minecraft:iron_ingot|2", "minecraft:gold_ingot|5", "minecraft:diamond|10"},
                "Items a Bum accepts as payment. Format: modid:item[@meta]|maxGifts; he gives back 1 to maxGifts items."));
        bumGifts = new CreepsItemList("BumGifts", config.getStringList("BumGifts", MISC_CATEGORY, new String[0],
                "What a paid Bum gives out. Format: modid:item[@meta]|weight (higher weight = more likely). "
                        + "Empty: any of the first 95 vanilla items, as in 1.2.5."));
        rockMonsterDrops = new CreepsItemList("RockMonsterDrops", config.getStringList("RockMonsterDrops", MISC_CATEGORY,
                new String[]{"minecraft:cobblestone|2", "minecraft:gravel|2", "minecraft:iron_ore|1", "minecraft:mossy_cobblestone|1"},
                "What a Rock Monster drops (0-2 of one entry, more with Looting). Format: modid:item[@meta]|weight. Empty: nothing."));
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
        replayLazyOptions();
    }

    /** Whether the creature registered as {@code riftflux.morecreeps.<name>} may exist. */
    public static boolean isMobEnabled(String name, String displayName) {
        return bool(MOBS_CATEGORY, name, true, "Enables the " + displayName + ". Off: it never enters the world and its spawn egg is hidden. Requires restart.");
    }

    /** Max durability for an item; 0 keeps the item unbreakable. */
    public static int itemDurability(String itemName, int defaultValue) {
        return integer(ITEMS_CATEGORY, itemName + "Durability", defaultValue, 0, 100000, "Durability (uses) of the " + itemName + "; 0 = unbreakable. Requires restart.");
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
        LazyOption option = new LazyOption(LazyOption.BOOLEAN, category, key, comment);
        option.booleanDefault = defaultValue;
        remember(option);
        return option.read().getBoolean(defaultValue);
    }

    public static int integer(String category, String key, int defaultValue, int min, int max, String comment) {
        LazyOption option = new LazyOption(LazyOption.INTEGER, category, key, comment);
        option.intDefault = defaultValue;
        option.intMin = min;
        option.intMax = max;
        remember(option);
        return config.getInt(key, category, defaultValue, min, max, comment);
    }

    public static float floating(String category, String key, float defaultValue, float min, float max, String comment) {
        LazyOption option = new LazyOption(LazyOption.FLOAT, category, key, comment);
        option.floatDefault = defaultValue;
        option.floatMin = min;
        option.floatMax = max;
        remember(option);
        return config.getFloat(key, category, defaultValue, min, max, comment);
    }

    /** An item list option in the RiftFlux {@code modid:item[@meta]|value} form ({@link CreepsItemList}). */
    public static CreepsItemList itemList(String category, String key, String[] defaults, String comment) {
        LazyOption option = new LazyOption(LazyOption.LIST, category, key, comment);
        option.listDefault = defaults;
        remember(option);
        return new CreepsItemList(key, option.read().getStringList());
    }

    /** A loot or drop list option in the RiftFlux {@code modid:item[@meta]|value|min-max} form ({@link CreepsLootList}). */
    public static CreepsLootList lootList(String category, String key, String[] defaults, String comment) {
        LazyOption option = new LazyOption(LazyOption.LIST, category, key, comment);
        option.listDefault = defaults;
        remember(option);
        return new CreepsLootList(key, option.read().getStringList());
    }

    /**
     * Options read by the module's classes, kept so every {@link #sync} registers them again. {@code ModConfig.reload()}
     * reloads riftflux.cfg from disk at load complete, which drops every description that was only set in memory, and
     * the option classes are only read once.
     */
    private static final List<LazyOption> LAZY_OPTIONS = new ArrayList<LazyOption>();

    private static void remember(LazyOption option) {
        LAZY_OPTIONS.add(option);
        option.read();
    }

    private static void replayLazyOptions() {
        for (int i = 0; i < LAZY_OPTIONS.size(); i++) {
            LAZY_OPTIONS.get(i).read();
        }
    }

    /** One lazily read option: registers it with its default, range and description. */
    private static final class LazyOption {
        static final int BOOLEAN = 0;
        static final int INTEGER = 1;
        static final int FLOAT = 2;
        static final int LIST = 3;

        final int type;
        final String category;
        final String key;
        final String comment;
        boolean booleanDefault;
        int intDefault;
        int intMin;
        int intMax;
        float floatDefault;
        float floatMin;
        float floatMax;
        String[] listDefault;

        LazyOption(int type, String category, String key, String comment) {
            this.type = type;
            this.category = category;
            this.key = key;
            this.comment = comment;
        }

        /** Registers the option (setting its description) and returns its property. */
        Property read() {
            String before = commentOf(category, key);
            switch (type) {
                case BOOLEAN:
                    config.getBoolean(key, category, booleanDefault, comment);
                    break;
                case INTEGER:
                    config.getInt(key, category, intDefault, intMin, intMax, comment);
                    break;
                case FLOAT:
                    config.getFloat(key, category, floatDefault, floatMin, floatMax, comment);
                    break;
                default:
                    config.getStringList(key, category, listDefault, comment);
                    break;
            }
            keepComment(category, key, before);
            return config.getCategory(category).get(key);
        }
    }

    private static String commentOf(String category, String key) {
        return config.hasCategory(category) && config.getCategory(category).containsKey(key)
                ? config.getCategory(category).get(key).comment
                : null;
    }

    /**
     * Forge only writes the file when a value changed, so an option that is already in the file never received a new
     * or updated description. Re-setting the unchanged value marks it for the save in {@link #saveIfChanged()}.
     */
    private static void keepComment(String category, String key, String before) {
        Property property = config.getCategory(category).get(key);
        String after = property.comment;
        if (after == null ? before == null : after.equals(before)) {
            return;
        }
        if (property.isList()) {
            property.set(property.getStringList());
        } else {
            property.setValue(property.getString());
        }
    }

    /** Writes options added through the lazy accessors. */
    static void saveIfChanged() {
        if (config != null && config.hasChanged()) {
            RiftFluxConfigSafety.save(config);
        }
    }
}

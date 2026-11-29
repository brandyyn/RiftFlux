package com.voidsrift.riftflux.amethyst;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for RiftFlux amethyst: coloured amethyst blocks, buds and shards, and amethyst geodes. Read while
 * the coremod loads the config (the Et Futurum geode mixin depends on it), so this class must not touch Minecraft
 * classes.
 */
public final class AmethystConfig {
    public static final String CATEGORY = "amethyst";
    public static final String GEODE_COLOR_CATEGORY = CATEGORY + ".geode colors";

    /** Colour names in Glint Rune metadata order (white to black). */
    public static final String[] COLOR_NAMES = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    };

    public static boolean enabled = true;
    public static boolean geodes = true;
    public static boolean disableEtFuturumGeodes = true;
    public static int geodeRarity = 53;
    public static int geodeMinY = 6;
    public static int geodeMaxY = 46;
    /** Filters for every geode; Filter.dimension lists hold dimension IDs, biome lists hold biome entries. */
    public static final Filter geodeFilter = new Filter();
    /** Per colour (Glint Rune metadata order): weight and filters applied on top of {@link #geodeFilter}. */
    public static final int[] geodeColorWeights = new int[COLOR_NAMES.length];
    public static final Filter[] geodeColorFilters = new Filter[COLOR_NAMES.length];
    public static String[] geodeOuterBlocks = {"etfuturum:smooth_basalt", "minecraft:obsidian"};
    public static String[] geodeMiddleBlocks = {"etfuturum:calcite", "minecraft:quartz_block"};
    public static int buddingMode = 0;
    public static String[] enchantingColorWeights = defaultEnchantingColorWeights();
    public static boolean enchantingGlintColor = true;

    private AmethystConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "RiftFlux amethyst: amethyst blocks, budding amethyst, buds, clusters "
                + "and shards in all sixteen Glint Rune colours. Purple keeps the classic amethyst look. Right-click a "
                + "RiftFlux amethyst block, budding amethyst, bud or cluster with a Glint Rune to recolour it (a blank rune "
                + "restores purple), or with Magic Powder for a random colour; each use consumes one item. Requires "
                + "restart.");
        enabled = config.getBoolean("Enabled", CATEGORY, true,
                "Register RiftFlux amethyst blocks and shards. false also disables the geodes below.");
        geodes = config.getBoolean("Geodes", CATEGORY, true,
                "Generate RiftFlux amethyst geodes in new chunks. Each geode has one colour, chosen by the weights in "
                        + "the per-colour categories under \"" + GEODE_COLOR_CATEGORY + "\" among the colours allowed at "
                        + "that dimension and biome.");
        disableEtFuturumGeodes = config.getBoolean("DisableEtFuturumGeodes", CATEGORY, true,
                "Stop Et Futurum Requiem from generating its own amethyst geodes, so new chunks only get RiftFlux "
                        + "geodes. Existing Et Futurum amethyst is not changed.");
        geodeRarity = config.getInt("GeodeRarity", CATEGORY, 53, 1, 1000,
                "A geode is attempted in 1 of this many chunks (1 = every chunk).");
        geodeMinY = config.getInt("GeodeMinY", CATEGORY, 6, 1, 240, "Lowest geode centre height.");
        geodeMaxY = config.getInt("GeodeMaxY", CATEGORY, 46, 1, 240,
                "Highest geode centre height. Values below GeodeMinY use GeodeMinY.");
        geodeFilter.read(config, CATEGORY, "Geode", new String[] {"-1", "1"}, "all RiftFlux amethyst geodes");
        for (int color = 0; color < COLOR_NAMES.length; color++) {
            String category = GEODE_COLOR_CATEGORY + "." + COLOR_NAMES[color];
            config.addCustomCategoryComment(category, "RiftFlux amethyst geodes of colour " + COLOR_NAMES[color]
                    + ". These lists apply on top of the geode lists in the amethyst category; a geode of this colour "
                    + "generates only where both allow it. Requires restart.");
            geodeColorWeights[color] = config.getInt("Weight", category, 1, 0, 1000,
                    "Chance of a geode having this colour, relative to the other colours allowed at that place. "
                            + "0 = never.");
            if (geodeColorFilters[color] == null) {
                geodeColorFilters[color] = new Filter();
            }
            geodeColorFilters[color].read(config, category, "", new String[0], COLOR_NAMES[color] + " geodes");
        }
        geodeOuterBlocks = config.getStringList("GeodeOuterBlocks", CATEGORY,
                new String[] {"etfuturum:smooth_basalt", "minecraft:obsidian"},
                "Outer geode shell. Format: modid:block[@meta]. The first entry that exists is used, so Et Futurum "
                        + "smooth basalt is used when installed and obsidian otherwise.");
        geodeMiddleBlocks = config.getStringList("GeodeMiddleBlocks", CATEGORY,
                new String[] {"etfuturum:calcite", "minecraft:quartz_block"},
                "Middle geode shell. Format: modid:block[@meta]. The first entry that exists is used, so Et Futurum "
                        + "calcite is used when installed and quartz block otherwise.");
        buddingMode = config.getInt("BuddingAmethystMode", CATEGORY, 0, 0, 2,
                "0 = budding amethyst cannot be obtained and breaks when pushed by a piston. 1 = drops with a Silk "
                        + "Touch pickaxe. 2 = drops when mined with a pickaxe.");
        enchantingGlintColor = config.getBoolean("EnchantingGlintColor", CATEGORY, true,
                "Items enchanted in the RiftFlux enchanting table with RiftFlux amethyst shards as fuel get the "
                        + "enchantment glint of the shard's colour (an orange shard gives an orange glint), like a Glint "
                        + "Rune. A glint already applied with a Glint Rune is kept. Et Futurum shards do not change the "
                        + "glint. Requires TakeOverEnchantingTable.");
        enchantingColorWeights = config.getStringList("EnchantingColorWeights", CATEGORY, defaultEnchantingColorWeights(),
                "Enchantment chances per amethyst colour in the RiftFlux enchanting table's fuel slot. Format: "
                        + "colour|enchantment|multiplier. The enchantment's weight (its base chance) is multiplied while "
                        + "shards of that colour are the fuel; several entries for one enchantment multiply. 0 removes the "
                        + "enchantment for that colour. Enchantments are matched by English name (fire_aspect or Fire "
                        + "Aspect), internal name (fire or enchantment.fire) or numeric ID. Colours without entries, and "
                        + "Et Futurum shards, use the normal chances. Unknown colours or enchantments are logged and "
                        + "ignored. Requires TakeOverEnchantingTable.");
    }

    private static String[] defaultEnchantingColorWeights() {
        return new String[] {
                "white|protection|3", "white|feather_falling|3",
                "orange|fire_aspect|3", "orange|flame|3", "orange|fire_protection|2",
                "magenta|looting|3", "magenta|fortune|3",
                "light_blue|respiration|3", "light_blue|aqua_affinity|3", "light_blue|feather_falling|2",
                "yellow|smite|3", "yellow|power|2",
                "lime|efficiency|3", "lime|unbreaking|2",
                "pink|luck_of_the_sea|3", "pink|lure|3",
                "gray|unbreaking|3", "gray|blast_protection|3",
                "light_gray|silk_touch|3", "light_gray|projectile_protection|3",
                "cyan|respiration|2", "cyan|aqua_affinity|2", "cyan|lure|2",
                "blue|infinity|3", "blue|power|2",
                "brown|fortune|3", "brown|efficiency|2",
                "green|bane_of_arthropods|3", "green|thorns|2",
                "red|sharpness|3", "red|knockback|2", "red|punch|2",
                "black|thorns|3", "black|smite|2"
        };
    }

    /**
     * Dimension and biome whitelist/blacklist, in the format of the other RiftFlux world generation lists: blacklists
     * take precedence and an empty whitelist allows everything. Biome entries are resolved by the generator after
     * biomes register.
     */
    public static final class Filter {
        public int[] dimensionWhitelist = new int[0];
        public int[] dimensionBlacklist = new int[0];
        public String[] biomeWhitelist = new String[0];
        public String[] biomeBlacklist = new String[0];

        void read(Configuration config, String category, String prefix, String[] defaultDimensionBlacklist, String what) {
            dimensionWhitelist = parseDimensions(config.getStringList(prefix + "DimensionWhitelist", category,
                    new String[0], "Dimension IDs where " + what + " may generate. Empty allows every dimension. The "
                            + "dimension blacklist takes precedence. Requires restart."), prefix + "DimensionWhitelist");
            dimensionBlacklist = parseDimensions(config.getStringList(prefix + "DimensionBlacklist", category,
                    defaultDimensionBlacklist, "Dimension IDs where " + what + " must never generate. Takes "
                            + "precedence over the dimension whitelist. Requires restart."), prefix + "DimensionBlacklist");
            biomeWhitelist = config.getStringList(prefix + "BiomeWhitelist", category, new String[0],
                    "Biomes where " + what + " may generate. Empty allows every biome. Entries may be biome IDs, exact "
                            + "names, name:<name>, or dictionary types such as type:FOREST. The biome blacklist takes "
                            + "precedence. Requires restart.");
            biomeBlacklist = config.getStringList(prefix + "BiomeBlacklist", category, new String[0],
                    "Biomes where " + what + " must never generate. Same entry format as the biome whitelist; takes "
                            + "precedence over it. Requires restart.");
        }

        /** Unparseable entries are logged and dropped, so they never widen the list. */
        private static int[] parseDimensions(String[] entries, String key) {
            int[] out = new int[entries.length];
            int count = 0;
            for (String entry : entries) {
                String text = entry == null ? "" : entry.trim();
                if (text.isEmpty()) {
                    continue;
                }
                try {
                    out[count++] = Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    org.apache.logging.log4j.LogManager.getLogger("RiftFluxAmethyst")
                            .warn("{}: '{}' is not a dimension ID; entry ignored", key, text);
                }
            }
            return java.util.Arrays.copyOf(out, count);
        }
    }
}

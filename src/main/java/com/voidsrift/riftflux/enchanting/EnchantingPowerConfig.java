package com.voidsrift.riftflux.enchanting;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for enchanting tables: area power, per-block power, power cap, table levels and XP cost. Read
 * while the coremod loads the config, so this class must not touch Minecraft classes.
 */
public final class EnchantingPowerConfig {
    public static final String CATEGORY = "enchanting power";

    public static boolean takeOverTable = true;
    public static String[] fuelItems = new String[] {"riftflux:amethyst_shard@*", "etfuturum:amethyst_shard@*"};
    public static boolean areaPower = true;
    public static int horizontalRadius = 11;
    public static int verticalRadius = 11;
    public static boolean spherical = false;
    public static String[] blockPowers = new String[0];
    public static int maxPower = 50;
    public static int maxLevel = 50;
    /** XP levels taken by options 1, 2 and 3. */
    public static final int[] levelCosts = {5, 5, 10};
    public static boolean showEnchantmentPreviews = false;

    private EnchantingPowerConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Vanilla tables only count bookshelves exactly two blocks away with air "
                + "between. With AreaPower every enchanting power block in the area counts, through walls: bookshelves, "
                + "placed book piles (normal and enchanted books) and any modded block with enchanting power. Works for the "
                + "vanilla and Et Futurum tables. The area is scanned once when an item is placed in the table and reused "
                + "until the table is closed; unloaded chunks are skipped. Requires restart.");
        takeOverTable = config.getBoolean("TakeOverEnchantingTable", CATEGORY, true,
                "Replace the vanilla enchanting table's menu with RiftFlux's 1.8-style enchanting (based on Et Futurum "
                        + "Requiem): a fuel slot, enchantment previews, a per-player seed so reopening does not reroll, and "
                        + "the level, cost and fuel options below. Works with and without Et Futurum; disable Et Futurum's "
                        + "own enchanting table so only the vanilla block is used. false = vanilla menu. Requires restart.");
        fuelItems = config.getStringList("FuelItems", CATEGORY, new String[] {"riftflux:amethyst_shard@*", "etfuturum:amethyst_shard@*"},
                "Items accepted in the fuel slot; option 1/2/3 uses 1/2/3 of them. Format: modid:item[@meta] or "
                        + "ore:name (@* = any metadata, no metadata = metadata 0), e.g. minecraft:dye@4 for lapis. The "
                        + "default accepts RiftFlux amethyst shards of every colour and Et Futurum amethyst shards. The "
                        + "first resolved entry is shown in the menu. Empty = no fuel slot. If no entry resolves (for "
                        + "example RiftFlux amethyst is disabled and Et Futurum is not installed), lapis lazuli is used "
                        + "and a warning is logged.");
        areaPower = config.getBoolean("AreaPower", CATEGORY, true,
                "Count enchanting power from every block in the area below instead of the vanilla ring. false = vanilla.");
        horizontalRadius = config.getInt("HorizontalRadius", CATEGORY, 11, 1, 32,
                "Blocks counted in each horizontal direction from the table.");
        verticalRadius = config.getInt("VerticalRadius", CATEGORY, 11, 0, 32,
                "Blocks counted above and below the table.");
        spherical = config.getBoolean("Spherical", CATEGORY, false,
                "Count an ellipsoid of these radii instead of a box.");
        blockPowers = config.getStringList("BlockPowers", CATEGORY, new String[] {"minecraft:bookshelf@*|1"},
                "Enchanting power per block in the AreaPower area, replacing the block's own value. "
                        + "Format: modid:block[@meta]|power, e.g. minecraft:bookshelf@*|1 or minecraft:obsidian|0.5. "
                        + "@* matches any metadata; an entry without metadata matches metadata 0. Power may be fractional "
                        + "or negative. Blocks not listed keep their own enchanting power. Unknown blocks are logged and "
                        + "ignored. Requires AreaPower.");
        maxPower = config.getInt("MaxPower", CATEGORY, 50, 1, 1000,
                "Highest enchanting power a table can use (15 = vanilla). Reaching MaxLevel needs this much power. "
                        + "Applies to every table, also without AreaPower.");
        maxLevel = config.getInt("MaxLevel", CATEGORY, 50, 1, 1000,
                "Enchantment level the top option reaches at MaxPower (vanilla: 30 at 15 power). Every option is scaled "
                        + "by MaxLevel / (2 x MaxPower), so twice MaxPower keeps the vanilla curve.");
        int[] defaults = {5, 5, 10};
        for (int option = 0; option < 3; option++) {
            levelCosts[option] = config.getInt("LevelCost" + (option + 1), CATEGORY, defaults[option], 0, 1000,
                    "Experience levels taken by enchanting option " + (option + 1) + " of the RiftFlux table. The "
                            + "displayed level is still required. Never more than the option's displayed level. 0 = "
                            + (option + 1) + " level" + (option == 0 ? "" : "s") + " (1.8 rules).");
        }
        showEnchantmentPreviews = config.getBoolean("ShowEnchantmentPreviews", CATEGORY, false,
                "RiftFlux table: show the \"<enchantment> . . . ?\" preview when hovering an option. false hides the "
                        + "preview; the level and fuel cost lines stay.");
    }

    /** Factor from the table's raw level (up to twice MaxPower) to the configured MaxLevel. */
    public static float levelScale() {
        return maxLevel / (2.0F * maxPower);
    }

    /** XP levels charged for an option; {@code tableDefault} is what the table itself would charge. */
    public static int levelsCharged(int slot, int displayedLevel, int tableDefault) {
        int cost = levelCosts[Math.min(Math.max(slot, 0), 2)];
        return cost <= 0 ? tableDefault : Math.min(cost, displayedLevel);
    }
}

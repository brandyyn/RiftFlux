package com.voidsrift.riftflux.diversity;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

import diversity.utils.Economy;
import com.voidsrift.riftflux.util.RiftFluxConfigSafety;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import net.minecraftforge.common.config.Configuration;

import java.util.Map;
import java.util.Set;

/**
 * RiftFlux-owned configuration for the integrated Diversity module.
 *
 * Property names intentionally match Diversity 1.6.1 so every original
 * setting remains recognizable, but all values now live in riftflux.cfg.
 */
public final class DiversityConfig {
    public static final String CATEGORY = "diversity";
    public static final String ECONOMY_CATEGORY = "diversity.economy";

    public static boolean enableDiversity;
    public static boolean structuresAvoidWater;
    public static int glowshroomCaveAttempts;
    public static boolean removeVanillaSpawnEgg;
    public static int tickUntilRandomVillagerBecomesChief;
    public static int aztecSpecialDartChance;
    public static int aztecDartDropMin;
    public static int aztecDartDropMax;
    public static int aztecDartEffectMin;
    public static int aztecDartEffectMax;

    private static final Object2IntLinkedOpenHashMap<String> GENERATION_RATES =
            new Object2IntLinkedOpenHashMap<String>();
    private static final Object2IntLinkedOpenHashMap<String> GENERATION_RATE_DEFAULTS =
            new Object2IntLinkedOpenHashMap<String>();
    private static final Map<String, String> BIOME_GROUPS = new Object2ObjectLinkedOpenHashMap<String, String>();
    private static final Map<String, String> BIOME_GROUP_DEFAULTS = new Object2ObjectLinkedOpenHashMap<String, String>();
    private static final Map<String, String> BIOME_BLACKLISTS = new Object2ObjectLinkedOpenHashMap<String, String>();
    private static final Map<String, String> BIOME_BLACKLIST_DEFAULTS = new Object2ObjectLinkedOpenHashMap<String, String>();
    private static final Object2IntLinkedOpenHashMap<String> BIOME_DEFAULT_WEIGHTS =
            new Object2IntLinkedOpenHashMap<String>();
    private static final Object2IntLinkedOpenHashMap<String> BIOME_DEFAULT_WEIGHT_DEFAULTS =
            new Object2IntLinkedOpenHashMap<String>();
    private static final Map<String, String> BIOME_WEIGHT_RULES = new Object2ObjectLinkedOpenHashMap<String, String>();
    private static final Map<String, String> BIOME_WEIGHT_RULE_DEFAULTS = new Object2ObjectLinkedOpenHashMap<String, String>();
    private static final IntSet STRUCTURE_DIMENSION_WHITELIST = new IntOpenHashSet();
    private static final IntSet STRUCTURE_DIMENSION_BLACKLIST = new IntOpenHashSet();
    private static boolean allStructureDimensions;

    static {
        GENERATION_RATES.put("MAXDISTANCEBETWEENVILLAGES", 32);
        GENERATION_RATES.put("MINDISTANCEBETWEENVILLAGES", 8);
        GENERATION_RATES.put("MAXDISTANCEBETWEENSTRUCTURES", 32);
        GENERATION_RATES.put("MINDISTANCEBETWEENSTRUCTURES", 8);
        GENERATION_RATES.put("MAXDISTANCEBETWEENCAVES", 32);
        GENERATION_RATES.put("MINDISTANCEBETWEENCAVES", 8);
        for (String key : GENERATION_RATES.keySet()) {
            GENERATION_RATE_DEFAULTS.put(key, GENERATION_RATES.getInt(key));
        }

        BIOME_GROUPS.put("EGYPTIAN_PYRAMID", "2,17");
        BIOME_GROUPS.put("AZTEC_PYRAMID", "21,22");
        BIOME_GROUPS.put("CATACOMB", "4");
        BIOME_GROUPS.put("WITCH_HUTT", "6");
        BIOME_GROUPS.put("INN", "1");
        BIOME_GROUPS.put("JUNGLE_VALLEY", "ALL");
        BIOME_GROUPS.put("SHROOM_CAVE", "ALL");
        BIOME_GROUPS.put("YETI_DEN", "13,140");
        BIOME_GROUPS.put("SPIDER_DEN", "29");
        BIOME_GROUPS.put("DWARVEN_CAVE", "ALL");
        BIOME_GROUPS.put("APACHE_VILLAGE", "ALL");
        BIOME_GROUPS.put("AZTEC_VILLAGE", "21");
        BIOME_GROUPS.put("INUIT_VILLAGE", "12");
        BIOME_GROUPS.put("SETTLED_VILLAGE", "1");
        BIOME_GROUPS.put("ZULU_VILLAGE", "35");
        BIOME_GROUPS.put("TIBETAN_VILLAGE", "3");
        BIOME_GROUPS.put("EGYPTIAN_VILLAGE", "2");
        BIOME_GROUPS.put("LAKESIDE_VILLAGE", "6");

        for (String key : BIOME_GROUPS.keySet()) {
            // Diversity structures/caves should not land in ocean biomes by
            // default. Shroom caves generate around Y=42, below sea level, so
            // keep them eligible for ocean biomes unless user blacklists them.
            String blacklist = "SHROOM_CAVE".equals(key) ? "" : "type:OCEAN";
            BIOME_GROUP_DEFAULTS.put(key, BIOME_GROUPS.get(key));
            BIOME_BLACKLIST_DEFAULTS.put(key, blacklist);
            BIOME_DEFAULT_WEIGHT_DEFAULTS.put(key, 10);
            BIOME_WEIGHT_RULE_DEFAULTS.put(key, "");
            BIOME_BLACKLISTS.put(key, blacklist);
            BIOME_DEFAULT_WEIGHTS.put(key, 10);
            BIOME_WEIGHT_RULES.put(key, "");
        }
        BIOME_DEFAULT_WEIGHT_DEFAULTS.put("SHROOM_CAVE", 1);
        BIOME_WEIGHT_RULE_DEFAULTS.put("SHROOM_CAVE", "type:JUNGLE=10,type:SWAMP=10");
        BIOME_DEFAULT_WEIGHTS.put("SHROOM_CAVE", 1);
        BIOME_WEIGHT_RULES.put("SHROOM_CAVE", "type:JUNGLE=10,type:SWAMP=10");
    }

    private DiversityConfig() {
    }

    public static void sync(Configuration config) {
        enableDiversity = config.getBoolean(
                "EnableDiversity",
                CATEGORY,
                true,
                "Enables RiftFlux's integrated Diversity module. Requires restart."
        );
        structuresAvoidWater = config.getBoolean(
                "STRUCTURES_AVOID_WATER",
                CATEGORY,
                true,
                "Prevents Diversity surface structures from generating over physical water blocks. Disable to skip the bounded block-surface checks; biome filters remain active. Requires restart."
        );
        glowshroomCaveAttempts = config.getInt(
                "GLOWSHROOM_CAVE_ATTEMPTS",
                CATEGORY,
                6,
                0,
                64,
                "Erebus glowshroom placement attempts per chunk overlapping a mushroom cave, on fungal floor with air above. Needs The Erebus. 0 disables. Surface glowshrooms are configured separately in the erebus glowshrooms category. Requires restart."
        );
        CavernLiquids.sync(config);
        syncStructureDimensions(config);

        syncGenerationRate(config, "MAXDISTANCEBETWEENVILLAGES");
        syncGenerationRate(config, "MINDISTANCEBETWEENVILLAGES");
        syncGenerationRate(config, "MAXDISTANCEBETWEENSTRUCTURES");
        syncGenerationRate(config, "MINDISTANCEBETWEENSTRUCTURES");
        syncGenerationRate(config, "MAXDISTANCEBETWEENCAVES");
        syncGenerationRate(config, "MINDISTANCEBETWEENCAVES");

        for (Map.Entry<String, String> entry : BIOME_GROUPS.entrySet()) {
            String key = entry.getKey();
            entry.setValue(config.getString(
                    key,
                    CATEGORY,
                    BIOME_GROUP_DEFAULTS.get(key),
                    "Biome whitelist for this Diversity structure group. Accepts ALL, biome IDs, id:<id>, name:<name>, and type:<BiomeDictionary type>. Requires restart."
            ));
            BIOME_BLACKLISTS.put(key, config.getString(
                    key + "_BIOME_BLACKLIST",
                    CATEGORY,
                    BIOME_BLACKLIST_DEFAULTS.get(key),
                    "Biome blacklist; matching entries override the whitelist. Same selector syntax as the whitelist. Requires restart."
            ));
            BIOME_DEFAULT_WEIGHTS.put(key, config.getInt(
                    key + "_WEIGHT",
                    CATEGORY,
                    BIOME_DEFAULT_WEIGHT_DEFAULTS.getInt(key),
                    0,
                    1000000,
                    "Base selection weight when this structure is allowed in a biome. Zero disables it."
            ));
            BIOME_WEIGHT_RULES.put(key, config.getString(
                    key + "_BIOME_WEIGHTS",
                    CATEGORY,
                    BIOME_WEIGHT_RULE_DEFAULTS.get(key),
                    "Comma-separated selector=weight overrides. Highest matching weight wins. Example: type:JUNGLE=10,type:SWAMP=10."
            ));
        }

        tickUntilRandomVillagerBecomesChief = config.getInt(
                "TICK_UNTIL_RANDOM_VILLAGER_BECOMES_CHIEF",
                CATEGORY,
                5000,
                1,
                Integer.MAX_VALUE,
                "Original Diversity chief-selection chance denominator, checked every 70-119 ticks."
        );
        removeVanillaSpawnEgg = config.getBoolean(
                "REMOVE_VANILLA_SPAWN_EGG",
                CATEGORY,
                true,
                "Removes vanilla villager spawn egg ID 120, matching original Diversity behavior."
        );
        aztecSpecialDartChance = config.getInt(
                "AZTEC_SPECIAL_DART_CHANCE",
                CATEGORY,
                35,
                0,
                100,
                "Percent chance for an Aztec blowpipe hunter to spawn with a random Rift Explorer infused dart loadout. The same loadout is used for every shot and drop."
        );
        int[] dartDropRange = parseRange(config.getString(
                "AZTEC_DART_DROP_RANGE",
                CATEGORY,
                "1-3",
                "Number of Rift Explorer darts dropped by an Aztec blowpipe hunter. Use a single number or min-max."
        ), 1, 3, 0, 64);
        aztecDartDropMin = dartDropRange[0];
        aztecDartDropMax = dartDropRange[1];
        int[] dartEffectRange = parseRange(config.getString(
                "AZTEC_DART_EFFECT_RANGE",
                CATEGORY,
                "1-4",
                "Number of unique extra potion effects on an Aztec's dart. Use a single number or min-max. The default maximum is one above the normal Rift Explorer dart cap."
        ), 1, 4, 0, 64);
        aztecDartEffectMin = dartEffectRange[0];
        aztecDartEffectMax = dartEffectRange[1];
        normalizeSpacingPair("MINDISTANCEBETWEENVILLAGES", "MAXDISTANCEBETWEENVILLAGES");
        normalizeSpacingPair("MINDISTANCEBETWEENSTRUCTURES", "MAXDISTANCEBETWEENSTRUCTURES");
        normalizeSpacingPair("MINDISTANCEBETWEENCAVES", "MAXDISTANCEBETWEENCAVES");
    }

    private static void syncStructureDimensions(Configuration config) {
        String whitelist = config.getString(
                "STRUCTURE_DIMENSION_WHITELIST",
                CATEGORY,
                "0",
                "Dimensions where Diversity villages, surface structures, and caves may generate. Comma-separated IDs or ALL. Vanilla generation is unaffected."
        );
        String blacklist = config.getString(
                "STRUCTURE_DIMENSION_BLACKLIST",
                CATEGORY,
                "",
                "Dimensions where Diversity structures may never generate. Blacklist overrides whitelist."
        );
        STRUCTURE_DIMENSION_WHITELIST.clear();
        STRUCTURE_DIMENSION_BLACKLIST.clear();
        allStructureDimensions = parseDimensionList(whitelist, STRUCTURE_DIMENSION_WHITELIST);
        parseDimensionList(blacklist, STRUCTURE_DIMENSION_BLACKLIST);
    }

    private static boolean parseDimensionList(String value, IntSet dimensions) {
        boolean all = false;
        if (value == null) {
            return false;
        }
        for (String part : value.split(",")) {
            String token = part.trim();
            if ("ALL".equalsIgnoreCase(token)) {
                all = true;
                continue;
            }
            try {
                dimensions.add(Integer.valueOf(token));
            } catch (NumberFormatException ignored) {
            }
        }
        return all;
    }

    /**
     * Economy prices reference vanilla Blocks and Items, so this must only run
     * during normal FML pre-init, never while the early mixin loader is active.
     */
    public static void syncEconomy(Configuration config) {
        Economy.syncPrices(config, ECONOMY_CATEGORY);
        if (config.hasChanged()) {
            RiftFluxConfigSafety.save(config);
        }
    }

    private static void syncGenerationRate(Configuration config, String key) {
        int defaultValue = GENERATION_RATE_DEFAULTS.getInt(key);
        GENERATION_RATES.put(key, config.getInt(
                key,
                CATEGORY,
                defaultValue,
                1,
                4096,
                "Original Diversity generation spacing in chunks. Maximum must be greater than minimum. Requires restart."
        ));
    }

    private static void normalizeSpacingPair(String minimumKey, String maximumKey) {
        int minimum = GENERATION_RATES.getInt(minimumKey);
        int maximum = GENERATION_RATES.getInt(maximumKey);
        if (maximum <= minimum) {
            maximum = minimum == 4096 ? 4096 : minimum + 1;
            if (maximum == minimum) {
                minimum = Math.max(1, maximum - 1);
            }
            GENERATION_RATES.put(minimumKey, minimum);
            GENERATION_RATES.put(maximumKey, maximum);
        }
    }

    private static int[] parseRange(String raw, int defaultMinimum, int defaultMaximum, int lowerBound, int upperBound) {
        int minimum = defaultMinimum;
        int maximum = defaultMaximum;
        if (raw != null) {
            String value = raw.trim();
            int separator = value.indexOf('-');
            try {
                if (separator < 0) {
                    minimum = maximum = Integer.parseInt(value);
                } else {
                    minimum = Integer.parseInt(value.substring(0, separator).trim());
                    maximum = Integer.parseInt(value.substring(separator + 1).trim());
                }
            } catch (NumberFormatException ignored) {
                minimum = defaultMinimum;
                maximum = defaultMaximum;
            }
        }
        minimum = Math.max(lowerBound, Math.min(upperBound, minimum));
        maximum = Math.max(lowerBound, Math.min(upperBound, maximum));
        if (maximum < minimum) {
            int swap = minimum;
            minimum = maximum;
            maximum = swap;
        }
        return new int[]{minimum, maximum};
    }

    public static int getGenerationRate(String key) {
        return GENERATION_RATES.containsKey(key) ? GENERATION_RATES.getInt(key) : 1;
    }

    public static String getBiomeGroup(String key) {
        String value = BIOME_GROUPS.get(key);
        return value == null ? "" : value;
    }

    public static String getBiomeBlacklist(String key) {
        String value = BIOME_BLACKLISTS.get(key);
        return value == null ? "" : value;
    }

    public static int getBiomeDefaultWeight(String key) {
        return BIOME_DEFAULT_WEIGHTS.getInt(key);
    }

    public static String getBiomeWeightRules(String key) {
        String value = BIOME_WEIGHT_RULES.get(key);
        return value == null ? "" : value;
    }

    public static boolean isStructureDimensionAllowed(int dimensionId) {
        return !STRUCTURE_DIMENSION_BLACKLIST.contains(dimensionId)
                && (allStructureDimensions || STRUCTURE_DIMENSION_WHITELIST.contains(dimensionId));
    }
}

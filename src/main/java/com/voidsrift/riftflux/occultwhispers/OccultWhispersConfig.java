package com.voidsrift.riftflux.occultwhispers;

import net.minecraftforge.common.config.Configuration;

public final class OccultWhispersConfig {
    private static boolean enabled;
    static int frogSpawnWeight;
    static int lizardSpawnWeight;
    static int fishSpawnWeight;
    static int sharkSpawnWeight;
    static int brownieSpawnWeight;
    static int fomorianSpawnWeight;
    static int impSpawnWeight;
    static int demonSpawnWeight;
    static int sprigganSpawnWeight;
    static int boggartSpawnWeight;
    static int warlockSpawnWeight;
    static int ghostSpawnWeight;
    static int damnedSoulSpawnWeight;
    static int hadesBrownieSpawnWeight;
    static int eternalFirePotionId;
    static boolean underworldEnabled;
    static boolean generateTartarusNetherFortresses;
    static boolean calendarSamhain;
    static int hadesDimensionId;
    static int tartarusDimensionId;
    static int hadesProviderId;
    static int tartarusProviderId;
    static int hadesBiomeId;
    static int tartarusBiomeId;
    static String[] entityIdOverrides;
    static String[] statueRewardRules;

    private OccultWhispersConfig() {}

    public static void sync(Configuration config) {
        enabled = config.getBoolean("EnableModule", "occultwhispers", false,
                "Enables Occult Whispers content. Requires restart.");
        eternalFirePotionId = config.getInt("EternalFirePotionId", "occultwhispers", 31, 0, 65535,
                "Potion ID for Eternal Fire. Must be free and match on client and server. Requires restart.");
        frogSpawnWeight = config.getInt("FrogSpawnWeight", "occultwhispers", 9, 0, 100,
                "Natural frog spawn weight in suitable biomes. Zero disables natural spawns. Requires restart.");
        lizardSpawnWeight = config.getInt("LizardSpawnWeight", "occultwhispers", 9, 0, 100,
                "Natural lizard spawn weight in forests, swamps, and jungles. Zero disables natural spawns. Requires restart.");
        fishSpawnWeight = config.getInt("FishSpawnWeight", "occultwhispers", 6, 0, 100,
                "Natural fish spawn weight in rivers and oceans. Zero disables natural spawns. Requires restart.");
        sharkSpawnWeight = config.getInt("SharkSpawnWeight", "occultwhispers", 3, 0, 100,
                "Natural shark spawn weight in oceans. Zero disables natural spawns. Requires restart.");
        brownieSpawnWeight = config.getInt("BrownieSpawnWeight", "occultwhispers", 9, 0, 100,
                "Natural brownie spawn weight in forests and swamps. Zero disables natural spawns. Requires restart.");
        fomorianSpawnWeight = config.getInt("FomorianSpawnWeight", "occultwhispers", 9, 0, 100,
                "Natural fomorian spawn weight in forests and swamps. Zero disables natural spawns. Requires restart.");
        impSpawnWeight = config.getInt("ImpSpawnWeight", "occultwhispers", 4, 0, 100,
                "Natural imp spawn weight in the Nether. Zero disables natural spawns. Requires restart.");
        demonSpawnWeight = config.getInt("DemonSpawnWeight", "occultwhispers", 12, 0, 100,
                "Natural demon spawn weight in the Nether and Tartarus. Zero disables natural spawns. Requires restart.");
        sprigganSpawnWeight = config.getInt("SprigganSpawnWeight", "occultwhispers", 4, 0, 100,
                "Natural Spriggan spawn weight in forests and swamps. Zero disables natural spawns. Requires restart.");
        boggartSpawnWeight = config.getInt("BoggartSpawnWeight", "occultwhispers", 9, 0, 100,
                "Natural Boggart spawn weight in swamps. Zero disables natural spawns. Requires restart.");
        warlockSpawnWeight = config.getInt("WarlockSpawnWeight", "occultwhispers", 5, 0, 100,
                "Natural Warlock spawn weight in forests. Zero disables natural spawns. Requires restart.");
        ghostSpawnWeight = config.getInt("GhostSpawnWeight", "occultwhispers", 2, 0, 100,
                "Default natural Vengeful Ghost spawn weight in Hades. Zero removes the default spawn. Requires restart.");
        damnedSoulSpawnWeight = config.getInt("DamnedSoulSpawnWeight", "occultwhispers", 7, 0, 100,
                "Default natural Damned Soul spawn weight in Tartarus. Zero removes the default spawn. Requires restart.");
        hadesBrownieSpawnWeight = config.getInt("HadesBrownieSpawnWeight", "occultwhispers", 1, 0, 100,
                "Default natural Brownie spawn weight in Hades. Zero removes this default spawn. Requires restart.");
        calendarSamhain = config.getBoolean("CalendarSamhain", "occultwhispers", true,
                "Start Samhain naturally on October 31 in the server's time zone. The Grave Dirt rite works independently.");
        underworldEnabled = config.getBoolean("EnableUnderworld", "occultwhispers", false,
                "Enables the Hades and Tartarus dimensions and their travel rites. Requires restart.");
        generateTartarusNetherFortresses = config.getBoolean("GenerateTartarusNetherFortresses", "occultwhispers", false,
                "Generate Nether fortresses in new Tartarus chunks when world structures are enabled. Requires restart.");
        hadesDimensionId = config.getInt("HadesDimensionId", "occultwhispers", 80, 2, 65535,
                "Free dimension ID for Hades. Must match on client and server. Requires restart.");
        tartarusDimensionId = config.getInt("TartarusDimensionId", "occultwhispers", 90, 2, 65535,
                "Free dimension ID for Tartarus. Must match on client and server. Requires restart.");
        hadesProviderId = config.getInt("HadesProviderId", "occultwhispers", 0, 0, 65535,
                "Free world provider type ID for Hades. Zero uses HadesDimensionId. Must match on client and server. Requires restart.");
        tartarusProviderId = config.getInt("TartarusProviderId", "occultwhispers", 0, 0, 65535,
                "Free world provider type ID for Tartarus. Zero uses TartarusDimensionId. Must match on client and server. Requires restart.");
        // Accept extended IDs here; registration validates against the actual biome registry capacity.
        hadesBiomeId = config.getInt("HadesBiomeId", "occultwhispers", 108, 0, 65535,
                "Free biome ID for the Meadows of Asphodel. IDs above 255 require EndlessIDs or an equivalent "
                        + "ID-extension mod. Registration checks the active biome registry capacity and rejects occupied IDs. "
                        + "Must match on client and server. Requires restart.");
        tartarusBiomeId = config.getInt("TartarusBiomeId", "occultwhispers", 109, 0, 65535,
                "Free biome ID for Tartarus. IDs above 255 require EndlessIDs or an equivalent "
                        + "ID-extension mod. Registration checks the active biome registry capacity and rejects occupied IDs. "
                        + "Must match on client and server. Requires restart.");
        entityIdOverrides = config.getStringList("EntityIdOverrides", "occultwhispers", new String[0],
                "Optional Forge mod entity ID overrides. One registered name|positive ID per line, e.g. occultwhispers.frog|10001. "
                        + "Omitted names keep their stable IDs. Must match on client and server. Requires restart.");
        statueRewardRules = config.getStringList("StatueRewards", "occultwhispers", new String[0],
                "Optional server-side rewards at cult statues and the Abrahamic Altar. One rule per line. Requires restart.\n"
                        + "offering|shrine|minTier|input@meta|inputCount|reward@meta|rewardCount\n"
                        + "milestone|shrine|minTier|reward@meta|rewardCount\n"
                        + "count|shrine|everyNOfferings|reward@meta|rewardCount\n"
                        + "Use registered modid:item names. Metadata defaults to 0. Inputs also accept @* and ore:name.\n"
                        + "Use the statue's cult ID (e.g. thor), lord for the altar, or baphomet. Baphomet tiers use Soul Taint; others use Faith.\n"
                        + "The highest eligible exchange wins. Milestones pay once per player and shrine on interaction. Count rules repeat.");
    }

    public static boolean enabled() {
        return enabled;
    }
}

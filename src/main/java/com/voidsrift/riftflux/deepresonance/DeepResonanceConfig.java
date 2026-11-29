package com.voidsrift.riftflux.deepresonance;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for the Deep Resonance module: a self-contained port of McJty's Deep Resonance crystal power
 * generation without McJtyLib or ElecCore. Nothing is registered when the module is disabled.
 */
public final class DeepResonanceConfig {
    public static final String CATEGORY = "deepresonance";

    /** Crystal colour names in Glint Rune metadata order (white to black), then the natural (untinted) crystal. */
    public static final String[] COLOR_NAMES = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black", "natural"
    };

    public static boolean enabled = true;

    // World generation
    public static boolean oreEnabled = true;
    public static int[] oreDimensionBlacklist = {-1};
    public static boolean oreDimensionWhitelist = true;
    public static int oreMinVein = 5;
    public static int oreMaxVein = 12;
    public static int oreVeinsPerChunk = 3;
    public static int oreMinY = 4;
    public static int oreMaxY = 120;
    public static int crystalChunkChance = 50;
    public static int crystalTries = 10;
    public static int[] crystalDimensionBlacklist = {0, -1};
    public static boolean crystalDimensionWhitelist = true;
    public static String[] crystalColors = defaultCrystalColors();
    public static String[] overchargeChances = {"0|1", "-1|2"};
    public static float overchargeMinStrength = 110.0F;
    public static float overchargeMaxStrength = 200.0F;

    // Power
    public static int maximumKiloRF = 1000000;
    public static int maximumRFPerTick = 20000;

    // Generator
    public static int startupTime = 70;
    public static int shutdownTime = 70;
    public static float generatorVolume = 1.0F;
    public static float loopVolumeFactor = 1.0F;
    public static int rfPerGeneratorBlock = 500000;
    public static int rfPerTickGenerator = 100000;
    public static int maxCrystalsPerBlock = 2;
    public static int maxRFInputPerBlock = 10000;
    public static int collectorHorizontalRange = 10;
    public static int collectorVerticalRange = 1;

    // Smelter
    public static int smelterRfPerTick = 200;
    public static int smelterRfPerOre = 10;
    public static int smelterRfMaximum = 50000;
    public static int smelterProcessTime = 200;
    public static int smelterLavaCost = 200;
    public static int smelterRclPerOre = 200;

    // Purifier
    public static int purifierTicksPerPurify = 100;
    public static int purifierRclPerPurify = 200;
    public static int purifierAddedPurity = 25;
    public static int purifierMaxPurity = 85;

    // Crystalizer
    public static int crystalizerRfPerTick = 200;
    public static int crystalizerRfPerRcl = 20;
    public static int crystalizerRfMaximum = 50000;
    public static int crystalizerRclPerCrystal = 6000;
    public static int crystalizerRclPerTick = 1;

    // Valve
    public static int valveTicksPerOperation = 5;
    public static int valveRclPerOperation = 100;

    // Laser
    public static int laserRfPerTick = 2000;
    public static int laserRfPerCatalyst = 4000;
    public static int laserTicks10PerCatalyst = 4;
    public static int laserRfMaximum = 100000;
    public static int laserLiquidMaximum = 20000;
    public static int laserMinLiquidPerCrystal = 2000;
    public static int laserMaxLiquidPerCrystal = 10000;
    public static int laserRclPerCatalyst = 500;
    public static int laserLiquidPerCatalyst = 50;
    public static String[] laserBonuses = defaultLaserBonuses();

    // Radiation
    public static boolean radiation = true;
    public static float minRadiationRadius = 5.0F;
    public static float maxRadiationRadius = 30.0F;
    public static float minRadiationStrength = 100.0F;
    public static float maxRadiationStrength = 1000000.0F;
    public static float strengthGrowthFactor = 0.001F;
    public static float strengthDecreasePerTick = 5.0F;
    public static float[] radiationLevels = {50000.0F, 100000.0F, 200000.0F, 500000.0F, 1000000.0F};
    public static float destructionLevel = 200000.0F;
    public static float destructionChance = 0.02F;
    public static float maxRadiationMeter = 200000.0F;
    public static float explosionRadiationFactor = 1.3F;
    public static float minExplosion = 6.0F;
    public static float maxExplosion = 17.0F;
    public static float absoluteMaxExplosion = 20.0F;
    public static float shieldObsidian = 0.2F;
    public static float shieldDenseObsidian = 0.05F;
    public static float shieldDenseGlass = 0.1F;
    public static float shieldLead = 0.1F;
    public static float[] suitProtection = {0.0F, 0.25F, 0.5F, 0.75F, 0.95F};
    public static int plateRadiationStrength = 20000;
    public static int plateRadiationRadius = 10;
    public static int plateRadiationTicks = 100;
    public static int overlayX = 10;
    public static int overlayY = 10;

    // Crystal recolouring
    public static boolean runeRecolor = true;
    public static boolean powderStarBeams = true;
    public static int starBeamParticlesPerTick = 2;

    private DeepResonanceConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Deep Resonance: crystal power generation (resonating ore, crystals, "
                + "generator multiblock, energy collector, smelter, purifier, crystalizer, infusing laser, tanks and "
                + "valves). Natural crystals keep the original look and can be dyed any of the sixteen Glint Rune colours. "
                + "Right-click a crystal with a Glint Rune to recolour it (a blank rune restores the natural crystal) and with Magic Powder to toggle "
                + "star-rail sparkle beams. Requires restart.");
        enabled = config.getBoolean("Enabled", CATEGORY, true, "Register the Deep Resonance blocks, items and machines.");

        oreEnabled = config.getBoolean("OreEnabled", CATEGORY, true, "Generate resonating ore in new chunks.");
        oreDimensionBlacklist = config.get(CATEGORY, "OreDimensionBlacklist", new int[] {-1},
                "Dimension IDs where resonating ore does not generate. The ore replaces netherrack in hell dimensions "
                        + "and stone elsewhere.").getIntList();
        oreDimensionWhitelist = config.getBoolean("OreDimensionBlacklistAsWhitelist", CATEGORY, true,
                "Treat OreDimensionBlacklist as a whitelist: ore only generates in the listed dimensions (default: "
                        + "the Nether only).");
        oreMinVein = config.getInt("OreMinVeinSize", CATEGORY, 5, 1, 64, "Minimum resonating ore vein size.");
        oreMaxVein = config.getInt("OreMaxVeinSize", CATEGORY, 12, 1, 64,
                "Maximum resonating ore vein size. Values below OreMinVeinSize use OreMinVeinSize.");
        oreVeinsPerChunk = config.getInt("OreVeinsPerChunk", CATEGORY, 3, 0, 64, "Resonating ore veins attempted per chunk.");
        oreMinY = config.getInt("OreMinY", CATEGORY, 4, 0, 255, "Lowest resonating ore height.");
        oreMaxY = config.getInt("OreMaxY", CATEGORY, 120, 1, 255,
                "Highest resonating ore height. Values below OreMinY use OreMinY.");
        crystalChunkChance = config.getInt("CrystalChunkChance", CATEGORY, 50, 0, 100000,
                "A natural crystal is attempted in 1 of this many chunks. 0 disables natural crystals.");
        crystalTries = config.getInt("CrystalTries", CATEGORY, 10, 1, 64,
                "Positions tried per chunk when placing a natural crystal in an underground air pocket.");
        crystalDimensionBlacklist = config.get(CATEGORY, "CrystalDimensionBlacklist", new int[] {0, -1},
                "Dimension IDs where natural crystals do not generate. Crystals grow from rock (stone, netherrack, "
                        + "resonating ore and other rock-material blocks) on floors, ceilings and walls of underground air "
                        + "pockets. Add 7 to the whitelist for the Twilight Forest.").getIntList();
        crystalDimensionWhitelist = config.getBoolean("CrystalDimensionBlacklistAsWhitelist", CATEGORY, true,
                "Treat CrystalDimensionBlacklist as a whitelist: crystals only generate in the listed dimensions "
                        + "(default: the Overworld and the Nether).");
        overchargeChances = config.getStringList("CrystalOverchargeChances", CATEGORY, new String[] {"0|1", "-1|2"},
                "Chance in percent that a natural crystal spawns overcharged, per dimension. Format: dimension|percent "
                        + "(example: 7|1.5 for the Twilight Forest). Unlisted dimensions never spawn overcharged crystals. "
                        + "Overcharged crystals hold far more than 100% strength and come full of power, but they are impure: "
                        + "they radiate hard and explode violently.");
        overchargeMinStrength = config.getFloat("CrystalOverchargeMinStrength", CATEGORY, 110.0F, 100.0F, 1000.0F,
                "Lowest strength (percent) of an overcharged crystal.");
        overchargeMaxStrength = config.getFloat("CrystalOverchargeMaxStrength", CATEGORY, 200.0F, 100.0F, 1000.0F,
                "Highest strength (percent) of an overcharged crystal. Values below the minimum use the minimum.");
        crystalColors = config.getStringList("CrystalColors", CATEGORY, defaultCrystalColors(),
                "Natural crystal colours and weights. Format: colour|weight with a Glint Rune colour (white, orange, "
                        + "magenta, light_blue, yellow, lime, pink, gray, light_gray, cyan, purple, blue, brown, green, "
                        + "red, black) or natural for the original uncoloured crystal. A colour without a weight has weight 1; weight 0 never generates. Unknown colours "
                        + "are logged and ignored. Empty = natural only.");

        maximumKiloRF = config.getInt("CrystalMaximumKiloRF", CATEGORY, 1000000, 1, 2000000000,
                "Thousands of RF a crystal with 100% strength holds.");
        maximumRFPerTick = config.getInt("CrystalMaximumRFPerTick", CATEGORY, 20000, 0, 20000,
                "RF/t a crystal with 100% efficiency gives.");

        startupTime = config.getInt("GeneratorStartupTicks", CATEGORY, 70, 1, 10000, "Generator start-up time in ticks.");
        shutdownTime = config.getInt("GeneratorShutdownTicks", CATEGORY, 70, 1, 10000, "Generator shut-down time in ticks.");
        generatorVolume = config.getFloat("GeneratorVolume", CATEGORY, 1.0F, 0.0F, 4.0F,
                "Generator sound volume. 0 disables the sounds.");
        loopVolumeFactor = config.getFloat("GeneratorLoopVolumeFactor", CATEGORY, 1.0F, 0.0F, 1.0F,
                "Relative volume of the running generator loop.");
        rfPerGeneratorBlock = config.getInt("RFPerGeneratorBlock", CATEGORY, 500000, 1, 2000000000,
                "RF stored per generator block.");
        rfPerTickGenerator = config.getInt("GeneratorRFPerTickPerSide", CATEGORY, 100000, 0, 2000000000,
                "RF/t a generator block pushes into each adjacent RF receiver.");
        maxCrystalsPerBlock = config.getInt("MaxCrystalsPerGeneratorBlock", CATEGORY, 2, 1, 64,
                "Crystals one generator block supports.");
        maxRFInputPerBlock = config.getInt("MaxRFInputPerGeneratorBlock", CATEGORY, 10000, 1, 2000000000,
                "Crystal RF/t one generator block supports.");
        collectorHorizontalRange = config.getInt("CollectorHorizontalRange", CATEGORY, 10, 1, 16,
                "Horizontal distance an energy collector searches for crystals.");
        collectorVerticalRange = config.getInt("CollectorVerticalRange", CATEGORY, 1, 0, 16,
                "Vertical distance an energy collector searches for crystals.");

        smelterRfPerTick = config.getInt("SmelterRFInput", CATEGORY, 200, 0, 100000, "Smelter RF/t input.");
        smelterRfPerOre = config.getInt("SmelterRFPerTick", CATEGORY, 10, 0, 100000, "Smelter RF/t while smelting.");
        smelterRfMaximum = config.getInt("SmelterRFStorage", CATEGORY, 50000, 0, 1000000000, "Smelter RF storage.");
        smelterProcessTime = config.getInt("SmelterTicks", CATEGORY, 200, 10, 10000, "Ticks to smelt one ore.");
        smelterLavaCost = config.getInt("SmelterLavaPerOre", CATEGORY, 200, 1, 16000, "Lava (mB) per ore.");
        smelterRclPerOre = config.getInt("SmelterRCLPerOre", CATEGORY, 200, 1, 16000, "Liquid crystal (mB) per ore.");

        purifierTicksPerPurify = config.getInt("PurifierTicks", CATEGORY, 100, 1, 10000, "Ticks per purifying step.");
        purifierRclPerPurify = config.getInt("PurifierRCLPerStep", CATEGORY, 200, 1, 16000, "Liquid crystal (mB) per step.");
        purifierAddedPurity = config.getInt("PurifierAddedPurity", CATEGORY, 25, 1, 100, "Purity % added per step.");
        purifierMaxPurity = config.getInt("PurifierMaxPurity", CATEGORY, 85, 1, 100, "Highest purity % the purifier reaches.");

        crystalizerRfPerTick = config.getInt("CrystalizerRFInput", CATEGORY, 200, 0, 100000, "Crystalizer RF/t input.");
        crystalizerRfPerRcl = config.getInt("CrystalizerRFPerStep", CATEGORY, 20, 0, 100000, "Crystalizer RF per step.");
        crystalizerRfMaximum = config.getInt("CrystalizerRFStorage", CATEGORY, 50000, 0, 1000000000, "Crystalizer RF storage.");
        crystalizerRclPerCrystal = config.getInt("CrystalizerRCLPerCrystal", CATEGORY, 6000, 10, 100000,
                "Liquid crystal (mB) per crystal.");
        crystalizerRclPerTick = config.getInt("CrystalizerRCLPerTick", CATEGORY, 1, 1, 100000, "Liquid crystal (mB) per tick.");

        valveTicksPerOperation = config.getInt("ValveTicks", CATEGORY, 5, 1, 10000, "Ticks per valve transfer.");
        valveRclPerOperation = config.getInt("ValveRCLPerTransfer", CATEGORY, 100, 1, 16000, "Liquid crystal (mB) per transfer.");

        laserRfPerTick = config.getInt("LaserRFInput", CATEGORY, 2000, 0, 100000, "Infusing laser RF/t input.");
        laserRfPerCatalyst = config.getInt("LaserRFPerCatalyst", CATEGORY, 4000, 0, 1000000, "RF per catalyst item.");
        laserTicks10PerCatalyst = config.getInt("LaserTenTicksPerCatalyst", CATEGORY, 4, 1, 10000,
                "Multiples of 10 ticks per catalyst item.");
        laserRfMaximum = config.getInt("LaserRFStorage", CATEGORY, 100000, 0, 1000000000, "Infusing laser RF storage.");
        laserLiquidMaximum = config.getInt("LaserCrystalLiquidMaximum", CATEGORY, 20000, 1, 100000000,
                "Liquefied spent crystal the laser holds (not liquid crystal).");
        laserMinLiquidPerCrystal = config.getInt("LaserMinLiquidPerCrystal", CATEGORY, 2000, 1, 10000000,
                "Liquefied crystal from a 0% strength crystal.");
        laserMaxLiquidPerCrystal = config.getInt("LaserMaxLiquidPerCrystal", CATEGORY, 10000, 1, 10000000,
                "Liquefied crystal from a 100% strength crystal.");
        laserRclPerCatalyst = config.getInt("LaserRCLPerCatalyst", CATEGORY, 500, 1, 16000,
                "Liquid crystal (mB) improved per catalyst item.");
        laserLiquidPerCatalyst = config.getInt("LaserLiquidPerCatalyst", CATEGORY, 50, 1, 10000000,
                "Liquefied crystal used per catalyst item.");
        laserBonuses = config.getStringList("LaserCatalysts", CATEGORY, defaultLaserBonuses(),
                "Infusing laser catalysts. Format: modid:item|beam|purity|strength|efficiency with beam blue, red, green "
                        + "or yellow and each bonus as change:limit in percent (a positive change raises the value up to "
                        + "the limit, a negative change lowers it down to the limit; limits scale with liquid quality). "
                        + "Use 0:0 for no change. Unknown items are logged and ignored.");

        radiation = config.getBoolean("Radiation", CATEGORY, true,
                "Impure crystals in a running generator, powered resonating plate blocks and exploding crystals create "
                        + "radiation that harms living things (hunger, slowness, weakness, poison, wither by strength), "
                        + "poisons dirt and strips leaves. false disables all radiation and its handlers.");
        minRadiationRadius = config.getFloat("RadiationMinRadius", CATEGORY, 5.0F, 0.0F, 128.0F, "Radiation radius of a 0% efficiency crystal.");
        maxRadiationRadius = config.getFloat("RadiationMaxRadius", CATEGORY, 30.0F, 0.0F, 128.0F, "Radiation radius of a 100% efficiency crystal.");
        minRadiationStrength = config.getFloat("RadiationMinStrength", CATEGORY, 100.0F, 0.0F, 1.0E9F, "Radiation strength of a 0% strength crystal.");
        maxRadiationStrength = config.getFloat("RadiationMaxStrength", CATEGORY, 1000000.0F, 0.0F, 1.0E9F, "Radiation strength of a 100% strength crystal.");
        strengthGrowthFactor = config.getFloat("RadiationGrowthFactor", CATEGORY, 0.001F, 0.0F, 1.0F,
                "Fraction of its maximum strength a source gains per tick while fed.");
        strengthDecreasePerTick = config.getFloat("RadiationDecayPerTick", CATEGORY, 5.0F, 0.0F, 1.0E6F, "Strength a source loses per tick.");
        for (int i = 0; i < radiationLevels.length; i++) {
            radiationLevels[i] = config.getFloat("RadiationLevel" + i, CATEGORY, radiationLevels[i], 0.0F, 1.0E9F,
                    "Felt strength below which effect tier " + i + " applies (tiers add hunger, slowness, weakness, poison, wither).");
        }
        destructionLevel = config.getFloat("RadiationDestructionLevel", CATEGORY, 200000.0F, 0.0F, 1.0E9F,
                "Source strength above which destruction events (poisoned dirt, stripped leaves, fire, harm) can happen.");
        destructionChance = config.getFloat("RadiationDestructionChance", CATEGORY, 0.02F, 0.0F, 1.0F,
                "Chance per half second of a destruction event for each strong source.");
        maxRadiationMeter = config.getFloat("RadiationMonitorMaximum", CATEGORY, 200000.0F, 1.0F, 1.0E9F,
                "Strength shown as a full radiation monitor.");
        explosionRadiationFactor = config.getFloat("ExplosionRadiationFactor", CATEGORY, 1.3F, 0.01F, 100.0F,
                "An exploding crystal's radiation radius is multiplied and its strength divided by this.");
        minExplosion = config.getFloat("CrystalExplosionMin", CATEGORY, 6.0F, 0.0F, 100.0F, "Explosion power of an empty or weak crystal.");
        maxExplosion = config.getFloat("CrystalExplosionMax", CATEGORY, 17.0F, 0.0F, 100.0F, "Explosion power of a full 100% strength crystal.");
        absoluteMaxExplosion = config.getFloat("CrystalExplosionCap", CATEGORY, 20.0F, 0.0F, 100.0F,
                "Highest crystal explosion power. 0 disables crystal explosions.");
        shieldObsidian = config.getFloat("ShieldObsidian", CATEGORY, 0.2F, 0.0F, 1.0F, "Radiation let through by obsidian (0 blocks all, 1 none).");
        shieldDenseObsidian = config.getFloat("ShieldDenseObsidian", CATEGORY, 0.05F, 0.0F, 1.0F, "Radiation let through by dense obsidian.");
        shieldDenseGlass = config.getFloat("ShieldDenseGlass", CATEGORY, 0.1F, 0.0F, 1.0F, "Radiation let through by dense glass.");
        shieldLead = config.getFloat("ShieldLead", CATEGORY, 0.1F, 0.0F, 1.0F, "Radiation let through by blockLead ore-dictionary blocks.");
        for (int i = 1; i < suitProtection.length; i++) {
            suitProtection[i] = config.getFloat("SuitProtection" + i, CATEGORY, suitProtection[i], 0.0F, 1.0F,
                    "Radiation blocked with " + i + " radiation suit piece(s) worn.");
        }
        plateRadiationStrength = config.getInt("PlateBlockRadiationStrength", CATEGORY, 20000, 0, 1000000000,
                "Radiation from a resonating plate block with a redstone signal. 0 disables it.");
        plateRadiationRadius = config.getInt("PlateBlockRadiationRadius", CATEGORY, 10, 1, 64, "Plate block radiation radius.");
        plateRadiationTicks = config.getInt("PlateBlockRadiationTicks", CATEGORY, 100, 1, 100000, "Ticks one plate block pulse feeds.");
        overlayX = config.getInt("RadiationOverlayX", CATEGORY, 10, -1, 10000,
                "Screen X of the radiation text while holding a monitor. -1 hides it.");
        overlayY = config.getInt("RadiationOverlayY", CATEGORY, 10, 0, 10000, "Screen Y of the radiation text.");

        runeRecolor = config.getBoolean("RuneRecolor", CATEGORY, true,
                "Right-clicking a crystal with a Glint Rune recolours it and its beam; one rune is used.");
        powderStarBeams = config.getBoolean("MagicPowderStarBeams", CATEGORY, true,
                "Right-clicking a crystal with Magic Powder toggles star-rail sparkle beams; one powder is used.");
        starBeamParticlesPerTick = config.getInt("StarBeamParticlesPerTick", CATEGORY, 2, 1, 16,
                "Sparkles spawned per star beam per tick on each client within 48 blocks.");
    }

    private static String[] defaultCrystalColors() {
        String[] entries = new String[COLOR_NAMES.length];
        for (int i = 0; i < entries.length; i++) {
            entries[i] = COLOR_NAMES[i] + (i == DRColor.NATURAL ? "|4" : "|1");
        }
        return entries;
    }

    private static String[] defaultLaserBonuses() {
        return new String[] {
                "minecraft:diamond|blue|5:100|0:0|0:0",
                "minecraft:emerald|green|8:100|0:0|0:0",
                "minecraft:ender_pearl|green|2:100|0:0|0:0",
                "minecraft:redstone|red|-1:0|5:60|0:0",
                "minecraft:gunpowder|red|-5:0|8:70|4:60",
                "minecraft:glowstone_dust|yellow|-2:0|6:50|3:50",
                "minecraft:blaze_powder|yellow|-6:0|5:70|5:70",
                "minecraft:quartz|blue|-1:0|0:0|7:80",
                "minecraft:nether_star|red|-60:0|90:100|90:100",
                "minecraft:ghast_tear|yellow|-20:0|25:100|15:100",
                "minecraft:slime_ball|green|0:0|0:0|-10:1",
                "minecraft:coal|red|-1:0|-10:0|0:0"
        };
    }
}

package com.voidsrift.riftflux;

import com.voidsrift.riftflux.util.ConfigResolver;
import com.voidsrift.riftflux.util.RiftFluxConfigSafety;
import com.voidsrift.riftflux.util.RiftFluxConfiguration;
import com.voidsrift.riftflux.world.MoonPhaseHelper;
import com.voidsrift.riftflux.chronos.ChronosDimensionSettings;
import cpw.mods.fml.common.FMLLog;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.io.File;
import makamys.mclib.config.item.RucksackConfigHelper;
import com.voidsrift.riftflux.dualhotbar.DualHotbarConfig;
import com.voidsrift.riftflux.diversity.DiversityConfig;
import com.voidsrift.riftflux.dimensiontransition.DimensionTransitionConfig;
import com.voidsrift.riftflux.client.PostProcessDimensionSettings;
import com.voidsrift.riftflux.terraarts.TerraArtsChestDimensionSettings;

public class ModConfig {
    private static final int ENDLESS_IDS_ENCHANTMENT_MAX_ID = 32767;
    private static final int ENDLESS_IDS_POTION_MAX_ID = 65535;
    private static final int ENDLESS_IDS_BIOME_MAX_ID = 65535;
    private static final String PALARIA_CATEGORY = "palaria";
    private static final String MOB_SPAWNING_CATEGORY = "mobspawning";
    private static final String MOB_SPAWNER_CATEGORY = "mob spawners";
    private static final String POST_PROCESSING_CATEGORY = "post processing";
    private static final String RENDER_RESOLUTION_CATEGORY = "render resolution";
    private static final String CLAY_SOLDIERS_CATEGORY = "claysoldiers";
    private static final String SMALL_PLATE_PRESSER_CATEGORY = "smallplatepresser";
    private static final String LOOT_CATEGORY = "loot";
    private static final String BETTER_STORAGE_CATEGORY = "BetterStorage";
    private static final String BETTER_STORAGE_TILE_CATEGORY = "BetterStorage.tile";
    private static final String BETTER_STORAGE_ITEM_CATEGORY = "BetterStorage.item";
    private static final String BETTER_STORAGE_ENCHANTMENT_CATEGORY = "BetterStorage.enchantment";
    private static final String BETTER_STORAGE_GENERAL_CATEGORY = "BetterStorage.general";
    private static final String RPG_INVENTORY_CATEGORY = "RPGInventory";
    private static final String SKINPORT_CATEGORY = "SkinPort";
    private static final String WOLF_ARMOUR_STORAGE_CATEGORY = "WolfArmourStorage";
    private static final String TERRA_ARTS_CATEGORY = "TerraArts";
    private static final String TERRA_ARTS_WORLD_CATEGORY = "TerraArts.world";
    private static final String TERRA_ARTS_ACCESSORIES_CATEGORY = "TerraArts.accessories";
    private static final String TERRA_ARTS_CLIENT_CATEGORY = "TerraArts.client";
    private static final String EARTHWORKS_CATEGORY = "Earthworks";
    private static final String EARTHWORKS_WORLD_CATEGORY = "Earthworks.world";
    private static final String FERRETS_CATEGORY = "Ferrets";
    private static final String ISOMETRIC_PHOTO_MODE_CATEGORY = "Isometric Photo Mode";
    private static final String FREELOOK_CATEGORY = "Freelook";
    private static final String CHRONOS_CATEGORY = "chronos";
    private static final String DIMENSION_TRANSITIONS_CATEGORY = "dimension transitions";
    private static final String SERVERSIDE_OPTIMIZATIONS_CATEGORY = "serverside optimizations";
    private static final String DISPLAY_CATEGORY = "display";
    private static final String[] DEFAULT_DIMENSION_TRANSITION_ROUTES = {
            "0|DOWN|-10|-1|255|EQUIVALENT",
            "-1|UP|255|0|255|EQUIVALENT"
    };
    private static final String[] NO_DIMENSION_TRANSITION_ACCESS_RULES = new String[0];
    private static final String[] DEFAULT_MOB_SPAWN_WHITELIST = new String[]{
            "riftflux.DemonEye|300|1-3|0",
            "riftflux.Cyclops|77|1|0",
            "riftflux.FlowerMan|330|1-2|0|forest,magical,river|Flower Forest,Forest,wheatfield",
            "riftflux.EnderTroll|150|1|0|forest,coniferous|wheatfield",
            "riftflux.Jaxx|150|1|0||wheatfield||night",
            "riftflux.BlackWidow|450|1-2|0|forest,coniferous|wheatfield",
            "riftflux.PumpkinZombie|450|3-5|0||wheatfield",
            "riftflux.PumpkinSkeleton|450|2-4|0||wheatfield",
            "riftflux.PumpkinCreeper|250|1-3|0||wheatfield",
            "riftflux.Creeptile|150|2-3|0||Extreme Hills,Extreme Hills Edge,Jungle,JungleHills",
            "riftflux.RaptorChicken|150|4-6|0||Extreme Hills,Extreme Hills Edge,Jungle,JungleHills",
            "riftflux.Cowasaurus|150|2-3|0||Extreme Hills,Extreme Hills Edge,Jungle,JungleHills",
            "riftflux.EnderWalker|150|2-5|0,1",
            "riftflux.Nimatin|88|1|0||Extreme Hills,Extreme Hills Edge,Jungle,JungleHills",
            "riftflux.EnderRaptorChicken|150|1|1,0||Sky",
            "riftflux.MagmaRaptorChicken|150|1|-1",
            "riftflux.Axolotl|330|1-3|0|swamp,river,jungle",
            "riftflux.duck|660|3-4|0|river",
            "riftflux.quackling|440|1-2|0|swamp,river",
            "riftflux.soot_sprite|800|2-8|0|magical,spooky",
            "riftflux.slingshot_skeleton|20|1-3|0",
            "riftflux.morecreeps.army_guy|7|1-4||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND|",
            "riftflux.morecreeps.babymummy|8|2-4||SANDY|",
            "riftflux.morecreeps.bigbaby|7|1||PLAINS,WASTELAND,CONIFEROUS,SWAMP,MUSHROOM|",
            "riftflux.morecreeps.blacksoul|7|2-4||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH,NETHER|",
            "riftflux.morecreeps.blorp|8|1-3||PLAINS,FOREST,SWAMP,MUSHROOM|",
            "riftflux.morecreeps.bubblescum|7|2-4||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.bum|6|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.camel|6|2-4||SANDY,SAVANNA|",
            "riftflux.morecreeps.cameljockey|6|1-4||SANDY,SAVANNA|",
            "riftflux.morecreeps.caveman|5|2-4||WASTELAND,MOUNTAIN,HILLS,CONIFEROUS|",
            "riftflux.morecreeps.desert_lizard|7|1-4||SANDY,SAVANNA|",
            "riftflux.morecreeps.digbug|5|1-2||FOREST,SWAMP,JUNGLE,MUSHROOM|",
            "riftflux.morecreeps.disco_mole|7|2-4||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.evilscientist|5|1||PLAINS,WASTELAND,CONIFEROUS,SWAMP|",
            "riftflux.morecreeps.floob|5|1-4||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.floobship|2|1|||Sky",
            "riftflux.morecreeps.g|5|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.googoat|6|1-3||PLAINS,MOUNTAIN,HILLS,FOREST,JUNGLE,SWAMP|",
            "riftflux.morecreeps.growbot_gregg|5|1-3||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.guineapig|10|1-5||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.hippo|7|1-4||RIVER,SWAMP,JUNGLE,SAVANNA|",
            "riftflux.morecreeps.horsehead|5|1-3||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.hotdog|10|1-3||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.hunchback|9|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.invisible_man|8|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.kid|7|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.lawyer_from_hell|9|2-6||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.lolliman|6|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.mandog|7|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.mummy|8|1-5||SANDY|",
            "riftflux.morecreeps.non_swimmer|5|1-2||BEACH,RIVER|",
            "riftflux.morecreeps.old_lady|5|1-2||PLAINS,FOREST,SWAMP,JUNGLE|",
            "riftflux.morecreeps.ponygirl|6|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.preacher|7|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.raging_bull|4|1||PLAINS,SANDY|",
            "riftflux.morecreeps.robot_ted|8|1-3||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.robot_todd|8|1-3||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.rock_monster|7|1-4||MOUNTAIN,HILLS,SANDY|",
            "riftflux.morecreeps.rocketgiraffe|6|1-3||SAVANNA,PLAINS,JUNGLE|",
            "riftflux.morecreeps.sneakysal|6|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.morecreeps.snowdevil|7|1-3||SNOWY|",
            "riftflux.morecreeps.thief|8|1||PLAINS,FOREST,MOUNTAIN,HILLS,SANDY,SWAMP,JUNGLE,WASTELAND,MUSHROOM,BEACH|",
            "riftflux.aquaticabyss.serpent|1|1-2|||Deep Ocean",
            "riftflux.aquaticabyss.seahorse|4|1-3|||Deep Ocean",
            "riftflux.aquaticabyss.sailfish|1|1-5|||Deep Ocean",
            "riftflux.aquaticabyss.swordfish|1|1-4|||Deep Ocean",
            "riftflux.morecreeps.zebra|7|2-4||SAVANNA,PLAINS|",
            "invasion:night_mobs|240|1-3"
    };
    private static final String[] DEFAULT_MOB_SPAWN_BLACKLIST = new String[]{
            "riftflux.Axolotl|||0|snowy",
            "riftflux.duck|||0|snowy",
            "riftflux.quackling|||0|snowy",
            "riftflux.slingshot_skeleton|||0||MushroomIsland,MushroomIslandShore"
    };
    private static final String[] DEFAULT_MOB_SPAWN_WHITELIST_ONLY_BIOMES = new String[0];
    private static final Map<String, String> RIFTFLUX_NATURAL_MOB_CONFIG_IDS = buildRiftFluxNaturalMobConfigIds();
    private static final String[] DEFAULT_JUKEBOX_TRACK_TIMINGS = new String[]{
            "13=178",
            "cat=185",
            "blocks=345",
            "chirp=185",
            "far=174",
            "mall=197",
            "mellohi=96",
            "stal=150",
            "strad=188",
            "ward=251",
            "11=71",
            "wait=238"
    };
    private static final String[] DEFAULT_ZELDA_HEART_COLOR_TIERS = new String[]{
            "10=EE8100",
            "20=E5CE00",
            "30=00DA00",
            "40=0C9DF1",
            "50=9859FF",
            "60=EE98FB",
            "70=FB658B",
            "80=FBD78B",
            "90=03EFEC",
            "100=B7E7FD"
    };
    private static final String[] DEFAULT_HEART_CRYSTAL_GENERATION_COLOR_CHANCES = new String[]{
            "BLUE=0.001",
            "GREEN=0.001",
            "PURPLE=0.001",
            "ORANGE=0.001",
            "YELLOW=0.001",
            "CYAN=0.001",
            "MAGENTA=0.001",
            "WHITE=0.001",
            "BLACK=0.001",
            "GRAY=0.001",
            "LIME=0.001",
            "GOLD=0.001"
    };
    private static final String[] DEFAULT_FISHING_WATER_BLOCKS = new String[]{
            "fluid:water"
    };
    private static final String[] DEFAULT_FISHING_FISH = new String[]{
            "balloon_fish|common|18",
            "hot_air_balloon_fish|uncommon|10",
            "weather_balloon_fish|exquisite|2",
            "water_balloon_fish|uncommon|10",
            "red_balloon_fish|uncommon|10",
            "peanut_butter_jellyfish|common|18",
            "grape_pbj_fish|uncommon|10",
            "crunchy_pbj_fish|rare|5",
            "strawberry_pbj_fish|rare|5",
            "concord_grape_pbj_fish|legendary|1",
            "cat_fish|common|18",
            "siamese_cat_fish|rare|5",
            "alley_cat_fish|uncommon|10",
            "tabby_cat_fish|uncommon|10",
            "tom_cat_fish|rare|5",
            "clown_fish|common|18",
            "sad_clown_fish|uncommon|10",
            "party_clown_fish|common|18",
            "circus_clown_fish|rare|5",
            "frozen_fish|uncommon|10",
            "star_fish|common|18",
            "five_star_fish|common|18",
            "rock_star_fish|uncommon|10",
            "shining_star_fish|rare|5",
            "all_star_fish|legendary|1",
            "holey_mackerel|exquisite|2",
            "dog_fish|uncommon|10",
            "bull_dog_fish|legendary|1",
            "hot_dog_fish|rare|5",
            "dalmatian_dog_fish|uncommon|10",
            "puppy_dog_fish|common|18",
            "devil_ray|legendary|1",
            "amore_eel|common|18",
            "electric_amore_eel|uncommon|10",
            "nurse_shark|uncommon|10",
            "clara_nurse_shark|rare|5",
            "florence_nurse_shark|legendary|1",
            "king_crab|common|18",
            "alaskan_king_crab|exquisite|2",
            "old_king_crab|exquisite|2",
            "moon_fish|common|18",
            "full_moon_fish|legendary|1",
            "crescent_moon_fish|rare|5",
            "new_moon_fish|uncommon|10",
            "half_moon_fish|exquisite|2",
            "harvest_moon_fish|rare|5",
            "sea_horse|common|18",
            "rocking_sea_horse|uncommon|10",
            "clydesdale_sea_horse|rare|5",
            "arabian_sea_horse|exquisite|2",
            "pool_shark|common|18",
            "kiddie_pool_shark|rare|5",
            "swimming_pool_shark|rare|5",
            "olympic_pool_shark|exquisite|2",
            "brown_bear_acuda|common|18",
            "black_bear_acuda|common|18",
            "koala_bear_acuda|uncommon|10",
            "honey_bear_acuda|rare|5",
            "polar_bear_acuda|rare|5",
            "panda_bear_acuda|exquisite|2",
            "kodiac_bear_acuda|exquisite|2",
            "grizzly_bear_acuda|legendary|1",
            "cutthroat_trout|common|18",
            "captain_cutthroat_trout|rare|5",
            "scurvy_cutthroat_trout|exquisite|2",
            "piano_tuna|uncommon|10",
            "baby_grand_piano_tuna|exquisite|2",
            "grand_piano_tuna|legendary|1",
            "upright_piano_tuna|rare|5",
            "player_piano_tuna|rare|5"
    };
    private static final String[] DEFAULT_FISHING_RARITY_COLORS = new String[]{
            "common|white",
            "uncommon|green",
            "rare|blue",
            "exquisite|gold",
            "legendary|red"
    };
    private static final String[] DEFAULT_FISHING_LOOT_POOLS = new String[0];
    private static final String[] DEFAULT_FISHING_LOOT_POOL_NAMES = new String[]{
            "standard|riftflux.fishing.pool.standard",
            "exquisite|riftflux.fishing.pool.exquisite",
            "dream|riftflux.fishing.pool.dream"
    };
    private static final String[] DEFAULT_FISHING_ROD_RULES = new String[]{
            "*|1|global|global|global|global|global|mixed|standard|1|1.0|1|0|global",
            "riftflux:jellybean_lace|1|global|global|global|global|global|global|global|2|0.75|2|15|riftflux:textures/entity/fishing_hook_jellybean.png"
    };
    private static final String[] DEFAULT_FISHING_ROD_BLACKLIST = new String[0];
    private static final String[] DEFAULT_FISHING_EVENT_RULES = new String[]{
            "normal|1.0|-1",
            "day|1.0|-1",
            "night|1.0|-1",
            "rain|1.0|-1",
            "thunder|1.0|-1",
            "weather|1.0|-1",
            "fog|1.0|-1",
            "mist|2.0|-1",
            "sun_event|1.0|-1",
            "moon_event|1.0|-1"
    };
    private static final String[] DEFAULT_TERRA_ARTS_CHEST_LOOT_POOL_SELECTIONS = new String[]{
            "iron|dungeonChest",
            "gold|dungeonChest",
            "diamond|dungeonChest",
            "gemstone|dungeonChest",
            "darkness|dungeonChest"
    };
    private static final String[] DEFAULT_TERRA_ARTS_CHEST_LOCK_COMPATIBILITY = new String[]{
            "wooden|iron,gold,diamond,gemstone,darkness",
            "gold|iron,gold,diamond,gemstone,darkness",
            "diamond|iron,gold,diamond,gemstone,darkness",
            "gemstone|diamond,gemstone,darkness",
            "darkness|diamond,gemstone,darkness"
    };
    private static final String[] DEFAULT_TERRA_ARTS_CHEST_LOOT_POOL_ENTRIES = new String[0];
    private static final String[] DEFAULT_TERRA_ARTS_CHEST_TERRA_ARTS_ITEMS_BY_TIER = new String[]{
            "iron|regenBand,aglet,iceSkates,obsidianSkull",
            "gold|baloonRed,hermesBoots,windBracer,flippers,divingGear",
            "diamond|luckyHorseshoe,cobaltShield,starCloak,titansGlove,goldenCross,waterWalkers,jellyfishsNeclase,magmaStone",
            "gemstone|cloudInABottle,blizzardInABottle,sandstormInABottle,rocketBoots,lavaWalkers,obsidianHorseshoe,obsidianShield,jellyfishsDG,lavaAmulet,golemsEye,sunStone,moonStone,luckyEmerald",
            "darkness|ankh,cloudInABaloon,blizzardInABaloon,sandstormInABaloon,fluffyBoots,wings,starVeil,ankhShield,ADG,celestialStone,paladinsShield"
    };
    private static final int[] DEFAULT_TERRA_ARTS_KEY_MAX_STACK_SIZES = new int[]{1, 1, 1, 1, 1};

    public static Configuration config;
    public static boolean enableConfigHotReload;
    public static boolean replaceWindowIcon;
    public static String windowIconPath;
    public static boolean disableEntityShadows;
    public static boolean cacheEmptyPotionEffects;
    public static boolean disableItemShadows;
    public static boolean armourersWorkshopDisableWardrobeDisplaySettingsTab;
    public static boolean disableVanillaHorizon;
    public static boolean keepMountWhenTeleporting;
    public static boolean mushroomsIgnoreLight;
    public static boolean mushroomsSpreadUseNaturalRules;
    public static int mushroomSpreadDensityLimit;
    public static int brownMushroomSpreadChance;
    public static int redMushroomSpreadChance;
    public static int blueMushroomSpreadChance;
    public static int phosMushroomSpreadChance;
    public static int mushroomNaturalGrowthChance;
    public static boolean mushroomNaturalGrowthRequiresSky;
    public static boolean throwableFireCharges;
    public static int fireChargeThrowCooldownTicks;
    public static int fireChargeMaxStackSize;
    public static float ghastFireballBlockResistanceMultiplier;
    public static boolean spidersNoFallDamage;
    public static boolean slimesNoFallDamage;
    public static boolean slimesSwim;
    public static boolean slimesNoDrown;
    public static boolean drowningBubbles;
    public static int drowningBubblesAirPercent;
    /** Air (out of vanilla's 300) at or below which drowning bubbles appear, derived from drowningBubblesAirPercent. */
    public static int drowningBubblesMaxAir;
    public static boolean drowningSounds;
    public static boolean drowningVision;
    public static int drowningVisionAirPercent;
    /** Air (out of vanilla's 300) below which drowning vision starts closing in, from drowningVisionAirPercent. */
    public static int drowningVisionStartAir;
    /** Client ticks below the start air until drowning vision reaches full darkness. */
    public static int drowningVisionFadeTicks;
    public static float drowningVisionMaxDarkness;
    public static boolean alwaysEatWhenFull;
    public static boolean milkDoesNotClearPotionEffects;
    public static int potionMaxStackSize;
    public static int tntMaxStackSize;
    public static int eyeOfEnderMaxStackSize;
    public static boolean dimensionTransitionsEnabled;
    public static int dimensionTransitionCheckIntervalTicks;
    public static int dimensionTransitionSafeSearchRadius;
    public static int dimensionTransitionSafeSearchVerticalDepth;
    public static int dimensionTransitionCooldownTicks;
    public static int dimensionTransitionFailedSearchRetryTicks;
    public static boolean dimensionTransitionShowFailureMessages;
    public static boolean dimensionTransitionFallbackToWorldSpawn;
    public static String[] dimensionTransitionRoutes;
    public static String[] dimensionTransitionRequiredInventoryItems;
    public static String[] dimensionTransitionRequiredAcquiredItems;
    private static final int VANILLA_POTION_ID_SLOWNESS = 2;
    private static final int VANILLA_POTION_ID_CONFUSION = 9;
    private static final int VANILLA_POTION_ID_REGENERATION = 10;
    private static final int VANILLA_POTION_ID_RESISTANCE = 11;
    private static final int VANILLA_POTION_ID_FIRE_RESISTANCE = 12;
    private static final int VANILLA_POTION_ID_INVISIBILITY = 14;

    public static boolean enableChromatiCraftMixin;

    public static boolean DisableAether2Portal;

    public static boolean hasSound;


    public static boolean playerOnlyHurtSound;
    public static boolean disableChickenClucking;
    public static double playerOnlyHurtSoundOofChance;
    public static boolean otherPlayersOOF;
    public static boolean hasShader;
    public static boolean skinPortRenderArmBackfaces;

    public static boolean disableStrataVents;

    public static boolean disableStrataOreVeins;
    public static boolean fixGeoStrataCrystalSpikeWaterlogging;
    public static boolean enableGeoStrataCeilingCrystalSpikes;
    public static boolean enableGeoStrataWallCrystalSpikes;
    public static boolean enableGeoStrataCrystalSpikeMatchedHitboxes;
    public static boolean stabilizeGeoStrataDecoGenShapes;
    public static boolean disableGeoStrataCrystalSpikeHeightDarkening;
    public static int geoStrataCrystalSpikeTextureBrightnessPercent;
    public static boolean disableGeoStrataCrystalSpikeFullbright;
    public static boolean disableGeoStrataArcticSpiresFreezing;
    public static boolean disableDragonAPILogging;
    public static boolean fixBuildCraftNEIEmptyOreInputs;
    public static boolean playDragonAPIStartupJingle;
    public static boolean optimizeDragonAPIParticleRenderLoop;
    public static boolean optimizeDragonAPICustomParticleInstancing;
    public static boolean fixChocolateQuestPlayerInfoResetRace;
    public static boolean optimizeAetherJumpStateAccess;
    public static boolean optimizeChocolateQuestStamina;
    public static boolean fixChromaticraftBallLightningBatchFlush;
    public static boolean fixChromaticraftPylonDepthOcclusion;
    public static boolean fixDragonAPIAngelicaTileBatching;
    public static boolean deferParticlesUntilAfterClouds;
    public static boolean restoreEntityPushingPlayer;
    public static boolean optimizedEntityCollisions;
    public static boolean clientPushingLocalPlayerOnly;
    public static boolean restingEntities;
    public static String[] restingEntitiesExcluded;
    public static int restingEntitiesRetryTicks;
    public static boolean restingEntitiesQuietTracking;
    public static boolean skipUnwatchedEntityPackets;
    public static boolean restingCarts;
    public static int mobLootPickupInterval;
    public static boolean cacheMobGriefingRule;
    public static boolean optimizedEntitySounds;
    public static boolean optimizedPlayerQueries;
    public static boolean optimizedTrackerChunkWatch;
    public static boolean playerStomping;
    public static boolean playerStompingOnlyPlayers;
    public static float playerStompingDamageMultiplier;
    public static float playerStompingFallDamageMultiplier;
    public static float mobStompingDamageMultiplier;
    public static float mobStompingFallDamageMultiplier;
    public static boolean optimizeDragonAPIBlockRenderFastPaths;
    public static boolean optimizeDragonAPIEntityRenderLoopFastPaths;
    public static boolean optimizeDragonAPIParticleRenderFastPaths;
    public static boolean limitDragonAPIParticleRenderDistance;
    public static boolean optimizeChromatiCraftRenderEventFastPaths;
    public static boolean optimizeChromatiCraftAbilityReads;
    public static boolean optimizeChromatiCraftHudElementDispatch;
    public static boolean chromatiCraftHudOverlaysAtCacheRate;
    public static boolean optimizeLambdaLibAuxGuiDispatch;
    public static boolean optimizeSignPictureChatRebuild;
    public static boolean optimizeChromatiCraftWorldShaderDispatch;
    public static boolean optimizeChromatiCraftCliffsChunkGeneration;
    public static boolean removeChromatiCraftItemSuffix;
    public static boolean disableChromatiCraftItemFabricator;
    public static boolean disableChromatiCraftPylonProximityOverlay;
    public static int[] chromatiCraftCrystalDimensionWhitelist;
    public static int[] chromatiCraftCrystalDimensionBlacklist;
    public static boolean chromatiCraftNetherBedrockBreakableLikeObsidian;
    public static boolean chromatiCraftNetherStructureShieldBreakableLikeObsidian;
    public static boolean chromatiCraftNetherStructureHutEnabled;
    public static boolean chromatiCraftNetherStructureTempleEnabled;
    public static boolean chromatiCraftNetherStructureMazeEnabled;
    public static boolean chromatiCraftNetherStructureSpiralEnabled;
    public static boolean chromatiCraftNetherStructureDioramaEnabled;
    public static boolean chromatiCraftNetherHolesEnabled;
    public static boolean chromatiCraftNetherLavaRiversEnabled;
    public static int chromatiCraftNetherStructureHutY;
    public static int chromatiCraftNetherStructureTempleY;
    public static int chromatiCraftNetherStructureMazeY;
    public static int chromatiCraftNetherStructureSpiralY;
    public static int chromatiCraftNetherStructureDioramaY;
    public static int chromatiCraftNetherHolesY;
    public static int chromatiCraftNetherLavaRiverMinY;
    public static int chromatiCraftNetherLavaRiverMaxY;
    public static boolean disableThermalDynamicsFacades;
    public static boolean fixChocolateQuestDivideByZero;
    public static boolean hideChocolateQuestGeneratingStructureOverlay;
    public static boolean thaumcraftOnlyWarpResearchRequiresMinigame;
    public static boolean thaumcraftSkinPortThaumometerCompat;
    public static boolean thaumcraftAlternateThaumometerHoldingPose;
    public static boolean thaumcraftCrucibleExplodesWhenOverflowBlocked;
    public static int thaumcraftCrucibleOverflowCheckRadius;
    public static boolean thaumcraftDisableCrucibleDuplication;
    public static boolean thaumcraftEssentiaTrailIgnoresBlocks;
    public static boolean thaumcraftEerieBiomeHeavyDarkFog;
    public static boolean thaumcraftTaintedLandHeavyDarkFog;
    public static float thaumcraftEerieBiomeFogThicknessPercent;
    public static float thaumcraftTaintedLandFogThicknessPercent;
    public static float thaumcraftEerieBiomeFogFadeSeconds;
    public static float thaumcraftTaintedLandFogFadeSeconds;

    public static boolean enableArmorMixin;

    public static boolean changeArmorBarAmount;

    public static float protectionMultiplier;
    public static float playerArmorCap;
    public static float mobArmorCap;

    public static boolean enableChestLaunch;
    public static float chestLaunchHorizontal;
    public static float chestLaunchUpward;

    public static boolean enableFullExplosionDrops;
    public static boolean explosionsIgnoreThinPlantsForExposure;

    public static boolean enableMeleeDamageTooltip;
    public static boolean enableUniversalDurabilityTooltip;
    public static boolean showInfiniteDurabilityTooltip;
    /**
     * Legacy Minecraft formatting sequence for the configured "Infinite"
     * tooltip word. Keep this as a string so the early core-plugin config
     * pass does not initialize Minecraft's EnumChatFormatting class before
     * the launcher has finished defining vanilla classes.
     */
    public static String infiniteDurabilityTooltipColor;

    private static Map<String, String> buildRiftFluxNaturalMobConfigIds() {
        HashMap<String, String> ids = new HashMap<String, String>();
        ids.put("demoneye", "riftflux.DemonEye");
        ids.put("cyclops", "riftflux.Cyclops");
        ids.put("flowerman", "riftflux.FlowerMan");
        ids.put("endertroll", "riftflux.EnderTroll");
        ids.put("jaxx", "riftflux.Jaxx");
        ids.put("blackwidow", "riftflux.BlackWidow");
        ids.put("pumpkinzombie", "riftflux.PumpkinZombie");
        ids.put("pumpkinskeleton", "riftflux.PumpkinSkeleton");
        ids.put("pumpkincreeper", "riftflux.PumpkinCreeper");
        ids.put("creeptile", "riftflux.Creeptile");
        ids.put("raptorchicken", "riftflux.RaptorChicken");
        ids.put("cowasaurus", "riftflux.Cowasaurus");
        ids.put("enderwalker", "riftflux.EnderWalker");
        ids.put("nimatin", "riftflux.Nimatin");
        ids.put("enderraptorchicken", "riftflux.EnderRaptorChicken");
        ids.put("magmaraptorchicken", "riftflux.MagmaRaptorChicken");
        ids.put("axolotl", "riftflux.Axolotl");
        ids.put("duck", "riftflux.duck");
        ids.put("quackling", "riftflux.quackling");
        ids.put("sootsprite", "riftflux.soot_sprite");
        ids.put("slingshotskeleton", "riftflux.slingshot_skeleton");
        return ids;
    }

    // Combat tweaks
    public static boolean enableFistDamageBoost;
    public static float fistDamageAmount;
    public static boolean enableStickDamageBonus;
    public static float stickDamageBonus;
    public static boolean enableThornsArmorTweaks;
    public static float vanillaArrowInaccuracy;
    public static boolean bowArrowsFromScreenCenter;
    public static float bowProjectileRenderDistance;
    public static float riftExplorerSpecialArrowInaccuracy;
    public static float riftExplorerDartInaccuracy;
    public static float riftExplorerPebbleInaccuracy;
    public static boolean enableToroHealthModule;
    public static boolean toroHealthShowDamageParticles;
    public static boolean toroHealthShowThroughWalls;
    public static float toroHealthParticleSize;
    public static int toroHealthHealColor;
    public static int toroHealthDamageColor;

    public static boolean reworkVillageGolems;
    public static int initialVillageGolems;
    public static boolean disableWitchingGadgetsVillageHouseGeneration;

    public static boolean disableSleepRainClear;
    public static boolean enableChronosModule;
    public static double chronosBaseTimescale;
    public static double chronosDayDurationMinutes;
    public static double chronosNightDurationMinutes;
    public static double chronosFirstDayDurationMinutes;
    public static int chronosNightStartTick;
    public static double chronosSleepMaximumMultiplier;
    public static double chronosSleepRampUpSeconds;
    public static double chronosSleepRampDownSeconds;
    public static int[] chronosDimensionWhitelist;
    public static int[] chronosDimensionBlacklist;
    public static Int2ObjectMap<ChronosDimensionSettings> chronosDimensionSettings;
    public static boolean jukeboxAutoLoopEnabled;
    public static int jukeboxLoopDelaySeconds;
    public static int jukeboxUnknownTrackLoopAfterSeconds;
    public static String[] jukeboxTrackTimings;
    public static String[] jukeboxAutoLoopBlacklist;
    public static boolean jukeboxRedstoneRestartEnabled;
    public static boolean pulseLockedHoppers;
    public static String[] riftFluxLootEntries;

    public static boolean enableBedChill;

    // Item pickup star (client)
    public static boolean enableItemPickupStar;
    public static boolean itemPickupStarOnStackIncrease; // highlight simple count increases too?
    public static boolean itemPickupStarClearHeldItem;
    public static boolean itemPickupStarClearOnInventoryClose;
    public static boolean itemPickupStarShowHotbarHud;
    public static boolean enableHotbarSelectorTexture;
    public static boolean hotbarSelectorAboveItemText;
    public static boolean enableHeldItemTooltipRarityColor;
    public static boolean alwaysShowHeldItemTooltip;
    public static boolean showHungerWhileRiding;
    public static boolean showExperienceWhileRidingHorse;
    public static boolean enableFenceTextureModule;
    public static boolean disableFencePumpkinConnections;
    public static boolean dualHotbarShowMountedHealth;
    public static boolean dualHotbarUseCustomMountOnboardPrompt;
    public static boolean enableJackOLanternHelmet;
    public static boolean disablePumpkinOverlay;
    public static boolean centerCrosshair;
    public static boolean disableUnderwaterOverlay;
    public static boolean fixUnderwaterMobDarkening;
    public static boolean fixLateStartingSoundsCutOff;
    public static boolean enablePostProcessing;
    public static boolean enablePostProcessMultipliedExposure;
    public static boolean enableAngelicaFullscreenQuadVbo;
    public static boolean postProcessConfigHotSwap;
    public static int[] postProcessDimensionWhitelist;
    public static int[] postProcessDimensionBlacklist;
    public static int[] postProcessCelestialBloomDimensionWhitelist;
    public static int[] postProcessCelestialBloomDimensionBlacklist;
    public static Int2ObjectMap<PostProcessDimensionSettings> postProcessDimensionOverrides;
    private static PostProcessDimensionSettings postProcessGlobalSettings;
    public static float postProcessGamma;
    public static float postProcessBrightness;
    public static float postProcessContrast;
    public static float postProcessExposure;
    public static float postProcessSunExposureCompensationPercent;
    public static float postProcessMoonExposureCompensationPercent;
    public static float postProcessSunEventExposureCompensationPercent;
    public static float postProcessMoonEventExposureCompensationPercent;
    public static float postProcessSaturationPercent;
    public static float postProcessVibrancyPercent;
    public static float postProcessLuminosityPercent;
    public static float postProcessRedMultiplier;
    public static float postProcessGreenMultiplier;
    public static float postProcessBlueMultiplier;
    public static float postProcessColorGradeShadowProtection;
    public static float postProcessBloomStrengthPercent;
    public static float postProcessBloomThreshold;
    public static boolean postProcessMistBloomHaloFix;
    public static boolean enablePostProcessMasks;
    public static boolean disableEntityBloom;
    public static float postProcessBloomRadiusPixels;
    public static float postProcessBloomResolutionPercent;
    public static boolean enablePostProcessWorldBloomCache;
    public static boolean enablePostProcessWorldBloomPreblur;
    public static float postProcessWorldBloomPreblurResolutionPercent;
    private static float postProcessWorldBloomPreblurResolutionScale;
    public static boolean enablePostProcessCelestialBloomPreblur;
    public static float postProcessWorldBloomFilterResolutionPercent;
    public static float postProcessCelestialBloomFilterResolutionPercent;
    public static boolean enablePostProcessCompactPipeline;
    public static boolean enablePostProcessDirectSceneBorrowing;
    public static boolean enablePostProcessFastGamma;
    public static boolean enablePostProcessConstantGrading;
    public static boolean enablePostProcessLinearGrading;
    public static boolean enablePostProcessOptimizedTransfers;
    public static boolean enablePostProcessDirectPresentation;
    public static boolean enableRenderResolution;
    public static int renderResolutionWidth;
    public static int renderResolutionHeight;
    /** 0 = integer, 1 = nearest, 2 = linear (RenderResolutionScaling). */
    public static int renderResolutionScaling;
    public static int postProcessCompactDiagnosticStage;
    public static String postProcessBenchmarkWorld;
    public static boolean logPostProcessGpuTimings;
    public static boolean enablePostProcessCelestialBloomCache;
    public static boolean postProcessCelestialBloomAfterAtmosphere;
    public static boolean enablePostProcessCelestialAtmosphereMask;
    public static boolean enablePostProcessAngelicaSkyCapture;
    // Resolved once by the early mixin capability check; this is not a user setting.
    public static boolean angelicaSkyCaptureCompatible;
    public static boolean enablePostProcessSharedDrawScope;
    public static int postProcessExperimentalPerformanceMode;
    public static boolean enablePostProcessNeutralCelestialDiscard;
    public static boolean postProcessCelestialAtmosphereMaskAllDay;
    public static boolean postProcessBloomCacheHighPrecision;
    public static boolean postProcessBloomPixelCenterFastPath;
    public static boolean postProcessBloomFiveTapFilter;
    public static boolean postProcessEntityBloomDepthMask;
    public static boolean postProcessBloomCacheUsePackedFormat;
    public static boolean postProcessBloomCacheUseFloatFormat;
    public static boolean enablePostProcessPersistentRenderTarget;
    public static boolean enablePostProcessAdditiveComposition;
    public static boolean enablePostProcessElideEmptyCelestialComposition;
    public static boolean enablePostProcessPrunedShaderResources;
    public static boolean postProcessBloomAffectsHeldItem;
    public static float postProcessCelestialBloomStrengthPercent;
    public static float postProcessCelestialBloomThreshold;
    public static float postProcessCelestialBloomRadiusPixels;
    public static int postProcessCelestialBloomStartTime;
    public static int postProcessCelestialBloomEndTime;
    public static int postProcessCelestialBloomFadeInTicks;
    public static int postProcessCelestialBloomFadeOutTicks;
    public static int postProcessCelestialAtmosphereMaskStartTime;
    public static int postProcessCelestialAtmosphereMaskEndTime;
    public static int postProcessMultipliedExposureStartTime;
    public static int postProcessMultipliedExposureEndTime;
    public static boolean enableCelestialEventTextures;
    public static float celestialSunEventChance;
    public static float celestialMoonEventChance;
    public static String[] celestialSunEventTextures;
    public static String[] celestialMoonEventTextures;
    public static String[] celestialSunEventNames;
    public static String[] celestialMoonEventNames;
    public static String celestialSunEventTexture;
    public static String celestialMoonEventTexture;
    public static boolean celestialFullSunriseSunsetTint;
    public static int celestialRainSkyColor;
    public static int celestialThunderSkyColor;
    public static int celestialNightSkyColor;
    public static float celestialWeatherSkyColorStrengthPercent;
    public static int celestialRainFogDayColor;
    public static int celestialRainFogNightColor;
    public static int celestialThunderFogDayColor;
    public static int celestialThunderFogNightColor;
    public static boolean celestialCloudsStayDaytimeWhite;
    public static boolean celestialCloudsStayDaytimeWhiteDuringWeather;
    public static boolean celestialWeatherCloudsUseNightColor;
    public static boolean celestialCloudTimeFade;
    public static int celestialCloudFadeOutTime;
    public static int celestialCloudFadeInTime;
    public static int celestialCloudFadeOutDuration;
    public static int celestialCloudFadeInDuration;
    public static float celestialCloudMinimumOpacityPercent;
    public static boolean celestialFogMatchesSky;
    public static boolean celestialFogPostProcessMatching;
    public static boolean celestialBetaStyleFogBiomeTint;
    public static boolean celestialBetaStyleFogBiomeTintWeatherEvent;
    public static boolean celestialFogChanceEventsUseSkyMatchingFog;
    public static float celestialBetaStyleFogBiomeTintWeatherEventChancePercent;
    public static float celestialBetaStyleFogBiomeTintDayEventChancePercent;
    public static float celestialBetaStyleFogBiomeTintNightEventChancePercent;
    public static float celestialFallingStarsNightEventChancePercent;
    public static String[] celestialEventExclusionGroups;
    public static boolean celestialFallingStarsAllowMagicPowderConversion;
    public static int celestialFallingStarsGroupMin;
    public static int celestialFallingStarsGroupMax;
    public static float celestialFallingStarsBetweenMinSeconds;
    public static float celestialFallingStarsBetweenMaxSeconds;
    public static float celestialFallingStarsGroupWaitMinSeconds;
    public static float celestialFallingStarsGroupWaitMaxSeconds;
    public static int[] celestialFogHorizonDimensionWhitelist;
    public static int[] celestialFogHorizonDimensionBlacklist;
    public static int[] celestialFogChanceEventDimensionWhitelist;
    public static int[] celestialFogChanceEventDimensionBlacklist;
    public static boolean celestialBlackNightFog;
    public static int celestialNightFogColor;
    public static float celestialFogDesaturationPercent;
    public static float celestialNightFogDesaturationPercent;
    public static float celestialFogDarknessPercent;
    public static float celestialNightFogDarknessPercent;
    public static boolean celestialFogDistanceGradient;
    public static float celestialFogDistanceGradientStrengthPercent;
    public static float celestialFogDistanceGradientStartPercent;
    public static float celestialFogDistanceGradientEndPercent;
    public static int celestialVoidFogStartHeight;
    public static int celestialVoidParticleStartHeight;
    public static boolean celestialStarColorEvents;
    public static String[] celestialStarColorWeights;
    public static int[] celestialStarEventColors;
    public static int[] celestialStarEventCumulativeWeights;
    public static int celestialStarEventTotalWeight;
    public static boolean betaStarsEnabled;
    public static boolean clipStarsBelowHorizon;
    public static boolean starsKeepBrightnessThroughClouds;
    public static int betaStarsCount;
    public static float betaStarsSizeMultiplier;
    public static boolean betaStarsRandomPatternEveryNight;
    public static boolean betaStarsRandomBlink;
    public static boolean enableAngelicaStarBuffers;
    public static boolean enableAngelicaSharedFogState;
    public static float betaStarsTwinkleSpeedMultiplier;
    public static int betaStarsSunsetFadeStartTick;
    public static int betaStarsSunsetFadeEndTick;
    public static boolean betaStarsSpinWithSunMoon;
    public static boolean betaStarsDisableBetterSkiesStars;
    public static boolean suppressTwilightForestStars;
    public static boolean disableTwilightForestEnforcedProgression;
    public static boolean twilightForestCharmsRequireBauble;

    // Zelda
    public static boolean zeldaHeartsEnabled;
    public static boolean zeldaHeartColorTiersEnabled;
    public static boolean zeldaHeartRegenerationShakeEnabled;
    public static boolean zeldaHeartLowHealthShakeEnabled;
    public static int zeldaHeartColorOverlayRows;
    public static String[] zeldaHeartColorTierEntries;
    public static int[] zeldaHeartColorTierThresholds;
    public static int[] zeldaHeartColorTierColors;
    public static boolean zeldaDisableRegen;
    public static int zeldaHeartPieceRarity;
    public static int zeldaStartingHearts;
    public static int zeldaMaximumHearts;
    public static String[] zeldaHeartContainerDropMobIds;
    public static boolean zeldaHeartContainerFirstKillOnly;
    public static int zeldaMobDrop;
    public static int zeldaBlockDrop;

    // DSS (Darwin Sprint System)
    public static boolean dssEnabled;
    public static double dssMaxSprintingTimeSeconds;
    public static double dssOverchargeRegenTimeSeconds;
    /** Percent of the full stamina bar drained by a portal, dimension change or long-range teleport. */
    public static double dssTeleportStaminaDrainPercent;
    /** Percent of the full stamina bar drained by ender-style teleports (EnderTeleportEvent: ender pearls etc.). */
    public static double dssEnderTeleportStaminaDrainPercent;
    /** Minimum same-dimension relocation, in blocks, that counts as a teleport. */
    public static double dssTeleportStaminaMinDistance;
    public static boolean dssEnableEnchantments;
    public static int dssEnchantmentMaxStaminaId;
    public static int dssEnchantmentStaminaRegenId;
    public static int dssEnchantmentOverloadReductionId;
    public static double dssEnchantmentMaxStaminaSeconds;
    public static double dssEnchantmentStaminaRegenSeconds;
    public static double dssEnchantmentOverloadReductionSeconds;
    public static boolean dssEnablePotionEffects;
    public static String dssPotionExpandMaxStaminaIds;
    public static String dssPotionReduceMaxStaminaIds;
    public static String dssPotionReduceRegenIds;
    public static String dssPotionRegenSpeedIds;
    public static double dssPotionExpandMaxStaminaMultiplier;
    public static double dssPotionReduceMaxStaminaMultiplier;
    public static double dssPotionReduceRegenMultiplier;
    public static double dssPotionRegenSpeedMultiplier;
    public static int dssBarSize;
    public static int dssBarOffsetX;
    public static int dssBarOffsetY;
    public static double dssBarTransparencyPercent;
    public static boolean enableLevelUpModule;
    public static boolean levelUpAllowHud;
    public static boolean levelUpOpenClassSkillsMenuAtAnyLevel;
    public static int levelUpClassSelectionLevel;
    public static int levelUpClassSelectionRows;
    public static int levelUpClassSelectionColumns;
    public static int levelUpClassSelectionButtonWidth;
    public static String[] levelUpClassSkillBonuses;
    public static float levelUpMiningOreBonusChancePerPointPercent;
    public static int levelUpMiningBonusDropCount;
    public static int levelUpMiningSpeedPointsPerStep;
    public static float levelUpMiningSpeedIncreasePerStep;
    public static float levelUpSwordCritChancePerPointPercent;
    public static float levelUpSwordCritDamageMultiplier;
    public static int levelUpSwordDamagePointsPerStep;
    public static float levelUpSwordDamagePercentPerStep;
    public static float levelUpDefenseSuperBlockChancePerPointPercent;
    public static float levelUpDefenseSuperBlockDamageMultiplier;
    public static int levelUpDefenseReductionPointsPerStep;
    public static float levelUpDefenseReductionPercentPerStep;
    public static float levelUpWoodPlankChancePerPointPercent;
    public static int levelUpWoodBonusPlankCount;
    public static float levelUpWoodStickChancePerPointPercent;
    public static int levelUpWoodBonusStickCount;
    public static int levelUpWoodSpeedPointsPerStep;
    public static float levelUpWoodSpeedIncreasePerStep;
    public static float levelUpSmeltingBonusYieldChancePerPointPercent;
    public static int levelUpSmeltingBonusYieldExtraCopies;
    public static int levelUpSmeltingSpeedPointsPerStep;
    public static int levelUpSmeltingSpeedExtraTicksPerStep;
    public static float levelUpArcheryProjectileSpeedPercentPerPoint;
    public static float levelUpArcheryProjectileDamagePercentPerPoint;
    public static int levelUpArcheryDrawSpeedPointsPerTick;
    public static float levelUpAthleticsSprintSpeedPercentPerPoint;
    public static int levelUpAthleticsFallReductionPointsPerStep;
    public static float levelUpAthleticsFallReductionPercentPerStep;
    public static float levelUpCookingBonusYieldChancePerPointPercent;
    public static int levelUpCookingBonusYieldExtraCopies;
    public static int levelUpCookingSpeedPointsPerStep;
    public static int levelUpCookingSpeedExtraTicksPerStep;
    public static float levelUpSneakingSpeedPercentPerPoint;
    public static float levelUpSneakingBaseMobSightRange;
    public static int levelUpSneakingSightReductionPointsPerStep;
    public static float levelUpSneakingSightRangeReductionPerStep;
    public static float levelUpFarmingGrowthChancePerPointPercent;
    public static int levelUpFarmingGrowthRangePointsPerBlock;
    public static int levelUpFarmingGrowthScanIntervalTicks;
    public static int levelUpFarmingGrowthMaxRadius;
    public static int levelUpFarmingGrowthMaxScanBlocks;
    public static int levelUpFarmingBonusDropPointsPerStep;
    public static float levelUpFarmingBonusDropChancePerStepPercent;
    public static int levelUpFarmingBonusDropCount;
    public static int levelUpFishingLootPointsPerStep;
    public static float levelUpFishingLootChancePerStepPercent;
    public static float levelUpDiggingLootChancePerPointPercent;
    public static float levelUpDiggingToolLootChancePercent;
    public static float levelUpDiggingValuableLootChancePercent;
    public static float levelUpDiggingDiamondLootChancePercent;
    public static float levelUpDiggingExtraStackItemChancePercent;
    public static int levelUpDiggingFlintPointsPerStep;
    public static float levelUpDiggingFlintChancePerStepPercent;
    public static int levelUpDiggingFlintCount;
    public static boolean levelUpRenderHudTopLeft;
    public static boolean levelUpRenderHudExpBar;
    public static boolean levelUpShowSkillPointsText;
    public static boolean levelUpShowSkillPointsTextInInventory;
    public static boolean levelUpSkillPointsTextClickOpensGui;
    public static int levelUpSkillPointsTextXOffset;
    public static int levelUpSkillPointsTextYOffset;
    public static int levelUpInventorySkillPointsTextX;
    public static int levelUpInventorySkillPointsTextY;
    public static boolean levelUpChangeFovWithSpeed;
    public static boolean levelUpRegisterTalismanOfWonder;
    public static boolean levelUpEnableUnlearningBook;
    public static boolean levelUpEnableLegacyRecipes;
    public static boolean levelUpEnableItemRecipes;
    public static int levelUpUnlearningBookDungeonLootWeight;
    public static boolean levelUpEarnSkillPointsBeforeClassChoice;
    public static boolean levelUpUnlearningBookResetClass;
    public static String[] levelUpFarmingBlacklist;
    public static int levelUpMaxPointsPerSkill;
    public static int levelUpBonusPointsForClasses;
    public static double levelUpXpGainPerLevel;
    public static int levelUpSkillPointsLostOnDeathPercent;
    public static boolean levelUpUseOldSpeedDirtAndGravelDigging;
    public static boolean levelUpUseOldSpeedRedstoneBreaking;
    public static boolean levelUpResetPlayerClassOnDeath;
    public static boolean levelUpPreventDuplicatedOresPlacing;
    public static boolean levelUpAddBonusXpOnCraft;
    public static boolean levelUpAddBonusXpOnMining;
    public static boolean levelUpAddXpOnCraftingSomeItems;
    public static boolean levelUpAddXpOnMiningSomeOre;
    public static boolean levelUpAddBonusXpOnFighting;
    public static float levelUpHudPulseSpeedHz;
    public static boolean levelUpEnableMeleeSneakAttackBonusDamage;
    public static boolean levelUpEnableRangedSneakAttackBonusDamage;
    public static float levelUpMeleeSneakAttackDamageMultiplier;
    public static float levelUpRangedSneakAttackDamageMultiplier;

    // Blessings
    public static boolean blessingsEnabled;
    public static boolean blessingsGrantOnFirstJoin;
    public static boolean blessingsAnnounceFirstJoinBlessing;
    public static boolean blessingsAllowInfernoOnFirstJoin;
    public static boolean blessingsPillarGenEnabled;
    public static boolean alienArtifactRandomGlintColors;
    public static int blessingsPillarGenChance;
    public static int[] blessingsPillarGenBlockedYRange;
    public static int alienArtifactMinYLevel;
    public static int alienArtifactMaxYLevel;
    public static String[] alienArtifactBiomeNameWhitelist;
    public static String[] alienArtifactBiomeNameBlacklist;
    public static String[] alienArtifactBiomeTypeWhitelist;
    public static String[] alienArtifactBiomeTypeBlacklist;
    public static int artifactActiveLightLevel;
    public static boolean artifactExclusiveActivation;
    public static int blessingNinjaInvisCooldownSeconds;
    public static float blessingMechanicExplosionDamageReductionPercent;
    public static float blessingVampireHealPercent;
    public static boolean loseBlessingOnArtifactBreak;
    public static boolean artifactActivationAroundMonsters;
    public static boolean loseBlessingOnDeath;
    public static String[] blessingThiefDropEntries;
    public static int[] blessingAlchemistPotionIds;
    public static int[] blessingDrunkNegativePotionIds;
    public static String[] blessingsDisabledList;

    // Natural mob spawning
    public static String initialMoonPhase;
    public static int initialMoonPhaseIndex;
    public static String[] hostileMobSpawnDisabledMoonPhases;
    public static boolean[] hostileMobSpawnDisabledMoonPhaseFlags;
    /** True when any moon phase disables hostile spawning; lets spawn checks skip the moon phase rule entirely. */
    public static boolean hasHostileMobSpawnDisabledMoonPhases;
    public static int hostileMobSpawnGracePeriodDays;
    public static int[] hostileMobSpawnGracePeriodDimensionWhitelist;
    public static int[] hostileMobSpawnGracePeriodDimensionBlacklist;
    public static boolean limitSurfaceHostileMobSpawningToTimeWindow;
    public static int surfaceHostileMobSpawnStartTime;
    public static int surfaceHostileMobSpawnEndTime;
    public static String[] mobSpawnWhitelist;
    public static String[] mobSpawnBlacklist;
    public static String[] mobSpawnWhitelistOnlyBiomes;
    public static int mobCapMonster;
    public static int mobCapCreature;
    public static int mobCapAmbient;
    public static int mobCapWaterCreature;
    public static int mobSpawnIntervalMonster;
    public static boolean mobSpawnHardCap;
    public static boolean mobCapCountsSpawnListTypes;
    public static boolean mobSpawnPerPlayerCap;
    public static int mobSpawnMinPlayerDistance;
    public static boolean mobSpawnPlayerDistanceInChunks;
    public static int mobSpawnMinPlayerChunkDistance;
    public static int mobSpawnPlayerGroupRange;
    public static int mobSpawnerActivationCheckInterval;
    public static boolean mobSpawnerDropsCageBlock;
    public static int mobSpawnerMaxNearbyMobs;
    public static int mobSpawnIntervalCreature;
    public static int mobSpawnIntervalAmbient;
    public static int mobSpawnIntervalWaterCreature;
    public static int mobSpawnerGlobalSpawnCap;
    public static String[] mobSpawnerSpawnCapWhitelist;
    public static boolean showMobSpawnerCapTextBackground;
    public static float mobSpawnerCapTextHeightOffset;

    // Avatar
    public static boolean enableAvatarModule;
    public static boolean gliderDyeRecipes;
    public static boolean gliderStackable;
    public static boolean gliderUseItemInHand;
    public static boolean enableGliderHoldAltitude;
    public static boolean gliderFireUpdraft;
    public static int gliderUpdraftHeight;
    public static double gliderUpdraftAcceleration;
    public static double gliderUpdraftMaxRise;
    public static boolean gliderExplosionBoost;
    public static double gliderExplosionBoostStrength;
    public static boolean blockEtFuturumElytraWhileAvatarGliding;
    public static boolean disableEtFuturumElytraFireworkBoost;
    public static boolean appaRequireTameToRide;
    public static boolean appaRestrictRideToOwner;
    public static boolean appaAllowMobPassengers;
    public static boolean appaMobPassengerWhitelistMode;
    public static String[] appaMobPassengerEntityFilter;
    public static int appaMobPassengerScanIntervalTicks;
    public static float appaMovementSpeed;

    // Terraria module
    public static boolean enableTerraModule;
    public static float demonEyeHealth;
    public static float demonEyeUnhangRange;
    public static float eyeOfCthulhuHealth;
    public static int eyeOfCthulhuExperience;
    public static float lensDropChance;
    public static float blackLensDropChance;
    public static boolean demonEyeDropsRequirePlayerKill;
    public static String[] eyeOfCthulhuDrops;
    public static boolean eyeOfCthulhuMusicEnabled;
    public static int eyeOfCthulhuDemonEyeWaveCount;
    public static int eyeOfCthulhuDemonEyeWaveIntervalSeconds;
    public static int eyeOfCthulhuDemonEyeCap;
    public static int eyeOfCthulhuDespawnNoPlayerDelaySeconds;
    public static int eyeOfCthulhuDespawnNoPlayerChunkRadius;
    public static int eyeOfCthulhuDespawnNoPlayerRadius;
    public static boolean destroyerEnabled;
    public static boolean destroyerMusicEnabled;
    public static float destroyerHealth;
    public static int destroyerExperience;
    public static int destroyerSegmentCount;
    public static float destroyerSegmentDistance;
    public static float destroyerDiveDepth;
    public static int destroyerDiveCycleTicks;
    public static float destroyerArmoredHealthThreshold;
    public static float destroyerHeadContactDamage;
    public static float destroyerHeadContactHealthPercent;
    public static float destroyerBodyContactDamage;
    public static float destroyerBodyContactHealthPercent;
    public static float destroyerProbeContactDamage;
    public static float destroyerProbeContactHealthPercent;
    public static float destroyerHeadLaserDamage;
    public static float destroyerHeadLaserMaxHealthPercent;
    public static float destroyerBodyLaserDamage;
    public static float destroyerProbeLaserDamage;
    public static int destroyerHeadLaserCooldownTicks;
    public static int destroyerBodyLaserCooldownTicks;
    public static int destroyerProbeLaserCooldownTicks;
    public static int destroyerBodyLaserEverySegments;
    public static int destroyerLaserLifetimeTicks;
    public static boolean destroyerProbesEnabled;
    public static float destroyerProbeHealth;
    public static int destroyerProbeChance;
    public static int destroyerProbeCooldownTicks;
    public static int destroyerProbeLifetimeTicks;
    public static int destroyerDespawnNoPlayerDelaySeconds;
    public static int destroyerDespawnNoPlayerChunkRadius;
    public static String[] destroyerDrops;
    public static int iceRodDurability;
    public static float iceRodBlockLifetimeSeconds;
    public static float iceRodSpawnDistance;
    public static boolean iceRodPlacementPreviewEnabled;
    public static boolean iceRodUseLegendGearMana;
    public static float iceRodLegendGearManaCost;
    public static boolean magicIceRequireSilkTouch;
    public static boolean magicPowderPermanentBlockConversionEnabled;
    public static int caneOfSomariaDurability;
    public static float caneOfSomariaBlockLifetimeSeconds;
    public static float caneOfSomariaSpawnDistance;
    public static boolean caneOfSomariaPlacementPreviewEnabled;
    public static boolean caneOfSomariaUseLegendGearMana;
    public static float caneOfSomariaLegendGearManaCost;
    public static boolean somariaBlockRequireSilkTouch;
    public static boolean somariaBlockRequirePickaxeToDrop;
    public static boolean whoopieCushionKnockbackEnabled;
    public static float whoopieCushionKnockbackRadius;
    public static float whoopieCushionKnockbackStrength;
    public static float whoopieCushionLegendGearManaCost;
    public static int terraMushroomSpawnAttempts;
    public static int daybloomSpawnAttempts;
    public static int blinkrootSpawnAttempts;
    public static int waterleafSpawnAttempts;
    public static int deathweedSpawnAttempts;
    public static int fireblossomSpawnAttempts;
    public static int jungleSporeSpawnAttempts;
    public static int moonglowSpawnAttempts;
    public static boolean terraMushroomRequireShears;
    public static boolean daybloomRequireShears;
    public static boolean blinkrootRequireShears;
    public static boolean waterleafRequireShears;
    public static boolean deathweedRequireShears;
    public static boolean fireblossomRequireShears;
    public static boolean jungleSporeRequireShears;
    public static boolean moonglowRequireShears;

    // Wheatfield biome
    public static boolean enableWheatfieldBiome;
    public static int wheatfieldBiomeId;
    public static int wheatfieldBiomeWeight;
    public static boolean wheatfieldAllowVillage;
    public static boolean climateControlForgeBiomes = true;
    public static int wheatfieldTreeChunkChance;
    public static int wheatfieldPumpkinChunkChance;
    public static int wheatfieldBarleyFistDropChancePercent;
    public static boolean wheatfieldBarleyOnlyDropsWhenSheared;

    // Hot Springs
    public static boolean enableHotSpringsModule;
    public static int hotSpringsBiomeId;
    public static int hotSpringsBiomeWeight;
    public static boolean hotSpringsAllowVillages;
    public static String[] hotSpringsPotionEffects;
    public static int hotSpringsManaRegenLevel;
    public static float hotSpringsSteamParticleChancePercent;
    public static int hotSpringsSteamParticlesPerDisplayTick;
    public static float hotSpringsSteamParticleRenderDistance;
    public static int hotSpringsSpringLakesPerChunk;
    public static int hotSpringsLavaLakesPerChunk;
    public static int hotSpringsLakeRarity;
    public static String[] hotSpringsLakeBiomeWhitelist;
    public static String[] hotSpringsLakeBiomeBlacklist;
    public static int[] hotSpringsLakeDimensionWhitelist;
    public static int[] hotSpringsLakeDimensionBlacklist;
    public static boolean lapisOnlyUnderOceans;
    public static boolean configurableWaterLakeYLevels;
    public static int waterLakeMinY;
    public static int waterLakeMaxY;

    // Erebus glowshrooms (standalone surface generation)
    public static boolean enableErebusGlowshrooms;
    public static int erebusGlowshroomChunkChance;
    public static int erebusGlowshroomAttemptsPerChunk;
    public static String[] erebusGlowshroomBiomeWhitelist;
    public static String[] erebusGlowshroomBiomeBlacklist;
    public static int[] erebusGlowshroomDimensionWhitelist;
    public static int[] erebusGlowshroomDimensionBlacklist;

    // Lush tree caves
    public static boolean enableLushTreeCaves;
    public static int lushTreeCaveChance;
    public static int lushTreeCaveMinY;
    public static int lushTreeCaveMaxY;
    public static String[] lushTreeCaveDimensionHeightRanges;
    public static int lushTreeCaveMinSurfaceClearance;
    public static int lushTreeCaveMinSpheres;
    public static int lushTreeCaveMaxSpheres;
    public static int lushTreeCaveMinSphereRadius;
    public static int lushTreeCaveMaxSphereRadius;
    public static int lushTreeCaveDecorationAttempts;
    public static int lushTreeCaveFoliageAttempts;
    public static float lushTreeCaveWoodChestChance;
    public static boolean lushTreeCaveGenerateTrees;
    public static boolean lushTreeCaveGenerateVegetation;
    public static String[] lushTreeCaveWallBlocks;
    public static int lushTreeCaveWallBlocksPerCave;
    public static int lushTreeCaveCeilingCoveragePercent;
    public static int lushTreeCaveWallCoveragePercent;
    public static boolean lushTreeCaveGenerateInFlatWorlds;
    public static String[] lushTreeCaveBiomeWhitelist;
    public static String[] lushTreeCaveBiomeBlacklist;
    public static int[] lushTreeCaveDimensionWhitelist;
    public static int[] lushTreeCaveDimensionBlacklist;

    // Witches and More ports
    public static boolean enableWitchesAndMoreModule;
    public static boolean enableCyclopsMob;
    public static int cyclopsMaxHealth;
    public static boolean enableFlowerManMob;
    public static int flowerManMaxHealth;
    public static boolean enableEnderTrollMob;
    public static int enderTrollMaxHealth;
    public static float enderTrollMovementSpeed;
    public static float enderTrollAttackDamage;
    public static boolean enableJaxxMob;
    public static int jaxxMaxHealth;
    public static boolean enableBlackWidowMob;
    public static int blackWidowMaxHealth;
    public static String[] wamCyclopsDropEntries;
    public static String[] wamFlowerManDropEntries;
    public static String[] wamEnderTrollDropEntries;
    public static String[] wamJaxxDropEntries;
    public static String[] wamBlackWidowDropEntries;

    // OffLawn ports
    public static boolean enableOffLawnModule;
    public static boolean offLawnEnableSunflowerWorldgen;
    public static int offLawnSunflowerPatchChance;
    public static int offLawnSunflowerAttemptsPerChunk;
    public static int offLawnSunflowerPatchRadiusBlocks;
    public static String[] offLawnSunflowerBiomeTypes;
    public static String[] offLawnSunflowerBiomeList;
    public static boolean offLawnEnableBrightSunflowerWorldgen;
    public static int offLawnBrightSunflowerPatchChance;
    public static int offLawnBrightSunflowerAttemptsPerChunk;
    public static int offLawnBrightSunflowerPatchRadiusBlocks;
    public static String[] offLawnBrightSunflowerBiomeTypes;
    public static String[] offLawnBrightSunflowerBiomeList;
    public static boolean offLawnEnableMixedSunflowerWorldgen;
    public static int offLawnMixedSunflowerPatchChance;
    public static int offLawnMixedSunflowerAttemptsPerChunk;
    public static int offLawnMixedSunflowerPatchRadiusBlocks;
    public static String[] offLawnMixedSunflowerBiomeTypes;
    public static String[] offLawnMixedSunflowerBiomeList;
    public static int offLawnBeanstalkMaxGrowthLevel;
    public static boolean offLawnSunflowerAuraEnabled;
    public static float offLawnSunflowerAuraRadius;
    public static String[] offLawnSunflowerAuraEffects;
    public static boolean offLawnBrightSunflowerAuraEnabled;
    public static float offLawnBrightSunflowerAuraRadius;
    public static String[] offLawnBrightSunflowerAuraEffects;
    public static boolean offLawnBrightSunflowerSpeedBoostEnabled;
    public static float offLawnBrightSunflowerSpeedBoostPercent;
    public static int offLawnBrightSunflowerHappyPotionId;
    public static float offLawnBrightSunflowerSpeedBoostRadius;
    public static int offLawnBrightSunflowerSpeedBoostDurationSeconds;
    public static float offLawnBrightSunflowerSeedChance;

    // Pumpkin Pastures ports
    public static boolean enableCarvablePumpkinsModule;
    public static String[] pumpkinCarvingItems;
    public static String[] pumpkinLightingItems;
    public static boolean enablePumpkinPasturesModule;
    public static float pumpkinPasturesCreeperExplosionStrength;
    public static float pumpkinPasturesCreeperDamageMultiplier;
    public static float pumpkinPasturesCreeperKnockbackMultiplier;
    public static boolean pumpkinPasturesCreeperExplosionDamagesEnvironment;
    public static float pumpkinPasturesEnderflameSwordDamage;
    public static int pumpkinPasturesEnderflameSwordDurability;
    public static int pumpkinPasturesEnderflamePickaxeDurability;
    public static int pumpkinPasturesEnderflameShaxDurability;
    public static float pumpkinPasturesEnderflameToolEfficiency;
    public static boolean pumpkinPasturesEnderflamePickaxeAutoSmelt;
    public static boolean pumpkinPasturesEnderflameShaxAutoSmelt;
    public static String[] pumpkinPasturesCorruptedSoulDropEntries;
    public static String[] pumpkinPasturesPumpkinSoulDropEntries;
    public static boolean pumpkinPasturesEnderflameStaffCastsSpell;
    public static float pumpkinPasturesEnderflameStaffManaCost;
    public static int pumpkinPasturesEnderflameStaffDurability;
    public static float pumpkinPasturesEnderflameStaffFireSeconds;
    public static float pumpkinPasturesEnderflameStaffSpellDamage;

    // Embedded legacy module ports
    public static boolean enableGravestoneModule;
    public static float curseSpawnerSpeedMultiplier;
    public static int curseHostileMobCapBonus;
    public static boolean curseBlackFog;
    public static int curseFogDistance;
    public static boolean waterlogGravestones;
    public static boolean enableInvasionModule;
    public static boolean invasionIncrementalSpawnPointPreparation;
    public static int invasionVoidWyrmContactScanIntervalTicks;
    public static boolean invasionFinalWaveEnabled;
    public static int invasionFinalWaveNumber;
    public static int invasionVoidWyrmWaveNumber;
    public static float invasionVoidWyrmHealth;
    public static String invasionVoidWyrmActivationItem;
    public static String[] invasionVoidWyrmDrops;
    public static boolean invasionVoidSpitIgnoresOwnerPets;
    public static boolean invasionVoidSpitIgnoresAllOwnedPets;
    public static String[] invasionVoidSpitPetProtectionBlacklist;
    public static String[] invasionVoidSpitPetProtectionWhitelist;
    public static String[] damageProtectedEntityIds;
    public static String[] protectedEntityDamageSourceBlacklist;
    public static String[] protectedEntityDamageSourceWhitelist;
    public static boolean invasionEndsWhenNoPlayersAlive;
    public static int[] invasionActivationDimensionWhitelist;
    public static int[] invasionActivationDimensionBlacklist;
    public static String[] invasionAdditionalMobSpawns;
    public static int invasionNexusHealth;
    public static boolean invasionDespawnMobsWhenNexusDestroyed;
    public static int invasionVoidSchismDurability;
    public static float invasionVoidSchismDamage;
    public static int invasionFluxFissionDurability;
    public static float invasionFluxFissionDamage;
    public static float invasionFluxFissionOverloadedDamage;
    public static int invasionFluxFissionArrowCount;
    public static int invasionFluxFissionBonusArrowCount;
    public static float invasionFluxFissionBonusArrowChance;
    public static int invasionFluxFissionSpecialChargeTicks;
    public static int invasionFluxFissionSpecialArrowCost;
    public static boolean invasionFluxFissionSpecialIgnoresEnchantments;
    public static float invasionFluxFissionBlazingEffectChance;
    public static float invasionFluxFissionEnderEffectChance;
    public static float invasionFluxFissionFrostbiteEffectChance;
    public static float invasionFluxFissionCrystalEffectChance;
    public static boolean invasionNightMobsBurnInDay;
    public static boolean invasionAllMobsCanDamageNexus;
    public static String[] invasionRiftFluxGeneratingWaves;
    public static int invasionDemonEyeStartWave;
    public static int invasionDemonEyeNexusDamage;
    public static float invasionDemonEyeT1Health;
    public static float invasionDemonEyeT1RarityWeight;
    public static String[] invasionDemonEyeT1DropEntries;
    public static int invasionDemonEyeT2StartWave;
    public static int invasionDemonEyeT2NexusDamage;
    public static float invasionDemonEyeT2Health;
    public static float invasionDemonEyeT2RarityWeight;
    public static String[] invasionDemonEyeT2DropEntries;
    public static String[] invasionSmallRemnantDropWhitelist;
    public static String[] invasionSmallRemnantDropBlacklist;
    public static boolean invasionNightMobsDropSmallRemnants;
    public static boolean invasionNightMobsCanMineBlocks;
    public static boolean invasionNightMobsCanDirectlyDestroyBlocks;
    public static boolean invasionNightMobSelfExplosionsCanDestroyBlocks;
    public static boolean invasionNightMobThrownExplosionsCanDestroyBlocks;
    public static String[] invasionBlockDestructionBlacklist;
    public static boolean enableGokiStatsModule;
    public static boolean enableRiftExplorerModule;
    public static boolean enableMoreBowsModule;
    public static boolean riftExplorerEnablePebbleRecipes;
    public static boolean riftExplorerPebblesDropFromGrass;
public static String[] riftExplorerSlingshotAmmoItems;
public static boolean riftExplorerSlingshotEnableOreDictionaryAmmo;
public static String[] riftExplorerSlingshotAmmoOreDictionary;
public static String[] riftExplorerSlingshotSpecialAmmoEntries;
public static String[] riftExplorerSlingshotDisabledAmmoItems;
public static String[] riftExplorerSlingshotSkeletonAmmoEntries;
public static String riftExplorerSlingshotAmmoIconCorner;
public static boolean riftExplorerSlingshotBlockBossCapture;
public static String[] riftExplorerSlingshotCaptureMobBlacklist;
    public static float riftExplorerSlingshotBaseDamage;
    public static boolean riftExplorerSlingshotCriticalHits;
    public static int riftExplorerSlingshotCriticalDamageMin;
    public static int riftExplorerSlingshotCriticalDamageMax;
    public static String[] riftExplorerDisabledLongbowArrows;
    public static int riftExplorerLongbowDurability;
    public static boolean riftExplorerLongbowArrowsFromScreenCenter;
    public static float riftExplorerLongbowProjectileRenderDistance;
    public static boolean riftExplorerBlowdartsFromScreenCenter;
    public static float riftExplorerBlowdartProjectileRenderDistance;
    public static int riftExplorerSlingshotDurability;
    public static int riftExplorerBoomerangDurability;
    public static String[] riftExplorerBoomerangImpactModifierItems;
    public static String[] riftExplorerBoomerangCapacityModifierItems;
    public static String[] riftExplorerBoomerangPowerModifierItems;
    public static String[] riftExplorerBoomerangReachModifierItems;
    public static String[] riftExplorerBoomerangEnderModifierItems;
    public static String[] riftExplorerBoomerangUnbreakingModifierItems;
    public static float riftExplorerBoomerangImpactModifierMaxPercent;
    public static int riftExplorerBoomerangCapacityModifierMaxStacks;
    public static float riftExplorerBoomerangPowerModifierMaxPercent;
    public static float riftExplorerBoomerangReachModifierMaxPercent;
    public static float riftExplorerBoomerangEnderModifierMaxPercent;
    public static float riftExplorerBoomerangUnbreakingModifierMaxPercent;
    public static int riftExplorerBoomerangMaxModifierTypes;
    public static String[] riftExplorerBoomerangStarInfusedItems;
    public static int riftExplorerBoomerangStarInfusedBonusModifierTypes;
    public static float riftExplorerBoomerangStarInfusedBonusPercent;
    public static float riftExplorerBoomerangMaxCombinedModifierPercent;
    public static int riftExplorerBlowpipeDurability;
    public static float riftExplorerDartDamage;
    public static int riftExplorerDartMaxPotionModifiers;
    public static float riftExplorerDartPotionDurationSeconds;
    public static boolean riftExplorerDartPotionEffectFilterWhitelistMode;
    public static String[] riftExplorerDartPotionEffectFilter;
    public static int riftExplorerDartPotionLevelCap;

    // Palaria mob ports
    public static boolean enablePalariaModule;
    public static boolean enablePalariaCowasaurus;
    public static float palariaCowasaurusMaxHealth;
    public static boolean enablePalariaCreeptile;
    public static float palariaCreeptileMaxHealth;
    public static float palariaCreeptileExplosionStrength;
    public static float palariaCreeptileDamageMultiplier;
    public static float palariaCreeptileKnockbackMultiplier;
    public static boolean palariaCreeptileExplosionDamagesEnvironment;
    public static boolean enablePalariaRaptorChicken;
    public static float palariaRaptorChickenMaxHealth;
    public static boolean enablePalariaEnderWalker;
    public static float palariaEnderWalkerMaxHealth;
    public static boolean enablePalariaNimatin;
    public static boolean palariaNimatinTameable;
    public static float palariaNimatinTameChance;
    public static float palariaNimatinMaxHealth;
    public static float palariaNimatinTamedMaxHealth;
    public static float palariaNimatinTamedDamage;
    public static float palariaNimatinRidingSpeed;
    public static float palariaNimatinMaxJumpHeight;
    public static boolean palariaNimatinDoubleJumpEnabled;
    public static float palariaNimatinDoubleJumpHeight;
    public static float palariaNimatinTeleportDistance;
    public static int palariaNimatinTalkInterval;
    public static float palariaNimatinKillHealAmount;
    public static float palariaNimatinOwnerKillHealMultiplier;
    public static String[] palariaNimatinTameItems;
    public static boolean palariaNimatinAllowMobPassengers;
    public static String[] palariaNimatinMobPassengerBlacklist;
    public static int palariaNimatinMobPassengerScanIntervalTicks;
    public static boolean enablePalariaEnderRaptorChicken;
    public static float palariaEnderRaptorChickenMaxHealth;
    public static boolean enablePalariaMagmaRaptorChicken;
    public static float palariaMagmaRaptorChickenMaxHealth;
    public static boolean palariaMagmaRaptorChickenPlaceFire;
    public static String[] palariaNimatinDropEntries;
    public static String[] palariaCowasaurusDropEntries;
    public static String[] palariaCreeptileDropEntries;

    public static boolean satisforestryLizardDoggoAllowNametagRename;
    public static boolean satisforestryLizardDoggoDisableRandomItemFinding;

    public static boolean enableWitchHouseStructure;
    public static boolean witchHouseGenerateEnchantingTable;
    public static boolean witchHouseGenerateBrewingStand;
    public static int witchHouseChunkChance;
    public static int witchHouseMinDistanceBlocks;
    public static int witchHouseInsideMobCount;
    public static int witchHouseOutsideMobCount;
    public static String[] witchHouseInsideMobIds;
    public static String[] witchHouseOutsideMobIds;
    public static String[] witchHouseChestLootEntries;

    // SpecialArmor integration
    public static boolean slimeyEnchantmentEnabled;
    public static int slimeyEnchantmentId;
    public static boolean specialArmorLootSlimeHelmet;
    public static boolean specialArmorLootDoubleJumpBoots;
    public static boolean specialArmorLootSkates;
    public static boolean specialArmorLootHeavyBoots;



    public static boolean enableInventoryPetsModule;
    public static boolean inventoryPetsHideFromNEI;
    public static String[] inventoryPetsNEIWhitelist;
    public static String[] inventoryPetsNEIBlacklist;
    public static String[] inventoryPetsEnabledEntries;
    public static String[] inventoryPetsDungeonLootEntries;
    public static int inventoryPetsDungeonLootChance;
    public static float inventoryPetsBananaDamage;

    private static final String[] DEFAULT_INVENTORY_PET_NEI_WHITELIST = new String[]{"banana"};
    private static final String[] DEFAULT_INVENTORY_PET_NEI_BLACKLIST = new String[0];
    private static final String[] DEFAULT_INVENTORY_PET_DUNGEON_LOOT = new String[]{
            "cow",
            "cow_flux",
            "sheep",
            "sheep_flux",
            "pig",
            "pig_flux",
            "chicken",
            "chicken_flux",
            "squid",
            "squid_flux",
            "ocelot",
            "ocelot_flux",
            "mooshroom",
            "mooshroom_flux",
            "ghast",
            "ghast_flux",
            "spider",
            "spider_flux",
            "iron_golem",
            "iron_golem_flux",
            "snow_golem",
            "snow_golem_flux",
            "enderman",
            "enderman_flux",
            "creeper",
            "creeper_flux",
            "magma_cube",
            "magma_cube_flux",
            "wither",
            "wither_flux",
            "blaze",
            "blaze_flux",
            "bed",
            "bed_flux",
            "chest",
            "chest_flux",
            "sated_chest",
            "double_chest",
            "double_chest_flux",
            "sated_double_chest",
            "ender_chest",
            "ender_chest_flux",
            "furnace",
            "furnace_flux",
            "crafting_table",
            "crafting_table_flux",
            "enchanting_table",
            "enchanting_table_flux",
            "jukebox",
            "jukebox_flux",
            "anvil",
            "anvil_flux",
            "brewing_stand",
            "brewing_stand_flux",
            "nether_portal",
            "nether_portal_flux",
            "end_portal",
            "sponge",
            "sponge_flux",
            "purplicious_cow",
            "purplicious_cow_flux",
            "mickerson",
            "mickerson_flux",
            "pingot",
            "dingot",
            "quantum_crystal_monster",
            "banana",
            "loot",
            "loot_flux",
            "illuminati",
            "illuminati_flux",
            "juggernaut",
            "juggernaut_flux",
            "grave",
            "quiver",
            "quiver_flux",
            "pacman",
            "pacman_flux",
            "cheetah",
            "cheetah_flux",
            "biome",
            "house",
            "house_flux",
            "silverfish",
            "silverfish_flux",
            "wolf",
            "wolf_flux",
            "siamese",
            "apple",
            "apple_flux",
            "sun",
            "slime",
            "slime_flux",
            "cloud",
            "cloud_flux",
            "pixie",
            "pufferfish",
            "pufferfish_flux",
            "black_hole",
            "black_hole_flux",
            "lead",
            "saddle",
            "flying_saddle",
            "shield",
            "shield_flux",
            "torch",
            "heart",
            "heart_flux",
            "moon",
            "moon_flux",
            "dubstep",
            "dubstep_flux",
            "custom",
            "dirt",
            "cobblestone",
            "christmas_tree",
            "christmas_tree_flux",
            "menorah",
            "menorah_flux",
            "mishumaa_saba",
            "mishumaa_saba_flux",
            "politically_correct",
            "politically_correct_flux",
            "april_fool",
            "april_fool_flux"
    };

    private static final String INVENTORY_PET_DUNGEON_LOOT_COMMENT =
            Arrays.toString(DEFAULT_INVENTORY_PET_DUNGEON_LOOT);

    private static String[] getDefaultRiftFluxLootEntries() {
        ArrayList<String> entries = new ArrayList<String>();

        // Magic Powder is the one always-visible default for this shared list.
        addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:itemMagicPowder", 1, 1, 6);

        if (specialArmorLootSlimeHelmet) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:slime_helmet", 8, 1, 1);
        }
        if (specialArmorLootDoubleJumpBoots) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:double_jump_boots", 8, 1, 1);
        }
        if (specialArmorLootSkates) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:skates", 8, 1, 1);
        }
        if (specialArmorLootHeavyBoots) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:heavy_boots", 8, 1, 1);
        }

        if (enableLevelUpModule && levelUpEnableUnlearningBook
                && levelUpUnlearningBookDungeonLootWeight > 0) {
            String metadata = levelUpUnlearningBookResetClass ? "@1" : "@0";
            addRiftFluxLootEntry(
                    entries,
                    "dungeonChest",
                    "levelup:respecBook" + metadata,
                    levelUpUnlearningBookDungeonLootWeight,
                    1,
                    1
            );
        }

        if (poptartDungeonLootWeight > 0) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:poptart", poptartDungeonLootWeight, 1, 2);
        }
        if (vortexGlintRuneDungeonLoot) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:glintrune@0-16", 1, 1, 1);
        }

        if (enableTerraModule) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:whoopie_cushion", 8, 1, 1);
        }

        if (satchelsEnablePouchUpgradeLoot && satchelsPouchUpgradeWeight > 0) {
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:pouch_upgrade", satchelsPouchUpgradeWeight, 1, 1);
        }

        if (zeldaHeartsEnabled) {
            addRiftFluxLootEntry(entries, "dungeonChest", "zelda:heartPiece", 10, 1, 2);
        }

        if (enableRiftExplorerModule) {
            addRiftFluxLootEntry(entries, "villageBlacksmith", "riftflux:slingshot", 5, 1, 2);
            addRiftFluxLootEntry(entries, "pyramidDesertyChest", "riftflux:slingshot", 5, 1, 2);
            addRiftFluxLootEntry(entries, "pyramidJungleChest", "riftflux:slingshot", 5, 1, 2);
            addRiftFluxLootEntry(entries, "pyramidDesertyChest", "riftflux:boomerang", 2, 1, 1);
            addRiftFluxLootEntry(entries, "pyramidJungleChest", "riftflux:boomerang", 2, 1, 1);
            addRiftFluxLootEntry(entries, "dungeonChest", "riftflux:boomerang", 2, 1, 1);
            addRiftFluxLootEntry(entries, "strongholdCorridor", "riftflux:boomerang", 2, 1, 1);
        }

        if (enableRpgInventoryModule) {
            String[] rpgPools = new String[]{
                    "dungeonChest",
                    "villageBlacksmith",
                    "pyramidJungleChest",
                    "pyramidDesertyChest",
                    "mineshaftCorridor"
            };
            if (rpgInventoryMoldLootRarity > 0) {
                for (String pool : rpgPools) {
                    addRiftFluxLootEntry(entries, pool, "riftflux:item.moldNeck", rpgInventoryMoldLootRarity, 1, 1);
                    addRiftFluxLootEntry(entries, pool, "riftflux:item.moldRing", rpgInventoryMoldLootRarity, 1, 1);
                    addRiftFluxLootEntry(entries, pool, "riftflux:item.moldGlove", rpgInventoryMoldLootRarity, 1, 1);
                }
            }
            for (String pool : rpgPools) {
                addRiftFluxLootEntry(entries, pool, "minecraft:gold_ingot", 15, 1, 3);
                addRiftFluxLootEntry(entries, pool, "minecraft:gold_block", 8, 1, 1);
            }
            String[] rpgRarePools = new String[]{
                    "dungeonChest",
                    "mineshaftCorridor",
                    "strongholdCorridor",
                    "strongholdLibrary",
                    "strongholdCrossing"
            };
            for (String pool : rpgRarePools) {
                addRiftFluxLootEntry(entries, pool, "riftflux:item.petCandy", 1, 1, 1);
            }
        }

        return entries.toArray(new String[entries.size()]);
    }

    private static void addRiftFluxLootEntry(
            List<String> entries,
            String pool,
            String item,
            int rarity,
            int minimum,
            int maximum) {
        if (rarity > 0 && minimum > 0 && maximum >= minimum && maximum <= 64) {
            entries.add(pool + "|" + item + "|" + rarity + "|" + minimum + "|" + maximum);
        }
    }

    private static final String[] DEFAULT_PALARIA_NIMATIN_DROPS = new String[]{
            "riftflux:petBanana|0.30",
            "riftflux:petCheetah|0.05",
            "riftflux:petCheetahVariant|0.05",
            "riftflux:petOcelot|0.05",
            "riftflux:petOcelotVariant|0.05",
            "riftflux:charmPendant@4|0.15",
            "riftflux:highlandspirit|0.15",
            "minecraft:beef*1-6|1.0",
            "minecraft:leather*1-6|1.0",
            "minecraft:bone*1-6|1.0"
    };

    private static final String[] DEFAULT_PALARIA_COWASAURUS_DROPS = new String[]{
            "riftflux:petCow|0.15",
            "riftflux:petCowVariant|0.15",
            "riftflux:petPurpliciousCow|0.05",
            "riftflux:petPurpliciousCowVariant|0.05",
            "riftflux:focusband|0.05",
            "minecraft:beef*1-6|1.0",
            "minecraft:leather*1-6|1.0",
            "minecraft:bone*1-6|1.0"
    };

    private static final String[] DEFAULT_PALARIA_CREEPTILE_DROPS = new String[]{
            "riftflux:whoopie_cushion|0.05",
            "riftflux:petCreeper|0.05",
            "riftflux:petCreeperVariant|0.05",
            "riftflux:creeptile_eye|0.05",
            "riftflux:charmPendant@3|0.05",
            "riftflux:as_shield_iron_gilded|0.05",
            "minecraft:gunpowder*1-12|1.0"
    };

    private static final String[] DEFAULT_WAM_CYCLOPS_DROPS = new String[]{
            "minecraft:beef*1-2|1.0"
    };

    private static final String[] DEFAULT_WAM_FLOWER_MAN_DROPS = new String[]{
            "flowerman_flower|1.0"
    };

    private static final String[] DEFAULT_WAM_ENDER_TROLL_DROPS = new String[]{
            "minecraft:ender_pearl|0.5",
            "minecraft:obsidian|0.5"
    };

    private static final String[] DEFAULT_WAM_JAXX_DROPS = new String[]{
            "minecraft:pumpkin|0.5",
            "minecraft:blaze_powder|0.5"
    };

    private static final String[] DEFAULT_WAM_BLACK_WIDOW_DROPS = new String[]{
            "minecraft:string*0-2|1.0",
            "minecraft:spider_eye|0.333"
    };

    private static final String[] DEFAULT_PALARIA_NIMATIN_TAME_ITEMS = new String[]{
            "riftflux:creeptile_eye"
    };

    private static final String[] DEFAULT_PALARIA_NIMATIN_PASSENGER_BLACKLIST = new String[]{
            "EntityNimatin",
            "EntityBison",
            "EntitySootSprite"
    };

    private static final String[] DEFAULT_DUCKLING_QUACKLING_TRADES = new String[]{
            "minecraft:emerald*1-6 -> minecraft:fish*1-6",
            "minecraft:emerald*1-6 -> riftflux:duck_egg*1-6",
            "minecraft:emerald*1-6 -> riftflux:reedPipes*1; chance=50",
            "minecraft:emerald*1-6 -> riftflux:creeptile_eye*1; chance=1",
            "minecraft:emerald*1-6 -> riftflux:glider_yellow*1; chance=5",
            "minecraft:emerald*1-6 -> riftflux:poptart*1-6; chance=15",
            "minecraft:emerald*1-6 -> riftflux:glintrune*1-3@4; chance=10",
            "minecraft:emerald*1-6 -> riftflux:suspicious_looking_eye*1; chance=2",
            "minecraft:emerald*1-6 -> riftflux:axolotl_bucket*1@2; chance=10",
            "minecraft:emerald*1-6 -> riftflux:pet_sun*1; chance=2",
            "minecraft:emerald*1-6 -> riftflux:bright_sunflower*16-32; chance=20",
            "minecraft:emerald*1-6 -> riftflux:sunflower_bush*16-32; chance=20",
            "minecraft:emerald*1-6 -> riftflux:beanstalk*16-32; chance=20",
            "minecraft:emerald*1-6 -> riftflux:blockBombFlower*1-3; chance=5",
            "minecraft:emerald*1-6 -> riftflux:furniture_curtain_yellow*1-3; chance=7",
            "minecraft:emerald*1-6 -> riftflux:heartContainer*1; chance=2",
            "minecraft:emerald*1-6 -> riftflux:petBanana*1; chance=2",
            "minecraft:emerald*1-6 -> riftflux:soot_jar*1; chance=7",
            "minecraft:emerald*1-6 -> riftflux:blowpipe*1; chance=25",
            "minecraft:emerald*1-6 -> riftflux:star_candy*1; chance=25",
            "minecraft:emerald*1-6 -> riftflux:toolbelt*1; chance=7",
            "minecraft:emerald*1-6 -> riftflux:pet_pixie*1; chance=1"
    };

    private static final String[] DEFAULT_DUCKLING_QUACKLING_BREED_ITEMS = new String[]{
            "minecraft:fish"
    };

    private static final String[] DEFAULT_DUCKLING_QUACKLING_BREED_ORE_DICTIONARY = new String[]{
            "listAllfishraw",
            "foodFishraw",
            "fishRaw"
    };

    private static final String[] DEFAULT_SOOT_SPRITE_HEALING_ITEMS = new String[]{
            "minecraft:coal@0",
            "minecraft:coal@1",
            "riftflux:star_candy"
    };
    private static final String[] DEFAULT_PERRY_NAMES = new String[]{
            "Agent D",
            "Perry",
            "Perry the Platypus"
    };

    private static final String[] OLD_DEFAULT_LEGACY_MYSTIC_SHRUB_DROP_ENTRIES = new String[]{
            "heartPickup*1|0.2",
            "emeraldShard*1|0.2",
            "minecraft:arrow*1|0.2",
            "riftflux:star_candy*1|0.01"
    };
    private static final String[] DEFAULT_LEGACY_MYSTIC_SHRUB_DROP_ENTRIES = new String[]{
            "heartPickup*1|0.2",
            "emeraldShard*1|0.2",
            "minecraft:arrow*1|0.2",
            "pebble*1|0.2",
            "riftflux:star_candy*1|0.01"
    };

    private static final String[] DEFAULT_LEGACY_MYSTIC_SHRUB_CHARGED_PRIZE_ENTRIES = new String[]{
            "minecraft:gold_nugget*1|20",
            "riftflux:heartPickup*3|20",
            "minecraft:arrow*5|20",
            "riftflux:emeraldShard*1@1|20",
            "riftflux:itemBomb*3|20"
    };
    private static final String[] OLD_DEFAULT_LEGACY_MYSTIC_SHRUB_BIOME_BLACKLIST = new String[]{
            "wheatfield"
    };
    private static final String[] DEFAULT_LEGACY_MYSTIC_SHRUB_BIOME_BLACKLIST = new String[]{
            "wheatfield",
            "sandy"
    };

    // Chester module
    public static boolean enableKimchiModule;
    public static boolean enableChesterModule;
    public static boolean enableChesterBaubleSlot;
    public static String[] baubleItemSlotMappings;
    public static String[] baubleSlotTypeMappings;
    public static String[] customBaubleSlots;
    public static boolean baublesSlotsInInventoryEnabled;
    public static boolean baublesSlotsAlwaysVisible;
    public static boolean baublesPreventDuplicates;
    public static int baublesSlotsColumns;
    public static int baublesSlotsRows;
    public static int baublesSlotsX;
    public static int baublesSlotsY;
    public static boolean baublesSlotsBackgroundEnabled;
    public static int baublesSlotsBackgroundRed;
    public static int baublesSlotsBackgroundGreen;
    public static int baublesSlotsBackgroundBlue;
    public static int baublesSlotsBackgroundOpacity;
    public static boolean battlegearSlotsInInventoryEnabled;
    public static boolean battlegearBlacklistThaumometer;
    public static boolean battlegearHideInventoryTab;
    public static boolean battlegearSlotsAlwaysVisible;
    public static boolean battlegearInventoryArrowsEnabled;
    public static boolean battlegearExplosiveArrowUsesTnt;
    public static float battlegearExplosiveArrowTntStrength;
    public static boolean battlegearNumberKeysSelectInventory;
    public static boolean battlegearShieldBashOnAttack;
    public static float battlegearShieldFirstPersonLowering;
    public static float battlegearAsgardShieldFirstPersonLowering;
    public static boolean battlegearRightClickOffhandAttack;
    public static int battlegearDualWieldAttackIFrames;
    public static boolean battlegearDisableQuiver;
    public static boolean battlegearDisableChainItem;
    public static boolean battlegearDisableFlagPoles;
    public static boolean battlegearDisableFlagSystem;
    public static boolean battlegearDisableIronBow;
    public static boolean battlegearDisableDiamondBow;
    public static boolean battlegearSlotsBackgroundEnabled;
    public static int battlegearSlotsBackgroundRed;
    public static int battlegearSlotsBackgroundGreen;
    public static int battlegearSlotsBackgroundBlue;
    public static int battlegearSlotsBackgroundOpacity;
    public static float chesterTeleportDistance;
    public static String chesterInventoryColor;
    public static String shadowChesterInventoryColor;

    // Supplementaries bubble wand backport
    public static boolean enableBubbleWand;
    public static boolean bubbleWandSlowMovementWhileUsing;
    public static boolean bubbleWandBlowMobsBack;
    public static boolean bubbleWandInfiniteUses;
    public static int bubbleWandStasisEnchantmentId;
    public static int bubbleWandDurability;
    public static int bubbleWandStasisDurabilityCost;
    public static float bubbleWandStasisBlockLifetimeSeconds;
    public static float bubbleWandStasisSpawnDistance;
    public static boolean bubbleWandStasisPlacementPreviewEnabled;
    public static boolean bubbleWandStasisUseLegendGearMana;
    public static float bubbleWandStasisLegendGearManaCost;
    public static boolean bubbleBlocksDropWhenBroken;
    public static boolean bubbleBlocksRequireSilkTouch;
    public static boolean enableBookPiles;
    public static float bookPileEnchantingPowerPerBook;
    public static boolean bookPileInstantPickup;
    public static boolean bookPileMagicFloatEnabled;
    public static boolean bookPileBreakWhenUnsupported;

    // Toontown-style fishing module
    public static boolean enableFishingModule;
    public static boolean fishingRequireJellybeans;
    public static int fishingJellybeanLaceDurability;
    public static boolean fishingJellybeanBlockSolidByDefault;
    public static boolean explosionScreenShake;
    public static boolean fishingHideFromNEI;
    public static boolean fishingRetractOnGuiOpen;
    public static boolean fishingRemoveShadowOnCatch;
    public static float fishingShadowDisappearChancePercent;
    public static float fishingAlignmentSeconds;
    public static float fishingPullMaximumMultiplier;
    public static float fishingVanillaLootChancePercent;
    public static float fishingCastMinimumRange;
    public static float fishingCastMaximumRange;
    public static int fishingCastChargeTicks;
    public static float fishingHookRenderDistance;
    public static int fishingSpotCount;
    public static int fishingSearchRadius;
    public static int fishingSearchVerticalRadius;
    public static int fishingSearchIntervalTicks;
    public static float fishingSpotMovementSpeed;
    public static int fishingSpotPauseMinimumTicks;
    public static int fishingSpotPauseMaximumTicks;
    public static float fishingShadowHitRadius;
    public static String[] fishingWaterBlocks;
    public static String[] fishingFish;
    public static String[] fishingRarityColors;
    public static String[] fishingLootPools;
    public static String[] fishingLootPoolNames;
    public static String[] fishingRodRules;
    public static String[] fishingRodBlacklist;
    public static String[] fishingEventRules;

    // Axolotl module
    public static boolean enableAxolotlModule;
    public static float axolotlMaxHealth;
    public static float axolotlPerryNaturalVariantChancePercent;
    public static String[] axolotlPerryNames;
    public static String[] axolotlTameItems;
    public static boolean axolotlSplayedLoafLegs;
    public static boolean ferretSplayedLoafLegs;
    public static boolean ferretNoFallDamage;

    // Ferrets module
    public static boolean enableFerretsModule;

    // NotEnoughPets module (parrots, crows, cat/dog/wolf/mooshroom variants)
    public static boolean enableNotEnoughPetsModule;
    public static boolean nepParrots;
    public static boolean nepCrows;
    public static int nepParrotSpawnWeight;
    public static int nepParrotMaxGroup;
    public static int nepCrowSpawnWeight;
    public static int nepCrowMaxGroup;
    public static String[] nepParrotTamingItems;
    public static String[] nepParrotHealingItems;
    public static float nepParrotHealDefault;
    public static String[] nepCrowTamingItems;
    public static String[] nepCrowHealingItems;
    public static float nepCrowHealDefault;
    public static boolean nepParrotCookiePoison;
    public static boolean nepParrotCookieKills;
    public static boolean nepShoulderPerching;
    public static float nepShoulderDismountFallHeight;
    public static boolean nepParrotMimicry;
    public static int nepParrotImitatePercent;
    public static int nepParrotAmbientPercent;
    public static String[] nepParrotMimicSounds;
    public static boolean nepParrotsDance;
    public static String[] nepDisabledParrotVariants;
    public static String[] nepDisabledCrowVariants;
    public static boolean nepCatBreeds;
    public static boolean nepDogBreeds;
    public static boolean nepWildWolfColours;
    public static int nepWildWolfNormalChance;
    public static boolean nepTamedOcelotsBecomeRandomCat;
    public static boolean nepTamedWolvesBecomeRandomDog;
    public static String[] nepDisabledCatBreeds;
    public static String[] nepDisabledDogBreeds;
    public static String[] nepDisabledWolfColours;
    public static String[] nepCatTamingItems;
    public static String[] nepCatHealingItems;
    public static float nepCatHealDefault;
    public static String[] nepDogTamingItems;
    public static String[] nepDogHealingItems;
    public static float nepDogHealDefault;
    public static int nepCatIdleSoundPercent;
    public static int nepDogIdleSoundPercent;
    public static boolean nepDogBreedScale;
    public static boolean nepVillageStrays;
    public static int[] nepStrayDimensions;
    public static int nepVillageStrayCapCat;
    public static int nepVillageStrayCapDog;
    public static float nepStrayCatFraction;
    public static int nepVillageStrayRatePercent;
    public static boolean nepStrayCapFromVillageRadius;
    public static boolean nepSwampHutCats;
    public static String[] nepSwampHutCatNames;
    public static boolean nepBrownMooshrooms;
    public static int nepBrownMooshroomChance;
    public static boolean nepCatCollars;
    public static boolean nepCatSounds;
    public static int nepNewbornOwnerCat;
    public static int nepNewbornOwnerDog;
    public static int nepNewbornOwnerBird;
    public static boolean nepOcelotBehaviour;
    public static boolean nepOcelotJungleSpawns;
    public static int nepOcelotSpawnWeight;
    public static int nepOcelotMaxGroup;
    public static int nepOcelotKittenChance;
    public static int nepOcelotKittenMin;
    public static int nepOcelotKittenMax;
    public static int nepCatKittenChance;
    public static int nepCatKittenMin;
    public static int nepCatKittenMax;
    public static String[] nepOcelotPrey;
    public static String[] nepCatPrey;
    public static int nepOcelotHuntChance;
    public static int nepCatHuntChance;
    public static boolean nepOcelotWildBreeding;
    public static boolean nepCatWildBreeding;
    public static boolean nepOcelotRetaliate;
    public static boolean nepCatRetaliate;

    // Foxes module (ported from D-Mod)
    public static boolean enableFoxesModule;
    public static int foxSpawnWeight;
    public static String[] foxBreedingItems;
    public static String foxBreedingFallbackItem;
    public static String[] foxTamingItems;
    public static String[] foxMouthItems;
    public static String[] foxRabbitEntities;
    public static String foxAbilityMode;
    public static float foxExpModifier;
    public static boolean foxWolvesTargetFoxes;
    public static boolean foxLootingFromWeapon;

    // Battle Cats module
    public static boolean enableBattleCatsModule;
    public static float battleCatsTamedMaxHealth;
    public static float battleCatsTamedAttackDamage;
    public static boolean battleCatsNoBlockSitting;
    public static boolean battleCatsPounce;

    // Bundles module (ported from D-Mod)
    public static boolean enableBundlesModule;
    public static String[] bundleCraftingItems;
    public static String bundleCraftingFallbackItem;
    public static String[] bundleItemBlacklist;
    public static boolean bundleCompactTooltip;
    public static boolean bundleBarColor;

    // Ghibli module
    public static boolean enableDucklingModule;
    public static boolean ghibliStarCandyRecipeEnabled;
    public static float ducklingAgentDNaturalVariantChancePercent;
    public static String[] ducklingAgentDNames;
    public static float ghibliSootSpriteCoalOreSpawnChancePercent;
    public static int ghibliSootSpriteCoalOreMinSpawns;
    public static int ghibliSootSpriteCoalOreMaxSpawns;
    public static int ghibliSootSpriteChirpIntervalTicks;
    public static float ghibliSootSpriteMaxHealth;
    public static String[] ghibliSootSpriteHealingItems;
    public static float ducklingQuacklingMaxHealth;
    public static boolean ducklingQuacklingTradingEnabled;
    public static boolean ducklingQuacklingTradeOnlyWhileFishing;
    public static String[] ducklingQuacklingTrades;
    public static boolean ducklingQuacklingRefreshTradesDaily;
    public static String[] ducklingQuacklingBreedItems;
    public static String[] ducklingQuacklingBreedOreDictionary;
    public static int[] ducklingQuacklingFishingCatchDelayTicks;
    public static int[] ducklingQuacklingFishingCatchesBeforeStop;
    public static int[] ducklingQuacklingFishingSessionsPerDay;
    public static int ducklingQuacklingFishingBumpRecoveryTicks;

    // LegendGear module
    public static boolean enableLegendGearModule;
    /** Client-only: overlay armor state on the LegendGear mana icons. */
    public static boolean legendGearManaArmorOverlayEnabled;
    public static boolean enableLocalLooksModule;
    public static boolean localLooksKillTrophies;
    public static int localLooksKillTrophyLimit;
    public static boolean localLooksKillTrophyLostOnDeath;
    public static String legendGearStardustRemovalItem;
    public static int legendGearMagicProtectionId;
    public static int legendGearSpellReachId;
    public static int legendGearSpellSpreadId;
    public static int legendGearSpellArmoredId;
    public static boolean legendGearEnableLegacyLegendGear;
    public static boolean legendGearSoulTetherEnabled;
    public static int legendGearLegacyFocusEnchantmentId;
    public static int legendGearLegacySoulTetherEnchantmentId;
    public static int legendGearLegacyBombBagCapacity;
    public static int legendGearLegacyBombMaxStackSize;
    public static int legendGearLegacyBombDamage;
    public static int legendGearLegacyBombFuseTimeTicks;
    public static float legendGearLegacyBombExplosionStrength;
    public static boolean legendGearLegacyBombsIgniteExplosiveBlocks;
    public static boolean legendGearLegacyBombFlowerPlaceAnywhere;
    public static boolean legendGearLegacyBombFlowerPlaceOnAnyBlockNearLava;
    public static boolean legendGearLegacyBombFlowerPickupWithShears;
    public static boolean legendGearLegacyBombFlowerPickupWithSilkTouch;
    public static boolean legendGearLegacyBombFlowerMobTrigger;
    public static int legendGearLegacyClayJarItemCapacity;
    public static boolean legendGearLegacyClayJarSneakPickupEnabled;
    public static boolean legendGearLegacyClayJarUndergroundGenEnabled;
    public static int legendGearLegacyClayJarUndergroundSpawnChance;
    public static int legendGearLegacyClayJarUndergroundMinY;
    public static int legendGearLegacyClayJarUndergroundMaxY;
    public static String[] legendGearLegacyClayJarNaturalLootEntries;
    public static String[] legendGearLegacyBombableBlocks;
    public static double legendGearLegacyMysticShrubGenStarChance;
    public static String[] legendGearLegacyMysticShrubChargedPrizeEntries;
    public static double legendGearLegacyMysticShrubJackpotChance;
    public static String[] legendGearLegacyMysticShrubDropEntries;
    public static int legendGearLegacyMysticShrubRarity;
    public static String[] legendGearLegacyMysticShrubBiomeWhitelist;
    public static String[] legendGearLegacyMysticShrubBiomeBlacklist;
    public static String[] legendGearAzuriteBiomeWhitelist;
    public static String[] legendGearAzuriteBiomeBlacklist;
    public static int[] legendGearLegacyMysticShrubDimensionWhitelist;
    public static int[] legendGearLegacyBombFlowerDimensionWhitelist;
    public static int legendGearLegacyQuiverMaxCapacity;
    public static int legendGearLegacyQuiverArrowIconX;
    public static int legendGearLegacyQuiverArrowIconY;
    public static boolean legendGearLegacyAllowCandy;
    public static boolean legendGearLegacyBombsAllowed;
    public static boolean legendGearLegacyEmeraldShardsAllowed;
    public static boolean legendGearLegacyHeartsAllowed;
    public static boolean legendGearLegacyMagicMirrorAllowed;
    public static int legendGearLegacyMagicMirrorDurability;
    public static boolean legendGearLegacyMagicMirrorInventoryOnly;
    public static int legendGearLegacyMagicMirrorInventoryScanIntervalTicks;
    public static boolean legendGearLegacyMagicMirrorManaEnabled;
    public static float legendGearLegacyMagicMirrorManaCost;
    public static boolean legendGearLegacyMagicMirrorTeleportEffectsEnabled;
    public static String[] legendGearFortuneCookiePotionEffects;
    public static String[] legendGearSweetSnackPotionEffects;
    public static boolean legendGearLegacyMedallionsAllowed;
    public static boolean legendGearLegacyMysticShrubAllowed;
    public static boolean legendGearLegacyMysticShrubSuperPrizes;
    public static boolean legendGearLegacyQuiverAllowed;
    public static boolean legendGearLegacyHookshotAnyBlock;
    public static String[] legendGearLegacyHookshotBlocks;
    public static int legendGearLegacyHookshotDurability;
    public static int legendGearLegacyAeroAmuletDurability;
    public static int legendGearLegacyGeoAmuletDurability;
    public static float legendGearLegacyGeoAmuletQuakeDamageMultiplier;
    public static int legendGearLegacyPyroAmuletDurability;
    public static boolean legendGearLegacyAmuletsUseBaublesSlot;
    public static boolean legendGearLegacyMedallionEffectsAffectPlayer;
    public static boolean legendGearLegacyWhirlwindBootsDashSound;
    public static boolean legendGearLegacyWhirlwindBootsUseDurability;
    public static double legendGearLegacyStarbeamRailLaunchStrength;
    public static int legendGearLegacyStarbeamRailConnectionRange;
    public static boolean legendGearLegacyStarbeamRailNoSlowdown;
    public static boolean legendGearLegacyStarbeamRailNoFallDamage;
    public static boolean legendGearLegacyStarbeamRailConnectAcrossTypes;
    public static boolean legendGearLegacyStarbeamRailRightClickAnyDirection;
    public static boolean legendGearLegacyTitanBandBlockBossPickup;
    public static String[] legendGearLegacyTitanBandPickupBlacklist;
    public static boolean legendGearLegacyTitanBandKeepPassengerOnCarrierHurt;
    public static int legendGearLegacyTitanBandDurability;
    public static boolean legendGearLegacyHeadbandOfValorDamageBonusWithArmor;
    public static boolean legendGearLegacyHeadbandOfValorHeadBaubleDamageBonus;
    public static int legendGearLegacyHeadbandOfValorDurability;
    public static float legendGearLegacyHeadbandOfValorBonusDamage;
    public static boolean legendGearLegacyStarbeamRailRightClickTravel;
    public static boolean legendGearAllowEmeraldDrops;
    public static boolean legendGearAllowHeartDrops;
    public static float legendGearItemSoundVolume;
    public static boolean legendGearFancyExperience;
    public static int legendGearMaxStarwellRetries;
    public static int legendGearStarwellGenerationRarity;
    public static int legendGearStarwellMinY;
    public static int legendGearStarwellMaxY;
    public static String[] legendGearStarwellBiomeWhitelist;
    public static String[] legendGearStarwellBiomeBlacklist;
    public static boolean legendGearFallingStarDamageEnabled;
    public static float legendGearFallingStarDamage;
    public static float legendGearNightFallingStarFrequency;
    public static boolean legendGearAprilFoolsBananaFallingStars;
    public static boolean legendGearMagicBoomerangInfiniteDurability;
    public static float legendGearMagicBoomerangDamage;
    public static boolean legendGearMagicBoomerangBreakPlants;
    public static boolean legendGearMagicBoomerangActivateLegacyPlants;
    public static boolean legendGearMagicBoomerangPickupBombFlowerBombs;
    public static boolean legendGearScytheWindPlantShearingEnabled;
    public static boolean legendGearSpellsProtectOwnedPets;
    public static boolean legendGearEnableBadBow;
    public static int legendGearDashRingMaxAirJumps;
    public static boolean legendGearDashRingUseOriginalBehavior;
    public static boolean legendGearDashRingAirJumpsRequireSprinting;
    public static float legendGearDashRingAirJumpManaCost;
    public static float legendGearDescentRingManaCost;
    public static boolean legendGearSprinkleStardustRequireSneak;
    public static int legendGearStarryBlockDurationSeconds;
    public static boolean legendGearStarryBlocksPermanent;
    public static boolean legendGearSpottingScopeConsumesMana;
    public static boolean legendGearLoginSparkleEffectEnabled;
    public static boolean legendGearDimensionChangeSparkleEffectEnabled;
    public static int legendGearTwinkleStaffDurability;
    public static int legendGearFireStaffDurability;
    public static int legendGearZapStaffDurability;
    public static int legendGearIceStaffDurability;
    public static float legendGearTwinkleStaffManaCost;
    public static float legendGearFireStaffManaCost;
    public static float legendGearZapStaffManaCost;
    public static float legendGearIceStaffManaCost;
    public static int legendGearStarPieceInfuseLevels;
    public static boolean legendGearPlaceableStarPieces;
    public static boolean legendGearInfusedStarPiecesActAsStarbeamRails;
    public static int legendGearStarInJarLightLevel;
    public static int legendGearPlacedStarPiecesLightLevel;
    public static boolean legendGearFulguriteRequiresSilkTouch;
    public static float legendGearEmberStaffFireSeconds;
    public static int legendGearManaRegenPotionId;
    public static int legendGearGroundedPotionId;
    public static float legendGearManaRegenPotionManaPerSecond;
    public static int legendGearStoneskinResistancePotionId;
    public static boolean legendGearCaltropsBreakOnTrigger;
    public static boolean legendGearCaltropsTriggerDropEnabled;
    public static float legendGearCaltropsMobDamageHearts;
    public static float legendGearCaltropsPlayerDamagePercent;
    public static boolean legendGearCaltropsIronBarsMiningSpeed;
    public static boolean legendGearCaltropsRequirePickaxeToDrop;
    public static boolean legendGearCaltropsUndergroundGenEnabled;
    public static int legendGearCaltropsUndergroundSpawnChance;
    public static int legendGearCaltropsUndergroundMinY;
    public static int legendGearCaltropsUndergroundMaxY;
    public static int legendGearCaltropsSlownessPotionId;
    public static int legendGearExitConfusionPotionId;
    public static int legendGearIceSpellSlownessPotionId;
    public static int legendGearPhoenixReviveResistancePotionId;
    public static int legendGearPhoenixReviveRegenerationPotionId;
    public static int legendGearPhoenixReviveFireResistancePotionId;
    public static boolean legendGearPhoenixFeatherReviveEnabled;
    public static int legendGearThiefRingInvisibilityPotionId;
    public static int legendGearPhoenixEmblemFireResistancePotionId;
    public static boolean enableAsgardShieldModule;
    public static int asgardShieldEquipmentDurabilityMultiplier;
    public static int asgardShieldHarkenVitalityAugmentId;
    public static int asgardShieldHarkenExudeAugmentId;
    public static int asgardShieldHarkenWardAugmentId;
    public static int asgardShieldHarkenSanguinaryAugmentId;
    public static boolean asgardShieldEnableVanguard;
    public static int asgardShieldHudVanguardYOffset;
    public static int asgardShieldHudGuardGaugeYOffset;
    public static int asgardShieldColorWood;
    public static int asgardShieldColorStone;
    public static int asgardShieldColorIron;
    public static int asgardShieldColorDiamond;
    public static int asgardShieldColorNether;
    public static int asgardShieldColorEnder;
    public static int asgardShieldColorSkull;
    public static int asgardShieldColorPatchwork;
    public static int asgardShieldColorLivingmetal;
    public static int asgardShieldColorBiomass;
    // Soul Hearts
    public static boolean enableSoulHeartsModule;
    public static float soulHeartsDamageMultiplier;
    public static boolean soulHeartsConsumeOneHeartPerHit;

    // Heart Crystal
    public static boolean enableHeartCrystalModule;
    public static int heartCrystalHeartsPerCrystal;
    public static int heartCrystalMiningLevel;
    public static int heartCrystalMaxHearts;
    public static int heartCrystalGenHeight;
    public static int heartCrystalGenChunkRarity;
    public static boolean waterlogHeartCrystals;
    public static boolean heartCrystalOldModel;
    public static boolean heartCrystalEnchantmentGlint;
    public static float heartCrystalHeartPetDropChance;
    public static String[] heartCrystalGenerationColorChanceEntries;
    public static int[] heartCrystalGenerationColors;
    public static float[] heartCrystalGenerationColorChances;
    public static boolean heartLanternAuraEnabled;
    public static float heartLanternAuraRadius;
    public static String[] heartLanternAuraEffects;
    public static boolean starLanternAuraEnabled;
    public static float starLanternAuraRadius;
    public static String[] starLanternAuraEffects;

    // Furniture
    public static boolean enableFurnitureModule;

    // Armor Overlay
    public static boolean enableArmorOverlayModule;
    public static int armorOverlayLevels;
    public static int armorOverlayArmorPieces;
    public static boolean armorOverlayShowNumbers;
    // DivineRPG
    public static boolean divineRpgDisableHaliteExtraArmorPieceRender;
    // TerraArts Goblin Tinkerer
    public static boolean terraArtsGoblinTinkererUndergroundSpawning;
    public static int terraArtsGoblinTinkererDailySpawnChance;
    public static boolean terraArtsGoblinTinkererStaysAfterTrade;
    public static int terraArtsGoblinTinkererCaveSpawnMinY;
    public static int terraArtsGoblinTinkererCaveSpawnMaxY;

    // Zyin's HUD
    public static boolean zyinQuickDepositEnabled;
    public static boolean zyinQuickDepositIgnoreHotbar;
    public static boolean zyinQuickDepositCloseChest;
    public static boolean zyinQuickDepositBlacklistTorch;
    public static boolean zyinQuickDepositBlacklistWeapons;
    public static boolean zyinQuickDepositBlacklistArrow;
    public static boolean zyinQuickDepositBlacklistEnderPearl;
    public static boolean zyinQuickDepositBlacklistFood;
    public static boolean zyinQuickDepositBlacklistWaterBucket;
    public static boolean zyinQuickDepositBlacklistClockCompass;
    public static boolean zyinItemSelectorEnabled;
    public static int zyinItemSelectorTimeout;
    public static boolean zyinItemSelectorSideButtons;
    public static int zyinItemSelectorHudOffsetY;
    public static boolean zyinItemSelectorIncludeHotbar;

    // Dual Hotbar
    public static boolean dualHotbarEnable;
    public static boolean dualHotbarEnablePickBlockImplementation;
    public static boolean dualHotbarLongHotbar;
    public static boolean dualHotbarDoubleTap;
    public static boolean dualHotbarKeyCombo;
    public static int dualHotbarDoubleTapTime;
    public static int dualHotbarNumHotbars;
    public static boolean dualHotbarHeldItemTooltipAboveBars;
    public static int dualHotbarHeldItemTooltipPadding;

    // Satchels
    public static boolean satchelsHotSwap;
    public static String satchelsPouchBgColor;
    public static String satchelsSatchelBgColor;
    public static String satchelsSidebarTextureSource;
    public static String satchelsTopLeftCornerColor;
    public static String satchelsTopRightCornerColor;
    public static String satchelsBottomLeftCornerColor;
    public static String satchelsBottomRightCornerColor;
    public static int satchelsPouchUpgradeWeight;
    public static boolean satchelsEnablePouchUpgrades;
    public static boolean satchelsEnablePouchUpgradeLoot;
    public static boolean satchelsDrawSatchel;
    public static boolean satchelsDrawSatchelStrap;
    public static boolean satchelsDrawLeftPouch;
    public static boolean satchelsDrawRightPouch;
    public static boolean satchelsCompatTechguns;
    public static String satchelsIngredient1;
    public static String satchelsIngredient2;
    public static String[] satchelsItemBlacklist;

    public static boolean enablePickupNotifier;
    public static int pickupNotifyDurationSeconds;       // e.g. 3
    public static int pickupNotifyMergeWindowSeconds;    // e.g. 1
    public static float pickupNotifyFadeSeconds;         // e.g. 0.6f
    public static int pickupNotifyMaxEntries; // e.g. 50

    public static boolean enableSafeEntityTick;
    public static boolean compactEndlessIdsFireData;
    public static boolean safeEntityTickLog;
    public static int     safeEntityTickSkipTicks;
    public static int     safeEntityTickMaxErrorsBeforeRemove;

    public static boolean disableFalseCrashImprover;

    public static boolean protectItemsFromExplosions;

    public static boolean enableClientPacketDrain;
    public static boolean enableDroppedItemRenderTweaks;
    public static int droppedItemLimit;
    public static int droppedItemMaxRenderDistance;

    public static boolean woolRequireShears;
    public static boolean shearsDamageOnAnyBlock;
    public static int deathRespawnDelaySeconds;
    public static boolean allowChatOnDeathScreen;
    public static boolean allowChatOnPauseScreen;
    public static boolean returnToGameOnE;
    public static boolean enableBetaLeavesLook;
    public static boolean enableBeta18SwampColors;
    public static boolean enableBeta18SwampWaterColor;
    public static boolean enableChatBubblesModule;
    public static boolean chatBubblesShowOwnMessages;
    public static boolean chatBubblesShowBackground;
    public static boolean chatBubblesRenderInPhotoMode;
    public static boolean chatBubblesUseCustomOwnBubbleColor;
    public static int chatBubblesOwnBubbleColor;
    public static boolean chatBubblesUseCustomOwnTextColor;
    public static int chatBubblesOwnTextColor;
    public static boolean chatBubblesRandomizeTextColorByUuid;
    public static boolean chatBubblesBlackTextBackground;
    public static final int CHAT_BUBBLES_MESSAGE_GAP_DEFAULT = 1;
    public static final int CHAT_BUBBLES_MESSAGE_GAP_MIN = 0;
    public static final int CHAT_BUBBLES_MESSAGE_GAP_MAX = 8;
    public static final String CHAT_BUBBLES_MESSAGE_GAP_COMMENT =
            "Number of blank line gaps between stacked chat bubble messages. 0 = no extra gap; 1 = default.";
    public static int chatBubblesMessageGap = CHAT_BUBBLES_MESSAGE_GAP_DEFAULT;
    public static final float CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_DEFAULT = 1.0F;
    public static final float CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MIN = 0.0F;
    public static final float CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MAX = 1.0F;
    public static final String CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_COMMENT =
            "Opacity for the solid black chat bubble text bar. 0.0 = transparent; 1.0 = fully opaque.";
    public static float chatBubblesBlackTextBackgroundOpacity = CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_DEFAULT;
    public static final float CHAT_BUBBLES_TEXT_SCALE_DEFAULT = 1.0F;
    public static final float CHAT_BUBBLES_TEXT_SCALE_MIN = 0.25F;
    public static final float CHAT_BUBBLES_TEXT_SCALE_MAX = 4.0F;
    public static final String CHAT_BUBBLES_TEXT_SCALE_COMMENT =
            "Multiplier for rendered chat bubble text and bubble size. 1.0 = default.";
    public static float chatBubblesTextScale = CHAT_BUBBLES_TEXT_SCALE_DEFAULT;
    public static int chatBubblesMessageLifetimeSeconds;
    public static int chatBubblesMaxLineLength;
    public static boolean enableChatSelectionCopy;
    public static boolean renderBackhandSlot;
    public static boolean backhandSurvivalSlotMoveUpOnePixel;
    public static boolean hideNormalInventoryCraftingText;
    public static boolean inventoryShortcutsHotSwap;
    public static boolean inventoryPhotoModeIconEnabled;
    public static int inventoryPhotoModeIconX;
    public static int inventoryPhotoModeIconY;
    public static int inventoryPhotoModeTextX;
    public static int inventoryPhotoModeTextY;
    public static boolean inventoryGokiStatsIconEnabled;
    public static int inventoryGokiStatsIconX;
    public static int inventoryGokiStatsIconY;
    public static int inventoryGokiStatsTextX;
    public static int inventoryGokiStatsTextY;
    public static boolean inventoryLevelUpIconEnabled;
    public static int inventoryLevelUpIconX;
    public static int inventoryLevelUpIconY;
    public static int inventoryLevelUpTextX;
    public static int inventoryLevelUpTextY;
    public static boolean inventoryWaypointsIconEnabled;
    public static int inventoryWaypointsIconX;
    public static int inventoryWaypointsIconY;
    public static int inventoryWaypointsTextX;
    public static int inventoryWaypointsTextY;
    public static boolean inventoryHatsIconEnabled;
    public static int inventoryHatsIconX;
    public static int inventoryHatsIconY;
    public static int inventoryHatsTextX;
    public static int inventoryHatsTextY;
    public static boolean inventoryPetRosterIconEnabled;
    public static boolean inventoryPetRosterIconHideWhenEmpty;
    public static int inventoryPetRosterIconX;
    public static int inventoryPetRosterIconY;
    public static float inventoryPetRosterIconScale;
    public static int inventoryPetRosterTextX;
    public static int inventoryPetRosterTextY;
    public static boolean enableIsometricPhotoMode;
    public static boolean enableFreelook;
    public static boolean freelookHideCrosshair;
    public static boolean disableMipmapping;
    public static boolean isometricPhotoModeEscapeExits;
    public static boolean isometricPhotoModeAllowZoomThroughBlocks;
    public static double isometricPhotoModeMaxZoomOut;
    public static float isometricPhotoModeHoldRotateDegreesPerTick;
    public static boolean isometricPhotoModeHideNetherNetherrackAndBedrock;
    public static boolean enableWorldTooltips;
    public static boolean worldTooltipsExpandedSearch;
    public static boolean worldTooltipsHideModName;
    public static int worldTooltipsMaxDistance;
    public static boolean worldTooltipsOverrideOutline;
    public static float worldTooltipsTransparency;
    public static float worldTooltipsVerticalOffset;
    public static float worldTooltipsTextScale;
    public static double worldTooltipsHoverRadiusHorizontal;
    public static double worldTooltipsHoverRadiusVertical;
    public static double worldTooltipsQueryPadding;
    public static double worldTooltipsDirectHitPadding;
    public static int worldTooltipsBackgroundColor;
    public static int worldTooltipsOutlineColor;

    public static boolean disableBonemeal;
    public static double bonemealFlowerChance;

    public static boolean allowPlantsOnAnyBlock;
    public static boolean allowPumpkinsOnAnyBlock;
    public static boolean allowSugarcaneOnAnyBlock;
    public static String[] sugarcaneGenerationBiomeWhitelist;
    public static String[] sugarcaneGenerationBiomeBlacklist;
    public static boolean preventDragonBlockDestruction;
    public static boolean magicPowderLocksBabyAge;
    public static boolean magicPowderInvisibleItemFrames;
    public static final String CONDITIONAL_DROPS_CATEGORY = "conditional drops";
    private static final String[] DEFAULT_CONDITIONAL_DROP_RULES = new String[]{
            "Enderman|chylex.hee.entity.mob.EntityMobEnderman|chylex.hee.entity.mob.EntityMobAngryEnderman"
                    + "|chylex.hee.entity.mob.EntityMobBabyEnderman|chylex.hee.entity.mob.EntityMobHomelandEnderman"
                    + " -> minecraft:ender_pearl; mode=only"
                    + "; killer=astrotibs.villagenames.prismarine.guardian.entity.monster.EntityGuardian"
    };
    public static boolean enableConditionalDrops;
    public static String[] conditionalDropRules;
    public static boolean allowSugarcaneInWater;
    public static boolean sugarcaneGeneratesOnRiverFloors;
    public static int sugarcaneRiverFloorRarity;
    public static int sugarcaneRiverFloorMinHeightAboveWater;
    public static int sugarcaneRiverFloorMaxHeightAboveWater;
    public static int sugarcaneMaxHeight;
    public static int sugarcaneMaxHeightAboveTopWaterBlock;
    public static boolean allowHangingSugarcane;
    public static boolean hangingSugarcaneGrowsWithWaterAboveSupport;
    public static boolean sugarcaneGrowsWhenSupportHasBlockBelow;
    public static boolean directionalCrossedPlantRenderingByPlacement;
    public static boolean directionalCrossedPlantFacePlayerOnPlacement;
    public static boolean allowTorchesOnAnyBlock;
    public static boolean doubleSidedTorchRendering;
    public static boolean billboardTorchRendering;
    public static String[] billboardTorchRenderingBlacklist;
    public static String[] billboardTorchRenderingWhitelist;
    public static boolean modernTorchRendering;
    public static boolean betterTorchTexture;
    public static String[] modernTorchRenderingBlacklist;
    public static String[] modernTorchRenderingWhitelist;
    public static boolean asyncWorldSelection;
    public static boolean asyncNeiWorldSaveReload;
    public static boolean asyncServerUtilitiesBackupScan;
    public static boolean saveWorldBeforeWindowClose;
    public static boolean preventBlockBreakingResetOnHeldItemChange;
    public static float movementSpeedFovFactorMax;

    public static boolean strictMobSpawnsZeroBlockLight;

    public static boolean wrongUseSingleDurability;

    public static boolean invincibleOwnedMobs;

    public static boolean invincibleOwnedAllMobs;

    public static boolean invincibleRideableEntities;
    public static boolean rideableDamageTransfersToRider;
    public static float rideableDamageTransferMultiplier;
    public static boolean dismountMobsWhenAttackedByPlayer;
    public static String[] playerAttackDismountMobBlacklist;

    public static boolean enablePetKnockdownSystem;
    public static boolean petKnockdownAllOwnedMobs;
    public static String[] petKnockdownMobWhitelist;
    public static String[] petKnockdownMobBlacklist;
    public static boolean showPetKnockdownRedTint;
    public static boolean showPetKnockdownParticles;
    public static float petKnockdownParticleHeightOffset;
    public static boolean silenceKnockedDownPets;
    public static boolean enablePetKnockdownPickupAndThrow;
    public static boolean petKnockdownCarryRequiresEmptyHand;
    public static boolean spinThrownKnockedDownPets;
    public static float thrownKnockedDownPetSpinSpeed;
    public static boolean enablePrimedTntPickupAndThrow;
    public static boolean punchTntToIgnite;
    public static boolean punchTntRequiresEmptyHand;
    /** Defaults enabled even before the persisted config has been loaded. */
    public static boolean shearsDefusePrimedTnt = true;
    public static boolean shearsBreakTntDropsItem;
    public static String[] primedTntDefuseItems;
    public static boolean spinThrownPrimedTnt;
    public static float thrownPrimedTntSpinSpeed;
    public static boolean showPetKnockdownDizzyStars;
    public static boolean rotatePetKnockdownDizzyStars;
    public static float petKnockdownDizzyStarHeightOffset;
    public static boolean enablePetKnockdownTimeout;
    public static int petKnockdownTimeoutSeconds;
    public static String[] petKnockdownTimeoutOverrides;
    public static String[] petKnockdownTimeoutMobWhitelist;
    public static String[] petKnockdownTimeoutMobBlacklist;
    public static boolean showPetKnockdownTimeoutAboveHead;
    public static boolean showPetKnockdownTimeoutTextBackground;
    public static float petKnockdownReviveTextHeightOffset;
    public static boolean enablePetRosterSystem;
    public static int petHomeConfirmationSeconds;
    public static int petDefaultWanderRadius;
    public static double petHealthMultiplier;
    public static String[] petMaxHealth;
    public static boolean petTeleportRequiresLinkedOcarina;
    public static int petTeleportCooldownSeconds;
    public static boolean petTeleportCooldownPerPet;
    public static boolean preventKnockedDownPetTeleport;
    public static boolean allowKnockedDownPetTeleportHome;
    public static boolean allowPetRosterRenaming;
    public static boolean notifyOwnerWhenPetDies;
    public static String[] petRosterWhitelist;
    public static boolean petRosterInstilledLoyalty;
    public static String[] petRosterBlacklist;
    public static boolean showEntityNameTagBackground;
    public static boolean enablePetOwnerMeleeProtection;
    public static boolean petOwnerMeleeProtectionAllOwnedMobs;
    public static String[] petOwnerMeleeProtectionMobWhitelist;
    public static String[] petOwnerMeleeProtectionMobBlacklist;
    public static boolean teleportOwnedPetsFromUnloadedChunks;
    public static float teleportOwnedPetsMinimumDistance;
    public static boolean preventLeadsBreaking;
    public static boolean preventLeashedMobFallDamage;

    public static boolean unsilenceCoveredNoteBlocks;
    public static boolean disableTintedSugarcane;

    public static boolean enableNetherrackTweak;
    public static boolean allowOwnerPlacedNetherrackDrops;
    public static int netherliciousBigNetherTopY;
    public static boolean enableDoorAirPlacement;
    public static boolean protectCircuitryFromWater;
    public static boolean preventWaterGrassDecay;
    public static boolean enablePodzolDirtTexture;
    public static boolean enableCustomPaintings;
    public static boolean enablePaintingSelection;
    public static boolean enablePaintingAirPlacement;
    public static String customPaintingDefaultTexture;
    public static String[] customPaintingEntries;

    public static boolean enableNewBlockHighlight;
    public static boolean blockHighlightRenderAfterPostProcessing;
    public static float blockHighlightBloomStrengthPercent;

    public static float THICKNESS;

    public static float ALPHA_BASE;
    public static boolean PULSE_ENABLED;
    public static float PULSE_SPEED_HZ;

    public static boolean disableSpecificPotions;

    public static boolean legacyBoatBuoyancy;
    public static float legacyBoatBuoyancyStrength;
    public static float boatsFallBreakDistance;
    public static int experiencePercentage;
    public static boolean experienceScalingEnabled;
    public static String[] experienceSourcePercentages;
    public static int itemLifespanExplosion;
    public static int itemLifespanTnt;
    public static int itemLifespanCreeper;
    public static String armorWeightAppliesTo;
    public static int droppedItemDetailDistance;
    public static double blockHardnessMultiplier;
    public static int itemLifespanGround;
    public static int itemLifespanMobDeath;
    public static int itemLifespanPlayerDeath;
    public static int itemLifespanTossed;
    public static int xpOrbLifespan;
    public static double armorSpeedPenaltyPerPoint;
    public static boolean lessObviousSilverfish;

    // Hanging ladders (place ladders downward by right-clicking an existing ladder with a ladder item)
    public static boolean enableLaddersModule;
    public static boolean enableHangingLadders;
    public static boolean extendLaddersDownward, laddersOnAnySurface, doubleSidedLadders, ladderContactClimbing;
    public static boolean ladderJumpClimb, ladderSneakHold, thinLadderCollision, clampLadderDescent;
    public static boolean render3DLadders;
    public static float ladderThickness = 1.0F;
    public static boolean useVanillaHangingLadders;
    public static boolean enableFasterLadders;
    public static boolean enableForwardLadderClimb;
    public static boolean floatingLaddersRequireSneak;
    public static int floatingLaddersMaxScan;

    // Hanging vines: the ladder tweaks with separate settings, for BlockVine and modded subclasses.
    public static boolean enableVinesModule;
    public static boolean enableHangingVines;
    public static boolean extendVinesDownward, vinesOnAnySurface, vineContactClimbing;
    public static boolean vineJumpClimb, vineSneakHold, thinVineCollision, clampVineDescent;
    public static boolean render3DVines;
    public static float vineThickness = 1.0F;
    public static boolean enableFasterVines;
    public static boolean enableForwardVineClimb;
    public static boolean hangingVinesRequireSneak;
    public static int hangingVinesMaxScan;

    // parsed set of disabled potion IDs (e.g. 14 for invisibility)
    private static final IntOpenHashSet disabledPotionIdsSet = new IntOpenHashSet();
    private static final Set<String> disabledBlessingsSet = new HashSet<String>();

    // vortex configs
    public static boolean enableVortexGearModule;
    public static boolean enableRiftRoses;
    public static int riftRoseNaturalSpawnRarity;
    public static boolean enableUnloader;
    public static int[] unloaderBlacklistedDimensions;
    public static boolean enablePlacedItem;
    public static boolean enablePlaceableGunpowder;
    public static boolean enableGlowstoneDust;
    public static int glowstoneDustLightLevel;
    public static int glowCarpetLightLevel;
    public static boolean randomizeGlowCarpetTextureOnPlacement;
    public static boolean randomizeGlowCarpetRotation;
    public static int sparklestoneLightLevel;
    public static boolean randomizeSparklestoneTextureOnPlacement;
    public static boolean randomizeSparklestoneRotationOnPlacement;
    public static int sparklestoneMinGlowLayers;
    public static int sparklestoneMaxGlowLayers;
    public static int voidFluxLightLevel;
    public static String[] voidLotusBiomeWhitelist;
    public static String[] voidLotusBiomeBlacklist;
    public static int[] voidLotusDimensionWhitelist;
    public static int[] voidLotusDimensionBlacklist;
    public static String[] moonlitVoidLotusBiomeWhitelist;
    public static String[] moonlitVoidLotusBiomeBlacklist;
    public static int[] moonlitVoidLotusDimensionWhitelist;
    public static int[] moonlitVoidLotusDimensionBlacklist;
    public static int voidLotusGenerationRarity;
    public static int moonlitVoidLotusGenerationRarity;
    public static int voidLotusDropChancePercent;
    public static int moonlitVoidLotusDropChancePercent;
    public static boolean placeableGunpowderSetsFireBelow;
    public static boolean placeableGunpowderEmitsRedstone;
    public static boolean placeableGunpowderIgnitesHbmBarrels;
    public static boolean arrowsDetonateExplosives;
    public static boolean flansBulletsDetonateExplosives;
    public static boolean hbmBulletsDetonateExplosives;
    public static boolean projectilesDetonateBombs;
    public static int butterflyKnifeDurability;
    public static float butterflyKnifeDamage;
    public static float butterflyKnifeBackstabDamage;
    public static float butterflyKnifeBackstabManaRegen;
    public static boolean butterflyKnifeStaminaBoost;
    public static float butterflyKnifeStaminaBoostAmount;
    public static boolean butterflyKnifeShowBackstabCounter;
    public static String butterflyKnifeBackstabCounterLabel;
    public static String[] butterflyKnifeFlickBoostEffects;
    public static String[] butterflyKnifeNormalFlickBoostEffects;
    public static int butterflyKnifeBackstabFlickBoostWindowTicks;
    public static int butterflyKnifeNormalFlickBoostWindowTicks;
    public static float butterflyKnifeNormalFlickManaCost;
    public static float butterflyKnifeBackstabFlickManaCost;
    public static boolean butterflyKnifeFlickParry;
    public static int butterflyKnifeFlickParryWindowTicks;
    public static int butterflyKnifeFlickCooldownTicks;
    public static boolean rucksackStorage;
    public static boolean rucksackBaubleEnabled;
    public static boolean rucksackDurability;
    public static int rucksackDurabilityAmount;
    public static int rucksackArmorPoints;
    public static int poptartFoodValue;
    public static float poptartSaturation;
    public static float poptartLegendGearManaRestore;
    public static int poptartDungeonLootWeight;
    public static boolean vortexGlintRuneDungeonLoot;
    public static boolean glintRuneColoredTorches;
    public static boolean glintRuneStarbeamNodes;
    public static boolean randomizeEnchantedGlintColors;
    public static boolean glintRuneOnUnenchantedItems;
    public static boolean translucentItemRuneGlint;
    public static int glintRuneAnvilCost;
    public static float glintRuneIntensity;
    public static int starSparkleEnchantmentId;
    public static float starSparkleFallingStarChancePercent;
    public static float starSparkleExplosionRadius;
    public static float starSparkleStardustDropChancePercent;
    public static int starglassSwordDurability;
    public static float starglassSwordDamage;
    public static int starmetalToolDurability;
    public static float starmetalToolSpeed;
    public static float starmetalToolDamage;
    public static boolean GluttonyCharm;
    public static float gluttonyCharmEatingSpeedPercent;
    public static int gluttonyCharmHungerCheckIntervalSeconds;
    public static int highlanderPotionEffectId;
    public static boolean enableClaySoldiersModule;
    public static boolean enableSmallPlatePresser;
    public static String[] smallPlatePresserPressingBlocks;
    public static String[] smallPlatePresserItemWhitelist;
    public static String[] smallPlatePresserItemBlacklist;
    public static String[] smallPlatePresserCustomMappings;
    public static int smallPlatePresserOutputAmount;
    public static boolean enableBetterStorageModule;
    public static boolean betterStorageRenderCapeWithBackpack;
    public static boolean betterStorageMatchBackpackGuiColor;
    public static boolean betterStorageCrateEnabled;
    public static boolean betterStorageReinforcedChestEnabled;
    public static boolean betterStorageLockerEnabled;
    public static boolean betterStorageArmorStandEnabled;
    public static boolean betterStorageBackpackEnabled;
    public static boolean betterStorageEnderBackpackEnabled;
    public static boolean betterStorageCardboardBoxEnabled;
    public static boolean betterStorageReinforcedLockerEnabled;
    public static boolean betterStorageCraftingStationEnabled;
    public static boolean betterStorageFlintBlockEnabled;
    public static boolean betterStorageLockableDoorEnabled;
    public static boolean betterStoragePresentEnabled;
    public static boolean betterStorageThaumcraftBackpackEnabled;
    public static boolean betterStorageThaumiumChestEnabled;
    public static boolean betterStorageKeyEnabled;
    public static boolean betterStorageLockEnabled;
    public static boolean betterStorageKeyringEnabled;
    public static boolean betterStorageCardboardSheetEnabled;
    public static boolean betterStorageMasterKeyEnabled;
    public static boolean betterStorageDrinkingHelmetEnabled;
    public static boolean betterStorageSlimeBucketEnabled;
    public static boolean betterStorageCardboardHelmetEnabled;
    public static boolean betterStorageCardboardChestplateEnabled;
    public static boolean betterStorageCardboardLeggingsEnabled;
    public static boolean betterStorageCardboardBootsEnabled;
    public static boolean betterStorageCardboardSwordEnabled;
    public static boolean betterStorageCardboardPickaxeEnabled;
    public static boolean betterStorageCardboardShovelEnabled;
    public static boolean betterStorageCardboardAxeEnabled;
    public static boolean betterStorageCardboardHoeEnabled;
    public static int betterStorageUnlockingEnchantmentId;
    public static int betterStorageLockpickingEnchantmentId;
    public static int betterStorageMorphingEnchantmentId;
    public static int betterStoragePersistanceEnchantmentId;
    public static int betterStorageSecurityEnchantmentId;
    public static int betterStorageShockEnchantmentId;
    public static int betterStorageTriggerEnchantmentId;
    public static int betterStorageReinforcedColumns;
    public static boolean betterStorageEnableCrateInventoryInterface;
    public static boolean betterStorageEnableCrateStorageInterface;
    public static boolean betterStorageCrateDebugMessages;
    public static boolean betterStorageBackpackChestplate;
    public static int betterStorageBackpackRows;
    public static boolean betterStorageEnableBackpackOpen;
    public static boolean betterStorageEnableBackpackInteraction;
    public static boolean betterStorageDropBackpackOnDeath;
    public static int betterStorageCardboardBoxRows;
    public static int betterStorageCardboardBoxUses;
    public static boolean betterStorageCardboardBoxShowContents;
    public static boolean betterStorageEnableStationAutoCrafting;
    public static boolean betterStorageEnableStationVanillaCrafting;
    public static int betterStorageStationAutocraftDelay;
    public static boolean betterStorageLockBreakable;
    public static boolean betterStorageEnableHelpTooltips;
    public static boolean betterStorageEnableWarningMessages;
    public static boolean betterStorageEnableChristmasEvent;
    public static float betterStorageEndermanEnderBackpackChancePercent;
    public static float betterStorageFriendermanEnderBackpackDropChancePercent;
    public static boolean enableRpgInventoryModule;
    public static int rpgInventoryDreadDecomposePotionId;
    public static int rpgInventoryDreadMasochismPotionId;
    public static boolean enableTerraArtsModule;
    public static boolean enableEarthworksModule;
    public static String[] earthworksBiomeWhitelist;
    public static String[] earthworksBiomeBlacklist;
    public static int[] earthworksDimensionWhitelist;
    public static int[] earthworksDimensionBlacklist;
    public static int earthworksChalkSpawnRate;
    public static int earthworksChalkMinSpawn;
    public static int earthworksChalkMaxSpawn;
    public static int earthworksChalkVeinSize;
    public static int earthworksSlateSpawnRate;
    public static int earthworksSlateMinSpawn;
    public static int earthworksSlateMaxSpawn;
    public static int earthworksSlateVeinSize;
    public static int terraArtsFallingStarEntityId;
    public static int terraArtsChestGenerationAttempts;
    public static int terraArtsWoodChestMinY;
    public static int terraArtsWoodChestMaxY;
    public static int terraArtsGoldChestMinY;
    public static int terraArtsGoldChestMaxY;
    /** Inventory rows by chest tier: wooden, gold, diamond, gemstone, darkness. */
    public static int[] terraArtsChestRows;
    public static Int2ObjectMap<TerraArtsChestDimensionSettings> terraArtsChestDimensionSettings;
    public static double[] terraArtsChestRarityThresholds;
    public static double[] terraArtsChestNaturalSpawnWeights;
    public static float terraArtsChestNaturalTintChancePercent;
    public static double[] terraArtsChestNaturalTintColorWeights;
    public static boolean[][] terraArtsChestLockCompatibility;
    public static String[] terraArtsChestLootPoolSelections;
    public static String[] terraArtsChestLootPoolEntries;
    public static String[] terraArtsChestTerraArtsItemsByTier;
    public static int terraArtsChestCustomLootRolls;
    public static boolean terraArtsChestGuaranteeTerraArtsItem;
    public static boolean terraArtsLogChestGeneration;
    public static double terraArtsKeyGenerationChance;
    public static boolean terraArtsChestsRequireKeys;
    public static boolean terraArtsChestsRememberUnlock;
    public static boolean terraArtsChestsConsumeKeys;
    public static boolean terraArtsChestsGeneratePlatforms;
    public static int terraArtsChestRendererId;
    /** Client-only visual option; never used for server-side chest behavior. */
    public static boolean terraArtsChestGlintRuneTintsLatches;
    /** Maximum stack size for TerraArts keys, in iron through darkness order. */
    public static int[] terraArtsKeyMaxStackSizes;
    public static float terraArtsBalloonJumpBoost;
    public static float terraArtsCloudDoubleJumpVelocity;
    public static float terraArtsBlizzardDoubleJumpVelocity;
    public static float terraArtsSandstormDoubleJumpVelocity;
    public static int terraArtsRocketFlightTicks;
    public static int terraArtsWingFlightTicks;
    public static int terraArtsWaterWalkingDurationSeconds;
    public static int terraArtsLavaWadersDurationSeconds;
    public static float terraArtsFlightAcceleration;
    public static float terraArtsFlightAirControl;
    public static int terraArtsDivingGearExtraAirTicks;
    public static int terraArtsLavaCharmProtectionTicks;
    public static int terraArtsHermesChargeTicks;
    public static float terraArtsHermesSpeedMultiplier;
    public static boolean terraArtsRocketParticles;
    public static boolean terraArtsLavaProtectionHud;
    public static boolean terraArtsShieldsBlockExplosionKnockback;
    public static String[] terraArtsAnkhPotionWhitelist;
    public static String[] terraArtsAnkhPotionBlacklist;
    public static float terraArtsAnkhManaDrainPerTick;
    public static boolean rpgInventoryRender3DItems;
    public static boolean rpgInventoryDisableMoldRecipes;
    public static int rpgInventoryMoldLootRarity;
    public static boolean rpgInventoryEnableInvisibilityCloak;
    public static float rpgInventoryBerserkerLowHealthThreshold25Percent;
    public static float rpgInventoryBerserkerLowHealthThreshold20Percent;
    public static float rpgInventoryBerserkerLowHealthThreshold15Percent;
    public static float rpgInventoryBerserkerLowHealthThreshold10Percent;
    public static float rpgInventoryBerserkerLowHealthThreshold5Percent;
    public static float rpgInventoryBerserkerLowHealthDamage25;
    public static float rpgInventoryBerserkerLowHealthDamage20;
    public static float rpgInventoryBerserkerLowHealthDamage15;
    public static float rpgInventoryBerserkerLowHealthDamage10;
    public static float rpgInventoryBerserkerLowHealthDamage5;
    public static int rpgInventoryHellforgeGuiColor;
    public static String[] rpgInventoryHellforgeCatalystItems;
    public static String[] rpgInventoryHellforgeFuels;
    public static String[] rpgInventoryAccessoryForgeRecipes;
    public static String[] rpgInventoryAccessoryEffects;
    public static String[] rpgInventoryEquipmentDurabilities;
    public static String[] rpgInventoryArmorProtection;
    public static String[] rpgInventoryShieldBlockChances;
    public static String[] rpgInventoryItemDamageAmounts;
    public static float rpgInventoryMageLegendGearManaDiscountPercent;
    public static float rpgInventoryArchmageLegendGearManaDiscountPercent;
    public static float rpgInventoryMagicianLegendGearManaDiscountPercent;
    public static float rpgInventoryMageLegendGearSpellDamage;
    public static float rpgInventoryArchmageLegendGearSpellDamage;
    public static float rpgInventoryMagicianLegendGearSpellDamage;
    public static int rpgInventoryBerserkerAbilityDurationSeconds;
    public static int rpgInventoryArcherAbilityDurationSeconds;
    public static int rpgInventoryNecromancerAbilityDurationSeconds;
    public static int rpgInventoryPaladinAbilityDurationSeconds;
    public static int rpgInventoryRogueAbilityDurationSeconds;
    public static float rpgInventoryRogueLungeDamage;
    public static float rpgInventoryRogueDaggerDualAttackDamageMultiplier;
    public static float rpgInventoryRogueDaggerDashCooldownSeconds;
    public static float rpgInventoryRogueDaggerDashManaPercent;
    public static float rpgInventoryRogueDaggerDashStaminaPercent;
    public static int vortexGearTribalAbilityDurationSeconds;
    public static int vortexGearThiefAbilityDurationSeconds;
    public static int vortexGearScaleAbilityDurationSeconds;
    public static int vortexGearMagicianAbilityDurationSeconds;

    /** Init-time lookup used while RPGInventory armor materials are created. */
    public static int rpgInventoryArmorProtection(String itemName, int fallback) {
        if (itemName == null || rpgInventoryArmorProtection == null) {
            return fallback;
        }
        for (String entry : rpgInventoryArmorProtection) {
            if (entry == null) continue;
            String[] parts = entry.split("\\|", -1);
            if (parts.length != 2 || !itemName.equalsIgnoreCase(parts[0].trim())) continue;
            try {
                int value = Integer.parseInt(parts[1].trim());
                return value >= 0 ? value : fallback;
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    /** Converts the configurable Rogue Dagger dash cooldown to server ticks. */
    public static int rpgInventoryRogueDaggerDashCooldownTicks() {
        return Math.max(0, Math.round(rpgInventoryRogueDaggerDashCooldownSeconds * 20.0F));
    }

    /**
     * Returns the configured RPGInventory full-block percentage for one
     * shield. A value of zero disables that shield's full-block roll.
     */
    public static double rpgInventoryShieldBlockChance(String itemName, double fallback) {
        if (itemName == null || rpgInventoryShieldBlockChances == null) {
            return fallback;
        }
        for (String entry : rpgInventoryShieldBlockChances) {
            if (entry == null) continue;
            String[] parts = entry.split("\\|", -1);
            if (parts.length < 2 || !itemName.equalsIgnoreCase(parts[0].trim())) continue;
            try {
                double value = Double.parseDouble(parts[1].trim());
                return value >= 0.0D && value <= 100.0D
                        && !Double.isNaN(value) && !Double.isInfinite(value) ? value : fallback;
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    /**
     * Returns the configured legacy/shared damage-reduction percentage for one
     * shield. This is also the melee value in the source-aware format.
     */
    public static double rpgInventoryShieldDamageReduction(String itemName, double fallback) {
        return rpgInventoryShieldProtectionPercent(itemName, 2, fallback);
    }

    /** Returns the configured melee damage-reduction percentage for one shield. */
    public static double rpgInventoryShieldMeleeDamageReduction(String itemName, double fallback) {
        return rpgInventoryShieldProtectionPercent(itemName, 2, fallback);
    }

    /**
     * Returns the configured ranged damage-reduction percentage for one shield.
     * Three-part entries remain valid and use their shared reduction for both
     * melee and ranged damage.
     */
    public static double rpgInventoryShieldRangedDamageReduction(String itemName, double fallback) {
        return rpgInventoryShieldProtectionPercent(itemName, 3,
                rpgInventoryShieldProtectionPercent(itemName, 2, fallback));
    }

    private static double rpgInventoryShieldProtectionPercent(
            String itemName, int valueIndex, double fallback) {
        if (itemName == null || rpgInventoryShieldBlockChances == null) {
            return fallback;
        }
        for (String entry : rpgInventoryShieldBlockChances) {
            if (entry == null) continue;
            String[] parts = entry.split("\\|", -1);
            if (parts.length <= valueIndex || !itemName.equalsIgnoreCase(parts[0].trim())) continue;
            try {
                double value = Double.parseDouble(parts[valueIndex].trim());
                return value >= 0.0D && value <= 100.0D
                        && !Double.isNaN(value) && !Double.isInfinite(value) ? value : fallback;
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }
    public static boolean enableWolfArmourStorageModule;
    public static int wolfArmourStorageArmorDurability = 720;
    public static String[] wolfArmourStoragePouchSlotItems;
    public static boolean wolfArmourStorageRenderArmor;
    public static boolean wolfArmourStorageRenderChest;
    public static boolean wolfArmourStorageDisplayArmor;
    public static boolean wolfArmourStorageDisplayHealth;
    public static boolean claySoldiersUseOldHurtSound;
    public static boolean xaeroMinimapImmediateWaypointDelete;
    public static boolean xaeroWorldMapThrottleVramQuery;
    public static boolean optimizeNetherliciousFogColour;
    public static boolean optimizeTragicMCAmuletTick;
    public static boolean optimizeLightsabersLivingUpdate;
    public static float claySoldiersBaseHealth;
    public static float claySoldiersBaseDamage;
    public static double claySoldiersStatItemRange;
    public static int claySoldiersClayHutSpawnChance;
    public static int claySoldiersClayHutZombieChance;

    // Server-side optimizations
    public static boolean lowTpsTimerCompensationEnabled;
    public static float lowTpsCompensationThreshold;
    public static int lowTpsMaxCompensationTicks;
    public static boolean lowTpsPotionTimers;
    public static boolean lowTpsBlockBreaking;
    public static boolean lowTpsMobAgeTimers;
    public static boolean lowTpsItemPickupTimers;
    public static boolean optimizeMobEquipmentChecks;
    public static boolean optimizeMobDespawning;
    public static int mobDespawnCheckInterval = 1;
    public static boolean mobDespawnProtectMatchViewDistance = true;
    public static int mobDespawnProtectMaxChunks = 8;
    public static int mobEquipmentCheckInterval;
    public static boolean lowTpsItemUseTimers;
    public static boolean lowTpsSleepTimers;
    public static boolean lowTpsPortalTimers;
    public static boolean lowTpsTntFuseTimers;
    public static boolean lowTpsWorldTime;
    public static float itemDropHorizontalSpreadMultiplier;
    public static float itemDropVerticalSpreadMultiplier;
    public static double itemPickupRange;
    public static boolean multithreadedMobPathfindingEnabled;
    public static boolean millenaireAsyncPathfindingEnabled;
    public static boolean millenaireServerThreadWorldInfo;
    public static int multithreadedMobPathfindingThreads;
    public static int multithreadedMobPathfindingQueueSize;
    public static int multithreadedMobPathfindingMaxSubmissionsPerTick;
    public static int multithreadedMobPathfindingMaxSubmissionsPerDimensionPerTick;
    public static int multithreadedMobPathfindingMaxSnapshotBlocks;
    public static int multithreadedMobPathfindingMaxVisitedNodes;
    public static int multithreadedMobPathfindingNoPathBackoffTicks;
    public static boolean multithreadedMobDecisionPlanningEnabled;
    public static int multithreadedMobDecisionPlanningMaxSubmissionsPerTick;
    public static int multithreadedMobDecisionPlanningMaxSubmissionsPerDimensionPerTick;
    public static boolean multithreadedSootTargetPlanningEnabled;
    public static int multithreadedSootTargetPlanningMaxSubmissionsPerTick;
    public static int multithreadedSootTargetPlanningMaxSubmissionsPerDimensionPerTick;
    public static int multithreadedSootTargetPlanningMaxCandidates;
    public static boolean multithreadedInvasionDensityPlanningEnabled;
    public static int multithreadedInvasionDensityPlanningMaxSubmissionsPerTick;
    public static int multithreadedInvasionDensityPlanningMaxSubmissionsPerDimensionPerTick;
    public static int multithreadedInvasionDensityPlanningMaxMobs;
    public static boolean multithreadedMobTargetSelectionEnabled;
    public static int multithreadedMobTargetSelectionMaxSubmissionsPerTick;
    public static int multithreadedMobTargetSelectionMaxSubmissionsPerDimensionPerTick;
    public static int multithreadedMobTargetSelectionMaxCandidates;
    public static boolean persistentChunkCacheEnabled;
    public static boolean fastDimensionManagerLookupsEnabled;
    public static boolean fastUuidConstructorsEnabled;
    public static boolean fastUuidStringFormattingEnabled;
    public static boolean fastMathApproximationsEnabled;
    public static boolean adaptiveServerTickLoopEnabled;
    public static int adaptiveServerTickLoopCatchUpMilliseconds;
    public static boolean enableIsModLoadedCachingTransformer;
    public static int serverPacketSchedulerMaxActionsPerTick;
    public static int serverPacketSchedulerMaxMillisecondsPerTick;
    public static int serverPacketSchedulerMaxQueueSize;
    public static int asyncOptimizationMaxSnapshotUnitsPerTick;
    public static int asyncOptimizationMaxResultApplicationsPerTick;
    public static int asyncOptimizationMaxResultMillisecondsPerTick;
    public static boolean asyncOptimizationPathRevisionTrackingEnabled;

    public static synchronized void init(File file){
        if (config != null) {
            return;
        }
        config = new RiftFluxConfiguration(file);
        syncConfig();
    }

    public static boolean reload() {
        if (config == null) {
            return false;
        }
        try {
            config.load();
            syncConfig();
            com.voidsrift.riftflux.pets.PetKnockdown.onConfigReloaded();
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static void saveConfig() {
        if (config != null) {
            RiftFluxConfigSafety.save(config);
        }
    }

    private static void syncBetterStorageConfig() {
        betterStorageCrateEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "crate", true,
                "Enable storage crates and their connected multi-block inventories.");
        betterStorageReinforcedChestEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "reinforcedChest", true,
                "Enable reinforced chests.");
        betterStorageLockerEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "locker", true,
                "Enable lockers.");
        betterStorageArmorStandEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "armorStand", true,
                "Enable BetterStorage armor stands.");
        betterStorageBackpackEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "backpack", true,
                "Enable placeable and wearable backpacks.");
        betterStorageEnderBackpackEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "enderBackpack", true,
                "Enable Ender Backpacks linked to player Ender Chest inventories.");
        betterStorageCardboardBoxEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "cardboardBox", true,
                "Enable cardboard boxes used to transport blocks and inventories.");
        betterStorageReinforcedLockerEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "reinforcedLocker", true,
                "Enable reinforced lockers.");
        betterStorageCraftingStationEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "craftingStation", true,
                "Enable BetterStorage crafting stations.");
        betterStorageFlintBlockEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "flintBlock", true,
                "Enable flint blocks.");
        betterStorageLockableDoorEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "lockableDoor", true,
                "Enable locks on iron doors.");
        betterStoragePresentEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "present", true,
                "Enable presents and present wrapping.");
        betterStorageThaumcraftBackpackEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "thaumcraftBackpack", true,
                "Enable Thaumcraft backpacks when Thaumcraft is installed.");
        betterStorageThaumiumChestEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_TILE_CATEGORY, "thaumiumChest", true,
                "Enable Thaumium chests when Thaumcraft is installed.");

        betterStorageKeyEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "key", true, "Enable keys.");
        betterStorageLockEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "lock", true, "Enable attachable locks.");
        betterStorageKeyringEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "keyring", true, "Enable keyrings.");
        betterStorageCardboardSheetEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardSheet", true,
                "Enable cardboard sheets and cardboard crafting.");
        betterStorageMasterKeyEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "masterKey", true, "Enable master keys.");
        betterStorageDrinkingHelmetEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "drinkingHelmet", true,
                "Enable drinking helmets.");
        betterStorageSlimeBucketEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "slimeBucket", true,
                "Enable buckets containing captured slimes.");
        betterStorageCardboardHelmetEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardHelmet", true,
                "Enable cardboard helmets.");
        betterStorageCardboardChestplateEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardChestplate", true,
                "Enable cardboard chestplates.");
        betterStorageCardboardLeggingsEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardLeggings", true,
                "Enable cardboard leggings.");
        betterStorageCardboardBootsEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardBoots", true,
                "Enable cardboard boots.");
        betterStorageCardboardSwordEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardSword", true,
                "Enable cardboard swords.");
        betterStorageCardboardPickaxeEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardPickaxe", true,
                "Enable cardboard pickaxes.");
        betterStorageCardboardShovelEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardShovel", true,
                "Enable cardboard shovels.");
        betterStorageCardboardAxeEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardAxe", true,
                "Enable cardboard axes.");
        betterStorageCardboardHoeEnabled = getBetterStorageRestartBoolean(BETTER_STORAGE_ITEM_CATEGORY, "cardboardHoe", true,
                "Enable cardboard hoes.");

        betterStorageUnlockingEnchantmentId = getBetterStorageEnchantmentId("unlocking", 170, "Unlocking");
        betterStorageLockpickingEnchantmentId = getBetterStorageEnchantmentId("lockpicking", 171, "Lockpicking");
        betterStorageMorphingEnchantmentId = getBetterStorageEnchantmentId("morphing", 172, "Morphing");
        betterStoragePersistanceEnchantmentId = getBetterStorageEnchantmentId("persistance", 173, "Persistance");
        betterStorageSecurityEnchantmentId = getBetterStorageEnchantmentId("security", 174, "Security");
        betterStorageShockEnchantmentId = getBetterStorageEnchantmentId("shock", 175, "Shock");
        betterStorageTriggerEnchantmentId = getBetterStorageEnchantmentId("trigger", 176, "Trigger");

        betterStorageReinforcedColumns = config.getInt("reinforcedColumns", BETTER_STORAGE_GENERAL_CATEGORY, 13, 9, 13,
                "Number of columns in reinforced chests and lockers. Valid BetterStorage layouts are 9, 11, or 13.");
        if (betterStorageReinforcedColumns != 9 && betterStorageReinforcedColumns != 11 && betterStorageReinforcedColumns != 13) {
            betterStorageReinforcedColumns = 13;
        }
        betterStorageEnableCrateInventoryInterface = config.getBoolean("enableCrateInventoryInterface", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Expose the normal crate inventory interface to automated item transport.");
        betterStorageEnableCrateStorageInterface = config.getBoolean("enableCrateStorageInterface", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Expose the special crate storage interface used by mods such as Applied Energistics.");
        betterStorageCrateDebugMessages = config.getBoolean("crateDebugMessages", BETTER_STORAGE_GENERAL_CATEGORY, false,
                "Log crate loading, saving, and connection diagnostics.");
        betterStorageBackpackChestplate = config.getBoolean("backpackChestplate", BETTER_STORAGE_GENERAL_CATEGORY, false,
                "Make backpacks occupy the player's chest armor slot. This value is synchronized by the server.");
        betterStorageBackpackRows = config.getInt("backpackRows", BETTER_STORAGE_GENERAL_CATEGORY, 4, 1, 6,
                "Number of inventory rows in normal backpacks.");
        betterStorageEnableBackpackOpen = config.getBoolean("enableBackpackOpen", BETTER_STORAGE_GENERAL_CATEGORY, false,
                "Allow equipped backpacks to open using the BetterStorage keybind. This value is synchronized by the server.");
        betterStorageEnableBackpackInteraction = config.getBoolean("enableBackpackInteraction", BETTER_STORAGE_GENERAL_CATEGORY, false,
                "Allow another player to open an equipped backpack by right-clicking its wearer.");
        betterStorageDropBackpackOnDeath = config.getBoolean("dropBackpackOnDeath", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Place backpacks as blocks on death instead of spilling their stored items.");
        betterStorageCardboardBoxRows = config.getInt("cardboardBoxRows", BETTER_STORAGE_GENERAL_CATEGORY, 2, 1, 3,
                "Number of inventory rows in cardboard boxes.");
        betterStorageCardboardBoxUses = config.getInt("cardboardBoxUses", BETTER_STORAGE_GENERAL_CATEGORY, 64, 0, Integer.MAX_VALUE,
                "Number of times a cardboard box can be picked up while holding contents. Set to 0 for unlimited uses. This value is synchronized by the server.");
        betterStorageCardboardBoxShowContents = config.getBoolean("cardboardBoxShowContents", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Show cardboard box contents in item tooltips.");
        betterStorageEnableStationAutoCrafting = config.getBoolean("enableStationAutoCrafting", BETTER_STORAGE_GENERAL_CATEGORY, false,
                "Allow automated systems to extract crafting-station output and auto-craft. This value is synchronized by the server.");
        betterStorageEnableStationVanillaCrafting = config.getBoolean("enableStationVanillaCrafting", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Allow vanilla crafting recipes in BetterStorage crafting stations. This value is synchronized by the server.");
        betterStorageStationAutocraftDelay = config.getInt("stationAutocraftDelay", BETTER_STORAGE_GENERAL_CATEGORY, 10, 0, Integer.MAX_VALUE,
                "Delay in ticks between automatic crafting-station operations.");
        betterStorageLockBreakable = config.getBoolean("lockBreakable", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Allow tools to break locks from locked containers. This value is synchronized by the server.");
        betterStorageEnableHelpTooltips = config.getBoolean("enableHelpTooltips", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Show BetterStorage usage hints in item tooltips.");
        betterStorageEnableWarningMessages = config.getBoolean("enableWarningMessages", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Log BetterStorage warnings for invalid connections and related problems.");
        betterStorageEnableChristmasEvent = config.getBoolean("enableChristmasEvent", BETTER_STORAGE_GENERAL_CATEGORY, true,
                "Enable BetterStorage's seasonal Christmas present event.");
        betterStorageEndermanEnderBackpackChancePercent = config.getFloat(
                "endermanEnderBackpackChancePercent",
                BETTER_STORAGE_GENERAL_CATEGORY,
                1.25F,
                0.0F,
                100.0F,
                "Chance, in percent, for a naturally spawning vanilla or Hardcore Ender Expansion Enderman to carry an Ender Backpack. "
                        + "The original BetterStorage chance was 1 in 80 (1.25%). Baby Endermen are excluded. "
                        + "Vanilla Endermen remain excluded from The End and Sky biome; HEE Endermen are allowed there."
        );
        betterStorageFriendermanEnderBackpackDropChancePercent = config.getFloat(
                "friendermanEnderBackpackDropChancePercent",
                BETTER_STORAGE_GENERAL_CATEGORY,
                10.0F,
                0.0F,
                100.0F,
                "Chance, in percent, for a Frienderman to drop its equipped Ender Backpack when killed."
        );
    }

    private static boolean getBetterStorageRestartBoolean(String category, String key, boolean defaultValue, String comment) {
        Property property = config.get(category, key, defaultValue, comment);
        property.setRequiresMcRestart(true);
        return property.getBoolean(defaultValue);
    }

    /**
     * Reads an enchantment ID using EndlessIDs' 32768-entry range (0-32767).
     * Registration code still validates the configured value against the live
     * registry and checks collisions.
     */
    private static int getEnchantmentId(String key, String category, int defaultValue, String comment) {
        Property property = config.get(category, key, defaultValue,
                comment + " Vanilla/Forge supports IDs 0-255; IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-32767. Requires restart.");
        property.setMinValue(0);
        property.setMaxValue(ENDLESS_IDS_ENCHANTMENT_MAX_ID);
        property.setRequiresMcRestart(true);
        return property.getInt(defaultValue);
    }

    private static int getBetterStorageEnchantmentId(String key, int defaultValue, String displayName) {
        Property property = config.get(BETTER_STORAGE_ENCHANTMENT_CATEGORY, key, defaultValue,
                "Numeric ID used by BetterStorage's " + displayName + " enchantment. Vanilla/Forge supports IDs 0-255; IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-32767. Requires restart.");
        property.setMinValue(0);
        property.setMaxValue(ENDLESS_IDS_ENCHANTMENT_MAX_ID);
        property.setRequiresMcRestart(true);
        return property.getInt(defaultValue);
    }

    private static void syncDimensionTransitionConfig() {
        dimensionTransitionsEnabled = config.getBoolean(
                "Enabled",
                DIMENSION_TRANSITIONS_CATEGORY,
                true,
                "Enable configurable drop/climb dimension transitions. Route checks run server-side and are indexed by source dimension; configured acquisition rules also use this system to record held items."
        );
        dimensionTransitionCheckIntervalTicks = config.getInt(
                "CheckIntervalTicks",
                DIMENSION_TRANSITIONS_CATEGORY,
                3,
                1,
                1200,
                "Server ticks between route checks and held-item acquisition checks. 1 checks every tick; 3 checks every 0.15 seconds. Vertical travel direction uses the player's change in height between checks. UP remains eligible at any height at or above its trigger while rising; DOWN remains eligible at any height at or below its trigger while falling. Higher values reduce overhead but increase response delay and can miss movement that reverses between checks."
        );
        dimensionTransitionSafeSearchRadius = config.getInt(
                "SafeSearchRadius",
                DIMENSION_TRANSITIONS_CATEGORY,
                64,
                0,
                256,
                "Maximum horizontal block radius around the requested X/Z searched for a safe destination. 0 checks only that column. Loaded chunks are checked first; wider searches may load more destination chunks."
        );
        dimensionTransitionSafeSearchVerticalDepth = config.getInt(
                "SafeSearchVerticalDepth",
                DIMENSION_TRANSITIONS_CATEGORY,
                64,
                1,
                256,
                "Vertical distance searched per candidate column. Searches downward from the requested arrival height or the column surface, whichever is lower, and also searches upward when needed. If the requested feet position is blocked, a safe position below it is preferred over one above the obstruction. Midair routes first test the requested height, then use this surface search if blocked."
        );
        dimensionTransitionCooldownTicks = config.getInt(
                "TransitionCooldownTicks",
                DIMENSION_TRANSITIONS_CATEGORY,
                20,
                1,
                1200,
                "Server ticks after a successful transfer before that player can trigger another route. Prevents linked boundaries from immediately retriggering."
        );
        dimensionTransitionFailedSearchRetryTicks = config.getInt(
                "FailedSearchRetryTicks",
                DIMENSION_TRANSITIONS_CATEGORY,
                100,
                20,
                6000,
                "Server ticks before retrying a route after a failed transition attempt, including a missing required item without a fallback or no safe destination. Prevents repeated expensive searches."
        );
        dimensionTransitionShowFailureMessages = config.getBoolean(
                "ShowFailureMessages",
                DIMENSION_TRANSITIONS_CATEGORY,
                true,
                "Send a chat message when a transition attempt is cancelled (missing required item without a fallback, unregistered or unloaded destination, or no safe destination). The failed-attempt retry delay still applies when disabled."
        );
        dimensionTransitionFallbackToWorldSpawn = config.getBoolean(
                "FallbackToWorldSpawn",
                DIMENSION_TRANSITIONS_CATEGORY,
                true,
                "If an EXACT/EQUIVALENT route cannot find a safe target within its search range, also search around the destination world's spawn. No blocks are created. Spawn-coordinate routes do not use this setting."
        );
        dimensionTransitionRoutes = config.getStringList(
                "Routes",
                DIMENSION_TRANSITIONS_CATEGORY,
                DEFAULT_DIMENSION_TRANSITION_ROUTES,
                "Each entry is sourceDimension|direction|triggerY|destinationDimension|arrivalY|coordinateMode. "
                        + "direction DOWN triggers while falling at or below triggerY; UP triggers while rising at or above triggerY. "
                        + "EQUIVALENT scales X/Z by the source/destination movement factors (portal-style); EXACT keeps X/Z unchanged; "
                        + "BED_THEN_WORLD_SPAWN uses a verified bed in the destination, otherwise world spawn; WORLD_SPAWN always uses world spawn. "
                        + "EXACT/EQUIVALENT use arrivalY as the target height; spawn modes ignore arrivalY. "
                        + "Optional suffixes: |true allows an EXACT/EQUIVALENT route to arrive in open air; |modid:item[@metadata] requires that item in main inventory or armor; "
                        + "|item|true combines an item requirement with midair arrival; |item|missingAction|fallbackDimension|fallbackArrivalY selects a route when the item is missing. "
                        + "For the fallback form, NO_TELEPORT/CANCEL/NONE leaves the player in the source; BED_THEN_WORLD_SPAWN, WORLD_SPAWN, EXACT, and EQUIVALENT choose the fallback destination. "
                        + "Append |true to the 10-field fallback form to allow midair on the primary route. Examples: 0|DOWN|-10|-1|255|EQUIVALENT|true; "
                        + "1|DOWN|-10|-60|255|EXACT|customitems:orpheus_pearl|WORLD_SPAWN|1|0. Midair requires a clear two-block player volume; open sky above the world's block height counts as clear. Blocked targets use surface-safe search. First matching route wins."
        );
        String accessRuleFormat = "Format: sourceDimension|modid:item[@metadata]|missingAction|fallbackDimension|fallbackArrivalY. "
                + "These are global rules for every route from sourceDimension and are checked in addition to any route-local item. "
                + "missingAction NO_TELEPORT/CANCEL/NONE leaves the player in the source; BED_THEN_WORLD_SPAWN, WORLD_SPAWN, EXACT, and EQUIVALENT use the configured fallback. "
                + "fallbackDimension and fallbackArrivalY are ignored when no fallback is selected, and fallbackArrivalY is ignored by spawn modes.";
        dimensionTransitionRequiredInventoryItems = config.getStringList(
                "RequiredInventoryItems",
                DIMENSION_TRANSITIONS_CATEGORY,
                NO_DIMENSION_TRANSITION_ACCESS_RULES,
                "Optional global inventory gates. Every listed item must currently exist in the player's main inventory or armor for routes from its source dimension. "
                        + accessRuleFormat + " Use a route suffix instead when a requirement should apply to only one route. "
                        + "Example: 0|minecraft:ender_pearl|BED_THEN_WORLD_SPAWN|0|0. Blank means no global inventory gates."
        );
        dimensionTransitionRequiredAcquiredItems = config.getStringList(
                "RequiredAcquiredItems",
                DIMENSION_TRANSITIONS_CATEGORY,
                NO_DIMENSION_TRANSITION_ACCESS_RULES,
                "Optional global permanent unlock gates. Holding the item in main/offhand or crafting it once records an unlock in persisted player NBT; the item is not required in inventory after unlock. "
                        + accessRuleFormat + " Example: 1|minecraft:dragon_egg|NO_TELEPORT|0|0. Blank means no acquisition tracking."
        );
    }

    public static void syncConfig(){
        com.voidsrift.riftflux.network.StartupNetworkConfig.load(config);
        com.voidsrift.riftflux.mist.MistConfig.load(config);
        com.voidsrift.riftflux.goldgear.GoldGearConfig.load(config);
        syncServersideOptimizationsConfig();
        DiversityConfig.sync(config);
        com.voidsrift.riftflux.morecreeps.MoreCreepsConfig.sync(config);
        com.voidsrift.riftflux.aquaticabyss.AquaticAbyssConfig.sync(config);
        com.voidsrift.riftflux.occultwhispers.OccultWhispersConfig.sync(config);
        com.voidsrift.riftflux.mobsizes.MobSizesConfig.sync(config);
        com.voidsrift.riftflux.waterbreath.WaterBreathConfig.sync(config);
        com.voidsrift.riftflux.waterbreath.SuffocationConfig.sync(config);
        com.voidsrift.riftflux.waterbreath.PlayerAirConfig.sync(config);
        com.voidsrift.riftflux.fuel.FuelConfig.sync(config);
        com.voidsrift.riftflux.enchanting.EnchantingPowerConfig.sync(config);
        com.voidsrift.riftflux.amethyst.AmethystConfig.sync(config);
        com.voidsrift.riftflux.enemies.EnemyScalingConfig.sync(config);
        com.voidsrift.riftflux.pigs.PigsConfig.sync(config);
        com.voidsrift.riftflux.minecart.MinecartConfig.sync(config);
        com.voidsrift.riftflux.leaves.LeafPassageConfig.sync(config);
        com.voidsrift.riftflux.cardinal.CardinalBiomesConfig.sync(config);
        com.voidsrift.riftflux.amplified.AmplifiedBiomesConfig.sync(config);
        com.voidsrift.riftflux.starsofdeath.StarsOfDeathConfig.sync(config);
        com.voidsrift.riftflux.deepresonance.DeepResonanceConfig.sync(config);
        com.voidsrift.riftflux.campfire.CampfiresConfig.sync(config);
        com.voidsrift.riftflux.respawnhistory.RespawnHistoryConfig.sync(config);
        com.voidsrift.riftflux.wetbeds.WetBedsConfig.sync(config);
        com.voidsrift.riftflux.drawncarts.DrawnCartsConfig.sync(config);
        syncDimensionTransitionConfig();
        DimensionTransitionConfig.rebuild();
        syncBetterStorageConfig();
        enableConfigHotReload = config.getBoolean(
                "EnableConfigHotReload",
                Configuration.CATEGORY_GENERAL,
                false,
                "If true, RiftFlux watches riftflux.cfg and reloads changed values during play. Off by default to avoid filesystem polling and config parsing overhead. Feature-specific hot-swap settings can still enable their own watcher."
        );
        disableMipmapping = config.getBoolean(
                "DisableMipmapping",
                DISPLAY_CATEGORY,
                true,
                "Disable texture mipmap generation, extra-level allocation/uploads and atlas mipmap processing. Hides the mipmap control in vanilla and Angelica video settings. Base textures and animations remain enabled; distant textures may shimmer. Requires restart."
        );
        replaceWindowIcon = config.getBoolean(
                "ReplaceWindowIcon",
                DISPLAY_CATEGORY,
                true,
                "Replace Minecraft's window icon before the native window is created. RiftFlux also takes priority over ITLT icon changes when enabled. Requires restart."
        );
        cacheEmptyPotionEffects = config.getBoolean(
                "CacheEmptyPotionEffects",
                DISPLAY_CATEGORY,
                true,
                "Cache potion metadata that produces no effects, avoiding repeated potion calculations during glint checks and other effect lookups. CustomPotionEffects NBT remains uncached. Does not change potion effects or glint appearance. Requires restart."
        );
        disableEntityShadows = config.getBoolean(
                "DisableEntityShadows",
                DISPLAY_CATEGORY,
                true,
                "If true, disables ground shadows for players, mobs, and other non-item entities. Dropped items use DisableItemShadows."
        );
        disableItemShadows = config.getBoolean(
                "DisableItemShadows",
                DISPLAY_CATEGORY,
                true,
                "If true, disables ground shadows for dropped item entities, independently of DisableEntityShadows."
        );
        windowIconPath = config.getString(
                "WindowIconPath",
                DISPLAY_CATEGORY,
                "config/itlt/icon.png",
                "PNG file used for the window icon. Relative paths resolve from the Minecraft game directory; absolute paths are also supported. Defaults to ITLT's config/itlt/icon.png. Requires restart."
        );
        Property armourersWorkshopDisplaySettingsTabProperty = config.get(
                Configuration.CATEGORY_GENERAL,
                "DisableArmourersWorkshopWardrobeDisplaySettingsTab",
                true,
                "If true, removes Armourer's Workshop's Wardrobe display settings tab. Requires restart."
        );
        armourersWorkshopDisplaySettingsTabProperty.setRequiresMcRestart(true);
        armourersWorkshopDisableWardrobeDisplaySettingsTab = armourersWorkshopDisplaySettingsTabProperty.getBoolean(false);
        disableVanillaHorizon = config.getBoolean(
                "DisableVanillaHorizon",
                "celestial",
                true,
                "If true, disables Minecraft's far horizon sky plane, matching Angelica's Horizon setting. Angelica can still disable the same horizon independently."
        );
        keepMountWhenTeleporting = config.getBoolean(
                "KeepMountWhenTeleporting",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, same-dimension teleports such as ender pearls and /tp move your mount with you and keep you mounted."
        );
        showHungerWhileRiding = config.getBoolean(
                "ShowHungerWhileRiding",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, keeps the hunger bar visible while riding any entity, with or without DualHotbar. Mount health stacks above hunger. Requires restart."
        );
        config.get(Configuration.CATEGORY_GENERAL, "ShowHungerWhileRiding", true).setRequiresMcRestart(true);
        showExperienceWhileRidingHorse = config.getBoolean(
                "ShowExperienceWhileRidingHorse",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, keeps the experience bar visible while riding a horse (vanilla or Mo'Creatures) and shows the horse jump bar only while the jump key is held. Works with DualHotbar layouts. Requires restart."
        );
        config.get(Configuration.CATEGORY_GENERAL, "ShowExperienceWhileRidingHorse", true).setRequiresMcRestart(true);
        mushroomsIgnoreLight = config.getBoolean(
                "MushroomsIgnoreLight",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, small mushrooms (vanilla and Diversity blue/phosphorescent) can be placed and stay regardless of light level. "
                        + "Which blocks they may sit on is controlled by AllowPlantsOnAnyBlock."
        );
        mushroomsSpreadUseNaturalRules = config.getBoolean(
                "MushroomsSpreadUseNaturalRules",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, mushrooms still spread only under their natural rules (dim light, below level 13, for vanilla and Diversity mushrooms) "
                        + "even when MushroomsIgnoreLight lets placed mushrooms ignore light and sky. If false, they also spread anywhere."
        );
        mushroomSpreadDensityLimit = config.getInt(
                "MushroomSpreadDensityLimit",
                Configuration.CATEGORY_GENERAL,
                5, 0, 243,
                "A mushroom stops spreading once this many of the same mushroom are within 4 blocks (vanilla 5). "
                        + "0 removes the limit and skips the neighbourhood scan entirely, the cheapest setting."
        );
        brownMushroomSpreadChance = config.getInt("BrownMushroomSpreadChance", Configuration.CATEGORY_GENERAL, 25, 0, 100000,
                "Brown mushrooms spread on 1 in this many random ticks (vanilla 25). Higher is rarer and cheaper; 0 disables spreading.");
        redMushroomSpreadChance = config.getInt("RedMushroomSpreadChance", Configuration.CATEGORY_GENERAL, 25, 0, 100000,
                "Red mushrooms spread on 1 in this many random ticks (vanilla 25). Higher is rarer and cheaper; 0 disables spreading.");
        blueMushroomSpreadChance = config.getInt("BlueMushroomSpreadChance", Configuration.CATEGORY_GENERAL, 25, 0, 100000,
                "Diversity blue mushrooms spread on 1 in this many random ticks (original 25). Higher is rarer and cheaper; 0 disables spreading.");
        phosMushroomSpreadChance = config.getInt("PhosphorescentMushroomSpreadChance", Configuration.CATEGORY_GENERAL, 100, 0, 100000,
                "Diversity phosphorescent mushrooms spread on 1 in this many random ticks (original 100). Higher is rarer and cheaper; 0 disables spreading.");
        mushroomNaturalGrowthChance = config.getInt("MushroomNaturalGrowthChance", Configuration.CATEGORY_GENERAL, 0, 0, 1000000,
                "Small mushrooms (vanilla and Diversity) grow into huge mushrooms by themselves on 1 in this many random ticks, "
                        + "as if bone-mealed. 0 disables natural growth (vanilla: bone meal only).");
        mushroomNaturalGrowthRequiresSky = config.getBoolean("MushroomNaturalGrowthRequiresSky", Configuration.CATEGORY_GENERAL, true,
                "If true, natural growth only happens where the mushroom can see the sky.");
        throwableFireCharges = config.getBoolean("ThrowableFireCharges", Configuration.CATEGORY_GENERAL, true,
                "If true, right-clicking a fire charge in the air shoots an explosive ghast fireball along your look direction. "
                        + "Right-clicking a block still lights fire as usual. Requires restart.");
        fireChargeThrowCooldownTicks = config.getInt("FireChargeThrowCooldownTicks", Configuration.CATEGORY_GENERAL, 20, 0, 1200,
                "Ticks a player must wait between thrown fire charges (20 ticks = 1 second).");
        fireChargeMaxStackSize = config.getInt("FireChargeMaxStackSize", Configuration.CATEGORY_GENERAL, 16, 1, 64,
                "Maximum stack size of fire charges (vanilla: 64). Requires restart.");
        ghastFireballBlockResistanceMultiplier = config.getFloat("GhastFireballBlockResistanceMultiplier", Configuration.CATEGORY_GENERAL, 0.2F, 0.0F, 1.0F,
                "Multiplies the block blast resistance seen by ghast fireballs and thrown fire charges, letting them break stone "
                        + "without a larger explosion radius. 1 = vanilla (cannot break stone). Requires restart.");
        sugarcaneGenerationBiomeWhitelist = config.getStringList(
                "SugarcaneGenerationBiomeWhitelist",
                Configuration.CATEGORY_GENERAL,
                new String[0],
                "Biomes where sugar cane may generate naturally. Leave empty to allow every biome. "
                        + "Entries may be biome IDs, exact names, name:<name>, or dictionary types such as type:RIVER. "
                        + "The blacklist takes precedence. Does not affect player-planted cane. Requires restart."
        );
        sugarcaneGenerationBiomeBlacklist = config.getStringList(
                "SugarcaneGenerationBiomeBlacklist",
                Configuration.CATEGORY_GENERAL,
                new String[]{"type:OCEAN"},
                "Biomes where sugar cane must never generate naturally. Uses the same entry format as "
                        + "SugarcaneGenerationBiomeWhitelist and takes precedence over it. Requires restart."
        );
        preventDragonBlockDestruction = config.getBoolean(
                "PreventDragonBlockDestruction",
                "tweaks",
                true,
                "If true, the vanilla Ender Dragon and the Hardcore Ender Expansion dragon never destroy blocks they fly through, "
                        + "as if mobGriefing were off for them only. Requires restart."
        );
        magicPowderLocksBabyAge = config.getBoolean(
                "MagicPowderLocksBabyAge",
                "tweaks",
                true,
                "If true, sprinkling LegendGear Magic Powder on a baby animal keeps it a baby forever instead of growing it up. "
                        + "Sprinkling it again unlocks it so it ages normally. Adults still turn into babies. Requires restart."
        );
        magicPowderInvisibleItemFrames = config.getBoolean(
                "MagicPowderInvisibleItemFrames",
                "tweaks",
                true,
                "If true, right-clicking an item frame with LegendGear Magic Powder makes the frame invisible while its item "
                        + "still shows. Sprinkling it again makes the frame visible. Requires restart."
        );
        enableConditionalDrops = config.getBoolean(
                "EnableConditionalDrops",
                CONDITIONAL_DROPS_CATEGORY,
                true,
                "If true, ConditionalDropRules control mob drops based on what killed the mob. Requires restart."
        );
        conditionalDropRules = config.getStringList(
                "ConditionalDropRules",
                CONDITIONAL_DROPS_CATEGORY,
                DEFAULT_CONDITIONAL_DROP_RULES,
                "Controls mob drops: restrict drops to certain killers or death causes, remove normal drops, or add new ones.\n"
                        + "One rule per line: <mobs> -> <item>; mode=<only|deny|add|replace|xp>; <conditions>; chance=<percent>\n"
                        + "  mobs: entity registry names, simple class names or full class names separated by |. Each matches that exact class.\n"
                        + "    Use * for every mob. Players are never affected, so their death inventories are untouched.\n"
                        + "  item: modid:name, optionally *min-max (add only) and @meta. Use 'any' with only/deny/replace to match every drop,\n"
                        + "    or ore:<name> to match every ore dictionary item with that name (not with add).\n"
                        + "  mode=only: the item drops only when the condition matches, with chance% per stack.\n"
                        + "  mode=deny: the item is removed when the condition matches, with chance% per stack.\n"
                        + "  mode=add: the item is added when the condition matches, with chance%. looting=N adds up to N extra per Looting level.\n"
                        + "  mode=replace: the item is swapped for into=modid:name[@meta] when the condition matches, keeping its stack size.\n"
                        + "  mode=xp: use 'xp' as the item and multiplier=<number> (0 = no XP, 2 = double). Matching xp rules multiply together.\n"
                        + "  name=<text> and lore=<line>|<line>: display name and lore for add/replace items. & colour codes work, e.g. &6Trophy.\n"
                        + "  chance: 0-100, default 100.\n"
                        + "Conditions (all optional; every condition present must match):\n"
                        + "  killer: entity names separated by |, or the special values player and none.\n"
                        + "  cause: explosion, fire, projectile, magic or an exact damage type such as lava, fall, drown or inWall, separated by |.\n"
                        + "  hit=player: a player hit the mob recently, even if something else landed the final blow (vanilla rare-drop rule).\n"
                        + "  baby=true|false: whether the mob is a baby.\n"
                        + "  named=true|false: whether the mob has a name tag.\n"
                        + "  spawned=spawner|natural: whether a mob spawner block spawned the mob. Only spawner mobs spawned\n"
                        + "    after this rule is added are known; older ones count as natural.\n"
                        + "  dim: dimension IDs separated by |, such as 0|-1.\n"
                        + "  Values within one condition are OR. A rule with no conditions always matches, so rules double as a general mob drop config.\n"
                        + "Order: deny and only are applied first, then the first matching replace. Rules run after other mods add their drops,\n"
                        + "  and only/deny/replace also catch items a modded mob spawns straight into the world while dying.\n"                        + "Notes: add rules respect doMobLoot and also apply to babies and non-player kills unless a condition says otherwise.\n"
                        + "  'any' with deny also removes armour and held items the mob was carrying.\n"
                        + "Examples:\n"
                        + "  Creeper -> minecraft:gunpowder*1-2; mode=add; cause=explosion; chance=50\n"
                        + "  Zombie|Skeleton -> any; mode=deny; cause=explosion\n"
                        + "  * -> minecraft:rotten_flesh; mode=deny\n"
                        + "  * -> minecraft:emerald; mode=add; killer=player; chance=1\n"
                        + "  Blaze -> minecraft:blaze_rod; mode=only; killer=player; chance=50\n"
                        + "  Cow -> minecraft:beef; mode=replace; into=minecraft:cooked_beef; cause=fire\n"
                        + "  Skeleton -> minecraft:bone*1; mode=add; hit=player; looting=2; dim=-1\n"
                        + "  * -> any; mode=deny; baby=true\n"
                        + "  * -> any; mode=deny; spawned=spawner; chance=50\n"
                        + "  * -> xp; mode=xp; multiplier=0.25; spawned=spawner\n"
                        + "  * -> any; mode=deny; named=true\n"
                        + "  WitherBoss -> minecraft:skull@1; mode=add; name=&6Wither Trophy; lore=&7Slain by a hero\n"
                        + "Unknown mobs, killers or items are ignored with a log warning and never widen a rule. Requires restart."
        );
        spidersNoFallDamage = config.getBoolean(
                "SpidersNoFallDamage",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, spiders and cave spiders take no fall damage."
        );
        slimesNoFallDamage = config.getBoolean(
                "SlimesNoFallDamage",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, slimes and magma cubes take no fall damage."
        );
        slimesSwim = config.getBoolean(
                "SlimesSwim",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, slimes and magma cubes swim upward in water instead of sinking."
        );
        slimesNoDrown = config.getBoolean(
                "SlimesNoDrown",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, slimes and magma cubes can breathe underwater and never drown."
        );
        drowningBubbles = config.getBoolean(
                "DrowningBubbles",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, players, pets, and monsters that are drowning (head underwater with no air left) breathe out "
                        + "bubbles at their mouth. Client-side visual only. Requires a restart to enable or disable."
        );
        drowningBubblesAirPercent = config.getInt(
                "DrowningBubblesAirPercent",
                Configuration.CATEGORY_GENERAL,
                33,
                0,
                100,
                "Drowning bubbles start once an entity underwater has this percent of its air left or less. "
                        + "0 = only while actually drowning (air bar empty), 100 = as soon as it starts losing air."
        );
        // Vanilla's full air bar is 300 for every entity. Capped at 299 because entities that breathe underwater
        // (squid, Water Breathing) sit at a full 300 while submerged; only entities actually losing air go lower.
        drowningBubblesMaxAir = Math.min(Math.round(drowningBubblesAirPercent * 3.0F), 299);
        drowningSounds = config.getBoolean(
                "DrowningSounds",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, drowning players, pets, and monsters make gurgling bubble sounds. Client-side only. "
                        + "Requires a restart to enable or disable."
        );
        drowningVision = config.getBoolean(
                "DrowningVision",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, darkness closes in from the screen edges as you run out of air underwater and fades "
                        + "back out once you can breathe. The HUD stays visible. Client-side only. Requires a restart "
                        + "to enable or disable."
        );
        drowningVisionAirPercent = config.getInt(
                "DrowningVisionAirPercent",
                Configuration.CATEGORY_GENERAL,
                33,
                0,
                100,
                "The darkness starts closing in once you have less than this percent of your air left. "
                        + "0 = only once the air bar is empty, 100 = as soon as you start losing air."
        );
        // Vanilla's full air bar is 300; the overlay compares air < start, so 100% still excludes a full bar.
        drowningVisionStartAir = Math.max(1, Math.round(drowningVisionAirPercent * 3.0F));
        drowningVisionFadeTicks = Math.max(1, Math.round(20.0F * config.getFloat(
                "DrowningVisionFadeSeconds",
                Configuration.CATEGORY_GENERAL,
                8.0F,
                0.5F,
                60.0F,
                "Seconds after the darkness starts (see DrowningVisionAirPercent) for it to close in from the "
                        + "screen edges to its maximum. At the default 33% you have about 5 seconds of air left, "
                        + "then a full-health player drowns in about 10 more."
        )));
        drowningVisionMaxDarkness = config.getFloat(
                "DrowningVisionMaxDarkness",
                Configuration.CATEGORY_GENERAL,
                0.9F,
                0.0F,
                1.0F,
                "How dark your vision gets once the darkness has fully closed in. 0 = no darkening, "
                        + "1 = completely black."
        );
        alwaysEatWhenFull = config.getBoolean(
                "AlwaysEatWhenFull",
                Configuration.CATEGORY_GENERAL,
                true,
                "If true, players can eat food even when their hunger bar is full. Creative-mode restrictions still apply."
        );
        potionMaxStackSize = config.getInt(
                "PotionMaxStackSize",
                Configuration.CATEGORY_GENERAL,
                1,
                1,
                64,
                "Global maximum stack size for every ItemPotion, including modded potion items. RiftFlux enforces this at the ItemStack limit, taking priority over item-defined limits."
        );
        tntMaxStackSize = config.getInt(
                "TntMaxStackSize",
                Configuration.CATEGORY_GENERAL,
                16,
                1,
                64,
                "Maximum inventory stack size for vanilla TNT. RiftFlux enforces this at the ItemStack limit, taking priority over item-defined limits."
        );
        eyeOfEnderMaxStackSize = config.getInt(
                "EyeOfEnderMaxStackSize",
                Configuration.CATEGORY_GENERAL,
                16,
                1,
                64,
                "Maximum inventory stack size for vanilla Eyes of Ender. RiftFlux enforces this at the ItemStack limit, taking priority over item-defined limits."
        );
        Property milkDoesNotClearPotionEffectsProperty = config.get(
                Configuration.CATEGORY_GENERAL,
                "MilkDoesNotClearPotionEffects",
                true,
                "If true, vanilla milk still gets consumed and leaves a bucket, but does not clear the player's potion effects. Requires restart."
        );
        milkDoesNotClearPotionEffectsProperty.setRequiresMcRestart(true);
        milkDoesNotClearPotionEffects = milkDoesNotClearPotionEffectsProperty.getBoolean(true);
        enableTerraArtsModule = config.getBoolean(
                "EnableModule", TERRA_ARTS_CATEGORY, true,
                "Enables RiftFlux's native TerraArts module. Requires restart."
        );
        terraArtsFallingStarEntityId = config.getInt(
                "FallingStarEntityId", TERRA_ARTS_CATEGORY, 414, 0, 65535,
                "Mod-local entity ID for TerraArts falling stars. Requires restart."
        );
        terraArtsChestGenerationAttempts = config.getInt(
                "ChestGenerationAttemptsPerChunk", TERRA_ARTS_WORLD_CATEGORY, 3, 0, 64,
                "Number of TerraArts chest placement attempts per generated chunk. Requires restart."
        );
        terraArtsWoodChestMinY = config.getInt(
                "WoodChestMinY", TERRA_ARTS_WORLD_CATEGORY, 33, 1, 255,
                "Minimum Y level for generated wooden TerraArts/TerraMine chests. The chest block itself uses this Y. Requires restart."
        );
        terraArtsWoodChestMaxY = config.getInt(
                "WoodChestMaxY", TERRA_ARTS_WORLD_CATEGORY, 111, 1, 255,
                "Maximum Y level for generated wooden TerraArts/TerraMine chests. The chest block itself uses this Y. Requires restart."
        );
        terraArtsGoldChestMinY = config.getInt(
                "GoldChestMinY", TERRA_ARTS_WORLD_CATEGORY, 6, 1, 255,
                "Minimum Y level for generated gold TerraArts/TerraMine chests. Gold chests are intended for underground generation. The chest block itself uses this Y. Requires restart."
        );
        terraArtsGoldChestMaxY = config.getInt(
                "GoldChestMaxY", TERRA_ARTS_WORLD_CATEGORY, 44, 1, 255,
                "Maximum Y level for generated gold TerraArts/TerraMine chests. Gold chests are intended for underground generation. The chest block itself uses this Y. Requires restart."
        );
        terraArtsChestRows = getTerraArtsChestRows();
        terraArtsChestDimensionSettings = TerraArtsChestDimensionSettings.parse(
                config.getStringList(
                        "ChestDimensionWhitelist",
                        TERRA_ARTS_WORLD_CATEGORY,
                        new String[]{"0"},
                        "Dimensions where TerraArts/TerraMine chests may generate. Each entry is also the per-dimension Y override. "
                                + "Format: dimensionId|woodMinY-woodMaxY|goldMinY-goldMaxY. "
                                + "Example: 0|33-111|6-44. Default entry 0 uses global WoodChestMinY/WoodChestMaxY and GoldChestMinY/GoldChestMaxY values; a range entry overrides them for that dimension. "
                                + "Empty allows every dimension using the global ranges; duplicate dimension entries use the last value. Requires restart."
                ),
                terraArtsWoodChestMinY,
                terraArtsWoodChestMaxY,
                terraArtsGoldChestMinY,
                terraArtsGoldChestMaxY
        );
        terraArtsChestLootPoolSelections = config.getStringList(
                "ChestLootPoolSelections",
                TERRA_ARTS_WORLD_CATEGORY,
                DEFAULT_TERRA_ARTS_CHEST_LOOT_POOL_SELECTIONS,
                "Loot source selected for each TerraArts/TerraMine lock tier. Format: tier|pool[,pool...]. "
                        + "The tier may be iron, gold, diamond, gemstone, darkness, or 0-4. "
                        + "A source matching a Forge ChestGenHooks table (for example dungeonChest, mineshaftCorridor, "
                        + "pyramidDesertChest, pyramidJungleChest, strongholdCorridor, strongholdCrossing, "
                        + "strongholdLibrary, villageBlacksmith, bonusChest, or netherFortress) uses that table. "
                        + "Add @weight to source names for weighted selection, such as dungeonChest@3,mineshaftCorridor@1. "
                        + "Use custom:poolName to force a configurable pool, forge:poolName to require a Forge table, or none to disable non-artifact loot for that tier. "
                        + "These selectors control lock/loot tiers; ChestNaturalSpawnWeights controls the visual chest variant independently."
        );
        terraArtsChestLootPoolEntries = config.getStringList(
                "ChestLootPoolEntries",
                TERRA_ARTS_WORLD_CATEGORY,
                DEFAULT_TERRA_ARTS_CHEST_LOOT_POOL_ENTRIES,
                "Additional configurable chest loot. Format: pool|item[@metadata]|weight|minCount|maxCount. "
                        + "Entries are appended to a selected Forge pool with the same name, or form a custom-only pool when selected with custom:pool. "
                        + "Item ids use the normal modid:item format; TerraArts artifact code names (for example rocketBoots or ankh) are also accepted. "
                        + "Counts are inclusive and capped at 64. Example: treasure|minecraft:gold_ingot|10|1|3."
        );
        terraArtsChestTerraArtsItemsByTier = config.getStringList(
                "ChestTerraArtsItemsByTier",
                TERRA_ARTS_WORLD_CATEGORY,
                DEFAULT_TERRA_ARTS_CHEST_TERRA_ARTS_ITEMS_BY_TIER,
                "Guaranteed TerraArts artifact candidates by lock tier. Format: tier|item[,item...]. "
                        + "The default list preserves the original TerraArts rarity tables. Item ids may be registry names or TerraArts artifact code names; append @metadata when needed. "
                        + "Use tier|none to intentionally remove the guaranteed artifact for one tier. Invalid names fall back to that tier's built-in list."
        );
        terraArtsChestCustomLootRolls = config.getInt(
                "ChestCustomLootRolls",
                TERRA_ARTS_WORLD_CATEGORY,
                3,
                0,
                18,
                "Number of weighted rolls used when a selected custom-only pool has no Forge ChestGenHooks table. "
                        + "This does not add extra rolls to Forge pools; custom entries appended to Forge pools use that pool's normal count."
        );
        terraArtsChestGuaranteeTerraArtsItem = config.getBoolean(
                "ChestGuaranteeTerraArtsItem",
                TERRA_ARTS_WORLD_CATEGORY,
                true,
                "If true, generated chests place one configured TerraArts artifact from their lock tier in the first slot. Set false to use only the selected loot pool."
        );
        terraArtsChestRarityThresholds = getTerraArtsRarityWeights();
        terraArtsChestNaturalSpawnWeights = getTerraArtsNaturalSpawnWeights();
        terraArtsChestNaturalTintChancePercent = config.getFloat(
                "ChestNaturalTintChancePercent", TERRA_ARTS_WORLD_CATEGORY, 1.0F, 0.0F, 100.0F,
                "Percentage of naturally generated TerraArts/TerraMine chests receiving a Glint Rune tint, including lush cave chests. Set to 0 to disable."
        );
        terraArtsChestNaturalTintColorWeights = getTerraArtsChestWeights(
                "ChestNaturalTintColorWeights",
                "Relative colour weights within ChestNaturalTintChancePercent, in rune order: white, orange, magenta, light blue, yellow, lime, pink, gray, light gray, cyan, purple, blue, brown, green, red, black. "
                        + "Use 16 non-negative values; 0 excludes a colour. Values need not add to 100. Null runes are excluded. Invalid or all-zero lists reset to equal weights.",
                new double[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        );
        terraArtsChestLockCompatibility = getTerraArtsChestLockCompatibility();
        terraArtsLogChestGeneration = config.getBoolean(
                "LogChestGeneration", TERRA_ARTS_WORLD_CATEGORY, false,
                "Logs coordinates, lock tier, and visual chest tier whenever a TerraArts chest generates."
        );
        terraArtsKeyGenerationChance = config.getFloat(
                "KeyGenerationChance", TERRA_ARTS_WORLD_CATEGORY, 0.4F, 0.0F, 1.0F,
                "Chance generated chests include a key for the next rarity."
        );
        terraArtsChestsRequireKeys = config.getBoolean(
                "ChestsRequireKeys", TERRA_ARTS_WORLD_CATEGORY, true,
                "Require a matching-or-better key before opening locked TerraArts chests."
        );
        terraArtsChestsRememberUnlock = config.getBoolean(
                "ChestsRememberUnlock", TERRA_ARTS_WORLD_CATEGORY, true,
                "Persist unlocked TerraArts chest state."
        );
        terraArtsChestsConsumeKeys = config.getBoolean(
                "ChestsConsumeKeys", TERRA_ARTS_WORLD_CATEGORY, true,
                "Consume the key when a chest becomes permanently unlocked."
        );
        terraArtsChestsGeneratePlatforms = config.getBoolean(
                "ChestsGeneratePlatforms", TERRA_ARTS_WORLD_CATEGORY, false,
                "Generate a small wooden platform beneath each TerraArts chest."
        );
        terraArtsChestRendererId = config.getInt(
                "ChestRendererId", TERRA_ARTS_CATEGORY, 1736001, 1, Integer.MAX_VALUE,
                "Legacy TerraArts chest render ID. Change only to resolve a renderer conflict. Requires restart."
        );
        terraArtsChestGlintRuneTintsLatches = config.getBoolean(
                "ChestGlintRuneTintsLatches",
                TERRA_ARTS_CLIENT_CATEGORY,
                false,
                "Client-only visual setting. If true, Glint Runes also recolour TerraArts/TerraMine chest latches. If false, latches always keep their rarity colour."
        );
        terraArtsKeyMaxStackSizes = getTerraArtsKeyMaxStackSizes();
        terraArtsBalloonJumpBoost = config.getFloat(
                "BalloonJumpBoost", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.2F, 0.0F, 2.0F,
                "Extra vertical velocity applied to normal and balloon-assisted double jumps."
        );
        terraArtsCloudDoubleJumpVelocity = config.getFloat(
                "CloudDoubleJumpVelocity", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.42F, 0.1F, 2.0F,
                "Vertical velocity for Cloud in a Bottle/Balloon double jumps."
        );
        terraArtsBlizzardDoubleJumpVelocity = config.getFloat(
                "BlizzardDoubleJumpVelocity", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.42F, 0.1F, 2.0F,
                "Vertical velocity for Blizzard in a Bottle/Balloon double jumps."
        );
        terraArtsSandstormDoubleJumpVelocity = config.getFloat(
                "SandstormDoubleJumpVelocity", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.42F, 0.1F, 2.0F,
                "Vertical velocity for Sandstorm in a Bottle/Balloon double jumps."
        );
        terraArtsRocketFlightTicks = config.getInt(
                "RocketFlightTicks", TERRA_ARTS_ACCESSORIES_CATEGORY, 32, 1, 1200,
                "Maximum airborne boost duration for Rocket Boots and Fluffy Boots."
        );
        terraArtsWingFlightTicks = config.getInt(
                "AngelWingFlightTicks", TERRA_ARTS_ACCESSORIES_CATEGORY, 68, 1, 1200,
                "Maximum Angel Wings flight duration. Default 68 ticks equals 3.4 seconds."
        );
        terraArtsWaterWalkingDurationSeconds = config.getInt(
                "WaterWalkingDurationSeconds", TERRA_ARTS_ACCESSORIES_CATEGORY, 7, 0, 3600,
                "Maximum time water-walking boots can support you per use. Recharges on dry ground; 0 disables water walking."
        );
        terraArtsLavaWadersDurationSeconds = config.getInt(
                "LavaWadersDurationSeconds", TERRA_ARTS_ACCESSORIES_CATEGORY, 7, 0, 3600,
                "Maximum time lava waders can support you per use. Recharges on dry ground; 0 disables lava walking."
        );
        terraArtsFlightAcceleration = config.getFloat(
                "FlightAcceleration", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.08F, 0.0F, 1.0F,
                "Vertical acceleration applied while holding jump with flight accessories."
        );
        terraArtsFlightAirControl = config.getFloat(
                "FlightAirControl", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.04F, 0.0F, 0.5F,
                "Extra horizontal air control while Rocket Boots, Fluffy Boots, or Angel Wings are actively boosting."
        );
        terraArtsDivingGearExtraAirTicks = config.getInt(
                "DivingGearExtraAirTicks", TERRA_ARTS_ACCESSORIES_CATEGORY, 300, 0, 72000,
                "Extra underwater breathing time supplied by diving gear."
        );
        terraArtsLavaCharmProtectionTicks = config.getInt(
                "LavaCharmProtectionTicks", TERRA_ARTS_ACCESSORIES_CATEGORY, 140, 0, 72000,
                "Rechargeable lava protection duration supplied by the Lava Amulet."
        );
        terraArtsHermesChargeTicks = config.getInt(
                "HermesChargeTicks", TERRA_ARTS_ACCESSORIES_CATEGORY, 50, 0, 1200,
                "Continuous sprint time before Hermes/Fluffy Boots reach full speed."
        );
        terraArtsHermesSpeedMultiplier = config.getFloat(
                "HermesSpeedMultiplier", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.5F, 0.0F, 4.0F,
                "Movement-speed multiplier granted by charged Hermes/Fluffy Boots."
        );
        terraArtsShieldsBlockExplosionKnockback = config.getBoolean(
                "ShieldsBlockExplosionKnockback", TERRA_ARTS_ACCESSORIES_CATEGORY, true,
                "If true, Cobalt/Obsidian/Ankh Shields also cancel explosion knockback, which vanilla applies regardless of knockback resistance. Requires restart."
        );
        terraArtsLavaProtectionHud = config.getBoolean(
                "LavaProtectionHud", TERRA_ARTS_ACCESSORIES_CATEGORY, true,
                "Show remaining Lava Charm/Lava Waders protection in the experience-bar slot while it is below full."
        );
        terraArtsRocketParticles = config.getBoolean(
                "RocketParticles", TERRA_ARTS_ACCESSORIES_CATEGORY, true,
                "Render one lightweight rocket/fluffy-boots particle every other flight tick."
        );
        terraArtsAnkhPotionWhitelist = config.getStringList(
                "AnkhPotionWhitelist", TERRA_ARTS_ACCESSORIES_CATEGORY, new String[0],
                "Additional potion names or IDs that the Ankh Charm blocks. "
                        + "Entries may be vanilla names (for example poison), mod potion names, or numeric IDs. "
                        + "A whitelist entry explicitly opts the potion in, even if the mod does not mark it negative. "
                        + "The Ankh Shield remains vanilla-negative-only."
        );
        terraArtsAnkhPotionBlacklist = config.getStringList(
                "AnkhPotionBlacklist", TERRA_ARTS_ACCESSORIES_CATEGORY, new String[0],
                "Potion names or IDs that the Ankh Charm must never block. "
                        + "Blacklist entries override the Charm whitelist and default vanilla set; the Ankh Shield ignores these lists."
        );
        terraArtsAnkhManaDrainPerTick = config.getFloat(
                "AnkhManaDrainPerTick", TERRA_ARTS_ACCESSORIES_CATEGORY, 0.05F, 0.0F, 20.0F,
                "LegendGear mana fatigue drained per server tick while the Ankh Charm or Ankh Shield blocks a negative potion. "
                        + "0.05 drains a full 20-point mana pool in 400 ticks (20 seconds); passive LegendGear recharge is paused while this fee is active. "
                        + "Creative players are not charged. An empty pool disables both Ankhs until it fully recharges."
        );
        enableEarthworksModule = config.getBoolean(
                "EnableModule", EARTHWORKS_CATEGORY, true,
                "Enables RiftFlux's native Earthworks module. Requires restart."
        );
        config.addCustomCategoryComment(EARTHWORKS_WORLD_CATEGORY, "World Gen Configs");
        earthworksBiomeWhitelist = config.getStringList(
                "BiomeWhitelist",
                EARTHWORKS_WORLD_CATEGORY,
                new String[0],
                "Biomes where Earthworks ores may generate. Leave empty to allow every biome in an allowed dimension. "
                        + "Entries may be biome IDs, exact names, name:<name>, or dictionary types such as type:FOREST. "
                        + "The biome blacklist takes precedence. Requires restart."
        );
        earthworksBiomeBlacklist = config.getStringList(
                "BiomeBlacklist",
                EARTHWORKS_WORLD_CATEGORY,
                new String[0],
                "Biomes where Earthworks ores must never generate. Uses the same entry format as BiomeWhitelist and takes precedence over it. Requires restart."
        );
        earthworksDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "DimensionWhitelist",
                EARTHWORKS_WORLD_CATEGORY,
                new String[]{"0"},
                "Dimension IDs where Earthworks ores may generate. Defaults to the overworld (0). "
                        + "The dimension blacklist takes precedence. Requires restart."
        ));
        earthworksDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "DimensionBlacklist",
                EARTHWORKS_WORLD_CATEGORY,
                new String[0],
                "Dimension IDs where Earthworks ores must never generate. Takes precedence over DimensionWhitelist. Requires restart."
        ));
        earthworksChalkSpawnRate = config.getInt(
                "chalk_spawn_rate", EARTHWORKS_WORLD_CATEGORY, 3, 0, 42,
                "Attempts the world generator will make to spawn a CHALK vein per chunk.  Set to 0 to turn off CHALK."
        );
        earthworksChalkMinSpawn = config.getInt(
                "chalk_min_spawn", EARTHWORKS_WORLD_CATEGORY, 48, 0, 256,
                "Minimum Y level at which CHALK can spawn."
        );
        earthworksChalkMaxSpawn = config.getInt(
                "chalk_max_spawn", EARTHWORKS_WORLD_CATEGORY, 256, 0, 256,
                "Maximum Y level at which CHALK can spawn."
        );
        earthworksChalkVeinSize = config.getInt(
                "chalk_vein_size", EARTHWORKS_WORLD_CATEGORY, 33, 0, 33,
                "Vein size that CHALK can spawn in."
        );
        earthworksSlateSpawnRate = config.getInt(
                "slate_spawn_rate", EARTHWORKS_WORLD_CATEGORY, 10, 0, 42,
                "Attempts the world generator will make to spawn a SLATE vein per chunk.  Set to 0 to turn off SLATE."
        );
        earthworksSlateMinSpawn = config.getInt(
                "slate_min_spawn", EARTHWORKS_WORLD_CATEGORY, 0, 0, 256,
                "Minimum Y level at which SLATE can spawn."
        );
        earthworksSlateMaxSpawn = config.getInt(
                "slate_max_spawn", EARTHWORKS_WORLD_CATEGORY, 256, 0, 256,
                "Maximum Y level at which SLATE can spawn."
        );
        earthworksSlateVeinSize = config.getInt(
                "slate_vein_size", EARTHWORKS_WORLD_CATEGORY, 33, 0, 33,
                "Vein size that SLATE can spawn in."
        );
        enableBetterStorageModule = config.getBoolean(
                "EnableModule",
                BETTER_STORAGE_CATEGORY,
                true,
                "Enables RiftFlux's native BetterStorage module. Requires restart."
        );
        betterStorageRenderCapeWithBackpack = config.getBoolean(
                "RenderCapeWithBackpack",
                BETTER_STORAGE_CATEGORY,
                true,
                "If true, player capes remain visible while a BetterStorage backpack is equipped."
        );
        betterStorageMatchBackpackGuiColor = config.getBoolean(
                "MatchBackpackGuiColor",
                BETTER_STORAGE_CATEGORY,
                true,
                "If true, backpack GUIs are tinted to the backpack's dyed or original color."
        );
        enableRpgInventoryModule = config.getBoolean(
                "EnableModule",
                RPG_INVENTORY_CATEGORY,
                true,
                "Enables RiftFlux's native RPGInventory module and bundled class addons. Requires restart."
        );
        rpgInventoryDreadDecomposePotionId = config.getInt(
                "DreadDecomposePotionId",
                RPG_INVENTORY_CATEGORY,
                29,
                0,
                ENDLESS_IDS_POTION_MAX_ID,
                "Configured potion ID for the RPGInventory Dread Decompose effect. Default 29 is within vanilla Minecraft's potion ID range. Vanilla Minecraft supports IDs 0-31; Forge 1.7.10 commonly exposes IDs 0-255. IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically; startup stops if it is occupied."
        );
        rpgInventoryDreadMasochismPotionId = config.getInt(
                "DreadMasochismPotionId",
                RPG_INVENTORY_CATEGORY,
                30,
                0,
                ENDLESS_IDS_POTION_MAX_ID,
                "Configured potion ID for the RPGInventory Dread Masochism effect. Default 30 is within vanilla Minecraft's potion ID range. Vanilla Minecraft supports IDs 0-31; Forge 1.7.10 commonly exposes IDs 0-255. IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically; startup stops if it is occupied."
        );
        Property skinPortArmBackfacesProperty = config.get(
                SKINPORT_CATEGORY,
                "RenderArmBackfaces",
                true,
                "Render both winding directions for SkinPort player arm layers in the magic mirror preview. Requires restart."
        );
        skinPortArmBackfacesProperty.setRequiresMcRestart(true);
        skinPortRenderArmBackfaces = skinPortArmBackfacesProperty.getBoolean(true);
        rpgInventoryRender3DItems = config.getBoolean(
                "Render3DItems",
                RPG_INVENTORY_CATEGORY,
                true,
                "Render RPGInventory equipment as fancy 3D items."
        );
        rpgInventoryEnableInvisibilityCloak = config.getBoolean(
                "EnableInvisibilityCloak",
                RPG_INVENTORY_CATEGORY,
                true,
                "If false, the invisibility cloak remains wearable but no longer makes its wearer invisible."
        );
        rpgInventoryBerserkerLowHealthThreshold25Percent = config.getFloat(
                "BerserkerLowHealthThreshold25Percent",
                RPG_INVENTORY_CATEGORY,
                25.0F,
                0.0F,
                100.0F,
                "Berserker armor damage tier 1 activates below this percent of maximum health."
        );
        rpgInventoryBerserkerLowHealthThreshold20Percent = config.getFloat(
                "BerserkerLowHealthThreshold20Percent",
                RPG_INVENTORY_CATEGORY,
                20.0F,
                0.0F,
                100.0F,
                "Berserker armor damage tier 2 activates below this percent of maximum health."
        );
        rpgInventoryBerserkerLowHealthThreshold15Percent = config.getFloat(
                "BerserkerLowHealthThreshold15Percent",
                RPG_INVENTORY_CATEGORY,
                15.0F,
                0.0F,
                100.0F,
                "Berserker armor damage tier 3 activates below this percent of maximum health."
        );
        rpgInventoryBerserkerLowHealthThreshold10Percent = config.getFloat(
                "BerserkerLowHealthThreshold10Percent",
                RPG_INVENTORY_CATEGORY,
                10.0F,
                0.0F,
                100.0F,
                "Berserker armor damage tier 4 activates below this percent of maximum health."
        );
        rpgInventoryBerserkerLowHealthThreshold5Percent = config.getFloat(
                "BerserkerLowHealthThreshold5Percent",
                RPG_INVENTORY_CATEGORY,
                5.0F,
                0.0F,
                100.0F,
                "Berserker armor damage tier 5 activates below this percent of maximum health."
        );
        rpgInventoryBerserkerLowHealthDamage25 = config.getFloat(
                "BerserkerLowHealthDamage25",
                RPG_INVENTORY_CATEGORY,
                3.0F,
                0.0F,
                Float.MAX_VALUE,
                "Flat melee damage added below the configured 25-percent Berserker health threshold."
        );
        rpgInventoryBerserkerLowHealthDamage20 = config.getFloat(
                "BerserkerLowHealthDamage20",
                RPG_INVENTORY_CATEGORY,
                6.0F,
                0.0F,
                Float.MAX_VALUE,
                "Flat melee damage added below the configured 20-percent Berserker health threshold."
        );
        rpgInventoryBerserkerLowHealthDamage15 = config.getFloat(
                "BerserkerLowHealthDamage15",
                RPG_INVENTORY_CATEGORY,
                9.0F,
                0.0F,
                Float.MAX_VALUE,
                "Flat melee damage added below the configured 15-percent Berserker health threshold."
        );
        rpgInventoryBerserkerLowHealthDamage10 = config.getFloat(
                "BerserkerLowHealthDamage10",
                RPG_INVENTORY_CATEGORY,
                12.0F,
                0.0F,
                Float.MAX_VALUE,
                "Flat melee damage added below the configured 10-percent Berserker health threshold."
        );
        rpgInventoryBerserkerLowHealthDamage5 = config.getFloat(
                "BerserkerLowHealthDamage5",
                RPG_INVENTORY_CATEGORY,
                15.0F,
                0.0F,
                Float.MAX_VALUE,
                "Flat melee damage added below the configured 5-percent Berserker health threshold."
        );
        rpgInventoryHellforgeGuiColor = parseRgbColor(config.getString(
                "HellforgeGuiColor",
                RPG_INVENTORY_CATEGORY,
                "4A1010",
                "Hellforge GUI and NEI page tint as #RRGGBB, 0xRRGGBB, or RRGGBB."
        ), 0x4A1010);
        rpgInventoryDisableMoldRecipes = config.getBoolean(
                "DisableMoldRecipes",
                RPG_INVENTORY_CATEGORY,
                true,
                "Disable RPGInventory mold crafting recipes that use an iron block catalyst. "
                        + "Hellforge accessory recipes remain available. Set false to enable. Requires restart."
        );
        rpgInventoryMoldLootRarity = config.getInt(
                "MoldLootRarity",
                RPG_INVENTORY_CATEGORY,
                2,
                0,
                Integer.MAX_VALUE,
                "Relative chest-loot weight for Ring, Amulet, and Gauntlet Molds. "
                        + "Higher values are more common; 0 disables mold chest loot. Requires restart."
        );
        rpgInventoryHellforgeCatalystItems = config.getStringList(
                "HellforgeCatalystItems",
                RPG_INVENTORY_CATEGORY,
                new String[]{"minecraft:gold_block"},
                "Items accepted by the Hellforge block/catalyst slot. Use modid:item[:metadata]. "
                        + "AccessoryForgeRecipes still defines which catalyst each recipe consumes. Requires restart."
        );
        rpgInventoryHellforgeFuels = config.getStringList(
                "HellforgeFuels",
                RPG_INVENTORY_CATEGORY,
                new String[]{
                        "minecraft:coal|100",
                        "minecraft:lava_bucket|3200",
                        "minecraft:blaze_rod|1600",
                        "minecraft:coal_block|800"
                },
                "Hellforge fuels. Format: modid:item|burn-ticks. Requires restart."
        );
        rpgInventoryAccessoryForgeRecipes = config.getStringList(
                "AccessoryForgeRecipes",
                RPG_INVENTORY_CATEGORY,
                new String[]{
                        "ring|minecraft:gold_ingot|minecraft:gold_block|hermes_ring",
                        "ring|minecraft:diamond|minecraft:gold_block|sovereign_ring",
                        "ring|minecraft:dye:4|minecraft:gold_block|strength_ring",
                        "ring|worldexplorer:raregem|minecraft:gold_block|verdant_ring",
                        "ring|etfuturum:amethyst_shard|minecraft:gold_block|amethyst_ring",
                        "ring|minecraft:redstone|minecraft:gold_block|spellcaster_ring",
                        "amulet|minecraft:gold_ingot|minecraft:gold_block|hermes_amulet",
                        "amulet|minecraft:diamond|minecraft:gold_block|sovereign_amulet",
                        "amulet|minecraft:dye:4|minecraft:gold_block|strength_necklace",
                        "amulet|worldexplorer:raregem|minecraft:gold_block|verdant_amulet",
                        "amulet|etfuturum:amethyst_shard|minecraft:gold_block|amethyst_amulet",
                        "amulet|minecraft:redstone|minecraft:gold_block|spellcaster_amulet",
                        "gauntlets|minecraft:gold_ingot|minecraft:gold_block|hermes_gauntlets",
                        "gauntlets|minecraft:diamond|minecraft:gold_block|sovereign_gauntlets",
                        "gauntlets|minecraft:dye:4|minecraft:gold_block|strength_gloves",
                        "gauntlets|worldexplorer:raregem|minecraft:gold_block|verdant_gauntlets",
                        "gauntlets|etfuturum:amethyst_shard|minecraft:gold_block|amethyst_gauntlets",
                        "gauntlets|minecraft:redstone|minecraft:gold_block|spellcaster_gauntlets",
                        "ring|minecraft:quartz|minecraft:gold_block|radiant_ring",
                        "amulet|minecraft:quartz|minecraft:gold_block|radiant_amulet",
                        "gauntlets|minecraft:quartz|minecraft:gold_block|radiant_gauntlets",
                        "hermes_ring|minecraft:coal_block|minecraft:iron_block|ring",
                        "hermes_amulet|minecraft:coal_block|minecraft:iron_block|amulet",
                        "hermes_gauntlets|minecraft:coal_block|minecraft:iron_block|gauntlets"
                },
                "Hellforge accessory recipes. Format: mold-or-item|ingredient|catalyst|output. "
                        + "Use ring, amulet, gauntlets, or output aliases shown by defaults, or modid:item[:metadata]. Requires restart."
        );
        rpgInventoryAccessoryEffects = config.getStringList(
                "AccessoryEffects",
                RPG_INVENTORY_CATEGORY,
                new String[]{
                        "hermes_ring|speed|12.5", "hermes_amulet|speed|12.5", "hermes_gauntlets|speed|12.5",
                        "sovereign_ring|healing|15", "sovereign_amulet|healing|15", "sovereign_gauntlets|healing|15",
                        "strength_ring|melee_damage|0.5", "strength_necklace|melee_damage|1.5", "strength_gloves|melee_damage|1",
                        "amethyst_ring|ranged_damage|0.5", "amethyst_amulet|ranged_damage|1.5", "amethyst_gauntlets|ranged_damage|1",
                        "verdant_ring|mining_speed|50", "verdant_ring|cleanse|1",
                        "verdant_amulet|water_breathing|1", "verdant_gauntlets|damage_reduction|20",
                        "spellcaster_ring|spell_damage|0.5", "spellcaster_amulet|spell_damage|1", "spellcaster_gauntlets|spell_damage|1",
                        "opalescent_ring|dodge_chance|5", "opalescent_amulet|dodge_chance|10", "opalescent_gauntlets|dodge_chance|10",
                        "radiant_ring|dodge_chance|5", "radiant_ring|mana_regen|10", "radiant_ring|mana_cost_reduction|10",
                        "radiant_amulet|dodge_chance|5", "radiant_amulet|mana_regen|10", "radiant_amulet|mana_cost_reduction|10",
                        "radiant_gauntlets|dodge_chance|5", "radiant_gauntlets|mana_regen|10", "radiant_gauntlets|mana_cost_reduction|10"
                },
                "Accessory buffs. Format: item|effect|amount. For repair effects, amount is whole durability points restored per repair. "
                        + "Set an item's optional interval inside the repair effect name, for example ring|nightrepair(interval=600)|1. "
                        + "That interval applies to all of the item's repair effects; if omitted, it defaults to 400 ticks. "
                        + "An item may have multiple lines. Effects: speed (percent), "
                        + "melee_damage, ranged_damage, healing (percent), mining_speed (percent), damage_reduction (percent), "
                        + "water_breathing (air per tick), spell_damage, dodge_chance, mana_regen, mana_cost_reduction, cleanse, "
                        + "and selfrepair (any time), nightrepair (night only), dayrepair (day only), skynightrepair (night with sky exposure), "
                        + "or skydayrepair (day with sky exposure), each repairing whole durability points on one damaged, repairable, "
                        + "single-stack tool in the main inventory. Tool repair has no default entries. "
                        + "Requires restart."
        );
        rpgInventoryEquipmentDurabilities = config.getStringList(
                "EquipmentDurabilities",
                RPG_INVENTORY_CATEGORY,
                new String[]{
                        "elmBow|350", "rageBreaker|1024",
                        "paladinPride|1024", "Skull|1024", "forestAxe|1280",
                        "shieldArcher|200", "shieldBerserker|450", "shieldalchemist|500", "archTome|300",
                        "shieldNecro|250", "shieldPaladin|450", "dagger|800", "rogueBash|800", "shieldBeastMaster|250",
                        "shieldWood|75", "shieldIron|200", "shieldGold|250", "shieldDiamond|500",
                        "mage1|440", "mage2|640", "mage3|600", "mage4|520",
                        "archer1|440", "archer2|640", "archer3|600", "archer4|520",
                        "berserk1|440", "berserk2|640", "berserk3|600", "berserk4|520",
                        "archMage1|220", "archMage2|320", "archMage3|300", "archMage4|260",
                        "necro1|220", "necro2|320", "necro3|300", "necro4|260",
                        "paladin1|220", "paladin2|320", "paladin3|300", "paladin4|260",
                        "rogue1|440", "rogue2|640", "rogue3|600", "rogue4|520",
                        "beast1|440", "beast2|640", "beast3|600", "beast4|520",
                        "riftflux:tribalHelmet|363", "riftflux:tribalChest|528",
                        "riftflux:tribalLeggings|495", "riftflux:tribalBoots|429",
                        "riftflux:thiefHelmet|363", "riftflux:thiefChest|528",
                        "riftflux:thiefLeggings|495", "riftflux:thiefBoots|429",
                        "riftflux:scaleHelmet|363", "riftflux:scaleChest|528",
                        "riftflux:scaleLeggings|495", "riftflux:scaleBoots|429",
                        "riftflux:magicHelmet|363", "riftflux:magicChest|528",
                        "riftflux:magicLeggings|495", "riftflux:magicBoots|429"
                },
                "RPGInventory equipment durability. Format: item-id-or-alias|durability. Registry IDs use modid:item. 0 gives infinite durability. Requires restart."
        );
        rpgInventoryArmorProtection = config.getStringList(
                "ArmorProtection",
                RPG_INVENTORY_CATEGORY,
                new String[]{
                        "mage1|2", "mage2|2", "mage3|2", "mage4|1",
                        "archer1|2", "archer2|3", "archer3|2", "archer4|2",
                        "berserk1|2", "berserk2|4", "berserk3|3", "berserk4|2",
                        "archMage1|4", "archMage2|4", "archMage3|4", "archMage4|2",
                        "necro1|2", "necro2|5", "necro3|1", "necro4|1",
                        "paladin1|4", "paladin2|7", "paladin3|2", "paladin4|1",
                        "rogue1|3", "rogue2|5", "rogue3|4", "rogue4|3",
                        "beast1|4", "beast2|5", "beast3|4", "beast4|3",
                        "riftflux:tribalHelmet|3", "riftflux:tribalChest|8",
                        "riftflux:tribalLeggings|6", "riftflux:tribalBoots|3",
                        "riftflux:thiefHelmet|3", "riftflux:thiefChest|8",
                        "riftflux:thiefLeggings|6", "riftflux:thiefBoots|3",
                        "riftflux:scaleHelmet|3", "riftflux:scaleChest|8",
                        "riftflux:scaleLeggings|6", "riftflux:scaleBoots|3",
                        "riftflux:magicHelmet|3", "riftflux:magicChest|8",
                        "riftflux:magicLeggings|6", "riftflux:magicBoots|3"
                },
                "Per-piece armor protection points. Format: item-id-or-alias|points. Registry IDs use modid:item. 0 disables protection. Requires restart."
        );
        rpgInventoryShieldBlockChances = config.getStringList(
                "ShieldBlockChances",
                RPG_INVENTORY_CATEGORY,
                new String[]{
                        "shieldWood|4.0|12.0|8.0", "shieldIron|7.0|20.0|14.0",
                        "shieldGold|10.0|14.0|25.0", "shieldDiamond|16.0|32.0|28.0",
                        "shieldBerserker|14.0|38.0|12.0", "shieldArcher|12.0|18.0|42.0",
                        "shieldalchemist|9.0|15.0|22.0", "archTome|11.0|22.0|35.0",
                        "shieldNecro|8.0|24.0|20.0", "shieldPaladin|18.0|34.0|30.0",
                        "shieldBeastMaster|10.0|27.0|16.0", "dagger|6.0|16.0|28.0", "rogueBash|6.0|16.0|28.0"
                },
                "RPGInventory shield protection. Format: item-id-or-alias|block-percent|melee-reduction-percent|ranged-reduction-percent. "
                        + "Block percent 0 disables full blocking and 100 blocks every eligible attack; reduction values are innate passive protection for that source, and 0 disables that source. "
                        + "Legacy three-part entries use their reduction value for both melee and ranged damage. Defaults are role-balanced per shield. Requires restart."
        );
        rpgInventoryItemDamageAmounts = config.getStringList(
                "ItemDamageAmounts",
                RPG_INVENTORY_CATEGORY,
                new String[]{
                        "elmBow|3", "rageBreaker|6",
                        "paladinPride|4", "Skull|5", "forestAxe|7"
                },
                "Base damage for RPGInventory weapons. Format: unlocalized-item-name|damage. Existing class, enchantment, and accessory bonuses are added afterward. Requires restart."
        );
        rpgInventoryMageLegendGearManaDiscountPercent = config.getFloat(
                "MageLegendGearManaDiscountPercent", RPG_INVENTORY_CATEGORY, 50.0F, 0.0F, 100.0F,
                "Percent reduction to LegendGear spell mana cost while the Mage set is active."
        );
        rpgInventoryArchmageLegendGearManaDiscountPercent = config.getFloat(
                "ArchmageLegendGearManaDiscountPercent", RPG_INVENTORY_CATEGORY, 75.0F, 0.0F, 100.0F,
                "Percent reduction to LegendGear spell mana cost while the Archmage set is active."
        );
        rpgInventoryMagicianLegendGearManaDiscountPercent = config.getFloat(
                "MagicianLegendGearManaDiscountPercent", RPG_INVENTORY_CATEGORY, 90.0F, 0.0F, 100.0F,
                "Percent reduction to LegendGear spell mana cost while the Magician set is active."
        );
        rpgInventoryMageLegendGearSpellDamage = config.getFloat(
                "MageLegendGearSpellDamage", RPG_INVENTORY_CATEGORY, 3.0F, 0.0F, Float.MAX_VALUE,
                "Flat LegendGear spell damage bonus from the Mage set."
        );
        rpgInventoryArchmageLegendGearSpellDamage = config.getFloat(
                "ArchmageLegendGearSpellDamage", RPG_INVENTORY_CATEGORY, 6.0F, 0.0F, Float.MAX_VALUE,
                "Flat LegendGear spell damage bonus from the Archmage set."
        );
        rpgInventoryMagicianLegendGearSpellDamage = config.getFloat(
                "MagicianLegendGearSpellDamage", RPG_INVENTORY_CATEGORY, 9.0F, 0.0F, Float.MAX_VALUE,
                "Flat LegendGear spell damage bonus from the Magician set."
        );
        rpgInventoryBerserkerAbilityDurationSeconds = config.getInt(
                "BerserkerSetAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 7, 0, 3600,
                "Cooldown duration after activating the Berserker set ability. 0 disables the cooldown."
        );
        rpgInventoryArcherAbilityDurationSeconds = config.getInt(
                "ArcherSetAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 30, 0, 3600,
                "Cooldown duration after activating the Archer set ability. 0 disables the cooldown."
        );
        rpgInventoryNecromancerAbilityDurationSeconds = config.getInt(
                "NecromancerSetAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 0, 0, 3600,
                "Cooldown duration after activating the Necromancer set ability. 0 disables the cooldown."
        );
        rpgInventoryPaladinAbilityDurationSeconds = config.getInt(
                "PaladinSetAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 7, 0, 3600,
                "Cooldown duration after activating the Paladin set ability. 0 disables the cooldown."
        );
        rpgInventoryRogueAbilityDurationSeconds = config.getInt(
                "RogueSetAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 5, 0, 3600,
                "Cooldown duration after activating the Rogue set ability. 0 disables the cooldown."
        );
        rpgInventoryRogueLungeDamage = config.getFloat(
                "RogueDaggerLungeDamage", RPG_INVENTORY_CATEGORY, 6.0F, 0.0F, 1000.0F,
                "Damage dealt to each mob contacted by the Rogue Dagger ground lunge."
        );
        rpgInventoryRogueDaggerDualAttackDamageMultiplier = config.getFloat(
                "RogueDaggerDualAttackDamageMultiplier", RPG_INVENTORY_CATEGORY, 1.5F,
                0.0F, 1000.0F,
                "Damage multiplier for each dagger hit in the crouch-right-click dual-dagger attack. "
                        + "1.0 is normal damage; 1.5 is the default."
        );
        rpgInventoryRogueDaggerDashCooldownSeconds = config.getFloat(
                "RogueDaggerDashCooldownSeconds", RPG_INVENTORY_CATEGORY, 1.0F, 0.0F, 3600.0F,
                "Cooldown for Rogue Dagger dash and ground-lunge abilities in seconds. "
                        + "The default 1.0 seconds equals 20 ticks; 0 disables the cooldown."
        );
        rpgInventoryRogueDaggerDashManaPercent = config.getFloat(
                "RogueDaggerDashManaPercent", RPG_INVENTORY_CATEGORY, 25.0F, 0.0F, 100.0F,
                "Percentage of the maximum LegendGear mana consumed by the two-dagger Rogue Dagger dash. "
                        + "0 disables this resource cost."
        );
        rpgInventoryRogueDaggerDashStaminaPercent = config.getFloat(
                "RogueDaggerDashStaminaPercent", RPG_INVENTORY_CATEGORY, 25.0F, 0.0F, 100.0F,
                "Percentage of the maximum Darwin Sprinting System stamina consumed by the two-dagger Rogue Dagger dash. "
                        + "0 disables this resource cost."
        );
        vortexGearTribalAbilityDurationSeconds = config.getInt(
                "VortexGearTribalAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 10, 0, 3600,
                "How long the Tribal set ability remains active after activation."
        );
        vortexGearThiefAbilityDurationSeconds = config.getInt(
                "VortexGearThiefAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 10, 0, 3600,
                "How long the Thief set ability remains active after activation."
        );
        vortexGearScaleAbilityDurationSeconds = config.getInt(
                "VortexGearScaleAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 5, 0, 3600,
                "How long the Scale set ability remains active after activation."
        );
        vortexGearMagicianAbilityDurationSeconds = config.getInt(
                "VortexGearMagicianAbilityDurationSeconds", RPG_INVENTORY_CATEGORY, 10, 0, 3600,
                "How long the Magician set ability remains active after activation."
        );
        enableWolfArmourStorageModule = config.getBoolean(
                "EnableModule",
                WOLF_ARMOUR_STORAGE_CATEGORY,
                true,
                "Enables RiftFlux's native Wolf Armor and Storage module. Requires restart."
        );
        wolfArmourStorageArmorDurability = config.getInt(
                "ArmourDurability", WOLF_ARMOUR_STORAGE_CATEGORY, 720, 1, 1000000,
                "Durability of all wolf armour. Armour fully absorbs eligible hits, including the hit that breaks it. "
                        + "Drowning, suffocation, starvation, magic, wither, thorns and void damage bypass it. Requires restart."
        );
        wolfArmourStoragePouchSlotItems = config.getStringList(
                "PouchSlotItems",
                WOLF_ARMOUR_STORAGE_CATEGORY,
                new String[]{"satchels:pouch"},
                "Items accepted by each wolf pouch slot. Use modid:item registry names. "
                        + "Each installed item unlocks one row of three storage slots. Requires restart."
        );
        wolfArmourStorageRenderArmor = config.getBoolean(
                "RenderWolfArmor",
                WOLF_ARMOUR_STORAGE_CATEGORY,
                true,
                "Render equipped wolf armor."
        );
        wolfArmourStorageRenderChest = config.getBoolean(
                "RenderWolfChest",
                WOLF_ARMOUR_STORAGE_CATEGORY,
                true,
                "Render equipped wolf storage pouches."
        );
        wolfArmourStorageDisplayArmor = config.getBoolean(
                "DisplayArmorInGui",
                WOLF_ARMOUR_STORAGE_CATEGORY,
                true,
                "Display remaining wolf armour durability in the wolf inventory GUI."
        );
        wolfArmourStorageDisplayHealth = config.getBoolean(
                "DisplayHealthInGui",
                WOLF_ARMOUR_STORAGE_CATEGORY,
                true,
                "Display wolf health in the wolf inventory GUI."
        );
        enableClaySoldiersModule = config.getBoolean(
                "enableClaySoldiersModule",
                CLAY_SOLDIERS_CATEGORY,
                true,
                "Enables RiftFlux's native Clay Soldiers module. Requires restart."
        );
        Property smallPlatePresserEnabledProperty = config.get(
                SMALL_PLATE_PRESSER_CATEGORY,
                "EnableSmallPlatePresser",
                true,
                "Adds the small plate presser behavior to downward-facing vanilla pistons. Requires restart. [default: true]"
        );
        smallPlatePresserEnabledProperty.setRequiresMcRestart(true);
        enableSmallPlatePresser = smallPlatePresserEnabledProperty.getBoolean(true);
        Property smallPlatePresserBlocksProperty = config.get(
                SMALL_PLATE_PRESSER_CATEGORY,
                "PressingBlocks",
                new String[]{"minecraft:obsidian"},
                "Blocks a downward-facing piston may press against. Use modid:block, bare names for vanilla blocks, "
                        + "or modid:block:metadata. Omit metadata to accept every metadata value; comma-separated "
                        + "values are also accepted. Requires restart. [default: [minecraft:obsidian]]"
        );
        smallPlatePresserBlocksProperty.setRequiresMcRestart(true);
        smallPlatePresserPressingBlocks = smallPlatePresserBlocksProperty.getStringList();
        Property smallPlatePresserItemWhitelistProperty = config.get(
                SMALL_PLATE_PRESSER_CATEGORY,
                "ItemWhitelist",
                new String[0],
                "Optional whitelist of plate output items the small plate presser may craft. Empty allows all outputs. "
                        + "Use modid:item[:metadata], bare names for vanilla items, modid or modid:* for all items from a mod, "
                        + "or * metadata; comma-separated values are also accepted. Requires restart. [default: ]"
        );
        smallPlatePresserItemWhitelistProperty.setRequiresMcRestart(true);
        smallPlatePresserItemWhitelist = smallPlatePresserItemWhitelistProperty.getStringList();
        Property smallPlatePresserItemBlacklistProperty = config.get(
                SMALL_PLATE_PRESSER_CATEGORY,
                "ItemBlacklist",
                new String[0],
                "Plate output items the small plate presser must never craft. Use modid:item[:metadata], bare names for "
                        + "vanilla items, modid or modid:* for all items from a mod, or * metadata; comma-separated values "
                        + "are also accepted. This takes precedence over ItemWhitelist. Requires restart. [default: ]"
        );
        smallPlatePresserItemBlacklistProperty.setRequiresMcRestart(true);
        smallPlatePresserItemBlacklist = smallPlatePresserItemBlacklistProperty.getStringList();
        Property smallPlatePresserCustomMappingsProperty = config.get(
                SMALL_PLATE_PRESSER_CATEGORY,
                "CustomMappings",
                new String[0],
                "Explicit block-to-item presser recipes. Format: input-block|output-item. Use modid:block[:metadata]|"
                        + "modid:item[:metadata], bare names for vanilla entries, and * metadata for any input block "
                        + "metadata. Explicit mappings take precedence over ore-dictionary block/plate matching for the "
                        + "same input block; comma-separated values are also accepted. Requires restart. [default: ]"
        );
        smallPlatePresserCustomMappingsProperty.setRequiresMcRestart(true);
        smallPlatePresserCustomMappings = smallPlatePresserCustomMappingsProperty.getStringList();
        Property smallPlatePresserOutputAmountProperty = config.get(
                SMALL_PLATE_PRESSER_CATEGORY,
                "OutputAmount",
                3,
                "Number of plates produced by each successful small plate presser operation. "
                        + "Valid values are 1-64. Requires restart. [range: 1 ~ 64, default: 3]"
        );
        smallPlatePresserOutputAmountProperty.setMinValue(1);
        smallPlatePresserOutputAmountProperty.setMaxValue(64);
        smallPlatePresserOutputAmountProperty.setRequiresMcRestart(true);
        smallPlatePresserOutputAmount = smallPlatePresserOutputAmountProperty.getInt(3);
        claySoldiersUseOldHurtSound = config.getBoolean(
                "Use old hurt sound",
                CLAY_SOLDIERS_CATEGORY,
                true,
                "Should soldiers use the old hurt sound?"
        );
        claySoldiersBaseHealth = config.getFloat(
                "Soldier Base Health",
                CLAY_SOLDIERS_CATEGORY,
                20.0F,
                1.0F,
                40.0F,
                "A soldier's base health."
        );
        claySoldiersBaseDamage = config.getFloat(
                "Soldier Base Damage",
                CLAY_SOLDIERS_CATEGORY,
                1.0F,
                1.0F,
                40.0F,
                "A soldier's unarmed/base damage."
        );
        claySoldiersStatItemRange = config.getFloat(
                "Stat Item Range",
                CLAY_SOLDIERS_CATEGORY,
                48.0F,
                1.0F,
                256.0F,
                "Maximum range used by the Clay Soldiers stat display."
        );
        claySoldiersClayHutSpawnChance = config.getInt(
                "Clay-Hut Spawn Chance",
                CLAY_SOLDIERS_CATEGORY,
                0,
                0,
                Integer.MAX_VALUE,
                "Clay hut rarity denominator. Higher values are rarer; 0 disables clay huts."
        );
        claySoldiersClayHutZombieChance = config.getInt(
                "Clay-Hut Zombie Chance",
                CLAY_SOLDIERS_CATEGORY,
                0,
                0,
                Integer.MAX_VALUE,
                "Zombie-infested clay hut rarity denominator. Higher values are rarer; 0 disables infestation."
        );

        enableChromatiCraftMixin = config.getBoolean("ChromatiCraftMixin","general",true,"Toggles the progression effects");

        DisableAether2Portal = config.getBoolean("MixinAetherPortal","general",true,"Disables Aether 2 Portal, used for Aether Legacy Departure");

        disableWitchingGadgetsVillageHouseGeneration = config.getBoolean(
                "DisableWitchingGadgetsVillageHouseGeneration",
                "general",
                false,
                "If true, prevents Witching Gadgets' Photographer's Workshop house from being added to villages. Requires restart."
        );

        hasSound = config.getBoolean("SoundEffect","general",true,"Toggles progression's sound effects");
        disableChickenClucking = config.getBoolean(
                "DisableChickenClucking",
                "general",
                true,
                "If true, chickens no longer make ambient clucking sounds. Hurt, death, step, and egg-laying sounds remain unchanged. Requires restart."
        );

        playerOnlyHurtSound = config.getBoolean("PlayerOnlyHurtSound","general",true,"Uses RiftFlux's custom hurt sound, this uses the original OOF hurt sound but was made so that modded mobs and player hurt sound are separated.");
        playerOnlyHurtSoundOofChance = config.getFloat(
                "PlayerOnlyHurtSoundOofChance",
                "general",
                0.02F,
                0.0F,
                1.0F,
                "Chance (0.0-1.0) for player hurt sound to use the roblox instead of riftflux:player_hurt when PlayerOnlyHurtSound is enabled."
        );
        otherPlayersOOF = config.getBoolean(
                "OtherPlayersOOF",
                "general",
                true,
                "If PlayerOnlyHurtSound is enabled, allows player-vs-player hurt sounds to use the roblox oof chance too."
        );

        hasShader= config.getBoolean("ShaderEffect","general",false,"Toggles progression's shader effects");

        disableStrataVents = config.getBoolean("DisableStrataVents","general",false,"Toggles GeoStrata's vent spawn");

        disableStrataOreVeins = config.getBoolean("DisableStrataOreVeins","general",false,"Toggles GeoStrata's ore vein spawn");

        fixGeoStrataCrystalSpikeWaterlogging = config.getBoolean(
                "FixCrystalSpikeWaterlogging",
                "geostrata",
                true,
                "If true, GeoStrata crystal spikes can be liquid-logged with water, lava, Hotspring Water, and modded Forge fluids. Requires restart."
        );

        enableGeoStrataCeilingCrystalSpikes = config.getBoolean(
                "EnableCeilingCrystalSpikes",
                "geostrata",
                true,
                "If true, GeoStrata crystal spikes placed against the underside of a block render downward from the ceiling. Requires restart."
        );

        enableGeoStrataWallCrystalSpikes = config.getBoolean(
                "EnableWallCrystalSpikes",
                "geostrata",
                true,
                "If true, GeoStrata crystal spikes placed against the side of a block render sideways out from the wall. Requires restart."
        );

        enableGeoStrataCrystalSpikeMatchedHitboxes = config.getBoolean(
                "EnableCrystalSpikeMatchedHitboxes",
                "geostrata",
                true,
                "If true, GeoStrata crystal spike collision and selection boxes are narrowed and oriented to match the rendered spike shape. If false, they use the original full-block bounds. Requires restart."
        );

        stabilizeGeoStrataDecoGenShapes = config.getBoolean(
                "StabilizeDecoGenShapes",
                "geostrata",
                true,
                "If true, GeoStrata decorative generation shapes use a deterministic startup seed so crystal spikes do not change their model shape between game reloads. Requires restart."
        );

        disableGeoStrataCrystalSpikeHeightDarkening = config.getBoolean(
                "DisableCrystalSpikeHeightDarkening",
                "geostrata",
                true,
                "If true, GeoStrata crystal spikes keep the same texture brightness along a stack instead of getting darker near the base as they get taller. Requires restart."
        );

        geoStrataCrystalSpikeTextureBrightnessPercent = config.getInt(
                "CrystalSpikeTextureBrightnessPercent",
                "geostrata",
                100,
                0,
                300,
                "Texture brightness multiplier for GeoStrata crystal spikes. 100 is vanilla, 0 is black, 200 is twice as bright, clamped to white. Requires restart."
        );

        disableGeoStrataCrystalSpikeFullbright = config.getBoolean(
                "DisableCrystalSpikeFullbright",
                "geostrata",
                true,
                "If true, GeoStrata crystal spikes use normal block lighting instead of rendering fullbright. Requires restart."
        );

        disableGeoStrataArcticSpiresFreezing = config.getBoolean(
                "DisableArcticSpiresFreezing",
                "geostrata",
                true,
                "If true, disables GeoStrata's Arctic Spires cold damage, synthetic air drain, and related air overlay. If false, GeoStrata's original freezing effect is used. Requires restart."
        );

        disableDragonAPILogging = config.getBoolean(
                "DisableDragonAPILogging",
                "general",
                true,
                "If true, suppresses DragonAPI's logging sinks and logger entry points with the ASM core transformer. This also silences Reika mod logging routed through DragonAPI's shared logger classes. Requires restart."
        );

        fixBuildCraftNEIEmptyOreInputs = config.getBoolean(
                "FixBuildCraftNEIEmptyOreInputs",
                "general",
                true,
                "If true, BuildCraft Compat's NEI recipe handlers skip recipes with an ore dictionary input that has no items, instead of crashing NEI usage lookups. Requires restart."
        );



        playDragonAPIStartupJingle = config.getBoolean(
                "PlayDragonAPIStartupJingle",
                "dragonapi",
                false,
                "If true, plays DragonAPI's three-note startup jingle after client loading completes. Requires restart."
        );

        restoreEntityPushingPlayer = config.getBoolean(
                "RestoreEntityPushingPlayer",
                "general",
                true,
                "If true, restores vanilla entities pushing the player while leaving broader entity-collision optimizations enabled for other entities. Requires restart."
        );
        optimizedEntityCollisions = config.getBoolean(
                "OptimizedEntityCollisions",
                "general",
                true,
                "If true, entity pushing and movement collision use one optimized pass: nearby-entity searches only return entities that can push or block, "
                        + "and mobs that have not moved and touch nothing skip their pushing search. RestoreEntityPushingPlayer is folded into the same pass. "
                        + "The only gameplay difference is that the first tick of contact with a standing mob applies one push instead of two. "
                        + "Set false for the vanilla collision code. Requires restart."
        );
        clientPushingLocalPlayerOnly = config.getBoolean(
                "ClientPushingLocalPlayerOnly",
                "general",
                true,
                "Client-side, needs OptimizedEntityCollisions: only your own player runs the pushing pass on your client. "
                        + "The server already decides where mobs are, so client-side pushes on them were overwritten and only cost CPU (and caused slight jitter in crowds). "
                        + "Mobs still push each other and you normally. Requires restart."
        );
        restingEntities = config.getBoolean(
                "RestingEntities",
                "general",
                true,
                "If true, a mob that has stopped on the ground skips its movement physics and water/lava scans until something changes: "
                        + "it is pushed, hit, knocked back, teleported, jumps, starts walking, changes size, mounts or is mounted, or any block near it changes. "
                        + "Mobs touching blocks that react to contact (portals, webs, cacti, pressure plates, modded blocks), on ladders, in water or lava never rest. "
                        + "Players never rest. If a mob misbehaves, add it to RestingEntitiesExcluded or set this to false. Requires restart."
        );
        restingEntitiesExcluded = config.getStringList(
                "RestingEntitiesExcluded",
                "general",
                new String[0],
                "Entity IDs (as used by /summon, e.g. Zombie or modid.EntityName) that never rest, including their subclasses. Unknown IDs are logged and ignored. Requires restart."
        );
        restingEntitiesRetryTicks = config.getInt(
                "RestingEntitiesRetryTicks",
                "general",
                40,
                1,
                1200,
                "Ticks a stopped mob waits before checking again whether it can rest, after it could not (standing in a web, on a ladder, next to a portal, etc.). "
                        + "Higher values cost less; the mob simply runs normal physics until then."
        );
        restingEntitiesQuietTracking = config.getBoolean(
                "RestingEntitiesQuietTracking",
                "general",
                true,
                "Server-side, needs RestingEntities: vanilla resends every entity's position to every watching player every 3 seconds even when it has not moved. "
                        + "Resting mobs skip that resend while their sent position is still exact. Rotation, head, velocity and the 20-second full position resync still go out. Requires restart."
        );
        restingCarts = config.getBoolean(
                "RestingCarts",
                "general",
                true,
                "Server-side: an empty minecart that has stopped skips its rail physics and nearby-cart search until it is pushed, hit, mounted, moved, "
                        + "or a block near it changes (rail powered, rail removed). Detector rails, activator rails, portals, chunk loading and other mods' cart events keep working. "
                        + "Also: every cart's per-tick collision search now only returns other carts (the only entities it acts on), with this option on or off. "
                        + "RestingEntitiesExcluded and RestingEntitiesRetryTicks apply to carts too. Requires restart."
        );
        mobLootPickupInterval = config.getInt(
                "MobLootPickupInterval",
                "general",
                20,
                1,
                200,
                "Server-side: ticks between a loot-picking mob's searches for nearby items (vanilla searches every tick). "
                        + "A mob next to a dropped item picks it up at most this many ticks later. 1 = vanilla (the optimization is then not loaded). Requires restart."
        );
        optimizedEntitySounds = config.getBoolean(
                "OptimizedEntitySounds",
                "general",
                true,
                "Server-side: entity sounds (idle, hurt, death, steps) are sent only to players already tracking the entity instead of checking "
                        + "every online player, and sounds from entities nobody tracks are not sent at all. Sounds louder than the entity's tracking range "
                        + "and players' own sounds use the vanilla path. Requires restart."
        );
        cacheMobGriefingRule = config.getBoolean(
                "CacheMobGriefingRule",
                "general",
                true,
                "Remembers the mobGriefing game rule instead of looking it up by name and parsing its text on every check "
                        + "(loot pickup, creepers, endermen, withers, zombies breaking doors and many modded mobs). "
                        + "Refreshed whenever any game rule is set, so /gamerule changes apply immediately. Requires restart."
        );
        skipUnwatchedEntityPackets = config.getBoolean(
                "SkipUnwatchedEntityPackets",
                "general",
                true,
                "Server-side: entities that no player is watching (chunk-loaded areas, spawn chunks) still had movement packets built every update and then thrown away. "
                        + "Those packets are no longer built; tracking state is still kept up to date. Requires restart."
        );
        optimizedPlayerQueries = config.getBoolean(
                "OptimizedPlayerQueries",
                "general",
                true,
                "If true, every \"players in this area\" search (mob look/avoid AI, spawners, many mods) reads the world's player list instead of scanning every entity in the nearby chunks. "
                        + "Same results, including ServerUtilities vanish, Et Futurum spectators and Ars Magica ethereal players. Requires restart."
        );
        optimizedTrackerChunkWatch = config.getBoolean(
                "OptimizedTrackerChunkWatch",
                "general",
                true,
                "Server-side: when a chunk is sent to a player, only the entities in that chunk are checked for tracking, instead of every tracked entity in the dimension. "
                        + "Same result as vanilla; large saving on servers with many entities and moving players. Requires restart."
        );

        playerStomping = config.getBoolean(
                "PlayerStomping",
                "general",
                true,
                "If true, falling onto nearby living entities damages them and applies the configured fall-damage multiplier to the falling entity. Requires restart."
        );

        playerStompingOnlyPlayers = config.getBoolean(
                "PlayerStompingOnlyPlayers",
                "general",
                false,
                "If true, only players can stomp nearby living entities. If false, all living entities can stomp. Requires restart."
        );

        playerStompingDamageMultiplier = config.getFloat(
                "PlayerStompingDamageMultiplier",
                "general",
                3.0F,
                0.0F,
                1024.0F,
                "Damage multiplier applied to nearby living entities when a player lands on them. 1 is normal fall damage. Requires restart."
        );

        playerStompingFallDamageMultiplier = config.getFloat(
                "PlayerStompingFallDamageMultiplier",
                "general",
                0.5F,
                0.0F,
                1024.0F,
                "Multiplier applied to fall damage received by a player after landing on a nearby living entity. 0 cancels it, 0.5 is half damage, and 1 is normal damage. Requires restart."
        );

        mobStompingDamageMultiplier = config.getFloat(
                "MobStompingDamageMultiplier",
                "general",
                3.0F,
                0.0F,
                1024.0F,
                "Damage multiplier applied to nearby living entities when a non-player living entity lands on them. 1 is normal fall damage. Requires restart."
        );

        mobStompingFallDamageMultiplier = config.getFloat(
                "MobStompingFallDamageMultiplier",
                "general",
                0.5F,
                0.0F,
                1024.0F,
                "Multiplier applied to fall damage received by a non-player living entity after landing on a nearby living entity. 0 cancels it, 0.5 is half damage, and 1 is normal damage. Requires restart."
        );

        optimizeDragonAPIBlockRenderFastPaths = config.getBoolean(
                "OptimizeDragonAPIBlockRenderFastPaths",
                "dragonapi",
                true,
                "If true, skips DragonAPI's block render listener bus for blocks that cannot use its water-submerge overlay path. This preserves DragonAPI block render behavior while avoiding per-block callback overhead on normal blocks. Requires restart."
        );

        optimizeDragonAPIEntityRenderLoopFastPaths = config.getBoolean(
                "OptimizeDragonAPIEntityRenderLoopFastPaths",
                "dragonapi",
                true,
                "If true, skips DragonAPI's per-entity-render-loop event post unless its debug change-packet renderer is active. This removes a Forge event post from the normal entity render path. Requires restart."
        );

        optimizeDragonAPIParticleRenderFastPaths = config.getBoolean(
                "OptimizeDragonAPIParticleRenderFastPaths",
                "dragonapi",
                true,
                "If true, skips DragonAPI's extra per-particle frustum gate after the optional render-distance check. Angelica's native particle culling remains enabled and continues to decide visibility for its own renderer. Requires restart."
        );

        limitDragonAPIParticleRenderDistance = config.getBoolean(
                "LimitDragonAPIParticleRenderDistance",
                "dragonapi",
                true,
                "If true, prevents DragonAPI particles from rendering beyond Minecraft's current render-distance setting. Requires restart."
        );

        optimizeDragonAPIParticleRenderLoop = config.getBoolean(
                "OptimizeDragonAPIParticleRenderLoop",
                "dragonapi",
                true,
                "If true, walks DragonAPI's particle lists by index instead of using fail-fast iterators or allocating per-frame snapshots. This avoids ConcurrentModificationException if a particle list changes during rendering and shows new particles on the next frame. Also reuses per-pass camera and render-distance values. Requires restart."
        );

        optimizeDragonAPICustomParticleInstancing = config.getBoolean(
                "OptimizeDragonAPICustomParticleInstancing", "dragonapi", true,
                "Use Angelica's particle instancer for DragonAPI custom-engine groups whose particles have supported direct descriptors. "
                        + "Retains each group's texture, fog, lighting, blend, depth and frustum rules. Groups containing unsupported custom geometry use their original renderer. "
                        + "Requires compatible Angelica and restart; vanilla/Beddium retain their ordinary rendering."
        );
        fixDragonAPIAngelicaTileBatching = config.getBoolean(
                "FixAngelicaTileBatching", "dragonapi", false,
                "Observe TESR model-batch eligibility around DragonAPI's replacement tile-render event call, which bypasses Angelica's ordinary dispatcher hook. "
                        + "Preserves event cancellation and callbacks; never forces an incompatible renderer SAFE. "
                        + "Opt-in: the tested scene showed no presentation-throughput benefit despite lower nest CPU cost. Requires compatible Angelica and restart."
        );
        fixChromaticraftPylonDepthOcclusion = config.getBoolean(
                "FixPylonDepthOcclusion", "chromaticraft", true,
                "Omit the six fully transparent terrain faces of crystal pylons (metadata 0), which can still write depth and cut a cube-shaped hole in their TESR glow. "
                        + "Keeps the original glow, particles, light, interaction and other pylon-block metadata. "
                        + "Disable if a resource pack deliberately gives the shared transparent icon visible artwork. Requires restart."
        );
        fixChromaticraftBallLightningBatchFlush = config.getBoolean(
                "FixBallLightningBatchFlush", "chromaticraft", true,
                "Draw unfogged ball lightning after Angelica flushes entity models, before tile rendering. "
                        + "Preserves the original glow and fog behavior without flushing the model batch per lightning. "
                        + "GUI and shader-pack rendering retain their original path. Requires compatible Angelica and restart."
        );
        optimizeAetherJumpStateAccess = config.getBoolean(
                "OptimizeJumpStateAccess", "aether", true,
                "Read Aether Legacy's player jump state through a vanilla field accessor instead of repeating reflective field-name lookup every player update. "
                        + "Preserves the same isJumping field and tick timing. Requires restart."
        );
        optimizeChocolateQuestStamina = config.getBoolean(
                "OptimizeStamina", "chocolatequest", true,
                "Recover CQ stamina on demand instead of touching player info and armor every player tick. "
                        + "Idle HUDs skip stamina lookups until CQ consumes stamina. No inventory scans; original costs and 0.075-per-tick recovery remain. "
                        + "Recovery uses the armor limit at the next read; equipment changes while unused are not replayed historically. Requires restart."
        );
        fixChocolateQuestPlayerInfoResetRace = config.getBoolean(
                "FixPlayerInfoResetRace", "chocolatequest", true,
                "Serialize Chocolate Quest player-info lookup/creation with its static world-unload reset. "
                        + "Prevents an integrated-server dimension unload from replacing data during a client stamina lookup. Requires restart."
        );
        deferParticlesUntilAfterClouds = config.getBoolean(
                "DeferParticlesUntilAfterClouds", "rendering", false,
                "Draw ordinary and lit particles after the final clouds/mist boundary. False keeps their original render positions and avoids the deferred state scope; "
                        + "clouds/mist may cover foreground particles. Does not disable particles, cloud rendering, weather ordering or the separate falling-star boundary. "
                        + "The full particle-render cost is not deferral overhead."
        );

        optimizeChromatiCraftRenderEventFastPaths = config.getBoolean(
                "OptimizeChromatiCraftRenderEventFastPaths",
                "chromaticraft",
                true,
                "If true, adds common-path short-circuits to ChromatiCraft's DragonAPI block, entity, and tile render listeners. This keeps the DragonAPI callbacks intact for ChromatiCraft while skipping most work when none of ChromatiCraft's special render features are active. Requires restart."
        );

        optimizeChromatiCraftAbilityReads = config.getBoolean(
                "OptimizeChromatiCraftAbilityReads",
                "chromaticraft",
                true,
                "If true, ability enabled/presence queries return false for absent ability data without creating empty entity or child NBT compounds. Existing ability data is read live; no ability state is cached. Requires restart."
        );

        optimizeChromatiCraftHudElementDispatch = config.getBoolean(
                "OptimizeChromatiCraftHudElementDispatch",
                "chromaticraft",
                true,
                "If true, ChromatiCraft's HUD overlay handler skips overlay elements it never draws on (everything except helmet, crosshairs and health) instead of pushing and popping all GL attributes for each of them. Requires restart."
        );

        chromatiCraftHudOverlaysAtCacheRate = config.getBoolean(
                "ChromatiCraftHudOverlaysAtCacheRate",
                "chromaticraft",
                true,
                "If true and Angelica's HUD caching is active, ChromatiCraft's HUD overlays (element pie, ability status, tile and progress overlays, flare messages) are drawn into Angelica's HUD cache and update at the HUD cache rate instead of every frame. Has no effect without Angelica or with HUD caching off. Requires restart."
        );

        optimizeLambdaLibAuxGuiDispatch = config.getBoolean(
                "OptimizeLambdaLibAuxGuiDispatch",
                "lambdalib",
                true,
                "If true, LambdaLib's HUD panel handler (AcademyCraft) only runs for the experience-bar overlay element it draws on, instead of rewriting GL state for every HUD overlay event. Requires restart."
        );

        optimizeSignPictureChatRebuild = config.getBoolean(
                "OptimizeSignPictureChatRebuild",
                "signpicture",
                true,
                "If true, rebuilds SignPicture's chat lists with append-and-reverse instead of repeated ArrayList front insertion. Preserves grouping, image availability checks and line order without caching mutable chat state. Requires restart."
        );

        optimizeChromatiCraftWorldShaderDispatch = config.getBoolean(
                "OptimizeChromatiCraftWorldShaderDispatch",
                "chromaticraft",
                true,
                "If true, skips DragonAPI's inactive ChromatiCraft world-shader dispatch and preserves the driver's batched terrain display-list call. Active Monument/Void rituals and standalone VoidMonster compatibility behavior remain unchanged. Requires restart."
        );

        optimizeChromatiCraftCliffsChunkGeneration = config.getBoolean(
                "OptimizeChromatiCraftCliffsChunkGeneration",
                "chromaticraft",
                true,
                "If true, skips ChromatiCraft's Glowing Cliffs auxiliary generation and cave-indicator passes on chunks that do not actually contain any Glowing Cliffs biome cells. This does not change generated content in relevant chunks; it only avoids wasted work in unrelated chunks. Requires restart."
        );

        removeChromatiCraftItemSuffix = config.getBoolean(
                "RemoveChromatiCraftItemSuffix",
                "chromaticraft",
                true,
                "If true, removes a trailing ' Item' from ChromatiCraft-owned item display names. For example, 'Mercury Item' becomes 'Mercury'. Requires restart."
        );

        disableChromatiCraftItemFabricator = config.getBoolean(
                "DisableChromatiCraftItemFabricator",
                "chromaticraft",
                true,
                "If true, prevents ChromatiCraft from registering the Item Fabricator casting recipe and its NEI recipe handler. Requires restart."
        );

        disableChromatiCraftPylonProximityOverlay = config.getBoolean(
                "DisablePylonProximityOverlay",
                "chromaticraft",
                true,
                "If true, disables ChromatiCraft's pylon aura overlay that appears when the player is near generated pylons. Explicit pylon flash effects can still render."
        );

        chromatiCraftCrystalDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "CrystalDimensionWhitelist",
                "chromaticraft",
                new String[0],
                "Dimension IDs where ChromatiCraft cave crystals may generate. Empty allows ChromatiCraft's default dimensions unless blacklisted."
        ));
        chromatiCraftCrystalDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "CrystalDimensionBlacklist",
                "chromaticraft",
                new String[0],
                "Dimension IDs where ChromatiCraft cave crystals must never generate. Blacklist takes precedence over CrystalDimensionWhitelist."
        ));

        chromatiCraftNetherBedrockBreakableLikeObsidian = config.getBoolean(
                "NetherBedrockBreakableLikeObsidian",
                "chromaticraft",
                true,
                "If true, vanilla bedrock has obsidian hardness in the Nether only. Other dimensions remain unbreakable. Requires restart."
        );

        chromatiCraftNetherStructureShieldBreakableLikeObsidian = config.getBoolean(
                "NetherStructureShieldBreakableLikeObsidian",
                "chromaticraft",
                true,
                "If true, ChromatiCraft structure shielding stone has obsidian hardness and is not treated as unbreakable in the Nether only. Requires restart."
        );

        chromatiCraftNetherStructureHutEnabled = getChromatiCraftNetherStructureEnabled("Hut", true);
        chromatiCraftNetherStructureTempleEnabled = getChromatiCraftNetherStructureEnabled("Temple", true);
        chromatiCraftNetherStructureMazeEnabled = getChromatiCraftNetherStructureEnabled("Maze", true);
        chromatiCraftNetherStructureSpiralEnabled = getChromatiCraftNetherStructureEnabled("Spiral", true);
        chromatiCraftNetherStructureDioramaEnabled = getChromatiCraftNetherStructureEnabled("Diorama", true);
        chromatiCraftNetherHolesEnabled = config.getBoolean(
                "NetherHolesEnabled",
                "chromaticraft",
                true,
                "If false, disables ChromatiCraft's Nether roof holes with kill/hurt/push gate zones. Requires restart."
        );
        chromatiCraftNetherLavaRiversEnabled = config.getBoolean(
                "NetherLavaRiversEnabled",
                "chromaticraft",
                true,
                "If false, disables ChromatiCraft's floating lava/liquid rivers above the Nether roof. Requires restart."
        );

        chromatiCraftNetherStructureHutY = getChromatiCraftNetherStructureY("Hut", 128);
        chromatiCraftNetherStructureTempleY = getChromatiCraftNetherStructureY("Temple", 128);
        chromatiCraftNetherStructureMazeY = getChromatiCraftNetherStructureY("Maze", 128);
        chromatiCraftNetherStructureSpiralY = getChromatiCraftNetherStructureY("Spiral", 128);
        chromatiCraftNetherStructureDioramaY = getChromatiCraftNetherStructureY("Diorama", 128);
        chromatiCraftNetherHolesY = config.getInt(
                "NetherHolesY",
                "chromaticraft",
                127,
                1,
                254,
                "Base Y level for ChromatiCraft's Nether roof holes with kill/hurt/push gate zones. The top bedrock cap is placed one block above this. Requires restart."
        );
        chromatiCraftNetherLavaRiverMinY = config.getInt(
                "NetherLavaRiverMinY",
                "chromaticraft",
                127,
                1,
                255,
                "Minimum Y level for ChromatiCraft's floating lava/liquid rivers above the Nether roof. Requires restart."
        );
        chromatiCraftNetherLavaRiverMaxY = config.getInt(
                "NetherLavaRiverMaxY",
                "chromaticraft",
                240,
                1,
                255,
                "Maximum Y level for ChromatiCraft's floating lava/liquid rivers above the Nether roof. Requires restart."
        );
        if (chromatiCraftNetherLavaRiverMinY > chromatiCraftNetherLavaRiverMaxY) {
            int swap = chromatiCraftNetherLavaRiverMinY;
            chromatiCraftNetherLavaRiverMinY = chromatiCraftNetherLavaRiverMaxY;
            chromatiCraftNetherLavaRiverMaxY = swap;
        }

        disableThermalDynamicsFacades = config.getBoolean(
                "DisableThermalDynamicsFacades",
                "general",
                true,
                "If true, completely disables ThermalDynamics facades/covers (creative tab, discovery scan, recipe, listings, and new placement) without modifying existing world data."
        );

        thaumcraftSkinPortThaumometerCompat = config.getBoolean(
                "SkinPortThaumometerCompat", "thaumcraft", true,
                "Render the thaumometer with SkinPort's correct left and right hands and sleeve layers. Requires restart.");
        thaumcraftAlternateThaumometerHoldingPose = config.getBoolean(
                "Alternate Thaumometer holding pose", "thaumcraft", false,
                "Use the alternate holding pose with the corrected left hand and original right-hand orientation. False corrects both hands. Requires SkinPortThaumometerCompat.");
        thaumcraftOnlyWarpResearchRequiresMinigame = config.getBoolean(
                "OnlyWarpResearchRequiresMinigame",
                "thaumcraft",
                true,
                "If true, direct-learn warp research creates a Thaumcraft research note instead of completing immediately. This lets Thaumcraft's own research_difficulty setting stay in control while keeping warp research dangerous. Requires restart."
        );
        thaumcraftCrucibleExplodesWhenOverflowBlocked = config.getBoolean(
                "CrucibleExplodesWhenOverflowBlocked",
                "thaumcraft",
                true,
                "If true, a Thaumcraft crucible creates a TNT-strength explosion when a normal flux overflow occurs and every position in its configured overflow area is blocked. Requires restart."
        );
        thaumcraftCrucibleOverflowCheckRadius = config.getInt(
                "CrucibleOverflowCheckRadius",
                "thaumcraft",
                3,
                1,
                16,
                "Block radius searched for normal crucible overflow placement before an enabled blocked-overflow explosion. Radius 1 is a 3x3x3 area; radius 2 is 5x5x5; radius 3 is the default 7x7x7 area. Requires restart."
        );
        thaumcraftDisableCrucibleDuplication = config.getBoolean(
                "DisableCrucibleDuplication",
                "thaumcraft",
                true,
                "If true, disables Thaumcraft crucible and Thaumatorium recipes that output more than one item, including nugget-style duplication. Research remains available, but those recipes cannot craft. Requires restart."
        );
        thaumcraftEssentiaTrailIgnoresBlocks = config.getBoolean(
                "EssentiaTrailIgnoresBlocks",
                "thaumcraft",
                true,
                "If true, Thaumcraft essentia trail particles can pass through solid blocks while travelling from jars to an infusion altar. This changes the client-side visual only; server-side essentia source selection already ignores intervening blocks. Requires restart."
        );
        thaumcraftEerieBiomeHeavyDarkFog = config.getBoolean(
                "EerieBiomeHeavyDarkFog",
                "thaumcraft",
                true,
                "If true, entering Thaumcraft's Eerie biome slowly darkens the sky to grey and fades in heavy, close dark fog. Requires restart."
        );
        thaumcraftTaintedLandHeavyDarkFog = config.getBoolean(
                "TaintedLandHeavyDarkFog",
                "thaumcraft",
                true,
                "If true, entering Thaumcraft's Tainted Land slowly darkens the sky and fades in very thick, close dark fog. Requires restart."
        );
        thaumcraftEerieBiomeFogThicknessPercent = config.getFloat(
                "EerieBiomeFogThicknessPercent",
                "thaumcraft",
                100.0F,
                0.0F,
                100.0F,
                "Controls Eerie biome fog thickness. 0 keeps normal view distance; higher values pull the fog closer; 100 uses the full close-fog effect."
        );
        thaumcraftTaintedLandFogThicknessPercent = config.getFloat(
                "TaintedLandFogThicknessPercent",
                "thaumcraft",
                55.0F,
                0.0F,
                100.0F,
                "Controls Tainted Land fog thickness. 0 keeps normal view distance; higher values pull the fog closer; 100 uses the full close-fog effect."
        );
        thaumcraftEerieBiomeFogFadeSeconds = config.getFloat(
                "EerieBiomeFogFadeSeconds",
                "thaumcraft",
                3.0F,
                0.1F,
                60.0F,
                "Seconds used to fade the Eerie biome dark sky and fog in or out."
        );
        thaumcraftTaintedLandFogFadeSeconds = config.getFloat(
                "TaintedLandFogFadeSeconds",
                "thaumcraft",
                3.0F,
                0.1F,
                60.0F,
                "Seconds used to fade the Tainted Land dark sky and fog in or out."
        );

        fixChocolateQuestDivideByZero = config.getBoolean(
                "FixChocolateQuestDivideByZero",
                "general",
                true,
                "If true, catches Chocolate Quest ArithmeticException (/ by zero) crashes during dungeon worldgen and skips only the failed generation call."
        );

        hideChocolateQuestGeneratingStructureOverlay = config.getBoolean(
                "HideChocolateQuestGeneratingStructureOverlay",
                "client",
                true,
                "If true, hides Chocolate Quest's \"Generating Structure... Please wait\" overlay."
        );

        enableArmorMixin = config.getBoolean("EnableArmorMixin","combat",true,"Enable mixin scaling armor protections");

        changeArmorBarAmount = config.getBoolean("ChangeArmorBarAmount","combat",true,
                "Enable mixin that changes armor bar displayed amount, may affect other things");

        protectionMultiplier = config.getFloat("protectionMultiplier","combat",0.5F,0.0F,1F,"Scales armor's protection(1.0 is unchanged armor)");

        playerArmorCap = config.getFloat("PlayerArmorCap", "combat", 0.8F, 0.0F, 1.0F,
                "Most damage a player's armor can block, as a fraction (0.8 = 80%), applied after protectionMultiplier when EnableArmorMixin is on. With ChangeArmorBarAmount on, the armor bar never shows more than this.");

        mobArmorCap = config.getFloat("MobArmorCap", "combat", 0.8F, 0.0F, 1.0F,
                "Most damage a mob's armor can block, as a fraction (0.8 = 80%, vanilla's 20 armor points), applied after the enemy DefenseMultiplier. Covers worn and innate armor of every mob.");

        enableChestLaunch = config.getBoolean("EnableChestLaunch","chest launching", true,
                "Launch entities standing on top when a chest opens.");

        chestLaunchHorizontal = (float) config.get("chest launching", "ChestLaunchHorizontal", 5,
                "Horizontal push when a chest opens, as a player's starting speed in blocks per tick. Items get a matching push so players, mobs and items land the same distance away. Capped at 3.9, the most the velocity packet can send to players.").getDouble(5);

        chestLaunchUpward = (float) config.get("chest launching", "ChestLaunchUpward", 1,
                "Upward boost when a chest opens, as a player's starting speed in blocks per tick. Capped at 3.9.").getDouble(1);
        com.voidsrift.riftflux.server.ChestLaunchProfile.configure(chestLaunchHorizontal, chestLaunchUpward);

        enableFullExplosionDrops = config.getBoolean(
                "EnableFullExplosionDrops", "general", true,
                "If true, ALL explosions drop 100% of affected blocks.");

        explosionsIgnoreThinPlantsForExposure = config.getBoolean(
                "ExplosionsIgnoreThinPlantsForExposure", "general", true,
                "If true, explosion exposure ray checks ignore collisionless plants like tall grass and Rift Flux barley so they do not block explosion damage.");

        enableMeleeDamageTooltip = config.getBoolean(
                "EnableMeleeDamageTooltip", "general", true,
                "Replace '+X Attack Damage' with a single gray 'X.X Melee Damage' line (includes +1 base and Sharpness)."
        );

        enableUniversalDurabilityTooltip = config.getBoolean(
                "EnableUniversalDurabilityTooltip", "general", true,
                "If true, any item with durability shows a gray 'Durability: current/max' tooltip line."
        );

        showInfiniteDurabilityTooltip = config.getBoolean(
                "ShowInfiniteDurabilityTooltip", "general", true,
                "If true, non-stackable tools, weapons, bows, and fishing rods with zero maximum durability show a 'Durability: Infinite' tooltip line when EnableUniversalDurabilityTooltip is true."
        );

        String infiniteDurabilityTooltipColorName = config.getString(
                "InfiniteDurabilityTooltipColor", "general", "dark_aqua",
                "Minecraft chat color for only the word 'Infinite' in the durability tooltip. Use a color name such as cyan, aqua, gold, yellow, green, blue, red, white, gray, dark_gray, or light_purple."
        );
        infiniteDurabilityTooltipColor = parseMinecraftChatColor(
                infiniteDurabilityTooltipColorName,
                "\u00A73"
        );

        enableFistDamageBoost = config.getBoolean(
                "EnableFistDamageBoost", "combat", true,
                "If true, empty-hand melee hits are boosted to at least FistDamageAmount (does not lower crit/strength hits)."
        );

        fistDamageAmount = (float) config.get(
                "combat", "FistDamageAmount", 2.0D,
                "Minimum damage for empty-hand melee hits when EnableFistDamageBoost is true. (no bounds)"
        ).getDouble(2.0D);

        enableStickDamageBonus = config.getBoolean(
                "EnableStickDamageBonus", "combat", true,
                "If true, sticks deal extra melee damage added on top of vanilla damage."
        );

        stickDamageBonus = (float) config.get(
                "combat", "StickDamageBonus", 1.0D,
                "Additional damage added to stick melee hits when EnableStickDamageBonus is true. (no bounds)"
        ).getDouble(1.0D);

        enableThornsArmorTweaks = config.getBoolean(
                "EnableThornsArmorTweaks",
                "combat",
                true,
                "If true, Thorns can be applied to any armor at the enchanting table and does not consume extra armor durability when it triggers. Requires restart."
        );

        vanillaArrowInaccuracy = config.getFloat(
                "VanillaArrowInaccuracy",
                "combat",
                0.0F,
                0.0F,
                100.0F,
                "Inaccuracy passed to vanilla EntityArrow.setThrowableHeading. Vanilla bow default is 1.0; 0.0 removes random spread."
        );

        bowArrowsFromScreenCenter = config.getBoolean(
                "BowArrowsFromScreenCenter",
                "combat",
                true,
                "If true, arrows fired from normal bows start at the shooter's eye/crosshair center instead of vanilla's offset position."
        );

        bowProjectileRenderDistance = config.getFloat(
                "BowProjectileRenderDistance",
                "combat",
                1.25F,
                0.0F,
                16.0F,
                "Distance in blocks a centered normal bow arrow must travel before its model is rendered in first person. Set to 0 to render immediately."
        );

        riftExplorerSpecialArrowInaccuracy = config.getFloat(
                "RiftExplorerSpecialArrowInaccuracy",
                "combat",
                0.0F,
                0.0F,
                100.0F,
                "Inaccuracy for Rift Explorer EntitySpecialArrow. Original value is 1.0; 0.0 removes random spread."
        );

        riftExplorerDartInaccuracy = config.getFloat(
                "RiftExplorerDartInaccuracy",
                "combat",
                1.0F,
                0.0F,
                100.0F,
                "Inaccuracy for Rift Explorer EntityDart. Original value is 1.0; 0.0 removes random spread."
        );

        riftExplorerPebbleInaccuracy = config.getFloat(
                "RiftExplorerPebbleInaccuracy",
                "combat",
                1.0F,
                0.0F,
                100.0F,
                "Inaccuracy for Rift Explorer EntityPebble. Original value is 1.0; 0.0 removes random spread."
        );

        enableToroHealthModule = config.getBoolean(
                "EnableToroHealthModule",
                "combat",
                true,
                "Master switch for RiftFlux-integrated ToroHealth damage/heal popoff particles."
        );

        toroHealthShowDamageParticles = config.getBoolean(
                "ToroHealthShowDamageParticles",
                "combat",
                true,
                "Show floating damage/heal numbers over entities."
        );

        toroHealthShowThroughWalls = config.getBoolean(
                "ToroHealthRenderThroughWalls",
                "combat",
                false,
                "Render ToroHealth particles through walls."
        );

        toroHealthParticleSize = config.getFloat(
                "ToroHealthParticleSize",
                "combat",
                2.5F,
                0.1F,
                32.0F,
                "Size multiplier for ToroHealth floating numbers."
        );

        String toroHealthHealColorRaw = config.getString(
                "ToroHealthHealColor",
                "combat",
                "LIME",
                "Heal text color name or hex (#RRGGBB, 0xRRGGBB, or RRGGBB)."
        );
        String toroHealthDamageColorRaw = config.getString(
                "ToroHealthDamageColor",
                "combat",
                "GOLD",
                "Damage text color name or hex (#RRGGBB, 0xRRGGBB, or RRGGBB)."
        );
        toroHealthHealColor = parseToroHealthColor(toroHealthHealColorRaw, 0x00FF00);
        toroHealthDamageColor = parseToroHealthColor(toroHealthDamageColorRaw, 0xFF0000);

        reworkVillageGolems = config.getBoolean(
                "ReworkVillageGolems", "general", true,
                "Stops villager-based iron golem farms; spawns a fixed number at village worldgen."
        );

        initialVillageGolems = config.getInt(
                "InitialVillageGolems", "general", 5, 0, 64,
                "Iron golems to spawn once per village at worldgen."
        );

        disableSleepRainClear = config.getBoolean(
                "DisableSleepRainClear", "general", true,
                "If true, sleeping no longer clears rain or thunder."
        );

        Property chronosEnabledProperty = config.get(
                CHRONOS_CATEGORY,
                "EnableChronosModule",
                true,
                "Enable RiftFlux's integrated Chronos world-time scaling. Requires restart."
        );
        chronosEnabledProperty.setRequiresMcRestart(true);
        enableChronosModule = chronosEnabledProperty.getBoolean(true);

        chronosBaseTimescale = config.getFloat(
                "BaseTimescale",
                CHRONOS_CATEGORY,
                0.4166F,
                0.0F,
                1000.0F,
                "Fallback calendar timescale. 1 is vanilla, 0.5 is half speed, 2 is double speed. "
                        + "DayDurationMinutes and NightDurationMinutes override this for their phases."
        );
        chronosDayDurationMinutes = config.getFloat(
                "DayDurationMinutes",
                CHRONOS_CATEGORY,
                40.0F,
                0.0F,
                100000.0F,
                "Real-time minutes from tick 0 through NightStartTick. 0 uses BaseTimescale."
        );
        chronosNightDurationMinutes = config.getFloat(
                "NightDurationMinutes",
                CHRONOS_CATEGORY,
                20.0F,
                0.0F,
                100000.0F,
                "Real-time minutes from NightStartTick through tick 24000. 0 uses BaseTimescale."
        );
        chronosFirstDayDurationMinutes = config.getFloat(
                "FirstDayDurationMinutes",
                CHRONOS_CATEGORY,
                120.0F,
                0.0F,
                100000.0F,
                "Real-time minutes for only the first world's daytime, ending at NightStartTick. "
                        + "0 disables the first-day override. Completion is saved with the world."
        );
        chronosNightStartTick = config.getInt(
                "NightStartTick",
                CHRONOS_CATEGORY,
                13000,
                1,
                23999,
                "Calendar tick where daytime ends and night scaling begins. 13000 is after vanilla sunset."
        );
        chronosSleepMaximumMultiplier = config.getFloat(
                "SleepMaximumMultiplier",
                CHRONOS_CATEGORY,
                2.0F,
                1.0F,
                100.0F,
                "Maximum multiplier applied on top of the active day/night timescale when every player "
                        + "in that dimension is in bed. Partial participation scales linearly."
        );
        chronosSleepRampUpSeconds = config.getFloat(
                "SleepRampUpSeconds",
                CHRONOS_CATEGORY,
                10.0F,
                0.0F,
                3600.0F,
                "Real-time seconds to ramp from no sleep boost to the maximum boost. 0 is instant."
        );
        chronosSleepRampDownSeconds = config.getFloat(
                "SleepRampDownSeconds",
                CHRONOS_CATEGORY,
                5.0F,
                0.0F,
                3600.0F,
                "Real-time seconds to return from the maximum sleep boost to normal. 0 is instant."
        );
        chronosDimensionWhitelist = config.get(
                CHRONOS_CATEGORY,
                "DimensionWhitelist",
                new int[]{0},
                "Dimensions whose calendar time Chronos controls. Empty controls all dimensions. "
                        + "Default is only the Overworld for broad mod compatibility."
        ).getIntList();
        chronosDimensionBlacklist = config.get(
                CHRONOS_CATEGORY,
                "DimensionBlacklist",
                new int[0],
                "Dimensions Chronos must never control. Blacklist takes precedence over DimensionWhitelist."
        ).getIntList();
        chronosDimensionSettings = ChronosDimensionSettings.parse(config.getStringList(
                "DimensionSettings",
                CHRONOS_CATEGORY,
                new String[0],
                "Per-dimension calendar settings. Unlisted dimensions use global values above.\n"
                        + "Format: dimensionId|BaseTimescale|DayDurationMinutes|NightDurationMinutes|NightStartTick|FirstDayDurationMinutes\n"
                        + "Example: 7|1.0|30|15|13000|90\n"
                        + "An override does not bypass DimensionWhitelist or DimensionBlacklist. Later duplicate dimension entries win."
        ));

        jukeboxAutoLoopEnabled = config.getBoolean(
                "JukeboxAutoLoopEnabled", "general", true,
                "If true, jukeboxes automatically replay the inserted disc after it finishes."
        );

        jukeboxLoopDelaySeconds = config.getInt(
                "JukeboxLoopDelaySeconds", "general", 5, 0, 3600,
                "Generic seconds to wait after a known/configured disc finishes before a looping jukebox starts it again."
        );

        jukeboxUnknownTrackLoopAfterSeconds = config.getInt(
                "JukeboxUnknownTrackLoopAfterSeconds", "general", 150, 1, 7200,
                "Total seconds after playback starts before replaying records not listed in JukeboxTrackTimings."
        );

        jukeboxTrackTimings = config.getStringList(
                "JukeboxTrackTimings",
                "general",
                DEFAULT_JUKEBOX_TRACK_TIMINGS,
                "Known jukebox track timings. Format: name=lengthSeconds or name=lengthSeconds,loopDelaySeconds.\n" +
                        "Name can be an ItemRecord recordName such as cat, an item registry name such as minecraft:record_cat, or a modded item name.\n" +
                        "Durations also accept mm:ss, for example minecraft:record_cat=3:05,5.\n" +
                        "Entries here override built-in vanilla timings and can provide per-track loop delays."
        );

        jukeboxAutoLoopBlacklist = config.getStringList(
                "JukeboxAutoLoopBlacklist",
                "general",
                new String[0],
                "Music discs that should play once instead of automatically looping.\n" +
                        "Each entry can be an ItemRecord recordName such as cat, an item registry name such as minecraft:record_cat, or a modded item name."
        );

        jukeboxRedstoneRestartEnabled = config.getBoolean(
                "JukeboxRedstoneRestartEnabled", "general", true,
                "If true, a redstone signal restarts an inserted jukebox disc from the beginning."
        );
        pulseLockedHoppers = config.getBoolean(
                "PulseLockedHoppers", "general", true,
                "If true, hoppers do not tick or transfer items normally. Each rising redstone pulse lets the hopper pull once and then push once. A constant signal only triggers once until it turns off and on again. Requires restart."
        );

        enableBedChill = config.getBoolean(
                "EnableBedChill", "general", true,
                "Lie in beds any time; ignore monsters & proximity; no night skip; no fade."
        );

        enableItemPickupStar = config.getBoolean(
                "EnableItemPickupStar", "general", true,
                "Show a small star on items you just picked up in your inventory until hovered."
        );

        itemPickupStarOnStackIncrease = config.getBoolean(
                "ItemPickupStarOnStackIncrease", "general", true,
                "Also show the star when a stack increases (same item, higher count). If false, only new/different stacks are highlighted."
        );

        itemPickupStarClearHeldItem = config.getBoolean(
                "ItemPickupStarClearHeldItem", "general", true,
                "If true, items currently held in your hand (selected hotbar slot) immediately lose the pickup star."
        );


        itemPickupStarClearOnInventoryClose = config.getBoolean(
                "ItemPickupStarClearOnInventoryClose", "general", false,
                "If true, closing an inventory GUI clears pickup stars for items in that container."
        );

        itemPickupStarShowHotbarHud = config.getBoolean(
                "ItemPickupStarShowHotbarHud", "general", true,
                "If true, show pickup stars on the in-game hotbar HUD."
        );

        enableHotbarSelectorTexture = config.getBoolean(
                "EnableRiftHotbarSelectorTexture", "general", true,
                "Use riftselector.png for the hotbar selection box to avoid vanilla cut-off."
        );

        hotbarSelectorAboveItemText = config.getBoolean(
                "HotbarSelectorAboveItemText", "general", true,
                "If true, render the hotbar selector above item count text and overlapping HUD text. If false, render beneath text like vanilla."
        );

        enableHeldItemTooltipRarityColor = config.getBoolean(
                "EnableHeldItemTooltipRarityColor",
                "client",
                true,
                "If true, color the held-item name above the hotbar using the item's tooltip rarity color. Requires restart."
        );

        alwaysShowHeldItemTooltip = config.getBoolean(
                "AlwaysShowHeldItemTooltip",
                "client",
                true,
                "If true, keep the held-item tooltip visible for as long as the current hotbar slot contains an item. The vanilla held-item tooltip setting still disables it when turned off. Requires client restart."
        );

        enableFenceTextureModule = config.getBoolean(
                "EnableFenceTextureModule",
                "client",
                true,
                "Master toggle for the custom fence textures, fence connections, and axe-based original-texture overrides."
        );

        disableFencePumpkinConnections = config.getBoolean(
                "DisableFencePumpkinConnections",
                "general",
                true,
                "If true, fences will not connect to pumpkins or jack o'lanterns."
        );

        enableJackOLanternHelmet = config.getBoolean(
                "EnableJackOLanternHelmet",
                "general",
                true,
                "If true, jack o' lanterns can be worn in the head slot and behave like pumpkins for overlays and Endermen."
        );

        disablePumpkinOverlay = config.getBoolean(
                "DisablePumpkinOverlay",
                "client",
                true,
                "If true, hides the pumpkin blur overlay while wearing a pumpkin."
        );

        centerCrosshair = config.getBoolean(
                "CenterCrosshair",
                "client",
                true,
                "If true, render the crosshair around the exact center of the scaled GUI instead of using vanilla integer positioning. Requires restart."
        );

        disableUnderwaterOverlay = config.getBoolean(
                "DisableUnderwaterOverlay",
                "client",
                true,
                "If true, hides the underwater distortion overlay while submerged."
        );

        fixLateStartingSoundsCutOff = config.getBoolean(
                "FixLateStartingSoundsCutOff",
                "client",
                true,
                "If true, a sound that the sound engine is slow to start (world load, many sounds at once) is no longer removed after one second, which cut it off a moment after it began. Requires restart."
        );

        fixUnderwaterMobDarkening = config.getBoolean(
                "FixUnderwaterMobDarkening",
                "client",
                true,
                "If true, living entities use water-surface light while underwater so mobs do not become unusually dark when submerged."
        );

        enablePostProcessing = config.getBoolean(
                "EnablePostProcessing",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, applies configurable post processing to the 3D scene after world and hand rendering. HUDs and menus are left untouched."
        );
        enablePostProcessMultipliedExposure = config.getBoolean(
                "EnablePostProcessMultipliedExposure",
                POST_PROCESSING_CATEGORY,
                false,
                "If true, intentionally renders the celestial post-processing pass a second time during the configured world-time window. This recreates the multiplied/overexposed sky effect without adding any skybox geometry and requires EnablePostProcessing."
        );
        enableAngelicaFullscreenQuadVbo = config.getBoolean(
                "EnableAngelicaFullscreenQuadVbo",
                POST_PROCESSING_CATEGORY,
                true,
                "If true and Angelica is loaded, post-processing uses a tracked fullscreen triangle on GL 3.3 or newer, or the tracked VBO/client-array path on older GL. Otherwise it uses the compatible immediate-mode path. All paths preserve the configured bloom filter and rendering resolution."
        );
        postProcessConfigHotSwap = config.getBoolean(
                "EnablePostProcessingConfigHotSwap",
                POST_PROCESSING_CATEGORY,
                false,
                "If true, post processing checks riftflux.cfg during play and reloads changed values without a restart."
        );
        postProcessDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "PostProcessDimensionWhitelist",
                POST_PROCESSING_CATEGORY,
                new String[0],
                "Dimension IDs where post processing may render. Leave empty to allow every dimension unless blacklisted."
        ));
        postProcessDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "PostProcessDimensionBlacklist",
                POST_PROCESSING_CATEGORY,
                new String[0],
                "Dimension IDs where post processing must not render. Blacklist takes precedence over whitelist."
        ));
        postProcessCelestialBloomDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "PostProcessCelestialBloomDimensionWhitelist",
                POST_PROCESSING_CATEGORY,
                new String[0],
                "Dimension IDs where celestial bloom may render. Leave empty to allow every dimension unless blacklisted."
        ));
        postProcessCelestialBloomDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "PostProcessCelestialBloomDimensionBlacklist",
                POST_PROCESSING_CATEGORY,
                new String[0],
                "Dimension IDs where celestial bloom must not render. Blacklist takes precedence over whitelist."
        ));
        postProcessGamma = config.getFloat(
                "PostProcessGamma",
                POST_PROCESSING_CATEGORY,
                0.525F,
                0.0F,
                1.0F,
                "Gamma adjustment using the reference final-shader curve. 0.5 is unchanged; higher values brighten, lower values darken."
        );
        postProcessBrightness = config.getFloat(
                "PostProcessBrightness",
                POST_PROCESSING_CATEGORY,
                0.0F,
                -1.0F,
                1.0F,
                "Flat brightness offset added to RGB after gamma. 0 is unchanged; negative values darken, positive values brighten."
        );
        postProcessContrast = config.getFloat(
                "PostProcessContrast",
                POST_PROCESSING_CATEGORY,
                -0.033F,
                -1.0F,
                1.0F,
                "Contrast adjustment around mid-gray. 0 is unchanged; negative values flatten, positive values increase contrast."
        );
        postProcessExposure = config.getFloat(
                "PostProcessExposure",
                POST_PROCESSING_CATEGORY,
                0.25F,
                -1.0F,
                1.0F,
                "Exposure multiplier adjustment. 0 is unchanged; positive values brighten, negative values darken."
        );
        postProcessSunExposureCompensationPercent = config.getFloat(
                "PostProcessSunExposureCompensationPercent",
                POST_PROCESSING_CATEGORY,
                333.0F,
                0.0F,
                1000.0F,
                "How much the sun is pre-compensated against PostProcessExposure before color grading. 100 roughly cancels exposure; higher values darken it further before post processing; 0 lets exposure affect it normally."
        );
        postProcessSunEventExposureCompensationPercent = config.getFloat(
                "PostProcessSunEventExposureCompensationPercent",
                POST_PROCESSING_CATEGORY,
                369.0F,
                0.0F,
                1000.0F,
                "How much custom/random sun event textures are pre-compensated against PostProcessExposure before color grading. 100 roughly cancels exposure; higher values darken them further before post processing; 0 lets exposure affect them normally."
        );
        postProcessMoonExposureCompensationPercent = config.getFloat(
                "PostProcessMoonExposureCompensationPercent",
                POST_PROCESSING_CATEGORY,
                369.0F,
                0.0F,
                1000.0F,
                "How much the moon is pre-compensated against PostProcessExposure before color grading. 100 roughly cancels exposure; higher values darken it further before post processing; 0 lets exposure affect it normally."
        );
        postProcessMoonEventExposureCompensationPercent = config.getFloat(
                "PostProcessMoonEventExposureCompensationPercent",
                POST_PROCESSING_CATEGORY,
                369.0F,
                0.0F,
                1000.0F,
                "How much custom/random moon event textures are pre-compensated against PostProcessExposure before color grading. 100 roughly cancels exposure; higher values darken them further before post processing; 0 lets exposure affect them normally."
        );
        postProcessSaturationPercent = config.getFloat(
                "PostProcessSaturationPercent",
                POST_PROCESSING_CATEGORY,
                7.5F,
                -100.0F,
                100.0F,
                "Saturation adjustment using the reference final-shader math. 0 is unchanged; negative values desaturate, positive values oversaturate."
        );
        postProcessVibrancyPercent = config.getFloat(
                "PostProcessVibrancyPercent",
                POST_PROCESSING_CATEGORY,
                0.0F,
                -100.0F,
                100.0F,
                "Selective saturation adjustment. Positive values strengthen muted colors while protecting already-saturated colors; negative values reduce muted colors. 0 is unchanged."
        );
        postProcessLuminosityPercent = config.getFloat(
                "PostProcessLuminosityPercent",
                POST_PROCESSING_CATEGORY,
                0.0F,
                -100.0F,
                100.0F,
                "Luminosity adjustment. Positive values move colors toward white; negative values move colors toward black. 0 is unchanged."
        );
        postProcessRedMultiplier = config.getFloat(
                "PostProcessRedMultiplier",
                POST_PROCESSING_CATEGORY,
                1.1F,
                0.0F,
                3.0F,
                "Red channel multiplier applied after saturation. 1 is unchanged."
        );
        postProcessGreenMultiplier = config.getFloat(
                "PostProcessGreenMultiplier",
                POST_PROCESSING_CATEGORY,
                1.0F,
                0.0F,
                3.0F,
                "Green channel multiplier applied after saturation. 1 is unchanged."
        );
        postProcessBlueMultiplier = config.getFloat(
                "PostProcessBlueMultiplier",
                POST_PROCESSING_CATEGORY,
                1.1F,
                0.0F,
                3.0F,
                "Blue channel multiplier applied after saturation. 1 is unchanged."
        );
        postProcessColorGradeShadowProtection = config.getFloat(
                "PostProcessColorGradeShadowProtection",
                POST_PROCESSING_CATEGORY,
                25.0F,
                0.0F,
                100.0F,
                "Protects dark pixels from desaturation and gamma, in percent. 0 affects all brightness levels; higher values preserve more shadows and darkness."
        );
        postProcessBloomStrengthPercent = config.getFloat(
                "PostProcessBloomStrengthPercent",
                POST_PROCESSING_CATEGORY,
                66.0F,
                0.0F,
                100.0F,
                "Strength of the subtle bright-pass bloom, in percent. 0 disables bloom while leaving desaturation/gamma active."
        );
        postProcessBloomThreshold = config.getFloat(
                "PostProcessBloomThreshold",
                POST_PROCESSING_CATEGORY,
                0.0F,
                0.0F,
                1.0F,
                "Brightness threshold where bloom starts. Lower values bloom more of the scene; higher values restrict bloom to brighter pixels."
        );
        enablePostProcessMasks = config.getBoolean(
                "EnablePostProcessMasks",
                POST_PROCESSING_CATEGORY,
                true,
                "Master switch for spatial post-processing masks. False disables celestial sky/fog coverage masks, the celestial fog distance gradient overlay, entity bloom exclusion, cloud star depth masking, mist bloom masking, and the near-surface bloom boost, regardless of their individual settings. Unmasked celestial bloom renders immediately after the sky, before terrain, even if PostProcessCelestialBloomAfterAtmosphere is true, so terrain cannot become its emission source. Colour grading and brightness-based bloom extraction/filtering remain enabled; to remove bloom blur as well, set PostProcessBloomStrengthPercent to 0. Applies both inside and outside photo mode."
        );
        postProcessMistBloomHaloFix = config.getBoolean(
                "PostProcessMistBloomHaloFix",
                POST_PROCESSING_CATEGORY,
                false,
                "If true, bloom during active mist uses brightness above the mist colour to prevent white halos around ordinary lit surfaces and mobs. Bloom remains enabled for lights brighter than the mist. If false, restores the previous mist bloom calculation, which can produce daytime halos. Does not change bloom outside mist or other post-processing effects."
        );
        disableEntityBloom = config.getBoolean(
                "DisableEntityBloom",
                POST_PROCESSING_CATEGORY,
                false,
                "If true, excludes visible depth-writing entity surfaces (including mobs, players, and dropped items) from normal world bloom in all weather. Terrain, sky bloom, colour grading, and dedicated depthless glow sprites such as LegendGear stars remain unchanged. If false, entity surfaces can produce bloom normally."
        );
        postProcessBloomRadiusPixels = config.getFloat(
                "PostProcessBloomRadiusPixels",
                POST_PROCESSING_CATEGORY,
                6.6F,
                0.25F,
                16.0F,
                "Approximate bloom sample radius in screen pixels."
        );
        postProcessBloomResolutionPercent = config.getFloat(
                "PostProcessBloomResolutionPercent",
                POST_PROCESSING_CATEGORY,
                100.0F,
                25.0F,
                100.0F,
                "Internal bloom buffer resolution, in percent of screen resolution. 100 preserves current bloom rendering; lower values reduce bloom GPU cost and soften/reduce detail. Requires EnablePostProcessingConfigHotSwap for live changes."
        );
        logPostProcessGpuTimings = config.getBoolean("LogPostProcessGpuTimings", POST_PROCESSING_CATEGORY, false,
                "Diagnostic only: asynchronously samples one in seventeen post-processing draws and color/depth snapshots and logs GPU times every two seconds. The odd interval samples both entity passes while reducing diagnostic overhead. Never reads results from a pending query. Disabled by default; enable temporarily for a performance capture. Measures individual GPU operations, not CPU work or total frame time. Requires GPU timestamp query support.");
        enablePostProcessWorldBloomPreblur = config.getBoolean(
                "EnablePostProcessWorldBloomPreblur", POST_PROCESSING_CATEGORY, false,
                "Opt-in world-bloom optimization. Extracts and applies the existing blur kernel in a half-resolution buffer, then composites once per output pixel. Keeps the configured screen-space radius, thresholds, strength, mask calculations and transfer curve; sky/star bloom keeps its existing resolution and route. Very small world highlights may differ. Existing lower BloomResolutionPercent values still apply. Requires an in-game comparison; false keeps the original full-output-resolution blur route."
        );
        postProcessWorldBloomPreblurResolutionPercent = config.getFloat(
                "PostProcessWorldBloomPreblurResolutionPercent", POST_PROCESSING_CATEGORY, 50.0F, 25.0F, 100.0F,
                "World-only preblur buffer size as a percentage of each screen dimension. Used only with EnablePostProcessWorldBloomPreblur. "
                        + "Preserves the configured screen-pixel bloom radius. Lower values reduce GPU work and fine emission detail; celestial bloom keeps its own resolution."
        );
        postProcessWorldBloomPreblurResolutionScale = postProcessWorldBloomPreblurResolutionPercent * 0.01F;
        postProcessWorldBloomFilterResolutionPercent = config.getFloat(
                "PostProcessWorldBloomFilterResolutionPercent", POST_PROCESSING_CATEGORY, 50.0F, 25.0F, 100.0F,
                "World bloom blur resolution, as a percentage of each screen dimension. Below 100, extraction, masks, radius, thresholds and strength stay at full resolution, "
                        + "but the thirteen-tap blur runs in a smaller buffer that is sampled once per screen pixel. The default 50 is visually indistinguishable from 100 in side-by-side captures "
                        + "(halos are fractionally softer) and removes most of the blur's GPU cost. 100 restores the reference route that blurs every screen pixel. Lower than 50 gives no further measured gain. "
                        + "Ignored when EnablePostProcessWorldBloomPreblur is enabled.");
        postProcessCelestialBloomFilterResolutionPercent = config.getFloat(
                "PostProcessCelestialBloomFilterResolutionPercent", POST_PROCESSING_CATEGORY, 50.0F, 25.0F, 100.0F,
                "Sky and star bloom blur resolution, as a percentage of each screen dimension. Below 100, extraction and the atmosphere receiver stay at full resolution, "
                        + "but the thirteen-tap blur runs in a smaller buffer that is sampled once per screen pixel. The default 50 is visually indistinguishable from 100 in side-by-side captures "
                        + "(star halos are fractionally softer) and removes most of the blur's GPU cost. 100 restores the reference route. "
                        + "Ignored when EnablePostProcessCelestialBloomPreblur is enabled.");

        enablePostProcessCelestialBloomPreblur = config.getBoolean(
                "EnablePostProcessCelestialBloomPreblur", POST_PROCESSING_CATEGORY, false,
                "Opt-in low-cost sky bloom. Extracts and filters celestial bloom at half resolution (or the lower BloomResolutionPercent), then samples the filtered result once per output pixel. Retains the configured screen-space radius, strength and full-resolution atmosphere receiver mask. Small star halos and fog boundaries can differ; compare in-game before choosing. False retains the existing sky filter. Supports live updates when EnablePostProcessingConfigHotSwap is enabled."
        );
        enablePostProcessCompactPipeline = config.getBoolean(
                "EnablePostProcessCompactPipeline", POST_PROCESSING_CATEGORY, false,
                "Opt-in minimum-cost renderer: one quarter-resolution global bloom extraction/filter and one combined bloom/colour-grade presentation. Honors PostProcessBloomFiveTapFilter; false keeps the reference thirteen-tap kernel. Omits entity exclusion, depth/proximity masks, separate celestial bloom and cloud-star reconstruction. Preserves colour grading after bloom; small highlights and celestial/fog appearance can differ. When held-item bloom is disabled, presents before the hand so it retains normal renderer shading without world halos showing through. False restores the reference pipeline. Other feature settings are retained, not overwritten. Stereo and unsupported shader/framebuffer capabilities use the reference renderer. Requires an in-game comparison."
        );
        postProcessCompactDiagnosticStage = config.getInt(
                "PostProcessCompactDiagnosticStage", POST_PROCESSING_CATEGORY, 0, 0, 4,
                "Diagnostic only; requires the compact pipeline and an otherwise active post-processing effect. 0 renders normally; 1 copies without grading or bloom; 2 adds grading only; 3 adds bloom only. 4 arms one automatic benchmark per launch: off, copy, grade, bloom, normal, off, each with 5 seconds warmup and 30 seconds measurement. Waits for ten stable seconds before starting. Focus, GUI, camera or window changes discard the attempt, restore settings and automatically wait to restart. World unload/disconnect ends the run. Logs whole-frame FPS and frame-time percentiles, then restores the original in-memory settings. Does not freeze time or weather; baseline drift must be checked. Does not save config. Other effect settings are retained. Stage 4 requires a restart; stages 0-3 follow EnablePostProcessingConfigHotSwap."
        );
        enablePostProcessDirectSceneBorrowing = config.getBoolean("EnablePostProcessDirectSceneBorrowing", POST_PROCESSING_CATEGORY, false,
                "Opt-in compact direct-presentation optimization: renders the scene in Minecraft's existing matching main target instead of a separate RiftFlux world target. Requires EnablePostProcessDirectPresentation and retains Angelica's presentation state transitions. False keeps the RiftFlux scene target. Compare appearance and performance on your renderer before enabling.");
        enablePostProcessFastGamma = config.getBoolean("EnablePostProcessFastGamma", POST_PROCESSING_CATEGORY, false,
                "Opt-in compact composition optimization: uses a bounded gamma approximation near neutral gamma (0.45-0.55), with exact powers outside that range or at strongly amplified grading settings. Refreshes bloom every frame, including camera movement. Small output rounding differences are possible. False retains exact gamma powers.");
        enablePostProcessConstantGrading = config.getBoolean("EnablePostProcessConstantGrading", POST_PROCESSING_CATEGORY, false,
                "Opt-in compact composition optimization: compiles immutable colour-grading inputs into each linked shader. Retains the grading operations, bloom shape, resolution and per-frame refresh. Replaces only the affected program when dimension, configuration or photo-mode settings change; does no per-frame source generation. Driver constant folding can change rare rounded output channels. False retains uniform inputs. Does not change the reference non-compact pipeline.");
        enablePostProcessLinearGrading = config.getBoolean("EnablePostProcessLinearGrading", POST_PROCESSING_CATEGORY, true,
                "Precomputes the linear colour transforms and shadow-mask constants when vibrancy is inactive. Retains the configured gamma, brightness, contrast, exposure, saturation, luminosity, RGB multipliers and shadow protection; only floating-point reassociation can change rare rounded output channels. Active vibrancy uses the existing grading path. False retains the sequential shader transforms. Does not change bloom resolution, filter, strength or refresh rate.");
        enablePostProcessOptimizedTransfers = config.getBoolean("EnablePostProcessOptimizedTransfers", POST_PROCESSING_CATEGORY, true,
                "Optimizes compact composition on every frame: folds bloom strength into the existing colour conversion and precomputes more shadow-mask arithmetic. With EnablePostProcessFastGamma, eligible grading settings use a cubic whose amplified error bound is below one 8-bit RGB level; other settings retain the previous gamma path. Retains bloom shape, strength, resolution, filter and refresh rate. False retains the previous transfer calculations.");
        enablePostProcessDirectPresentation = config.getBoolean("EnablePostProcessDirectPresentation", POST_PROCESSING_CATEGORY, false,
                "Opt-in Angelica compact-renderer optimization: presents the combined effects directly to the window before the hand/HUD, and skips only the later redundant presentation draw while retaining Angelica's state handling. Retains the RiftFlux world scene target unless EnablePostProcessDirectSceneBorrowing is enabled. Keeps normal screenshot capture on the visible window. Requires Angelica, a matching full-size main framebuffer, non-stereo rendering and no vanilla/Iris shader group; otherwise uses the existing renderer. Requires restart and in-game validation; false retains the existing presentation route.");
        enableRenderResolution = config.getBoolean("EnableRenderResolution", RENDER_RESOLUTION_CATEGORY, false,
                "Render the world (terrain, entities, held item and every post-processing effect) at a lower internal resolution, "
                        + "then upscale it to the window (see RenderResolutionScaling). The window size, HUD and menus stay at "
                        + "full resolution. Raises FPS and gives a retro look. Not applied while a shader pack is active or when the "
                        + "window is already no larger than the render resolution. false = render at the window size. Requires restart.");
        renderResolutionWidth = config.getInt("RenderResolutionWidth", RENDER_RESOLUTION_CATEGORY, 1280, 16, 16384,
                "Maximum internal render width in pixels. The window's aspect ratio is kept: the world is scaled down until it "
                        + "fits within RenderResolutionWidth x RenderResolutionHeight.");
        renderResolutionHeight = config.getInt("RenderResolutionHeight", RENDER_RESOLUTION_CATEGORY, 720, 16, 16384,
                "Maximum internal render height in pixels. See RenderResolutionWidth.");
        String scaling = config.getString("RenderResolutionScaling", RENDER_RESOLUTION_CATEGORY, "integer",
                "How the reduced world image is scaled to the window. integer = whole-number pixel scale (2x, 3x, ...) "
                        + "closest to RenderResolutionWidth x RenderResolutionHeight, so every pixel is the same size and "
                        + "nothing shimmers; the actual resolution can differ from the configured one (a 1920x1080 window "
                        + "renders at 960x540, 2560x1440 at 1280x720). nearest = exactly the configured size with sharp "
                        + "pixels; at non-whole scales pixels have uneven sizes and shimmer while moving. linear = exactly "
                        + "the configured size, smoothly filtered (soft, no shimmer).",
                new String[] {"integer", "nearest", "linear"}).trim();
        renderResolutionScaling = "linear".equalsIgnoreCase(scaling) ? 2 : "nearest".equalsIgnoreCase(scaling) ? 1 : 0;
        postProcessBenchmarkWorld = config.getString("PostProcessBenchmarkWorld", POST_PROCESSING_CATEGORY, "",
                "Diagnostic only, stage 4: exact existing singleplayer save-folder name to open automatically from the main menu. Empty waits for manual world selection. Never creates a world. Used once per launch; no effect during normal rendering.").trim();
        enablePostProcessWorldBloomCache = config.getBoolean(
                "EnablePostProcessWorldBloomCache",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, world bloom precomputes its full-resolution bright pass once per pixel and reuses it for blur samples. Falls back to direct bloom if framebuffer caching is unavailable."
        );
        enablePostProcessCelestialBloomCache = config.getBoolean(
                "EnablePostProcessCelestialBloomCache",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, celestial bloom precomputes its full-resolution bright pass once per pixel and reuses it for blur samples. Falls back to direct bloom if framebuffer caching is unavailable."
        );
        postProcessCelestialBloomAfterAtmosphere = config.getBoolean(
                "PostProcessCelestialBloomAfterAtmosphere",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, applies celestial bloom after sky, clouds, and fog render, but limits bloom sources and receivers to far-distance pixels so nearby terrain and lights keep their normal appearance."
        );
        enablePostProcessCelestialAtmosphereMask = config.getBoolean(
                "EnablePostProcessCelestialAtmosphereMask",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, uses the captured sky color and radial fog-aware mask for deferred celestial bloom. At geometry depth, celestial bloom uses only sky background color, even when this mask is off."
        );
        enablePostProcessAngelicaSkyCapture = config.getBoolean(
                "EnablePostProcessAngelicaSkyCapture", POST_PROCESSING_CATEGORY, false,
                "WIP: captures the celestial sky in a second colour attachment while Angelica draws it, avoiding the later sky image copy. Retains bloom, mask, resolution and grading. Requires a compatible Angelica fixed-function renderer; custom provider skies, shader packs, photo mode and unsupported paths use ordinary capture. Multi-layer resource-pack skies (MCPatcher) write every layer twice and measured slower than the ordinary copy. Disabled by default; restart required."
        );
        postProcessExperimentalPerformanceMode = config.getInt(
                "PostProcessExperimentalPerformanceMode", POST_PROCESSING_CATEGORY, 0, 0, 2,
                "WIP performance test mode. 0 retains your configured renderer. 1 tests full-resolution world/atmosphere pass fusion on supported Angelica paths, allowing small RGB rounding differences. 2 tests quarter-resolution five-tap bloom and bounded fast gamma while retaining the atmosphere mask; entities may bloom instead of requiring exclusion depth captures. Mode 2 changes fine glow detail and takes precedence over the compact pipeline. Unsupported fusion paths use the ordinary renderer. Photo mode always uses your normal settings. Does not rewrite individual settings; 0 restores them."
        );
        enablePostProcessSharedDrawScope = config.getBoolean(
                "EnablePostProcessSharedDrawScope", POST_PROCESSING_CATEGORY, true,
                "Shares graphics attribute setup across consecutive owned bloom extraction and composition draws. Preserves the mask, filter, colour precision and ordering. Final window presentation retains its separate scope so window draw-buffer state is restored correctly."
        );
        enablePostProcessNeutralCelestialDiscard = config.getBoolean(
                "EnablePostProcessNeutralCelestialDiscard", POST_PROCESSING_CATEGORY, true,
                "Skips framebuffer writes for exactly zero celestial-bloom contributions only after the immediately preceding owned world-bloom draw has established the same pixels' alpha. Preserves the atmosphere mask, filter, faint emission, hand opacity and colour precision. Uses Angelica's tracked logic-operation state; other renderers retain ordinary writes. Does not skip game frames or reuse old bloom."
        );
        postProcessCelestialAtmosphereMaskAllDay = config.getBoolean(
                "PostProcessCelestialAtmosphereMaskAllDay",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, the deferred celestial atmosphere mask stays enabled whenever celestial bloom runs, without checking world time. If false, its start and end ticks control when it is active."
        );
        postProcessBloomCacheHighPrecision = config.getBoolean(
                "PostProcessBloomCacheHighPrecision",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, bloom caches prefer a 16-bit-per-channel texture to minimize interpolation and banding differences. Automatically falls back to RGBA8 if unsupported."
        );
        postProcessBloomPixelCenterFastPath = config.getBoolean(
                "PostProcessBloomPixelCenterFastPath",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, matching-resolution bloom caches extract each source pixel once instead of interpolating four bright-pass samples. "
                        + "Only applies when cache and source dimensions match; downsampled caches keep the existing interpolation. "
                        + "Intended to preserve bloom appearance, but small floating-point differences may be visible. Disable to compare with the original path."
        );
        postProcessBloomFiveTapFilter = config.getBoolean(
                "PostProcessBloomFiveTapFilter",
                POST_PROCESSING_CATEGORY,
                false,
                "If true, uses five bloom filter samples instead of thirteen, preserving total weight and spatial variance. "
                        + "Keeps the same bright-pass thresholds, depth exclusions and atmosphere masks, but changes the halo shape. "
                        + "False retains the original filter. Supports live changes through post-processing config hot-swap."
        );
        postProcessEntityBloomDepthMask = config.getBoolean(
                "PostProcessEntityBloomDepthMask",
                POST_PROCESSING_CATEGORY,
                true,
                "Precompute entity-only bloom exclusion depths using the persistent world depth texture. "
                        + "Removes after-entity depth copies and halves exclusion texture reads while preserving later occluders. "
                        + "Requires the persistent render target and renderable R32F textures; otherwise uses the original snapshots. "
                        + "Set false to compare with the original entity bloom exclusion path. "
                        + "This selects the exclusion implementation; DisableEntityBloom controls whether exclusion is enabled."
        );
        postProcessBloomCacheUsePackedFormat = config.getBoolean(
                "PostProcessBloomCacheUsePackedFormat",
                POST_PROCESSING_CATEGORY,
                false,
                "If true, bloom caches use RGB10_A2 to halve cache memory and bandwidth versus RGBA16. This may slightly change bloom appearance on some GPUs. Takes precedence over PostProcessBloomCacheHighPrecision and falls back automatically if unsupported."
        );
        postProcessBloomCacheUseFloatFormat = config.getBoolean(
                "PostProcessBloomCacheUseFloatFormat", POST_PROCESSING_CATEGORY, false,
                "Use R11F_G11F_B10F bloom caches to halve memory and bandwidth versus RGBA16. "
                        + "Retains the resolution, filter and masks, with small floating-point rounding differences. "
                        + "Takes precedence over PostProcessBloomCacheUsePackedFormat and PostProcessBloomCacheHighPrecision. "
                        + "Unsupported contexts retain the configured packed or high-precision format."
        );
        enablePostProcessAdditiveComposition = config.getBoolean(
                "EnablePostProcessAdditiveComposition", POST_PROCESSING_CATEGORY, true,
                "Add cached bloom directly into an owned colour target when no colour grading is required. "
                        + "Preserves the bloom filter, strength and masks while avoiding a scene-texture read and colour-target swap. "
                        + "Disable to compare with the original composition path."
        );
        enablePostProcessElideEmptyCelestialComposition = config.getBoolean(
                "EnablePostProcessElideEmptyCelestialComposition", POST_PROCESSING_CATEGORY, true,
                "Skip an empty celestial composition immediately after world bloom already performed the same alpha write. "
                        + "Uses Angelica's tracked logic-op state; other renderer paths retain the ordinary composition. "
                        + "Preserves active celestial bloom and does not reuse pixels across frames."
        );
        enablePostProcessPrunedShaderResources = config.getBoolean(
                "EnablePostProcessPrunedShaderResources", POST_PROCESSING_CATEGORY, true,
                "Generate pass-specific shader functions and resources so Vulkan does not bind unreachable samplers or upload unused uniforms. Preserves shader calculations and bloom quality."
        );
        enablePostProcessPersistentRenderTarget = config.getBoolean(
                "EnablePostProcessPersistentRenderTarget",
                POST_PROCESSING_CATEGORY,
                true,
                "If true, renders the 3D scene directly into persistent color/depth textures and ping-pongs post processing without framebuffer copies. Automatically falls back to the copy renderer when incompatible."
        );
        postProcessBloomAffectsHeldItem = config.getBoolean(
                "PostProcessBloomAffectsHeldItem",
                POST_PROCESSING_CATEGORY,
                false,
                "If true, bloom is applied after first-person hand and held item rendering. If false, bloom is applied before the hand renders so held items do not glow."
        );
        postProcessCelestialBloomStrengthPercent = config.getFloat(
                "PostProcessCelestialBloomStrengthPercent",
                POST_PROCESSING_CATEGORY,
                66.0F,
                0.0F,
                800.0F,
                "Extra bloom strength for bright non-blue sky objects like the sun, moon, and stars. This sky-only pass is separate from normal world bloom."
        );
        postProcessCelestialBloomThreshold = config.getFloat(
                "PostProcessCelestialBloomThreshold",
                POST_PROCESSING_CATEGORY,
                0.0F,
                0.0F,
                100.0F,
                "Sky bloom inclusion, in percent. 0 blooms only small star-like points; higher values gradually include broader bright sun, moon, and sky pixels."
        );
        postProcessCelestialBloomRadiusPixels = config.getFloat(
                "PostProcessCelestialBloomRadiusPixels",
                POST_PROCESSING_CATEGORY,
                2.5F,
                0.25F,
                32.0F,
                "Approximate sky-only bloom radius in screen pixels for sun, moon, and stars. Separate from normal world bloom radius."
        );
        postProcessCelestialBloomStartTime = config.getInt(
                "PostProcessCelestialBloomStartTime",
                POST_PROCESSING_CATEGORY,
                12500,
                0,
                23999,
                "World time tick when the star-bloom schedule starts. PostProcessCelestialBloomFadeInTicks controls its fade-in. Equal start and end times disable this time gate; star visibility still applies. Other celestial emission also depends on its threshold."
        );
        postProcessCelestialBloomEndTime = config.getInt(
                "PostProcessCelestialBloomEndTime",
                POST_PROCESSING_CATEGORY,
                21500,
                0,
                23999,
                "World time tick when the star-bloom schedule ends. Its fade-out begins PostProcessCelestialBloomFadeOutTicks earlier, limited to half the active window. Equal start and end times disable this time gate; a window may wrap past midnight."
        );
        postProcessCelestialBloomFadeInTicks = config.getInt(
                "PostProcessCelestialBloomFadeInTicks",
                POST_PROCESSING_CATEGORY,
                1500,
                0,
                24000,
                "Star-bloom fade-in duration in world ticks, limited to half the active window. 0 switches on immediately at the start. Equal start and end times bypass both fades."
        );
        postProcessCelestialBloomFadeOutTicks = config.getInt(
                "PostProcessCelestialBloomFadeOutTicks",
                POST_PROCESSING_CATEGORY,
                1500,
                0,
                24000,
                "Star-bloom fade-out duration in world ticks, limited to half the active window. 0 switches off immediately after the end. For an end of 22000 and a fade beginning at 20000, use 2000. Equal start and end times bypass both fades."
        );
        postProcessCelestialAtmosphereMaskStartTime = config.getInt(
                "PostProcessCelestialAtmosphereMaskStartTime",
                POST_PROCESSING_CATEGORY,
                0,
                0,
                23999,
                "World time tick when the deferred celestial atmosphere mask becomes active if PostProcessCelestialAtmosphereMaskAllDay is false. Equal start and end times keep it active all day."
        );
        postProcessCelestialAtmosphereMaskEndTime = config.getInt(
                "PostProcessCelestialAtmosphereMaskEndTime",
                POST_PROCESSING_CATEGORY,
                0,
                0,
                23999,
                "World time tick when the deferred celestial atmosphere mask stops if PostProcessCelestialAtmosphereMaskAllDay is false. A window can wrap past midnight."
        );
        postProcessMultipliedExposureStartTime = config.getInt(
                "PostProcessMultipliedExposureStartTime",
                POST_PROCESSING_CATEGORY,
                12500,
                0,
                23999,
                "World time tick when the intentional multiplied celestial exposure starts. No additional celestial pass is applied before this time unless the window wraps past midnight."
        );
        postProcessMultipliedExposureEndTime = config.getInt(
                "PostProcessMultipliedExposureEndTime",
                POST_PROCESSING_CATEGORY,
                21500,
                0,
                23999,
                "World time tick when the intentional multiplied celestial exposure ends. No additional celestial pass is applied after this time unless the window wraps past midnight."
        );
        postProcessGlobalSettings = PostProcessDimensionSettings.fromGlobal();
        postProcessDimensionOverrides = PostProcessDimensionSettings.parse(config.getStringList(
                "PostProcessDimensionOverrides",
                POST_PROCESSING_CATEGORY,
                new String[0],
                "Per-dimension post-processing overrides. Format: dimensionId|key=value|key=value. Unlisted keys inherit global values. "
                        + "Supported keys: enabled, bloomAffectsHeldItem, gamma, brightness, contrast, exposure, saturation, vibrancy, luminosity, "
                        + "red, green, blue, shadowProtection, bloomStrength, bloomThreshold, bloomRadius, bloomResolution, "
                        + "celestialBloomStrength, celestialBloomThreshold, celestialBloomRadius. "
                        + "Example: 4|exposure=-0.35|brightness=-0.10|bloomStrength=20. "
                        + "Use PostProcessDimensionBlacklist for a hard per-dimension off switch; blacklist takes precedence."
        ), postProcessGlobalSettings);

        deathRespawnDelaySeconds = config.getInt(
                "DeathRespawnDelaySeconds",
                "client",
                12,
                0,
                120,
                "Delay in seconds before the Respawn button can be clicked after dying. Set to 0 to disable."
        );

        allowChatOnDeathScreen = config.getBoolean(
                "AllowChatOnDeathScreen",
                "client",
                true,
                "If true, pressing chat/command keys on the death screen opens chat so you can type before respawning."
        );

        allowChatOnPauseScreen = config.getBoolean(
                "AllowChatOnPauseScreen",
                "client",
                true,
                "If true, pressing chat/command keys on the pause screen opens chat without leaving the pause menu."
        );

        returnToGameOnE = config.getBoolean(
                "ReturnToGameOnE",
                "client",
                true,
                "If true, pressing E on the pause screen returns to the game. Requires restart."
        );

        enableBetaLeavesLook = config.getBoolean(
                "EnableBetaLeavesLook",
                "client",
                true,
                "If true, uses beta-style leaf interior shading while keeping normal leaf shadows below trees. Requires restart."
        );

        enableBeta18SwampColors = config.getBoolean(
                "EnableBeta18SwampColors",
                "client",
                true,
                "If true, swamp grass and foliage use their Minecraft Beta 1.8 colors. Requires restart."
        );

        enableBeta18SwampWaterColor = config.getBoolean(
                "EnableBeta18SwampWaterColor",
                "client",
                true,
                "If true, swamp water uses its Minecraft Beta 1.8 color. Requires restart."
        );

        enableChatBubblesModule = config.getBoolean(
                "EnableChatBubblesModule",
                "chatbubbles",
                true,
                "If true, renders chat bubbles above players when their chat messages can be parsed."
        );
        chatBubblesShowOwnMessages = config.getBoolean(
                "ChatBubblesShowOwnMessages",
                "chatbubbles",
                true,
                "If true, your own parsed chat messages can render above your own head in third-person, including in singleplayer."
        );
        chatBubblesShowBackground = config.getBoolean(
                "ChatBubblesShowBackground",
                "chatbubbles",
                false,
                "If true, chat bubbles render their speech-bubble background and tail behind the text."
        );
        chatBubblesRenderInPhotoMode = config.getBoolean(
                "ChatBubblesRenderInPhotoMode",
                "chatbubbles",
                true,
                "If true, chat bubbles are rendered while isometric photo mode is active."
        );
        String chatBubblesOwnBubbleColorRaw = config.getString(
                "ChatBubblesOwnBubbleColor",
                "chatbubbles",
                "",
                "Optional custom color for your own player's chat bubble. Leave blank or set to AUTO to use local gold for yourself and UUID-based colors for others. Accepts #RRGGBB, 0xRRGGBB, or named colors; custom values are advertised to the server so other RiftFlux clients can see them."
        );
        String chatBubblesOwnBubbleColorValue =
                chatBubblesOwnBubbleColorRaw == null ? "" : chatBubblesOwnBubbleColorRaw.trim();
        chatBubblesUseCustomOwnBubbleColor =
                !chatBubblesOwnBubbleColorValue.isEmpty()
                        && !"AUTO".equalsIgnoreCase(chatBubblesOwnBubbleColorValue);
        chatBubblesOwnBubbleColor = parseRgbColor(
                chatBubblesUseCustomOwnBubbleColor ? chatBubblesOwnBubbleColorValue : null,
                0xFFD700
        );
        String chatBubblesOwnTextColorRaw = config.getString(
                "ChatBubblesOwnTextColor",
                "chatbubbles",
                "AUTO",
                "Optional custom color for your own player's chat bubble text. Leave blank or set to AUTO for the default white text, or UUID-random text if ChatBubblesRandomizeTextColorByUuid is enabled. Accepts #RRGGBB, 0xRRGGBB, or named colors; custom values are advertised to the server so other RiftFlux clients can see them."
        );
        String chatBubblesOwnTextColorValue =
                chatBubblesOwnTextColorRaw == null ? "" : chatBubblesOwnTextColorRaw.trim();
        chatBubblesUseCustomOwnTextColor =
                !chatBubblesOwnTextColorValue.isEmpty()
                        && !"AUTO".equalsIgnoreCase(chatBubblesOwnTextColorValue);
        chatBubblesOwnTextColor = parseRgbColor(
                chatBubblesUseCustomOwnTextColor ? chatBubblesOwnTextColorValue : null,
                0xFFFFFF
        );
        chatBubblesRandomizeTextColorByUuid = config.getBoolean(
                "ChatBubblesRandomizeTextColorByUuid",
                "chatbubbles",
                false,
                "If true, chat bubble text uses a stable UUID-based random color for players who have not set their own synced text color."
        );
        chatBubblesMessageGap = config.getInt(
                "ChatBubblesMessageGap",
                "chatbubbles",
                CHAT_BUBBLES_MESSAGE_GAP_DEFAULT,
                CHAT_BUBBLES_MESSAGE_GAP_MIN,
                CHAT_BUBBLES_MESSAGE_GAP_MAX,
                CHAT_BUBBLES_MESSAGE_GAP_COMMENT
        );
        chatBubblesBlackTextBackground = config.getBoolean(
                "ChatBubblesBlackTextBackground",
                "chatbubbles",
                false,
                "If true, draws a solid black bar behind each chat bubble text line."
        );
        chatBubblesBlackTextBackgroundOpacity = clampChatBubblesBlackTextBackgroundOpacity(config.getFloat(
                "ChatBubblesBlackTextBackgroundOpacity",
                "chatbubbles",
                CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_DEFAULT,
                CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MIN,
                CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MAX,
                CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_COMMENT
        ));

        chatBubblesTextScale = clampChatBubblesTextScale(config.getFloat(
                "ChatBubblesTextScale",
                "chatbubbles",
                CHAT_BUBBLES_TEXT_SCALE_DEFAULT,
                CHAT_BUBBLES_TEXT_SCALE_MIN,
                CHAT_BUBBLES_TEXT_SCALE_MAX,
                CHAT_BUBBLES_TEXT_SCALE_COMMENT
        ));

        chatBubblesMessageLifetimeSeconds = config.getInt(
                "ChatBubblesMessageLifetimeSeconds",
                "chatbubbles",
                12,
                1,
                120,
                "How long chat bubbles remain visible, in seconds."
        );

        chatBubblesMaxLineLength = config.getInt(
                "ChatBubblesMaxLineLength",
                "chatbubbles",
                30,
                8,
                120,
                "Maximum approximate characters per rendered chat bubble line before wrapping."
        );

        enableChatSelectionCopy = config.getBoolean(
                "EnableChatSelectionCopy",
                "client",
                true,
                "Allow click-drag selection in chat and copy the exact visible text, including clickable command output."
        );

        renderBackhandSlot = config.getBoolean(
                "RenderBackhandSlot",
                "client",
                true,
                "Render the Backhand offhand slot background in supported inventory screens. "
                        + "Disabling this only hides the slot background; the slot remains usable."
        );

        backhandSurvivalSlotMoveUpOnePixel = config.getBoolean(
                "MoveSurvivalSlotUpOnePixel",
                "backhand",
                true,
                "Move the Backhand offhand slot up by one pixel in the survival inventory container."
        );

        hideNormalInventoryCraftingText = config.getBoolean(
                "HideNormalInventoryCraftingText",
                "client",
                true,
                "Hide the Crafting label in the normal player inventory, including Satchels' replacement GUI."
        );

        inventoryShortcutsHotSwap = config.getBoolean(
                "EnableHotSwap",
                "Inventory Shortcuts",
                false,
                "Reload inventory shortcut enable and position values while the game is running."
        );
        inventoryPhotoModeIconEnabled = config.getBoolean(
                "PhotoModeIconEnabled",
                "Inventory Shortcuts",
                true,
                "Show the Photo Mode shortcut icon in the player inventory."
        );
        inventoryPhotoModeIconX = config.getInt(
                "PhotoModeIconX",
                "Inventory Shortcuts",
                -26,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Photo Mode icon X offset from the middle of the screen."
        );
        inventoryPhotoModeIconY = config.getInt(
                "PhotoModeIconY",
                "Inventory Shortcuts",
                -8,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Photo Mode icon Y offset from the middle of the screen."
        );
        inventoryPhotoModeTextX = config.getInt(
                "PhotoModeTextX",
                "Inventory Shortcuts",
                4,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Photo Mode hover text X offset from the icon's top-left corner."
        );
        inventoryPhotoModeTextY = config.getInt(
                "PhotoModeTextY",
                "Inventory Shortcuts",
                -56,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Photo Mode hover text Y offset from the icon's top-left corner."
        );
        inventoryGokiStatsIconEnabled = config.getBoolean(
                "GokiStatsIconEnabled",
                "Inventory Shortcuts",
                true,
                "Show the Goki Stats shortcut icon in the player inventory."
        );
        inventoryGokiStatsIconX = config.getInt(
                "GokiStatsIconX",
                "Inventory Shortcuts",
                -8,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Goki Stats icon X offset from the middle of the screen."
        );
        inventoryGokiStatsIconY = config.getInt(
                "GokiStatsIconY",
                "Inventory Shortcuts",
                -8,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Goki Stats icon Y offset from the middle of the screen."
        );
        inventoryGokiStatsTextX = config.getInt(
                "GokiStatsTextX",
                "Inventory Shortcuts",
                4,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Goki Stats hover text X offset from the icon's top-left corner."
        );
        inventoryGokiStatsTextY = config.getInt(
                "GokiStatsTextY",
                "Inventory Shortcuts",
                -56,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Goki Stats hover text Y offset from the icon's top-left corner."
        );
        inventoryLevelUpIconEnabled = config.getBoolean(
                "LevelUpIconEnabled",
                "Inventory Shortcuts",
                true,
                "Show the Level Up shortcut icon in the player inventory."
        );
        inventoryLevelUpIconX = config.getInt(
                "LevelUpIconX",
                "Inventory Shortcuts",
                10,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Level Up icon X offset from the middle of the screen."
        );
        inventoryLevelUpIconY = config.getInt(
                "LevelUpIconY",
                "Inventory Shortcuts",
                -8,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Level Up icon Y offset from the middle of the screen."
        );
        inventoryLevelUpTextX = config.getInt(
                "LevelUpTextX",
                "Inventory Shortcuts",
                4,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Level Up hover text X offset from the icon's top-left corner."
        );
        inventoryLevelUpTextY = config.getInt(
                "LevelUpTextY",
                "Inventory Shortcuts",
                -56,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Level Up hover text Y offset from the icon's top-left corner."
        );
        inventoryWaypointsIconEnabled = config.getBoolean(
                "WaypointsIconEnabled",
                "Inventory Shortcuts",
                true,
                "Show the Xaero's Minimap Waypoints shortcut icon in the player inventory when Xaero's Minimap is installed."
        );
        inventoryWaypointsIconX = config.getInt(
                "WaypointsIconX",
                "Inventory Shortcuts",
                28,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Waypoints icon X offset from the middle of the screen."
        );
        inventoryWaypointsIconY = config.getInt(
                "WaypointsIconY",
                "Inventory Shortcuts",
                -8,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Waypoints icon Y offset from the middle of the screen."
        );
        inventoryWaypointsTextX = config.getInt(
                "WaypointsTextX",
                "Inventory Shortcuts",
                4,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Waypoints hover text X offset from the icon's top-left corner."
        );
        inventoryWaypointsTextY = config.getInt(
                "WaypointsTextY",
                "Inventory Shortcuts",
                -56,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Waypoints hover text Y offset from the icon's top-left corner."
        );
        inventoryHatsIconEnabled = config.getBoolean(
                "HatsIconEnabled",
                "Inventory Shortcuts",
                true,
                "Show the Hats shortcut icon in the player inventory when the Hats mod is installed."
        );
        inventoryHatsIconX = config.getInt(
                "HatsIconX",
                "Inventory Shortcuts",
                46,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Hats icon X offset from the middle of the screen."
        );
        inventoryHatsIconY = config.getInt(
                "HatsIconY",
                "Inventory Shortcuts",
                -8,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Hats icon Y offset from the middle of the screen."
        );
        inventoryHatsTextX = config.getInt(
                "HatsTextX",
                "Inventory Shortcuts",
                4,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Hats hover text X offset from the icon's top-left corner."
        );
        inventoryHatsTextY = config.getInt(
                "HatsTextY",
                "Inventory Shortcuts",
                -56,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Hats hover text Y offset from the icon's top-left corner."
        );
        inventoryPetRosterIconEnabled = config.getBoolean(
                "PetRosterIconEnabled",
                "Inventory Shortcuts",
                true,
                "Show the Pet Roster book icon in the player inventory."
        );
        inventoryPetRosterIconHideWhenEmpty = config.getBoolean(
                "HidePetRosterIconWhenNoPets",
                "Inventory Shortcuts",
                true,
                "Hide the Pet Roster book icon when the player has no living pets."
        );
        inventoryPetRosterIconX = config.getInt(
                "PetRosterIconX",
                "Inventory Shortcuts",
                51,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Pet Roster icon X offset from the middle of the screen."
        );
        inventoryPetRosterIconY = config.getInt(
                "PetRosterIconY",
                "Inventory Shortcuts",
                -78,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Pet Roster icon Y offset from the middle of the screen."
        );
        inventoryPetRosterIconScale = config.getFloat(
                "PetRosterIconScale",
                "Inventory Shortcuts",
                1.0F,
                0.25F,
                4.0F,
                "Size multiplier for the Pet Roster book icon in the inventory. The icon grows from its top-left corner (PetRosterIconX/Y)."
        );
        inventoryPetRosterTextX = config.getInt(
                "PetRosterTextX",
                "Inventory Shortcuts",
                4,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Pet Roster hover text X offset from the icon's top-left corner."
        );
        inventoryPetRosterTextY = config.getInt(
                "PetRosterTextY",
                "Inventory Shortcuts",
                -56,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Pet Roster hover text Y offset from the icon's top-left corner."
        );

        enableFreelook = config.getBoolean(
                "EnableFreelook",
                FREELOOK_CATEGORY,
                true,
                "Master toggle for freelook. In third person, holding the Freelook key (default Left Alt) orbits the camera around the player without turning the player. When false, the keybind is not registered and the mixin is not loaded."
        );

        freelookHideCrosshair = config.getBoolean(
                "FreelookHideCrosshair",
                FREELOOK_CATEGORY,
                true,
                "If true, the crosshair is hidden while freelook is active."
        );

        enableIsometricPhotoMode = config.getBoolean(
                "EnableIsometricPhotoMode",
                ISOMETRIC_PHOTO_MODE_CATEGORY,
                true,
                "Master toggle for the isometric photo mode feature and its keybind/mixins."
        );

        isometricPhotoModeEscapeExits = config.getBoolean(
                "IsometricPhotoModeEscapeExits",
                ISOMETRIC_PHOTO_MODE_CATEGORY,
                true,
                "If true, pressing Escape while photo mode is active exits photo mode instead of opening the pause menu."
        );

        isometricPhotoModeAllowZoomThroughBlocks = config.getBoolean(
                "IsometricPhotoModeAllowZoomThroughBlocks",
                ISOMETRIC_PHOTO_MODE_CATEGORY,
                false,
                "Use extra zoom input to remove foreground terrain without changing isometric photo mode framing. [WIP]"
        );

        isometricPhotoModeMaxZoomOut = config.getFloat(
                "IsometricPhotoModeMaxZoomOut",
                ISOMETRIC_PHOTO_MODE_CATEGORY,
                256.0F,
                4.0F,
                4096.0F,
                "Maximum orthographic view height allowed when zooming out in isometric photo mode."
        );

        isometricPhotoModeHoldRotateDegreesPerTick = config.getFloat(
                "IsometricPhotoModeHoldRotateDegreesPerTick",
                ISOMETRIC_PHOTO_MODE_CATEGORY,
                3.3F,
                0.05F,
                10.0F,
                "Continuous horizontal orbit speed in isometric photo mode while holding left/right, in degrees per client tick."
        );

        isometricPhotoModeHideNetherNetherrackAndBedrock = config.getBoolean(
                "IsometricPhotoModeHideNetherNetherrackAndBedrock",
                ISOMETRIC_PHOTO_MODE_CATEGORY,
                true,
                "If true, netherrack and bedrock are hidden while isometric photo mode is active in the Nether."
        );

        enableWorldTooltips = config.getBoolean(
                "EnableWorldTooltips",
                "client",
                true,
                "Render hovered item tooltips directly in the world."
        );

        worldTooltipsExpandedSearch = config.getBoolean(
                "WorldTooltipsExpandedSearch",
                "client",
                true,
                "If true, world item tooltips use expanded entity hitboxes and hover radii. If false, they use direct entity-ray targeting with WorldTooltipsDirectHitPadding."
        );

        double worldTooltipsQueryPaddingRaw = config.get(
                "client",
                "WorldTooltipsQueryPadding",
                0.25D,
                "Extra padding around the world-tooltip ray query used to collect candidate dropped items. Does not change item hitbox size; higher values inspect more nearby entities."
        ).getDouble(0.25D);
        worldTooltipsQueryPadding = worldTooltipsQueryPaddingRaw >= 0.0D
                && !Double.isNaN(worldTooltipsQueryPaddingRaw)
                && !Double.isInfinite(worldTooltipsQueryPaddingRaw)
                ? worldTooltipsQueryPaddingRaw
                : 0.25D;

        double worldTooltipsDirectHitPaddingRaw = config.get(
                "client",
                "WorldTooltipsDirectHitPadding",
                0.25D,
                "Extra padding around dropped-item hitboxes when WorldTooltipsExpandedSearch is false. Does not change expanded-search behavior."
        ).getDouble(0.25D);
        worldTooltipsDirectHitPadding = worldTooltipsDirectHitPaddingRaw >= 0.0D
                && !Double.isNaN(worldTooltipsDirectHitPaddingRaw)
                && !Double.isInfinite(worldTooltipsDirectHitPaddingRaw)
                ? worldTooltipsDirectHitPaddingRaw
                : 0.25D;

        worldTooltipsHideModName = config.getBoolean(
                "WorldTooltipsHideModName",
                "client",
                true,
                "Hide mod names on world item tooltips."
        );

        worldTooltipsMaxDistance = config.getInt(
                "WorldTooltipsMaxDistance",
                "client",
                5,
                2,
                64,
                "Maximum distance in blocks where world item tooltips can be shown."
        );

        worldTooltipsOverrideOutline = config.getBoolean(
                "WorldTooltipsOverrideOutline",
                "client",
                false,
                "If true, world item tooltips use WorldTooltipsOutlineColor instead of item rarity colors."
        );

        worldTooltipsTransparency = config.getFloat(
                "WorldTooltipsTransparency",
                "client",
                0.0F,
                0.0F,
                1.0F,
                "Opacity for world item tooltips. 0.0 is fully transparent and 1.0 is fully opaque."
        );

        worldTooltipsVerticalOffset = config.getFloat(
                "WorldTooltipsVerticalOffset",
                "client",
                0.55F,
                -2.0F,
                4.0F,
                "Vertical anchor offset for world item tooltips in blocks. Negative values move the tooltip down; positive values move it up."
        );

        worldTooltipsTextScale = config.getFloat(
                "WorldTooltipsTextScale",
                "client",
                1.0F,
                0.25F,
                4.0F,
                "Scale multiplier for world tooltip text and its background. 1.0 is the default size."
        );

        worldTooltipsHoverRadiusHorizontal = config.get(
                "client",
                "WorldTooltipsHoverRadiusHorizontal",
                0.12D,
                "Extra horizontal hover radius used when aiming at dropped-item world tooltips. Higher values make tooltips easier to trigger."
        ).getDouble(0.12D);

        worldTooltipsHoverRadiusVertical = config.get(
                "client",
                "WorldTooltipsHoverRadiusVertical",
                0.12D,
                "Extra vertical hover radius used when aiming at dropped-item world tooltips. Higher values make tooltips easier to trigger."
        ).getDouble(0.12D);

        String worldTooltipsBackgroundColorRaw = config.getString(
                "WorldTooltipsBackgroundColor",
                "client",
                "0x100010",
                "Background color for world item tooltips. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        String worldTooltipsOutlineColorRaw = config.getString(
                "WorldTooltipsOutlineColor",
                "client",
                "0x5000FF",
                "Outline color for world item tooltips when WorldTooltipsOverrideOutline is enabled. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        worldTooltipsBackgroundColor = parseRgbColor(worldTooltipsBackgroundColorRaw, 0x100010);
        worldTooltipsOutlineColor = parseRgbColor(worldTooltipsOutlineColorRaw, 0x5000FF);

        enableCelestialEventTextures = config.getBoolean(
                "EnableCelestialEventTextures",
                "celestial",
                true,
                "If true, the server can activate the configured sun/moon event textures. Fishing EventRules can target each exact selected texture."
        );

        celestialSunEventChance = config.getFloat(
                "CelestialSunEventChance",
                "celestial",
                0.10F,
                0.0F,
                1.0F,
                "Chance between 0.0 and 1.0 each day for a configured sun event texture to be active."
        );

        celestialSunEventTextures = sanitizeCelestialTextureList(config.getStringList(
                "CelestialSunEventTextures",
                "celestial",
                new String[]{"riftflux:textures/environment/sun_event.png"},
                "Candidate sun textures. One entry is selected deterministically for each event day.\n" +
                        "Format: namespace:path. The exact selected string is the event identity used by fishing EventRules.\n" +
                        "If empty, falls back to CelestialSunEventTexture."
        ));
        config.getCategory("celestial")
                .get("CelestialSunEventTextures")
                .set(celestialSunEventTextures);

        celestialSunEventTexture = config.getString(
                "CelestialSunEventTexture",
                "celestial",
                "riftflux:textures/environment/sun_event.png",
                "Legacy single sun texture for event days. Used only when CelestialSunEventTextures is empty."
        );

        celestialSunEventNames = sanitizeCelestialEventNameList(config.getStringList(
                "CelestialSunEventNames",
                "celestial",
                new String[]{"sunspiked"},
                "Command names for CelestialSunEventTextures. Entries are paired by position with the sun texture list; " +
                        "use /riftflux event <name> (or /rf event <name>) to toggle one event texture. " +
                        "Names may contain letters, numbers, underscores, and hyphens."
        ), celestialEventTextureCount(celestialSunEventTextures, celestialSunEventTexture), "sun_");
        config.getCategory("celestial")
                .get("CelestialSunEventNames")
                .set(celestialSunEventNames);

        celestialMoonEventChance = config.getFloat(
                "CelestialMoonEventChance",
                "celestial",
                0.0F,
                0.0F,
                1.0F,
                "Chance between 0.0 and 1.0 each day for a configured moon event texture to be active."
        );

        celestialMoonEventTextures = sanitizeCelestialTextureList(config.getStringList(
                "CelestialMoonEventTextures",
                "celestial",
                new String[]{"riftflux:textures/environment/moon_event_phases.png"},
                "Candidate moon phase-sheet textures. One entry is selected deterministically for each event day.\n" +
                        "Format: namespace:path. The exact selected string is the event identity used by fishing EventRules.\n" +
                        "Each texture must be a vanilla-style 4x2 phase sheet.\n" +
                        "A default tiled sheet based on the included moon event texture is provided.\n" +
                        "If empty, falls back to CelestialMoonEventTexture."
        ));
        config.getCategory("celestial")
                .get("CelestialMoonEventTextures")
                .set(celestialMoonEventTextures);

        celestialMoonEventTexture = config.getString(
                "CelestialMoonEventTexture",
                "celestial",
                "textures/environment/moon_phases.png",
                "Legacy single moon texture for event days. Used only when CelestialMoonEventTextures is empty."
        );
        celestialMoonEventNames = sanitizeCelestialEventNameList(config.getStringList(
                "CelestialMoonEventNames",
                "celestial",
                new String[]{"moonphases"},
                "Command names for CelestialMoonEventTextures. Entries are paired by position with the moon texture list; " +
                        "use /riftflux event <name> (or /rf event <name>) to toggle one event texture. " +
                        "Names may contain letters, numbers, underscores, and hyphens."
        ), celestialEventTextureCount(celestialMoonEventTextures, celestialMoonEventTexture), "moon_");
        config.getCategory("celestial")
                .get("CelestialMoonEventNames")
                .set(celestialMoonEventNames);
        celestialFullSunriseSunsetTint = config.getBoolean(
                "CelestialFullSunriseSunsetTint",
                "celestial",
                true,
                "If true, sunrise and sunset tint the full sky and fog instead of only the direction you are looking."
        );
        String celestialRainSkyColorRaw = config.getString(
                "CelestialRainSkyColor",
                "celestial",
                "0x2D3C61",
                "Sky color during rain. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialRainSkyColor = parseRgbColor(celestialRainSkyColorRaw, 0x2D3C61);
        String celestialThunderSkyColorRaw = config.getString(
                "CelestialThunderSkyColor",
                "celestial",
                "0x2A2638",
                "Sky color during thunderstorms. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialThunderSkyColor = parseRgbColor(celestialThunderSkyColorRaw, 0x2A2638);
        String celestialNightSkyColorRaw = config.getString(
                "CelestialNightSkyColor",
                "celestial",
                "0x01030C",
                "Sky color during nighttime after sunrise and sunset tint have finished. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialNightSkyColor = parseRgbColor(celestialNightSkyColorRaw, 0x01030C);
        celestialWeatherSkyColorStrengthPercent = config.getFloat(
                "CelestialWeatherSkyColorStrengthPercent",
                "celestial",
                100.0F,
                0.0F,
                100.0F,
                "Strength of the configured rain and thunder sky colors. 0 disables the weather sky tint; 100 fully reaches the configured color at maximum weather strength."
        );
        String celestialRainFogDayColorRaw = config.getString(
                "CelestialRainFogDayColor",
                "celestial",
                "0x2D3C61",
                "Fog color during daytime rain. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialRainFogDayColor = parseRgbColor(celestialRainFogDayColorRaw, 0x2D3C61);
        String celestialRainFogNightColorRaw = config.getString(
                "CelestialRainFogNightColor",
                "celestial",
                "0x2D3C61",
                "Fog color during nighttime rain. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialRainFogNightColor = parseRgbColor(celestialRainFogNightColorRaw, 0x2D3C61);
        String celestialThunderFogDayColorRaw = config.getString(
                "CelestialThunderFogDayColor",
                "celestial",
                "0x2A2638",
                "Fog color during daytime thunderstorms. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialThunderFogDayColor = parseRgbColor(celestialThunderFogDayColorRaw, 0x2A2638);
        String celestialThunderFogNightColorRaw = config.getString(
                "CelestialThunderFogNightColor",
                "celestial",
                "0x2A2638",
                "Fog color during nighttime thunderstorms. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialThunderFogNightColor = parseRgbColor(celestialThunderFogNightColorRaw, 0x2A2638);
        celestialCloudsStayDaytimeWhite = config.getBoolean(
                "CelestialCloudsStayDaytimeWhite",
                "celestial",
                false,
                "If true, clouds keep their normal daytime white base color at sunset and night. Vanilla rain and thunder darkening still applies. Obeys CelestialFogHorizonDimensionWhitelist/Blacklist."
        );
        celestialCloudsStayDaytimeWhiteDuringWeather = config.getBoolean(
                "CelestialCloudsStayDaytimeWhiteDuringWeather",
                "celestial",
                false,
                "If true, CelestialCloudsStayDaytimeWhite also keeps clouds pure white during rain and thunderstorms instead of applying vanilla weather darkening."
        );
        celestialWeatherCloudsUseNightColor = config.getBoolean(
                "CelestialWeatherCloudsUseNightColor",
                "celestial",
                true,
                "If true, rain and thunder clouds use the corresponding nighttime weather cloud colors, including during daytime weather."
        );
        celestialCloudTimeFade = config.getBoolean(
                "CelestialCloudTimeFade",
                "celestial",
                false,
                "If true, clouds fade out and return at the configured world times."
        );
        celestialCloudFadeOutTime = config.getInt(
                "CelestialCloudFadeOutTime",
                "celestial",
                12000,
                0,
                23999,
                "World time tick when clouds begin fading out."
        );
        celestialCloudFadeInTime = config.getInt(
                "CelestialCloudFadeInTime",
                "celestial",
                23000,
                0,
                23999,
                "World time tick when clouds begin fading back in."
        );
        celestialCloudFadeOutDuration = config.getInt(
                "CelestialCloudFadeOutDuration",
                "celestial",
                1000,
                0,
                24000,
                "Number of world ticks clouds take to fade out. 0 makes them disappear immediately."
        );
        celestialCloudFadeInDuration = config.getInt(
                "CelestialCloudFadeInDuration",
                "celestial",
                1000,
                0,
                24000,
                "Number of world ticks clouds take to fade in. 0 makes them reappear immediately."
        );
        celestialCloudMinimumOpacityPercent = config.getFloat(
                "CelestialCloudMinimumOpacityPercent",
                "celestial",
                17.0F,
                0.0F,
                100.0F,
                "Minimum cloud opacity during the period between fading out and fading back in, in percent. The default 1 prevents Angelica from abruptly removing zero-alpha clouds."
        );
        celestialFogMatchesSky = config.getBoolean(
                "CelestialFogMatchesSky",
                "celestial",
                true,
                "If true, normal overworld-style fog starts from the exact final sky tint, including biome, weather, and sunrise/sunset colors, then applies configured fog desaturation and darkness."
        );
        celestialFogPostProcessMatching = config.getBoolean(
                "CelestialFogPostProcessMatching",
                "celestial",
                false,
                "[WIP] Experimental automatic displayed-colour fog matching for CelestialFogMatchesSky. Disabled by default; leave disabled for the atmosphere-mask appearance. Uses the current world sky, time, weather and per-dimension post-processing settings; applies fog desaturation/darkness after the sky transfer. Calculates changed colours on a bounded background worker. When a current result is ready, renders celestial bloom before terrain instead of projecting it through the atmosphere mask. Retains the existing path while preparing or in unsupported compact/preblur/uncached, mist or replacement-sky paths. Does not change underwater/lava or beta-style fog. RGB8/clipping and neighbouring bloom limit exact matches."
        );
        celestialBetaStyleFogBiomeTint = config.getBoolean(
                "CelestialBetaStyleFogBiomeTint",
                "celestial",
                false,
                "If true, overworld fog keeps a desaturated beta-style grey and only tints toward non-default biome sky colors. Takes precedence over CelestialFogMatchesSky."
        );
        celestialBetaStyleFogBiomeTintWeatherEvent = config.getBoolean(
                "CelestialBetaStyleFogBiomeTintWeatherEvent",
                "celestial",
                true,
                "If true, the chance-based fog event can activate during rain and thunderstorms even when CelestialBetaStyleFogBiomeTint itself is disabled. In multiplayer, the server owns this event state."
        );
        celestialFogChanceEventsUseSkyMatchingFog = config.getBoolean(
                "CelestialFogChanceEventsUseSkyMatchingFog",
                "celestial",
                true,
                "If true, the weather/day/night fog chance events use the CelestialFogMatchesSky color style with the day or night fog desaturation percent instead of beta-style biome fog. CelestialBetaStyleFogBiomeTint still forces beta-style fog when enabled."
        );
        celestialBetaStyleFogBiomeTintWeatherEventChancePercent = config.getFloat(
                "CelestialBetaStyleFogBiomeTintWeatherEventChancePercent",
                "celestial",
                30.0F,
                0.0F,
                100.0F,
                "Server-side chance that a rain or thunderstorm starts a fog event. Only used when CelestialBetaStyleFogBiomeTintWeatherEvent is true."
        );
        celestialBetaStyleFogBiomeTintDayEventChancePercent = config.getFloat(
                "CelestialBetaStyleFogBiomeTintDayEventChancePercent",
                "celestial",
                15.0F,
                0.0F,
                100.0F,
                "Server-side chance per Minecraft day that a fog event appears during the daytime without rain. 0 disables random daytime fog events."
        );
        celestialBetaStyleFogBiomeTintNightEventChancePercent = config.getFloat(
                "CelestialBetaStyleFogBiomeTintNightEventChancePercent",
                "celestial",
                15.0F,
                0.0F,
                100.0F,
                "Server-side chance per Minecraft night that a fog event appears during the night without rain. 0 disables random nighttime fog events."
        );
        celestialFallingStarsNightEventChancePercent = config.getFloat(
                "CelestialFallingStarsNightEventChancePercent",
                "celestial",
                0.5F,
                0.0F,
                100.0F,
                "Server-side chance per Minecraft night for a LegendGear falling-star shower. During an active shower, falling stars continue spawning throughout the night. Requires the LegendGear module and a dimension with a sky."
        );
        celestialEventExclusionGroups = config.getStringList(
                "CelestialEventExclusionGroups",
                "celestial",
                new String[0],
                "Groups of events that may not happen at the same time, one comma-separated group per line, for example mist,star_shower or sunspiked,mist,fog. "
                        + "Names: fog, day_fog, night_fog, weather_fog, mist, day_mist, night_mist, star_shower, sun_event, moon_event, "
                        + "or any name from CelestialSunEventNames / CelestialMoonEventNames such as sunspiked. "
                        + "The first active event listed in a group wins and the others are suppressed. Sun and moon events always win their group "
                        + "because clients compute them from the shared seed. Commands (/riftflux event) still force events on. "
                        + "Unknown names are ignored. Empty = all events may overlap."
        );
        celestialFallingStarsAllowMagicPowderConversion = config.getBoolean(
                "CelestialFallingStarsAllowMagicPowderConversion",
                "celestial",
                true,
                "Allow Magic Powder to convert starshower stars into Vortex starmetal lumps."
        );
        celestialFallingStarsGroupMin = config.getInt(
                "CelestialFallingStarsGroupMin",
                "celestial",
                5,
                1,
                15,
                "Minimum number of quiet Stardust stars in each starshower group."
        );
        celestialFallingStarsGroupMax = config.getInt(
                "CelestialFallingStarsGroupMax",
                "celestial",
                15,
                1,
                15,
                "Maximum number of quiet Stardust stars in each starshower group."
        );
        celestialFallingStarsBetweenMinSeconds = config.getFloat(
                "CelestialFallingStarsBetweenMinSeconds",
                "celestial",
                0.3F,
                0.05F,
                60.0F,
                "Minimum seconds between individual stars in one starshower group."
        );
        celestialFallingStarsBetweenMaxSeconds = config.getFloat(
                "CelestialFallingStarsBetweenMaxSeconds",
                "celestial",
                0.6F,
                0.05F,
                60.0F,
                "Maximum seconds between individual stars in one starshower group."
        );
        celestialFallingStarsGroupWaitMinSeconds = config.getFloat(
                "CelestialFallingStarsGroupWaitMinSeconds",
                "celestial",
                3.0F,
                0.0F,
                600.0F,
                "Minimum seconds to wait after a starshower group before starting the next group."
        );
        celestialFallingStarsGroupWaitMaxSeconds = config.getFloat(
                "CelestialFallingStarsGroupWaitMaxSeconds",
                "celestial",
                33.0F,
                0.0F,
                600.0F,
                "Maximum seconds to wait after a starshower group before starting the next group."
        );
        celestialFogHorizonDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "CelestialFogHorizonDimensionWhitelist",
                "celestial",
                new String[]{"0"},
                "Dimension IDs where RiftFlux fog and horizon changes may render. Leave empty to allow every dimension unless blacklisted."
        ));
        celestialFogHorizonDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "CelestialFogHorizonDimensionBlacklist",
                "celestial",
                new String[0],
                "Dimension IDs where RiftFlux fog and horizon changes must not render. Blacklist takes precedence over whitelist."
        ));
        celestialFogChanceEventDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "CelestialFogChanceEventDimensionWhitelist",
                "celestial",
                new String[]{"0"},
                "Dimension IDs where random foggy day, night, and weather events may occur. Leave empty to allow every dimension unless blacklisted."
        ));
        celestialFogChanceEventDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "CelestialFogChanceEventDimensionBlacklist",
                "celestial",
                new String[0],
                "Dimension IDs where random foggy day, night, and weather events must not occur. Blacklist takes precedence over whitelist."
        ));
        celestialBlackNightFog = config.getBoolean(
                "CelestialBlackNightFog",
                "celestial",
                true,
                "If true, night-time fog is forced to CelestialNightFogColor after sunrise and sunset tint have finished. Ignored while CelestialFogMatchesSky or CelestialBetaStyleFogBiomeTint is enabled."
        );
        String celestialNightFogColorRaw = config.getString(
                "CelestialNightFogColor",
                "celestial",
                "0x020817",
                "Night-time fog color used by CelestialBlackNightFog. Accepts #RRGGBB, 0xRRGGBB, or RRGGBB."
        );
        celestialNightFogColor = parseRgbColor(celestialNightFogColorRaw, 0x020817);
        celestialFogDesaturationPercent = config.getFloat(
                "CelestialFogDesaturationPercent",
                "celestial",
                15.0F,
                0.0F,
                100.0F,
                "Desaturates fog colors after the final sky tint for RiftFlux celestial fog modes. 0 disables desaturation."
        );
        celestialNightFogDesaturationPercent = config.getFloat(
                "CelestialNightFogDesaturationPercent",
                "celestial",
                0.0F,
                0.0F,
                100.0F,
                "Separate night-time fog desaturation/brightness lift. 0 keeps night fog black; higher values make night fog less black without changing daytime fog."
        );
        celestialFogDarknessPercent = config.getFloat(
                "CelestialFogDarknessPercent",
                "celestial",
                0.0F,
                0.0F,
                100.0F,
                "Darkens daytime fog by this percentage after the final sky tint and desaturation. 0 leaves fog brightness unchanged; 100 makes fog black."
        );
        celestialNightFogDarknessPercent = config.getFloat(
                "CelestialNightFogDarknessPercent",
                "celestial",
                0.0F,
                0.0F,
                100.0F,
                "Separate nighttime fog darkness. 0 leaves fog brightness unchanged; 100 makes fog black."
        );
        celestialFogDistanceGradient = config.getBoolean(
                "CelestialFogDistanceGradient",
                "celestial",
                false,
                "If true, applies the depth-aware fog colour gradient after world rendering so entities and tile entities are covered by the same distant fog as blocks. [WIP]"
        );
        celestialFogDistanceGradientStrengthPercent = config.getFloat(
                "CelestialFogDistanceGradientStrengthPercent",
                "celestial",
                100.0F,
                0.0F,
                100.0F,
                "How strongly distant fog shifts toward the current sky colour. 100 applies the full colour shift to the fogged portion of far pixels."
        );
        celestialFogDistanceGradientStartPercent = config.getFloat(
                "CelestialFogDistanceGradientStartPercent",
                "celestial",
                30.0F,
                0.0F,
                100.0F,
                "Where the distance colour shift begins, as a percent through the active vanilla fog distance range."
        );
        celestialFogDistanceGradientEndPercent = config.getFloat(
                "CelestialFogDistanceGradientEndPercent",
                "celestial",
                100.0F,
                0.0F,
                100.0F,
                "Where the distance colour shift reaches full strength, as a percent through the active vanilla fog distance range."
        );
        celestialVoidFogStartHeight = config.getInt(
                "CelestialVoidFogStartHeight",
                "celestial",
                28,
                -256,
                512,
                "Approximate Y height where vanilla void fog starts ramping in. Vanilla behavior is about 28."
        );
        celestialVoidParticleStartHeight = config.getInt(
                "CelestialVoidParticleStartHeight",
                "celestial",
                8,
                -256,
                512,
                "Y height below which vanilla void particles can spawn. Vanilla behavior is 8."
        );
        if (celestialMoonEventTextures.length == 1
                && "textures/environment/moon_phases.png".equalsIgnoreCase(celestialMoonEventTextures[0])
                && "textures/environment/moon_phases.png".equalsIgnoreCase(celestialMoonEventTexture)) {
            celestialMoonEventTextures = new String[]{"riftflux:textures/environment/moon_event_phases.png"};
            config.getCategory("celestial")
                    .get("CelestialMoonEventTextures")
                    .set(celestialMoonEventTextures);
        }

        celestialStarColorEvents = config.getBoolean(
                "EnableCelestialStarColorEvents",
                "celestial",
                true,
                "If true, all sky stars receive one deterministic weighted colour per Minecraft night."
        );
        celestialStarColorWeights = config.getStringList(
                "CelestialStarColorWeights",
                "celestial",
                new String[]{"WHITE=85", "RED=9", "8B0000=1", "E0FFFF=5"},
                "Weighted nightly star colours. Format: colour=weight. Colours may be names, RRGGBB, or 0xRRGGBB; weights are positive integers and need not total 100."
        );
        parseCelestialStarColorWeights(celestialStarColorWeights);

        betaStarsEnabled = config.getBoolean(
                "EnableBetaStars",
                "celestial",
                true,
                "If true, replaces vanilla sky stars with larger beta-style stars."
        );
        clipStarsBelowHorizon = config.getBoolean(
                "ClipStarsBelowHorizon",
                "celestial",
                true,
                "If true, clips vanilla and RiftFlux beta-style stars below the world horizon. Works independently of post processing and its fog mask."
        );
        starsKeepBrightnessThroughClouds = config.getBoolean(
                "StarsKeepBrightnessThroughClouds",
                "celestial",
                false,
                "If true, vanilla and Angelica clouds preserve the brightness of visible stars behind them. Solid terrain remains excluded. Mist keeps its normal star occlusion."
        );

        betaStarsCount = config.getInt(
                "BetaStarsCount",
                "celestial",
                1500,
                0,
                20000,
                "How many RiftFlux beta-style stars to render. Higher values increase sky density."
        );

        betaStarsSizeMultiplier = config.getFloat(
                "BetaStarsSizeMultiplier",
                "celestial",
                1.0F,
                0.1F,
                8.0F,
                "Size multiplier for beta-style stars. 1.0 = default RiftFlux beta-star size."
        );
        betaStarsRandomPatternEveryNight = config.getBoolean(
                "BetaStarsRandomPatternEveryNight",
                "celestial",
                true,
                "If true, RiftFlux beta stars use a different deterministic star pattern each Minecraft night."
        );
        enableAngelicaStarBuffers = config.getBoolean(
                "EnableAngelicaStarBuffers", "celestial", false,
                "Opt-in star buffer optimization. Keeps the original CPU twinkle calculation and Angelica's fixed-function pipeline; uploads positions only when the star pattern changes and updates packed vertex colours only when their bytes change. No custom star shader. Uses the original renderer without Angelica, during display-list compilation, when another shader owns the draw, and during very faint fades where stars must be omitted. Requires an in-game appearance comparison before enabling by default."
        );
        betaStarsRandomBlink = config.getBoolean(
                "BetaStarsTwinkle",
                "celestial",
                true,
                "If true, RiftFlux beta stars use subtle per-star randomized twinkling."
        );
        enableAngelicaSharedFogState = config.getBoolean(
                "EnableAngelicaSharedFogState",
                "celestial",
                true,
                "If true, Angelica reads the fog color and range already computed by vanilla/RiftFlux setupFog, "
                        + "instead of recomputing them for each terrain fog getter. Updates follow each fog setup stage, "
                        + "including clouds, fluids and photo-mode transitions. False restores the older getter overrides. Requires restart."
        );
        betaStarsTwinkleSpeedMultiplier = config.getFloat(
                "BetaStarsTwinkleSpeedMultiplier",
                "celestial",
                0.25F,
                0.05F,
                4.0F,
                "Speed multiplier for beta-star twinkling. Lower values twinkle less frequently; 0.25 is slow and subtle, 1.0 is the original faster twinkle."
        );

        betaStarsSunsetFadeStartTick = config.getInt(
                "BetaStarsSunsetFadeStartTick",
                "celestial",
                13200,
                12000,
                18000,
                "World time when RiftFlux beta stars start fading in during sunset. Increase this if stars appear too early."
        );
        betaStarsSunsetFadeEndTick = config.getInt(
                "BetaStarsSunsetFadeEndTick",
                "celestial",
                15000,
                12001,
                19000,
                "World time when RiftFlux beta stars finish fading in during sunset. Must be after BetaStarsSunsetFadeStartTick."
        );
        if (betaStarsSunsetFadeEndTick <= betaStarsSunsetFadeStartTick) {
            betaStarsSunsetFadeEndTick = betaStarsSunsetFadeStartTick + 1;
        }

        betaStarsSpinWithSunMoon = config.getBoolean(
                "BetaStarsSpinWithSunMoon",
                "celestial",
                true,
                "If true, RiftFlux beta stars use the same celestial rotation as the sun and moon. If false, they stay fixed."
        );

        betaStarsDisableBetterSkiesStars = config.getBoolean(
                "BetaStarsDisableBetterSkiesStars",
                "celestial",
                true,
                "If true, suppresses MCPatcherForge/BetterSkies star layers while beta stars are enabled so RiftFlux beta stars replace them."
        );
        suppressTwilightForestStars = config.getBoolean(
                "SuppressTwilightForestStars",
                "celestial",
                true,
                "If true, suppresses the Twilight Forest sky renderer's built-in stars without affecting its sky color, fog, or sky planes."
        );
        Property disableTwilightForestProgressionProperty = config.get(
                "twilightforest",
                "DisableEnforcedProgression",
                true,
                "Permanently keeps tfEnforcedProgression false and skips Twilight Forest's progression enforcement work."
        );
        disableTwilightForestProgressionProperty.setRequiresMcRestart(true);
        disableTwilightForestEnforcedProgression = disableTwilightForestProgressionProperty.getBoolean(true);

        Property twilightForestCharmsRequireBaubleProperty = config.get(
                "twilightforest",
                "TwilightForestCharmsRequireBauble",
                true,
                "If true, Twilight Forest Charms of Life and Charms of Keeping only work while equipped in a Baubles charm slot instead of from the main inventory. Requires restart."
        );
        twilightForestCharmsRequireBaubleProperty.setRequiresMcRestart(true);
        twilightForestCharmsRequireBauble = twilightForestCharmsRequireBaubleProperty.getBoolean(true);

        zeldaHeartsEnabled = config.getBoolean(
                "EnableHeartsModule",
                "zelda",
                true,
                "If false, disables the Zelda hearts module (HUD, heart items/drops, and regen rule changes)."
        );

        zeldaHeartColorTiersEnabled = config.getBoolean(
                "EnableHeartColorTiers",
                "zelda",
                true,
                "If true, compact Zelda HUD overlap borders use configured visual-heart tiers. "
                        + "Eaten heart fills keep their crystal colour. HeartColorOverlayRows controls how many rows "
                        + "remain separate before later rows overlap and each tier spans one complete row group."
        );

        zeldaHeartRegenerationShakeEnabled = config.getBoolean(
                "EnableRegenerationHeartShake",
                "zelda",
                false,
                "If true, one heart bobs while the player has regeneration. If false, regeneration does not animate the heart HUD."
        );

        zeldaHeartLowHealthShakeEnabled = config.getBoolean(
                "EnableLowHealthHeartShake",
                "zelda",
                false,
                "If true, hearts jitter while health is low. If false, low health does not animate the heart HUD."
        );

        zeldaHeartColorOverlayRows = config.getInt(
                "HeartColorOverlayRows",
                "zelda",
                2,
                1,
                64,
                "Number of ten-heart rows shown separately before later rows overlap them in the compact tier HUD."
        );

        zeldaHeartColorTierEntries = config.getStringList(
                "HeartColorTiers",
                "zelda",
                DEFAULT_ZELDA_HEART_COLOR_TIERS,
                "Zelda heart border tiers. Format: first visual heart index=RRGGBB. Index 10 is the first overlap tier. "
                        + "In compact mode, each tier spans HeartColorOverlayRows complete rows; eaten heart fills keep their crystal colour. "
                        + "If an earlier index is omitted, hearts before the first configured index keep the original Zelda texture colour; add 0=... to override the first heart tier. "
                        + "Accepts named colours or RRGGBB/#RRGGBB/0xRRGGBB. "
                        + "Defaults mirror TConstruct's tier palette after the first 10 Zelda hearts."
        );
        parseZeldaHeartColorTiers(zeldaHeartColorTierEntries);

        zeldaDisableRegen = config.getBoolean(
                "disableRegen",
                "zelda",
                false,
                "False if you want to enable natural health regen."
        );

        zeldaHeartPieceRarity = config.getInt(
                "heartPieceRarity",
                "zelda",
                10,
                0,
                Integer.MAX_VALUE,
                "The higher the number, the more common the heart pieces will generate in chests. 0 to disable."
        );

        zeldaStartingHearts = config.getInt(
                "startingHearts",
                "zelda",
                3,
                1,
                Integer.MAX_VALUE,
                "The amount of hearts you will initially spawn with."
        );

        zeldaMaximumHearts = config.getInt(
                "maximumHearts",
                "zelda",
                10,
                1,
                Integer.MAX_VALUE,
                "The maximum amount of hearts you can have."
        );

        zeldaHeartContainerDropMobIds = config.getStringList(
                "HeartContainerDropMobIds",
                "zelda",
                new String[]{"enderdragon", "wither", "eyeofcthulhu"},
                "Normalized entity ids, simple class names, or full class names that should always drop a heart container.\n"
                        + "Examples: wither, enderdragon, eyeofcthulhu, entitywither, net.minecraft.entity.boss.EntityWither\n"
                        + "Leave empty to disable guaranteed heart container drops."
        );

        zeldaHeartContainerFirstKillOnly = config.getBoolean(
                "HeartContainerFirstKillOnly",
                "zelda",
                true,
                "If true, each configured entity in HeartContainerDropMobIds drops a heart container only the first time each player kills that specific entity.\n"
                        + "Example: a player can get one from their first wither kill, one from their first ender dragon kill, and one from their first Eye of Cthulhu kill.\n"
                        + "Only player-caused kills count when this is enabled."
        );

        zeldaMobDrop = config.getInt(
                "mobDrop",
                "zelda",
                3,
                0,
                Integer.MAX_VALUE,
                "The higher the number, the rarer the hearts will drop from mobs. 0 to disable."
        );

        zeldaBlockDrop = config.getInt(
                "blockDrop",
                "zelda",
                20,
                0,
                Integer.MAX_VALUE,
                "The higher the number, the rarer the hearts will drop from tall grass. 0 to disable."
        );

        dssEnabled = config.getBoolean(
                "EnableDSS",
                "Darwin Sprinting System",
                true,
                "If false, disables the DSS stamina system, HUD, and commands."
        );

        dssMaxSprintingTimeSeconds = config.get(
                "Darwin Sprinting System",
                "MaxSprintingTimeSeconds",
                15.0,
                "Max sprinting time in seconds (1.0 = 1s)."
        ).getDouble(15.0);

        dssOverchargeRegenTimeSeconds = config.get(
                "Darwin Sprinting System",
                "OverchargeRegenTimeSeconds",
                22.5,
                "Time to recover after stamina reaches 0% (1.0 = 1s)."
        ).getDouble(22.5);

        dssTeleportStaminaDrainPercent = config.get(
                "Darwin Sprinting System",
                "TeleportStaminaDrainPercent",
                100.0,
                "Percent of the full stamina bar drained when a player teleports: portals, dimension changes, "
                        + "waystones, rifts, teleport commands and any other server-side relocation of at least "
                        + "TeleportStaminaMinDistance blocks. Reaching an empty bar starts the normal recovery "
                        + "lockout. 0 disables. Creative players are never drained.",
                0.0,
                100.0
        ).getDouble(100.0);

        dssEnderTeleportStaminaDrainPercent = config.get(
                "Darwin Sprinting System",
                "EnderTeleportStaminaDrainPercent",
                100.0,
                "Percent of the full stamina bar drained by ender-style teleports (ender pearls and any item or "
                        + "ability that fires Forge's EnderTeleportEvent). Overrides TeleportStaminaDrainPercent "
                        + "for those teleports. 0 disables.",
                0.0,
                100.0
        ).getDouble(100.0);

        dssTeleportStaminaMinDistance = config.get(
                "Darwin Sprinting System",
                "TeleportStaminaMinDistance",
                16.0,
                "Minimum distance in blocks a same-dimension relocation must cover to count as a teleport for "
                        + "TeleportStaminaDrainPercent. Keeps server position corrections, mounting, dismounting "
                        + "and short hops from draining stamina. Dimension changes always count.",
                0.0,
                Double.MAX_VALUE
        ).getDouble(16.0);

        dssEnableEnchantments = config.getBoolean(
                "EnableEnchantments",
                "Darwin Sprinting System",
                true,
                "Enable or disable DSS stamina enchantments."
        );

        dssEnchantmentMaxStaminaId = getEnchantmentId(
                "EnchantmentMaxStaminaId",
                "Darwin Sprinting System",
                120,
                "Enchantment ID for DSS Max Stamina."
        );

        dssEnchantmentStaminaRegenId = getEnchantmentId(
                "EnchantmentStaminaRegenId",
                "Darwin Sprinting System",
                121,
                "Enchantment ID for DSS Stamina Regeneration."
        );

        dssEnchantmentOverloadReductionId = getEnchantmentId(
                "EnchantmentOverloadReductionId",
                "Darwin Sprinting System",
                122,
                "Enchantment ID for DSS Overload Reduction."
        );

        dssEnchantmentMaxStaminaSeconds = config.get(
                "Darwin Sprinting System",
                "EnchantmentMaxStaminaSeconds",
                1.0,
                "Increase max stamina per enchantment level (in seconds)."
        ).getDouble(1.0);

        dssEnchantmentStaminaRegenSeconds = config.get(
                "Darwin Sprinting System",
                "EnchantmentStaminaRegenSeconds",
                0.5,
                "Increase stamina regeneration per enchantment level (in seconds)."
        ).getDouble(0.5);

        dssEnchantmentOverloadReductionSeconds = config.get(
                "Darwin Sprinting System",
                "EnchantmentOverloadReductionSeconds",
                1.0,
                "Reduce overcharge recovery time per enchantment level (in seconds)."
        ).getDouble(1.0);

        dssEnablePotionEffects = config.getBoolean(
                "EnablePotionEffects",
                "Darwin Sprinting System",
                false,
                "Enable or disable DSS potion effect modifiers."
        );

        dssPotionExpandMaxStaminaIds = config.get(
                "Darwin Sprinting System",
                "PotionExpandMaxStaminaIds",
                "",
                "Potion IDs that expand max stamina (comma-separated)."
        ).getString();

        dssPotionReduceMaxStaminaIds = config.get(
                "Darwin Sprinting System",
                "PotionReduceMaxStaminaIds",
                "",
                "Potion IDs that reduce max stamina (comma-separated)."
        ).getString();

        dssPotionReduceRegenIds = config.get(
                "Darwin Sprinting System",
                "PotionReduceRegenIds",
                "",
                "Potion IDs that reduce stamina regeneration (comma-separated)."
        ).getString();

        dssPotionRegenSpeedIds = config.get(
                "Darwin Sprinting System",
                "PotionRegenSpeedIds",
                "",
                "Potion IDs that speed up stamina regeneration (comma-separated)."
        ).getString();

        dssPotionExpandMaxStaminaMultiplier = config.get(
                "Darwin Sprinting System",
                "PotionExpandMaxStaminaMultiplier",
                0.2,
                "Percent to expand max stamina (0.2 = 20%)."
        ).getDouble(0.2);

        dssPotionReduceMaxStaminaMultiplier = config.get(
                "Darwin Sprinting System",
                "PotionReduceMaxStaminaMultiplier",
                0.2,
                "Percent to reduce max stamina (0.2 = 20%)."
        ).getDouble(0.2);

        dssPotionReduceRegenMultiplier = config.get(
                "Darwin Sprinting System",
                "PotionReduceRegenMultiplier",
                0.2,
                "Percent to reduce stamina regeneration (0.2 = 20%)."
        ).getDouble(0.2);

        dssPotionRegenSpeedMultiplier = config.get(
                "Darwin Sprinting System",
                "PotionRegenSpeedMultiplier",
                0.2,
                "Percent to speed up stamina regeneration (0.2 = 20%)."
        ).getDouble(0.2);

        dssBarSize = config.getInt(
                "BarSize",
                "Darwin Sprinting System",
                0,
                0,
                2,
                "Size of the bar: 0 = tiny, 1 = small, 2 = big."
        );

        dssBarOffsetX = config.getInt(
                "BarOffsetX",
                "Darwin Sprinting System",
                22,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "X offset of the bar from the middle of the screen."
        );

        dssBarOffsetY = config.getInt(
                "BarOffsetY",
                "Darwin Sprinting System",
                0,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Y offset of the bar from the middle of the screen."
        );

        dssBarTransparencyPercent = config.get(
                "Darwin Sprinting System",
                "BarTransparencyPercent",
                100.0,
                "Transparency in percent (10 = 10%)."
        ).getDouble(100.0);

        enableLevelUpModule = config.getBoolean(
                "EnableLevelUpModule",
                "LevelUp",
                true,
                "Master switch for integrated LevelUp! content (skills, classes, HUD, items, and event handlers)."
        );
        levelUpAllowHud = config.getBoolean(
                "AllowHud",
                "LevelUp",
                true,
                "If anything from the LevelUp HUD should be rendered on screen at all."
        );
        levelUpOpenClassSkillsMenuAtAnyLevel = config.getBoolean(
                "OpenClassSkillsMenuAtAnyLevel",
                "LevelUp",
                true,
                "Allow players without a class to open and browse the Class Skills menu at any experience level. "
                        + "Class selection remains locked until normal LevelUp eligibility is reached."
        );
        levelUpClassSelectionLevel = config.getInt(
                "ClassSelectionLevel",
                "LevelUp",
                5,
                0,
                Integer.MAX_VALUE,
                "Experience level required to select a LevelUp class. Accumulated pre-class skill points "
                        + "can also satisfy the equivalent number of levels."
        );
        levelUpClassSelectionRows = config.getInt(
                "ClassSelectionRows",
                "LevelUp",
                4,
                1,
                32,
                "Maximum number of horizontal class-button rows shown on each class selection page."
        );
        levelUpClassSelectionColumns = config.getInt(
                "ClassSelectionColumns",
                "LevelUp",
                5,
                1,
                32,
                "Maximum number of class buttons shown in each row. Screen width may reduce this value."
        );
        levelUpClassSelectionButtonWidth = config.getInt(
                "ClassSelectionButtonWidth",
                "LevelUp",
                96,
                20,
                512,
                "Width of each class selection button in pixels. Screen width may limit the effective width."
        );
        levelUpClassSkillBonuses = config.getStringList(
                "ClassSkillBonuses",
                "LevelUp",
                new String[]{
                        "Miner=Bonus:Mining,Mining:10,Digging:5,Smelting:5",
                        "Warrior=Bonus:Combat,Sword:10,Defense:5,Archery:5",
                        "Artisan=Bonus:Crafting,Smelting:10,WoodCutting:5,Cooking:5",
                        "Spelunker=Bonus:Mining,Defense:10,Athletics:5,Mining:5",
                        "Scout=Bonus:Combat,Archery:10,Sneaking:5,Athletics:5",
                        "Farmer=Bonus:Crafting,Farming:10,Fishing:5,WoodCutting:5",
                        "Archaeologist=Bonus:Mining,Digging:10,WoodCutting:5,Mining:5",
                        "Assassin=Bonus:Combat,Sneaking:10,Sword:5,Archery:5",
                        "Lumberjack=Bonus:Crafting,WoodCutting:10,Defense:5,Athletics:5",
                        "Hermit=Bonus:Mining,Cooking:10,Digging:5,Mining:5",
                        "Zealot=Bonus:Combat,Athletics:10,Sword:5,Defense:5",
                        "Fisherman=Bonus:Crafting,Fishing:10,Cooking:5,WoodCutting:5",
                        "Freelancer=Bonus:None,XP:20",
                        "Rift Explorer=Bonus:None,Athletics:10,Sword:5,Defense:5,XP:5",
                        "Rift Demon=Bonus:None,XP:33",
                        "Adventurer=Bonus:Mining+Combat+Crafting,Mining:5,Sword:5",
                        "Blacksmith=Bonus:Mining+Crafting,Smelting:10,Mining:5,Defense:5",
                        "Swashbuckler=Bonus:Combat,Digging:10,Sneaking:10,Athletics:10",
                        "Privateer=Bonus:Combat+Crafting,Sword:10,Fishing:5,Athletics:5",
                        "Alchemist=Bonus:Crafting,Smelting:10,Cooking:10,Farming:10",
                        "Ghost=Bonus:Combat,Athletics:15,Sneaking:15",
                        "Sunshine=Bonus:None,Cooking:30"
                },
                "Defines every class, its extra-XP sources, and starting skills. Add another list entry to add another class. "
                        + "Format: Class=Tooltip:name,Bonus:type*multiplier+type,Restrict:Skill+Skill,Skill:amount. Tooltip is optional and may differ from the button/class name. "
                        + "Bonus types: Mining, Combat, Crafting, None. "
                        + "Join multiple bonus sources with +, such as Bonus:Mining+Crafting; multiply source XP with * (for example Bonus:Combat*2). "
                        + "Restrict prevents spending new points in listed skills (for example Restrict:Fishing). "
                        + "Valid skills: Mining, Sword, Defense, WoodCutting, Smelting, Archery, Athletics, "
                        + "Cooking, Sneaking, Farming, Fishing, Digging, XP. Class order becomes its saved numeric ID; "
                        + "do not reorder or remove classes after players have selected them."
        );
        levelUpMiningOreBonusChancePerPointPercent = config.getFloat(
                "MiningOreBonusChancePerPointPercent", "LevelUp", 0.5F, 0.0F, 100.0F,
                "Extra-ore drop chance added by each Mining point, in percent."
        );
        levelUpMiningBonusDropCount = config.getInt(
                "MiningBonusDropCount", "LevelUp", 1, 0, Integer.MAX_VALUE,
                "Number of extra ore items produced when Mining's bonus-drop roll succeeds."
        );
        levelUpMiningSpeedPointsPerStep = config.getInt(
                "MiningSpeedPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Mining points required for each mining-speed increase step."
        );
        levelUpMiningSpeedIncreasePerStep = config.getFloat(
                "MiningSpeedIncreasePerStep", "LevelUp", 0.2F, 0.0F, Float.MAX_VALUE,
                "Break-speed value added by each completed Mining speed step."
        );
        levelUpSwordCritChancePerPointPercent = config.getFloat(
                "SwordCritChancePerPointPercent", "LevelUp", 0.5F, 0.0F, 100.0F,
                "Critical-hit chance added by each Sword point, in percent."
        );
        levelUpSwordCritDamageMultiplier = config.getFloat(
                "SwordCritDamageMultiplier", "LevelUp", 2.0F, 0.0F, Float.MAX_VALUE,
                "Damage multiplier used when Sword's critical-hit roll succeeds."
        );
        levelUpSwordDamagePointsPerStep = config.getInt(
                "SwordDamagePointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Sword points required for each normal-damage increase step."
        );
        levelUpSwordDamagePercentPerStep = config.getFloat(
                "SwordDamagePercentPerStep", "LevelUp", 5.0F, 0.0F, Float.MAX_VALUE,
                "Normal melee damage added by each completed Sword step, in percent."
        );
        levelUpDefenseSuperBlockChancePerPointPercent = config.getFloat(
                "DefenseSuperBlockChancePerPointPercent", "LevelUp", 1.0F, 0.0F, 100.0F,
                "Super-block chance added by each Defense point while blocking, in percent."
        );
        levelUpDefenseSuperBlockDamageMultiplier = config.getFloat(
                "DefenseSuperBlockDamageMultiplier", "LevelUp", 0.0F, 0.0F, Float.MAX_VALUE,
                "Incoming damage multiplier when Defense's super-block roll succeeds."
        );
        levelUpDefenseReductionPointsPerStep = config.getInt(
                "DefenseReductionPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Defense points required for each normal damage-reduction step."
        );
        levelUpDefenseReductionPercentPerStep = config.getFloat(
                "DefenseReductionPercentPerStep", "LevelUp", 5.0F, 0.0F, 100.0F,
                "Blockable incoming damage removed by each completed Defense step, in percent."
        );
        levelUpWoodPlankChancePerPointPercent = config.getFloat(
                "WoodCuttingPlankChancePerPointPercent", "LevelUp", 0.6666667F, 0.0F, 100.0F,
                "Bonus-plank chance added by each WoodCutting point, in percent."
        );
        levelUpWoodBonusPlankCount = config.getInt(
                "WoodCuttingBonusPlankCount", "LevelUp", 2, 0, Integer.MAX_VALUE,
                "Number of bonus planks produced by WoodCutting's plank roll."
        );
        levelUpWoodStickChancePerPointPercent = config.getFloat(
                "WoodCuttingStickChancePerPointPercent", "LevelUp", 0.6666667F, 0.0F, 100.0F,
                "Bonus-stick chance added by each WoodCutting point, in percent."
        );
        levelUpWoodBonusStickCount = config.getInt(
                "WoodCuttingBonusStickCount", "LevelUp", 2, 0, Integer.MAX_VALUE,
                "Number of bonus sticks produced by WoodCutting's stick roll."
        );
        levelUpWoodSpeedPointsPerStep = config.getInt(
                "WoodCuttingSpeedPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "WoodCutting points required for each chopping-speed increase step."
        );
        levelUpWoodSpeedIncreasePerStep = config.getFloat(
                "WoodCuttingSpeedIncreasePerStep", "LevelUp", 0.2F, 0.0F, Float.MAX_VALUE,
                "Break-speed value added by each completed WoodCutting speed step."
        );
        levelUpSmeltingBonusYieldChancePerPointPercent = config.getFloat(
                "SmeltingBonusYieldChancePerPointPercent", "LevelUp", 0.5F, 0.0F, 100.0F,
                "Bonus smelting-output chance added by each Smelting point, in percent."
        );
        levelUpSmeltingBonusYieldExtraCopies = config.getInt(
                "SmeltingBonusYieldExtraCopies", "LevelUp", 1, 0, Integer.MAX_VALUE,
                "Extra copies of the completed smelting output produced after a successful roll."
        );
        levelUpSmeltingSpeedPointsPerStep = config.getInt(
                "SmeltingSpeedPointsPerStep", "LevelUp", 10, 1, Integer.MAX_VALUE,
                "Smelting points required to expand the random furnace-speed boost by one step."
        );
        levelUpSmeltingSpeedExtraTicksPerStep = config.getInt(
                "SmeltingSpeedExtraTicksPerStep", "LevelUp", 1, 0, Integer.MAX_VALUE,
                "Extra furnace cook ticks added to the random range per completed Smelting speed step."
        );
        levelUpArcheryProjectileSpeedPercentPerPoint = config.getFloat(
                "ArcheryProjectileSpeedPercentPerPoint", "LevelUp", 1.0F, 0.0F, Float.MAX_VALUE,
                "Projectile velocity added by each Archery point, in percent."
        );
        levelUpArcheryProjectileDamagePercentPerPoint = config.getFloat(
                "ArcheryProjectileDamagePercentPerPoint", "LevelUp", 1.0F, 0.0F, Float.MAX_VALUE,
                "Non-arrow ranged damage added by each Archery point, in percent."
        );
        levelUpArcheryDrawSpeedPointsPerTick = config.getInt(
                "ArcheryDrawSpeedPointsPerTick", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Archery points required to remove one tick from bow use duration."
        );
        levelUpAthleticsSprintSpeedPercentPerPoint = config.getFloat(
                "AthleticsSprintSpeedPercentPerPoint", "LevelUp", 1.0F, 0.0F, Float.MAX_VALUE,
                "Sprinting speed added by each Athletics point, in percent."
        );
        levelUpAthleticsFallReductionPointsPerStep = config.getInt(
                "AthleticsFallReductionPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Athletics points required for each fall-distance reduction step."
        );
        levelUpAthleticsFallReductionPercentPerStep = config.getFloat(
                "AthleticsFallReductionPercentPerStep", "LevelUp", 1.0F, 0.0F, 100.0F,
                "Fall distance removed by each completed Athletics step, in percent."
        );
        levelUpCookingBonusYieldChancePerPointPercent = config.getFloat(
                "CookingBonusYieldChancePerPointPercent", "LevelUp", 0.5F, 0.0F, 100.0F,
                "Bonus cooking-output chance added by each Cooking point, in percent."
        );
        levelUpCookingBonusYieldExtraCopies = config.getInt(
                "CookingBonusYieldExtraCopies", "LevelUp", 1, 0, Integer.MAX_VALUE,
                "Extra copies of the completed cooking output produced after a successful roll."
        );
        levelUpCookingSpeedPointsPerStep = config.getInt(
                "CookingSpeedPointsPerStep", "LevelUp", 10, 1, Integer.MAX_VALUE,
                "Cooking points required to expand the random furnace-speed boost by one step."
        );
        levelUpCookingSpeedExtraTicksPerStep = config.getInt(
                "CookingSpeedExtraTicksPerStep", "LevelUp", 1, 0, Integer.MAX_VALUE,
                "Extra furnace cook ticks added to the random range per completed Cooking speed step."
        );
        levelUpSneakingSpeedPercentPerPoint = config.getFloat(
                "SneakingSpeedPercentPerPoint", "LevelUp", 2.0F, 0.0F, Float.MAX_VALUE,
                "Sneaking movement speed added by each Sneaking point, in percent."
        );
        levelUpSneakingBaseMobSightRange = config.getFloat(
                "SneakingBaseMobSightRange", "LevelUp", 16.0F, 0.0F, Float.MAX_VALUE,
                "Base mob sight range used by the Sneaking skill, in blocks."
        );
        levelUpSneakingSightReductionPointsPerStep = config.getInt(
                "SneakingSightReductionPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Sneaking points required for each mob-sight reduction step."
        );
        levelUpSneakingSightRangeReductionPerStep = config.getFloat(
                "SneakingSightRangeSquaredReductionPerStep", "LevelUp", 12.8F, 0.0F, Float.MAX_VALUE,
                "Squared mob sight-distance removed by each completed Sneaking sight-reduction step."
        );
        levelUpFarmingGrowthChancePerPointPercent = config.getFloat(
                "FarmingGrowthChancePerPointPercent", "LevelUp", 0.04F, 0.0F, 100.0F,
                "Chance per eligible Farming crop-growth scan, added by each Farming point, in percent."
        );
        levelUpFarmingGrowthRangePointsPerBlock = config.getInt(
                "FarmingGrowthRangePointsPerBlock", "LevelUp", 4, 1, Integer.MAX_VALUE,
                "Farming points required for each block of crop-growth range."
        );
        levelUpFarmingGrowthScanIntervalTicks = config.getInt(
                "FarmingGrowthScanIntervalTicks", "LevelUp", 10, 1, Integer.MAX_VALUE,
                "Minimum server ticks between Farming crop-growth scans. The chance roll is made only when a scan is eligible."
        );
        levelUpFarmingGrowthMaxRadius = config.getInt(
                "FarmingGrowthMaxRadius", "LevelUp", 8, 1, 64,
                "Maximum half-width of the cubic Farming crop-growth scan, in blocks."
        );
        levelUpFarmingGrowthMaxScanBlocks = config.getInt(
                "FarmingGrowthMaxScanBlocks", "LevelUp", 4096, 1, Integer.MAX_VALUE,
                "Maximum number of block lookups allowed per Farming crop-growth scan."
        );
        levelUpFarmingBonusDropPointsPerStep = config.getInt(
                "FarmingBonusDropPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Farming points required for each crop bonus-drop chance step."
        );
        levelUpFarmingBonusDropChancePerStepPercent = config.getFloat(
                "FarmingBonusDropChancePerStepPercent", "LevelUp", 10.0F, 0.0F, 100.0F,
                "Crop bonus-drop chance added by each completed Farming step, in percent."
        );
        levelUpFarmingBonusDropCount = config.getInt(
                "FarmingBonusDropCount", "LevelUp", 1, 0, Integer.MAX_VALUE,
                "Number of bonus crop items produced after a successful Farming roll."
        );
        levelUpFishingLootPointsPerStep = config.getInt(
                "FishingLootPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Fishing points required for each special-loot chance step."
        );
        levelUpFishingLootChancePerStepPercent = config.getFloat(
                "FishingLootChancePerStepPercent", "LevelUp", 5.0F, 0.0F, 100.0F,
                "Special fishing-loot chance added by each completed Fishing step, in percent."
        );
        levelUpDiggingLootChancePerPointPercent = config.getFloat(
                "DiggingLootChancePerPointPercent", "LevelUp", 0.5F, 0.0F, 100.0F,
                "Buried-loot chance added by each Digging point, in percent."
        );
        levelUpDiggingToolLootChancePercent = config.getFloat(
                "DiggingToolLootChancePercent", "LevelUp", 40.0F, 0.0F, 100.0F,
                "Cumulative chance that successful Digging loot comes from the tool tier."
        );
        levelUpDiggingValuableLootChancePercent = config.getFloat(
                "DiggingValuableLootChancePercent", "LevelUp", 10.0F, 0.0F, 100.0F,
                "Cumulative chance that successful Digging loot comes from the valuable tier."
        );
        levelUpDiggingDiamondLootChancePercent = config.getFloat(
                "DiggingDiamondLootChancePercent", "LevelUp", 0.2F, 0.0F, 100.0F,
                "Cumulative chance that successful Digging loot comes from the diamond tier."
        );
        levelUpDiggingExtraStackItemChancePercent = config.getFloat(
                "DiggingExtraStackItemChancePercent", "LevelUp", 50.0F, 0.0F, 100.0F,
                "Chance for each extra item in a buried-loot stack to be retained, in percent."
        );
        levelUpDiggingFlintPointsPerStep = config.getInt(
                "DiggingFlintPointsPerStep", "LevelUp", 5, 1, Integer.MAX_VALUE,
                "Digging points required for each gravel-to-flint chance step."
        );
        levelUpDiggingFlintChancePerStepPercent = config.getFloat(
                "DiggingFlintChancePerStepPercent", "LevelUp", 10.0F, 0.0F, 100.0F,
                "Gravel-to-flint chance added by each completed Digging step, in percent."
        );
        levelUpDiggingFlintCount = config.getInt(
                "DiggingFlintCount", "LevelUp", 1, 0, Integer.MAX_VALUE,
                "Number of flint items produced after a successful Digging gravel roll."
        );
        levelUpRenderHudTopLeft = config.getBoolean(
                "RenderHudOnTopLeft",
                "LevelUp",
                false,
                "Render the LevelUp Class HUD in the top-left corner."
        );
        levelUpRenderHudExpBar = config.getBoolean(
                "RenderHudOnExpBar",
                "LevelUp",
                true,
                "Render the LevelUp HUD above the vanilla experience bar."
        );
        levelUpShowSkillPointsText = config.getBoolean(
                "ShowSkillPointsText",
                "LevelUp",
                true,
                "Show the LevelUp skill points or class selection text on the HUD and in the inventory when enabled."
        );
        levelUpShowSkillPointsTextInInventory = config.getBoolean(
                "ShowSkillPointsTextInInventory",
                "LevelUp",
                true,
                "Show the LevelUp skill points or class selection text in the player inventory."
        );
        levelUpSkillPointsTextClickOpensGui = config.getBoolean(
                "ClickSkillPointsTextToOpenGui",
                "LevelUp",
                true,
                "If true, clicking the skill points text in the inventory opens the LevelUp skills or class screen."
        );
        levelUpSkillPointsTextXOffset = config.getInt(
                "SkillPointsTextXOffset",
                "LevelUp",
                0,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Horizontal pixel offset for the LevelUp skill points text above the experience bar."
        );
        levelUpSkillPointsTextYOffset = config.getInt(
                "SkillPointsTextYOffset",
                "LevelUp",
                0,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Vertical pixel offset for the LevelUp skill points text above the experience bar."
        );
        levelUpInventorySkillPointsTextX = config.getInt(
                "InventorySkillPointsTextX",
                "LevelUp",
                100,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Horizontal position in pixels from the upper-left corner of the player inventory window."
        );
        levelUpInventorySkillPointsTextY = config.getInt(
                "InventorySkillPointsTextY",
                "LevelUp",
                72,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE,
                "Vertical position in pixels from the upper-left corner of the player inventory window."
        );
        levelUpChangeFovWithSpeed = config.getBoolean(
                "ChangeFovWithSpeed",
                "LevelUp",
                true,
                "If true, LevelUp athletics and sneak speed changes can affect FOV."
        );
        levelUpRegisterTalismanOfWonder = config.getBoolean(
                "RegisterTalismanOfWonder",
                "LevelUp",
                false,
                "If false, the Talisman of Wonder is not registered and none of its recipes are added."
        );
        levelUpEnableUnlearningBook = config.getBoolean(
                "EnableUnlearningBook",
                "LevelUp",
                true,
                "Enable the Book of Unlearning item and its recipe."
        );
        levelUpEnableLegacyRecipes = config.getBoolean(
                "EnableLegacyRecipes",
                "LevelUp",
                false,
                "Enable LevelUp's legacy pumpkin seed and flint-to-gravel recipes."
        );
        levelUpEnableItemRecipes = config.getBoolean(
                "EnableItemRecipes",
                "LevelUp",
                true,
                "If false, LevelUp item recipes are disabled (Talisman of Wonder and Book of Unlearning)."
        );
        levelUpUnlearningBookDungeonLootWeight = config.getInt(
                "UnlearningBookDungeonLootWeight",
                "LevelUp",
                1,
                0,
                1000,
                "Dungeon chest weight for the Book of Unlearning. Set to 0 to disable dungeon loot."
        );
        levelUpEarnSkillPointsBeforeClassChoice = config.getBoolean(
                "EarnSkillPointsBeforeClassChoice",
                "LevelUp",
                true,
                "If true, skill points from XP continue accumulating before choosing a class."
        );
        levelUpUnlearningBookResetClass = config.getBoolean(
                "UnlearningBookResetClass",
                "LevelUp",
                true,
                "If true, the Book of Unlearning also removes the player's class."
        );
        levelUpFarmingBlacklist = config.getStringList(
                "FarmingBlacklist",
                "LevelUp",
                new String[]{""},
                "Block registry names ignored by LevelUp farming growth effects."
        );
        levelUpMaxPointsPerSkill = config.getInt(
                "MaxPointsPerSkill",
                "LevelUp",
                50,
                1,
                Integer.MAX_VALUE,
                "Maximum points that can be invested into a single LevelUp skill."
        );
        levelUpBonusPointsForClasses = config.getInt(
                "BonusPointsForClasses",
                "LevelUp",
                20,
                0,
                Integer.MAX_VALUE,
                "Legacy class-bonus total retained for compatibility. "
                        + "ClassSkillBonuses controls the actual per-class starting skills."
        );
        levelUpXpGainPerLevel = config.get(
                "LevelUp",
                "XpGainPerLevel",
                2.0,
                "Base LevelUp XP gain per level."
        ).getDouble(3.0);
        levelUpSkillPointsLostOnDeathPercent = config.getInt(
                "SkillPointsLostOnDeathPercent",
                "LevelUp",
                0,
                0,
                100,
                "Percent of unspent LevelUp skill points lost on death."
        );
        levelUpUseOldSpeedDirtAndGravelDigging = config.getBoolean(
                "UseOldSpeedDirtAndGravelDigging",
                "LevelUp",
                false,
                "Use the original LevelUp digging speed behavior for dirt and gravel."
        );
        levelUpUseOldSpeedRedstoneBreaking = config.getBoolean(
                "UseOldSpeedRedstoneBreaking",
                "LevelUp",
                false,
                "Use the original LevelUp redstone ore breaking speed behavior."
        );
        levelUpResetPlayerClassOnDeath = config.getBoolean(
                "ResetPlayerClassOnDeath",
                "LevelUp",
                false,
                "If true, the player's LevelUp class is removed on death."
        );
        levelUpPreventDuplicatedOresPlacing = config.getBoolean(
                "PreventDuplicatedOresPlacing",
                "LevelUp",
                true,
                "Prevent duplicated ores created by LevelUp skills from being placed for infinite duplication."
        );
        levelUpAddBonusXpOnCraft = config.getBoolean(
                "AddBonusXpOnCraft",
                "LevelUp",
                true,
                "Enable class-based bonus XP on crafting."
        );
        levelUpAddBonusXpOnMining = config.getBoolean(
                "AddBonusXpOnMining",
                "LevelUp",
                true,
                "Enable class-based bonus XP on mining."
        );
        levelUpAddXpOnCraftingSomeItems = config.getBoolean(
                "AddXpOnCraftingSomeItems",
                "LevelUp",
                true,
                "Enable general LevelUp XP gains for crafting certain items."
        );
        levelUpAddXpOnMiningSomeOre = config.getBoolean(
                "AddXpOnMiningSomeOre",
                "LevelUp",
                true,
                "Enable general LevelUp XP gains for mining coal, lapis, redstone, iron, gold, emerald, diamond, and nether quartz ore, plus modded ore blocks registered in the Ore Dictionary under names starting with ore."
        );
        levelUpAddBonusXpOnFighting = config.getBoolean(
                "AddBonusXpOnFighting",
                "LevelUp",
                true,
                "Enable class-based bonus XP on fighting."
        );

        levelUpHudPulseSpeedHz = config.getFloat(
                "HudTextPulseSpeedHz",
                "LevelUp",
                0.33F,
                0.0F,
                5.0F,
                "Pulse speed in cycles per second for LevelUp class selection prompt. Set to 0 for a constant full-bright color."
        );

        levelUpEnableMeleeSneakAttackBonusDamage = config.getBoolean(
                "EnableMeleeSneakAttackBonusDamage",
                "LevelUp",
                false,
                "If true, melee sneak attacks from behind apply the configured multiplier."
        );
        levelUpEnableRangedSneakAttackBonusDamage = config.getBoolean(
                "EnableRangedSneakAttackBonusDamage",
                "LevelUp",
                false,
                "If true, ranged sneak attacks from behind apply the configured multiplier."
        );
        levelUpMeleeSneakAttackDamageMultiplier = config.getFloat(
                "MeleeSneakAttackDamageMultiplier",
                "LevelUp",
                1.5F,
                0.0F,
                20.0F,
                "Damage multiplier for melee sneak attacks from behind."
        );
        levelUpRangedSneakAttackDamageMultiplier = config.getFloat(
                "RangedSneakAttackDamageMultiplier",
                "LevelUp",
                1.5F,
                0.0F,
                20.0F,
                "Damage multiplier for ranged sneak attacks from behind."
        );

        blessingsEnabled = config.getBoolean(
                "EnableBlessings",
                "Blessings",
                true,
                "If false, disables the Blessings system."
        );

        blessingsGrantOnFirstJoin = config.getBoolean(
                "BlessingsGrantOnFirstJoin",
                "Blessings",
                true,
                "If true, players receive a random blessing when they first join a world."
        );

        blessingsAnnounceFirstJoinBlessing = config.getBoolean(
                "BlessingsAnnounceFirstJoinBlessing",
                "Blessings",
                true,
                "If true, players are told their random blessing in chat when BlessingsGrantOnFirstJoin grants one."
        );

        blessingsAllowInfernoOnFirstJoin = config.getBoolean(
                "BlessingsAllowInfernoOnFirstJoin",
                "Blessings",
                true,
                "If true, Inferno may be chosen as a starting blessing."
        );

        blessingsPillarGenEnabled = config.getBoolean(
                "BlessingsPillarGenEnabled",
                "Blessings",
                true,
                "If true, blessing pillars generate in the overworld."
        );

        alienArtifactRandomGlintColors = config.getBoolean(
                "AlienArtifactRandomGlintColors",
                "Blessings",
                true,
                "If true, newly generated Alien Artifacts pick a random highlight colour (the original purple or any of the 16 Glint Rune colours). Glint Runes recolour them either way; a null rune restores purple."
        );

        blessingsPillarGenChance = config.getInt(
                "BlessingsPillarGenChance",
                "Blessings",
                333,
                1,
                Integer.MAX_VALUE,
                "Literal 1 in N chance per newly generated chunk to place one alien artifact. The default 333 is one chance per 333 chunks. A successful roll places at most one artifact."
        );

        blessingsPillarGenBlockedYRange = getIntRangeConfig(
                "Blessings",
                "BlessingsPillarGenBlockedYRange",
                60,
                111,
                0,
                254,
                "Inclusive Y range where blessing pillars must never generate. Format: [minimum, maximum]. Default: [60, 111]."
        );

        alienArtifactMinYLevel = config.getInt(
                "AlienArtifactMinYLevel",
                "Blessings",
                32,
                1,
                254,
                "Minimum Y level of the alien artifact's lower block."
        );

        alienArtifactMaxYLevel = config.getInt(
                "AlienArtifactMaxYLevel",
                "Blessings",
                254,
                1,
                254,
                "Maximum Y level of the alien artifact's lower block."
        );

        alienArtifactBiomeNameWhitelist = config.getStringList(
                "AlienArtifactBiomeNameWhitelist",
                "Blessings",
                new String[]{},
                "Exact biome names where alien artifacts may generate (case-insensitive). Empty allows every biome not blacklisted."
        );

        alienArtifactBiomeNameBlacklist = config.getStringList(
                "AlienArtifactBiomeNameBlacklist",
                "Blessings",
                new String[]{},
                "Exact biome names where alien artifacts must never generate. Takes precedence over both whitelists."
        );

        alienArtifactBiomeTypeWhitelist = config.getStringList(
                "AlienArtifactBiomeTypeWhitelist",
                "Blessings",
                new String[]{},
                "Forge biome dictionary types where alien artifacts may generate, such as FOREST or MOUNTAIN. Empty allows every type not blacklisted."
        );

        alienArtifactBiomeTypeBlacklist = config.getStringList(
                "AlienArtifactBiomeTypeBlacklist",
                "Blessings",
                new String[]{},
                "Forge biome dictionary types where alien artifacts must never generate. Takes precedence over both whitelists."
        );

        artifactActiveLightLevel = config.getInt(
                "ArtifactActiveLightLevel",
                "Blessings",
                8,
                0,
                15,
                "Light level emitted by an activated artifact (0-15)."
        );

        artifactExclusiveActivation = config.getBoolean(
                "ArtifactExclusiveActivation",
                "Blessings",
                false,
                "If true, only one player can have a given artifact as their blessing source at a time."
        );

        blessingNinjaInvisCooldownSeconds = config.getInt(
                "BlessingNinjaInvisCooldownSeconds",
                "Blessings",
                12,
                0,
                3600,
                "Cooldown in seconds before Ninja invisibility can be applied again."
        );

        blessingMechanicExplosionDamageReductionPercent = config.getFloat(
                "BlessingMechanicExplosionDamageReductionPercent",
                "Blessings",
                50.0F,
                0.0F,
                100.0F,
                "Percent of explosive damage prevented by the Mechanic blessing."
        );

        blessingVampireHealPercent = config.getFloat(
                "BlessingVampireHealPercent",
                "Blessings",
                7.0F,
                0.0F,
                1000.0F,
                "Percent of damage dealt that Vampire heals back."
        );

        loseBlessingOnArtifactBreak = config.getBoolean(
                "LoseBlessingOnArtifactBreak",
                "Blessings",
                true,
                "If true, breaking the pillar that granted your blessing removes that blessing."
        );

        artifactActivationAroundMonsters = config.getBoolean(
                "ArtifactActivationAroundMonsters",
                "Blessings",
                true,
                "If true, blessing pillars can be activated even when monsters are nearby."
        );

        loseBlessingOnDeath = config.getBoolean(
                "LoseBlessingOnDeath",
                "Blessings",
                false,
                "If true, dying clears your current blessing."
        );

        blessingsDisabledList = config.getStringList(
                "BlessingsDisabled",
                "Blessings",
                new String[]{},
                "List of blessings to disable by name (case-insensitive). Disabled blessings won't be granted or selectable."
        );
        parseDisabledBlessings(blessingsDisabledList);

        blessingThiefDropEntries = config.getStringList(
                "BlessingThiefExtraDrops",
                "Blessings",
                new String[]{
                        "minecraft:gold_ingot|0.05",
                        "minecraft:iron_ingot|0.05"
                },
                "Items that may drop additionally when you have the Thief blessing.\n" +
                        "Format: modid:item[@meta]|chance (chance can be 0-1 or percent)."
        );

        blessingAlchemistPotionIds = parsePotionIdList(config.getStringList(
                "BlessingAlchemistPotionIds",
                "Blessings",
                new String[]{"1", "3", "5", "8", "10", "11", "12", "13", "14", "16", "21", "22"},
                "Potion IDs eligible for the Alchemist blessing bonus effect."
        ));

        blessingDrunkNegativePotionIds = parsePotionIdList(config.getStringList(
                "BlessingDrunkNegativePotionIds",
                "Blessings",
                new String[]{"2", "4", "9", "15", "17", "18", "19", "20"},
                "Potion IDs eligible for the Drunk blessing negative effect."
        ));

        initialMoonPhase = MoonPhaseHelper.canonicalName(config.getString(
                "InitialMoonPhase",
                "celestial",
                "waning_crescent",
                "Moon phase used on the first night of the world's lunar cycle. This offsets the cycle without changing world time.\n"
                        + "Accepted names: full_moon, waning_gibbous, last_quarter, waning_crescent, new_moon, waxing_crescent, first_quarter, waxing_gibbous. Numeric values 0-7 are also accepted.\n"
                        + "Changing this shifts the moon phase in existing worlds too."
        ), MoonPhaseHelper.WANING_CRESCENT);
        initialMoonPhaseIndex = MoonPhaseHelper.parsePhase(initialMoonPhase, MoonPhaseHelper.WANING_CRESCENT);
        config.getCategory("celestial").get("InitialMoonPhase").set(initialMoonPhase);

        hostileMobSpawnDisabledMoonPhases = MoonPhaseHelper.sanitizePhaseList(config.getStringList(
                "HostileMobSpawnDisabledMoonPhases",
                MOB_SPAWNING_CATEGORY,
                new String[0],
                "Moon phases where natural hostile mob spawning is disabled for vanilla, modded, and RiftFlux-configured mobs.\n"
                        + "Accepted names: full_moon, waning_gibbous, last_quarter, waning_crescent, new_moon, waxing_crescent, first_quarter, waxing_gibbous. Numeric values 0-7 are also accepted.\n"
                        + "Spawn eggs, mob spawners, structures, commands, and scripted boss/minion spawns are not affected."
        ));
        hostileMobSpawnDisabledMoonPhaseFlags =
                MoonPhaseHelper.parsePhaseFlags(hostileMobSpawnDisabledMoonPhases);
        hasHostileMobSpawnDisabledMoonPhases = false;
        for (boolean disabled : hostileMobSpawnDisabledMoonPhaseFlags) {
            hasHostileMobSpawnDisabledMoonPhases |= disabled;
        }
        config.getCategory(MOB_SPAWNING_CATEGORY)
                .get("HostileMobSpawnDisabledMoonPhases")
                .set(hostileMobSpawnDisabledMoonPhases);

        hostileMobSpawnGracePeriodDays = config.getInt(
                "HostileMobSpawnGracePeriodDays",
                MOB_SPAWNING_CATEGORY,
                0,
                0,
                1000000,
                "Number of complete Minecraft days after world creation during which natural hostile mob spawning is disabled.\n"
                        + "0 allows hostile spawning immediately. Uses the current Minecraft day, so custom day speeds, sleeping, and time changes affect the grace period.\n"
                        + "Applies to vanilla, modded, and RiftFlux-configured mobs. Spawn eggs, mob spawners, structures, commands, and scripted boss/minion spawns are not affected."
        );
        hostileMobSpawnGracePeriodDimensionWhitelist = config.get(
                MOB_SPAWNING_CATEGORY,
                "HostileMobSpawnGracePeriodDimensionWhitelist",
                new int[]{0},
                "Dimensions where HostileMobSpawnGracePeriodDays applies. Empty applies to every dimension. "
                        + "Default is only the Overworld (dimension 0)."
        ).getIntList();
        hostileMobSpawnGracePeriodDimensionBlacklist = config.get(
                MOB_SPAWNING_CATEGORY,
                "HostileMobSpawnGracePeriodDimensionBlacklist",
                new int[0],
                "Dimensions where HostileMobSpawnGracePeriodDays never applies. "
                        + "Blacklist takes priority over HostileMobSpawnGracePeriodDimensionWhitelist."
        ).getIntList();

        limitSurfaceHostileMobSpawningToTimeWindow = config.getBoolean(
                "LimitSurfaceHostileMobSpawningToTimeWindow",
                MOB_SPAWNING_CATEGORY,
                false,
                "If true, natural hostile mobs at positions with a direct view of the sky may only spawn during the configured time window.\n"
                        + "Cave and covered spawns are not time-limited. Spawn eggs, mob spawners, structures, commands, and scripted boss/minion spawns are not affected."
        );
        surfaceHostileMobSpawnStartTime = config.getInt(
                "SurfaceHostileMobSpawnStartTime",
                MOB_SPAWNING_CATEGORY,
                13000,
                0,
                23999,
                "First Minecraft day tick when natural surface hostile spawning is allowed (inclusive). 0 = sunrise, 6000 = noon, 12000 = sunset, 18000 = midnight.\n"
                        + "A start later than the end wraps across tick 0. If start and end are equal, the window is empty."
        );
        surfaceHostileMobSpawnEndTime = config.getInt(
                "SurfaceHostileMobSpawnEndTime",
                MOB_SPAWNING_CATEGORY,
                23000,
                0,
                23999,
                "Minecraft day tick when natural surface hostile spawning stops (exclusive). 0 = sunrise, 6000 = noon, 12000 = sunset, 18000 = midnight.\n"
                        + "A start later than the end wraps across tick 0. If start and end are equal, the window is empty."
        );

        mobSpawnWhitelist = config.getStringList(
                "Whitelist",
                MOB_SPAWNING_CATEGORY,
                DEFAULT_MOB_SPAWN_WHITELIST,
                "Natural mob spawn whitelist. RiftFlux mobs without module spawn defaults only spawn naturally when listed here. A whitelist row replaces that mob's module defaults or existing biome spawn entries.\n"
                        + "Format: mobname|spawnweight|min-max group size|dimension ids|biome types|biome names or ids|events|spawn ticks|min Y|max Y|despawn after event|weather|star colours|moon phases\n"
                        + "Rows add mobs to the natural spawn pool alongside each biome's own mobs; they do not remove other mobs (only WhitelistOnlyBiomes does that).\n"
                        + "The special mob name invasion:night_mobs adds Invasion's natural night mobs (requires Invasion night-spawns-enabled).\n"
                        + "Spawn weight is relative to other entries in the same biome and creature type: higher = more common, lower = rarer. A whitelist entry with weight 0 is ignored.\n"
                        + "A biome name/id may override the entry weight with biome(weight), for example Jungle(60), Desert(40), Taiga(500). Higher per-biome weight = more common in that biome.\n"
                        + "Leave dimension ids empty for every dimension. Leave biome types and biome names/ids empty for every biome in the matched dimensions.\n"
                        + "Separate dimensions, biome types, or biome names/ids with commas. Biome types are Forge BiomeDictionary tags such as forest, magic, dry, river, swamp. The aliases ice and icy map to the snowy tag.\n"
                        + "Biome names/ids accept exact biome display names, numeric ids, id:123, name:Biome Name, or the special token wheatfield. Names are resolved to numeric biome ids once at startup; spawn checks do not perform string matching.\n"
                        + "Use the Forge 1.7.10 entity id for RiftFlux mobs, for example riftflux.BlackWidow or riftflux.quackling, to avoid matching another mod's entity with the same simple name. riftflux: still resolves as an alias.\n"
                        + "Optional events: mist, day_mist, night_mist, fog, day_fog, night_fog, weather_fog, star_shower, sun (any sun event), moon (any moon event), clear (no event active), "
                        + "or any name from CelestialSunEventNames / CelestialMoonEventNames such as sunspiked or moonphases. "
                        + "Commas separate alternatives (any one may match); + requires several at once, for example mist+sunspiked. Empty = any event.\n"
                        + "Optional weather (comma separated, any may match): clear, rain, thunder. rain means rain without thunder; thunder means a thunderstorm. Empty = any weather.\n"
                        + "Optional star colours (comma separated): colours from CelestialStarColorWeights as names, RRGGBB, or 0xRRGGBB; matches at night while the stars show that colour. Empty = any.\n"
                        + "Optional moon phases (comma separated): full_moon, waning_gibbous, last_quarter, waning_crescent, new_moon, waxing_crescent, first_quarter, waxing_gibbous, or 0-7. Empty = any.\n"
                        + "Optional spawn ticks: start:end (start inclusive, end exclusive), night (13000:23000), or all (whole day). Wraps at midnight; equal ticks means no spawning. Empty = no per-mob time limit. Explicit time windows replace the global surface hostile time/daylight restriction; grace period, moon restrictions and block light rules still apply.\n"
                        + "Optional min/max Y are inclusive, 0..255. Empty defaults to 0/255. All fields in one row must match; separate rows are alternatives.\n"
                        + "Optional despawn after event is true/false. Rows with events, weather, star colours, or moon phases default to true, so naturally spawned mobs are removed once those conditions end (checked once per second); tamed mobs are kept. Use false to keep an event-spawned mob permanently.\n"
                        + "Structure and manual mob spawning are not configured here."
        );
        mobSpawnWhitelist = sanitizeMobSpawnRules(mobSpawnWhitelist);
        config.getCategory(MOB_SPAWNING_CATEGORY).get("Whitelist").set(mobSpawnWhitelist);

        mobSpawnBlacklist = config.getStringList(
                "Blacklist",
                MOB_SPAWNING_CATEGORY,
                DEFAULT_MOB_SPAWN_BLACKLIST,
                "Natural mob spawn blacklist using the same fields as Whitelist. Spawn weight and group size are ignored here.\n"
                        + "Blacklist entries take precedence over whitelist entries, so a mob can be whitelisted for a dimension/type and then blocked from one biome name/id."
        );
        mobSpawnBlacklist = sanitizeMobSpawnRules(mobSpawnBlacklist);
        config.getCategory(MOB_SPAWNING_CATEGORY).get("Blacklist").set(mobSpawnBlacklist);

        mobSpawnWhitelistOnlyBiomes = config.getStringList(
                "WhitelistOnlyBiomes",
                MOB_SPAWNING_CATEGORY,
                DEFAULT_MOB_SPAWN_WHITELIST_ONLY_BIOMES,
                "Biome names or ids where natural spawning is locked to mobs that have a matching Whitelist entry for that biome.\n"
                        + "Any existing vanilla/mod spawn-list entries in these biomes are removed unless that mob is whitelisted here. CheckSpawn also denies unlisted mobs in these biomes.\n"
                        + "Accepts exact biome display names, numeric ids, id:123, name:Biome Name, or wheatfield. Names are resolved once at startup."
        );
        mobSpawnWhitelistOnlyBiomes = sanitizeBiomeNameIdList(mobSpawnWhitelistOnlyBiomes);
        config.getCategory(MOB_SPAWNING_CATEGORY).get("WhitelistOnlyBiomes").set(mobSpawnWhitelistOnlyBiomes);

        mobCapMonster = config.getInt("MobCapMonster", MOB_SPAWNING_CATEGORY, 70, 0, 10000,
                "Natural spawn cap for the monster creature type (vanilla default 70). Requires restart.");
        mobCapCreature = config.getInt("MobCapCreature", MOB_SPAWNING_CATEGORY, 10, 0, 10000,
                "Natural spawn cap for the creature (passive animal) type (vanilla default 10). Requires restart.");
        mobCapAmbient = config.getInt("MobCapAmbient", MOB_SPAWNING_CATEGORY, 15, 0, 10000,
                "Natural spawn cap for the ambient type, such as bats (vanilla default 15). Requires restart.");
        mobCapWaterCreature = config.getInt("MobCapWaterCreature", MOB_SPAWNING_CATEGORY, 5, 0, 10000,
                "Natural spawn cap for the water creature type, such as squid (vanilla default 5). Requires restart.");
        mobSpawnIntervalMonster = config.getInt("MobSpawnIntervalMonster", MOB_SPAWNING_CATEGORY, 200, 1, 72000,
                "Length in ticks of one monster spawn cycle (20 ticks = 1 second; vanilla runs a full pass every tick). "
                        + "Each cycle counts mobs once and then visits every chunk near players once, a few chunks per tick spread evenly over the cycle, "
                        + "so spawning is a steady trickle with no lag spikes. Longer cycles do less work but refill emptied areas (mainly caves) more slowly. "
                        + "Cycles of different types and dimensions start on different ticks. The same applies to the other MobSpawnInterval options. Requires restart.");
        mobSpawnMinPlayerDistance = config.getInt("MobSpawnMinPlayerDistance", MOB_SPAWNING_CATEGORY, 24, 0, 128,
                "Used when MobSpawnPlayerDistanceInChunks is false. Chunks within this many blocks of a player (horizontally) are skipped for natural spawning, so mobs appear away from players and walk in. "
                        + "Checked once per chunk instead of on every spawn attempt (vanilla checks each attempt against 24 blocks); a mob can still land up to "
                        + "about 20 blocks closer than this, because spawn attempts wander from their chunk, but never right on top of a player. "
                        + "Raise it to keep spawns farther away; 0 disables the rule. Requires restart.");
        mobSpawnPlayerDistanceInChunks = config.getBoolean("MobSpawnPlayerDistanceInChunks", MOB_SPAWNING_CATEGORY, true,
                "If true, natural spawning skips chunks within MobSpawnMinPlayerChunkDistance chunks of a player's chunk instead of using "
                        + "MobSpawnMinPlayerDistance in blocks. Cheapest option: blocked chunks are marked only when a player changes chunk, and each "
                        + "spawn chunk is then one lookup. The gap from the player depends on where they stand in their chunk. Requires restart.");
        mobSpawnMinPlayerChunkDistance = config.getInt("MobSpawnMinPlayerChunkDistance", MOB_SPAWNING_CATEGORY, 1, -1, 8,
                "Used when MobSpawnPlayerDistanceInChunks is true. Chunks within this many chunks of a player's chunk get no natural spawns: "
                        + "1 = the player's chunk and the 8 around it (mobs start roughly 16-32 blocks away, similar to vanilla's 24), "
                        + "0 = only the player's own chunk, -1 = no gap. Requires restart.");
        mobSpawnPlayerGroupRange = config.getInt("MobSpawnPlayerGroupRange", MOB_SPAWNING_CATEGORY, 3, 0, 8,
                "With MobSpawnPerPlayerCap, players within this many chunks of each other share one mob cap, since their 17x17-chunk spawn areas "
                        + "mostly overlap. Grouped players cost the same as one player during spawning. 0 = only players in the same chunk share. Requires restart.");
        mobCapCountsSpawnListTypes = config.getBoolean("MobCapCountsSpawnListTypes", MOB_SPAWNING_CATEGORY, true,
                "If true, every mob counts toward the mob cap of each creature type it spawns as (its biome spawn list entries), as well as "
                        + "the vanilla type of its base class. Vanilla only counts EntityAnimal subclasses toward the creature cap, so mobs registered "
                        + "as creatures that are not animals (More Creeps mandogs and many others) spawn without any cap and pile up. Mobs that override "
                        + "isCreatureType keep their own answer. False = vanilla counting. Requires restart.");
        mobSpawnHardCap = config.getBoolean("MobSpawnHardCap", MOB_SPAWNING_CATEGORY, true,
                "If true, a natural spawn pass stops once it has spawned enough mobs to reach that type's mob cap. "
                        + "Vanilla checks the cap only before the pass, so one pass can overshoot it many times over, especially water mobs in oceans. Requires restart.");
        mobSpawnPerPlayerCap = config.getBoolean("MobSpawnPerPlayerCap", MOB_SPAWNING_CATEGORY, true,
                "If true, each player gets their own mob cap, counting only mobs within 8 chunks of them, and a chunk can only spawn mobs "
                        + "while a player in range of it is under their cap. The per-player cap matches a lone vanilla player (MobCap x 289 / 256). "
                        + "If false, vanilla's shared world cap is used, scaled by all chunks near any player, so mobs gathered around one player block spawning for others. Requires restart.");
        mobSpawnIntervalCreature = config.getInt("MobSpawnIntervalCreature", MOB_SPAWNING_CATEGORY, 400, 1, 72000,
                "Length in ticks of one creature (passive animal) spawn cycle (20 ticks = 1 second; vanilla runs a pass every 400 ticks). Requires restart.");
        mobSpawnIntervalAmbient = config.getInt("MobSpawnIntervalAmbient", MOB_SPAWNING_CATEGORY, 200, 1, 72000,
                "Length in ticks of one ambient (bats and similar) spawn cycle (20 ticks = 1 second; vanilla runs a pass every tick). Requires restart.");
        mobSpawnIntervalWaterCreature = config.getInt("MobSpawnIntervalWaterCreature", MOB_SPAWNING_CATEGORY, 60, 1, 72000,
                "Length in ticks of one water creature (squid, fish) spawn cycle (20 ticks = 1 second; vanilla runs a pass every tick). "
                        + "Kept shorter so water near a moving boat still fills in. Requires restart.");

        mobSpawnerActivationCheckInterval = config.getInt(
                "ActivationCheckInterval",
                MOB_SPAWNER_CATEGORY,
                20,
                1,
                200,
                "Ticks between each mob spawner's check for a player within its activation range (vanilla checks every tick on client and server, "
                        + "looping over every player). Spawners wake up or go idle up to this many ticks later. Checks are staggered between spawners. "
                        + "1 = vanilla. Requires restart."
        );
        mobSpawnerDropsCageBlock = config.getBoolean(
                "DropCageBlock",
                MOB_SPAWNER_CATEGORY,
                true,
                "Breaking a mob spawner with a pickaxe drops a Monster Cage. Empty cages are decorative. "
                        + "When Kimchi is enabled, his owner can capture and release him using a cage. Requires restart."
        );
        mobSpawnerMaxNearbyMobs = config.getInt(
                "MaxNearbyMobs",
                MOB_SPAWNER_CATEGORY,
                -1,
                -1,
                1000,
                "Overrides how many of a spawner's mob may be near it before it stops spawning (vanilla 6, stored per spawner). "
                        + "-1 = use each spawner's own value; 0 = no limit, which also skips the nearby mob search entirely. Requires restart."
        );
        mobSpawnerGlobalSpawnCap = config.getInt(
                "GlobalSpawnCap",
                MOB_SPAWNER_CATEGORY,
                100,
                0,
                Integer.MAX_VALUE,
                "Maximum successful mob spawns allowed over each mob spawner block's lifetime. "
                        + "0 makes spawners unlimited unless Whitelist contains an override for their mob."
        );
        mobSpawnerSpawnCapWhitelist = config.getStringList(
                "Whitelist",
                MOB_SPAWNER_CATEGORY,
                new String[0],
                "Per-mob spawner cap overrides. These entries always override GlobalSpawnCap, including 0 for unlimited spawning.\n"
                        + "Format: registered entity id=cap. Examples: Blaze=70, Slime=50, riftflux.BlackWidow=25."
        );
        showMobSpawnerCapTextBackground = config.getBoolean(
                "ShowTextBackground",
                MOB_SPAWNER_CATEGORY,
                false,
                "If true, highlighted mob spawner count text has a translucent black background. Disabled by default."
        );
        mobSpawnerCapTextHeightOffset = config.getFloat(
                "TextHeightOffset",
                MOB_SPAWNER_CATEGORY,
                0.35F,
                -2.0F,
                10.0F,
                "Vertical offset in blocks above the mob spawner's top face for highlighted count text."
        );
        com.voidsrift.riftflux.spawner.MobSpawnerCapConfig.configure(
                mobSpawnerGlobalSpawnCap,
                mobSpawnerSpawnCapWhitelist
        );

        enableAvatarModule = config.getBoolean(
                "EnableAvatarModule",
                "avatar",
                true,
                "Master switch for the Avatar module (Appa and gliders). Requires restart."
        );

        gliderDyeRecipes = config.getBoolean(
                "GliderDyeRecipes",
                "avatar",
                true,
                "If true, gliders can be recolored with dyes in a crafting grid."
        );
        gliderStackable = config.getBoolean(
                "GliderStackable",
                "avatar",
                false,
                "If true, Avatar gliders can stack. If false, each glider is unstackable."
        );

        gliderUseItemInHand = config.getBoolean(
                "GliderUseItemInHand",
                "avatar",
                false,
                "If true, use the normal item model in-hand instead of the 3D staff model when holding a glider."
        );
        enableGliderHoldAltitude = config.getBoolean(
                "enableGliderHoldAltitude",
                "avatar",
                true,
                "If true, holding the jump key while gliding prevents downward motion and consumes stamina at sprint rate. Works best with DSS enabled."
        );
        gliderFireUpdraft = config.getBoolean(
                "GliderFireUpdraft",
                "avatar",
                true,
                "If true, gliding above fire or a lit campfire rides a rising thermal that lifts the player upwards. "
                        + "Solid blocks between the player and the fire block the updraft. Hold sneak to dive through it."
        );
        gliderUpdraftHeight = config.getInt(
                "GliderUpdraftHeight",
                "avatar",
                16,
                1,
                64,
                "How many blocks above a fire or lit campfire the glider updraft reaches. Lift fades towards the top."
        );
        gliderUpdraftAcceleration = config.getFloat(
                "GliderUpdraftAcceleration",
                "avatar",
                0.12f,
                0.0f,
                1.0f,
                "Upward motion added per tick while gliding through a fire updraft (at full strength, right above the fire)."
        );
        gliderUpdraftMaxRise = config.getFloat(
                "GliderUpdraftMaxRise",
                "avatar",
                0.6f,
                0.0f,
                3.0f,
                "Maximum upward speed (blocks per tick) a fire updraft can push a glider to."
        );
        gliderExplosionBoost = config.getBoolean(
                "GliderExplosionBoost",
                "avatar",
                true,
                "If true, explosions near a gliding player launch them upwards. Requires restart."
        );
        gliderExplosionBoostStrength = config.getFloat(
                "GliderExplosionBoostStrength",
                "avatar",
                1.2f,
                0.0f,
                5.0f,
                "Upward speed (blocks per tick) given to a glider at the centre of an explosion. Fades with distance."
        );

        blockEtFuturumElytraWhileAvatarGliding = config.getBoolean(
                "BlockEtFuturumElytraWhileAvatarGliding",
                "avatar",
                true,
                "If true, Et Futurum Requiem Elytra cannot be activated while Avatar glider mode is active."
        );

        disableEtFuturumElytraFireworkBoost = config.getBoolean(
                "DisableElytraFireworkBoost",
                "etfuturum",
                false,
                "If true, using a firework rocket while flying with an Et Futurum Requiem Elytra no longer boosts the player. Requires restart."
        );

        appaRequireTameToRide = config.getBoolean(
                "AppaRequireTameToRide",
                "avatar",
                true,
                "If true, Appa can only be ridden after being tamed."
        );

        appaRestrictRideToOwner = config.getBoolean(
                "AppaRestrictRideToOwner",
                "avatar",
                false,
                "If true, only the owner can ride a tamed Appa."
        );

        appaAllowMobPassengers = config.getBoolean(
                "AppaAllowMobPassengers",
                "avatar",
                true,
                "If true, non-player mobs can occupy Appa's passenger seats when pushed into them."
        );

        appaMobPassengerWhitelistMode = config.getBoolean(
                "AppaMobPassengerWhitelistMode",
                "avatar",
                false,
                "If false, AppaMobPassengerEntityFilter is a blacklist.\n" +
                        "If true, AppaMobPassengerEntityFilter is a whitelist."
        );

        appaMobPassengerEntityFilter = config.getStringList(
                "AppaMobPassengerEntityFilter",
                "avatar",
                new String[]{
                        "EntityBison",
                        "EntityNimatin",
                        "EntitySootSprite"
                },
                "Entity IDs/class names used to filter which mobs can ride Appa.\n" +
                        "Matches entity ID, class simple name, or full class name.\n" +
                        "Default blocks Appa from mounting itself, Nimatins from riding Appa, and Soot Sprites from riding Appa."
        );
        appaMobPassengerEntityFilter = sanitizeAppaPassengerFilter(appaMobPassengerEntityFilter);
        config.getCategory("avatar")
                .get("AppaMobPassengerEntityFilter")
                .set(appaMobPassengerEntityFilter);

        appaMobPassengerScanIntervalTicks = config.getInt(
                "AppaMobPassengerScanIntervalTicks",
                "avatar",
                5,
                1,
                100,
                "Ticks between Appa's nearby-mob passenger searches while standing still. Lower values detect passengers sooner but perform more AABB queries."
        );

        appaMovementSpeed = config.getFloat(
                "AppaMovementSpeed",
                "avatar",
                0.1F,
                0.0F,
                2.0F,
                "Base movement speed for Appa. Lower values make Appa slower."
        );

        enableTerraModule = config.getBoolean(
                "EnableTerraModule",
                "terraria",
                true,
                "Master switch for the Terraria/TerraMine module (Demon Eye, Eye of Cthulhu, Destroyer, Suspicious Looking Eye, lenses, Ice Rod, and TerraMine chests)."
        );

        demonEyeHealth = config.getFloat(
                "DemonEyeHealth",
                "terraria",
                14.0F,
                1.0F,
                2048.0F,
                "Max health for Demon Eye."
        );

        demonEyeUnhangRange = config.getFloat(
                "DemonEyeUnhangRange",
                "terraria",
                5.0F,
                0.0F,
                128.0F,
                "Distance in blocks at which a hanging Demon Eye wakes and starts flying."
        );

        eyeOfCthulhuHealth = config.getFloat(
                "EyeOfCthulhuHealth",
                "terraria",
                400.0F,
                1.0F,
                2048.0F,
                "Max health for Eye of Cthulhu."
        );

        eyeOfCthulhuExperience = config.getInt(
                "EyeOfCthulhuExperience",
                "terraria",
                3600,
                0,
                1000000,
                "Total experience dropped by Eye of Cthulhu during its death sequence."
        );

        lensDropChance = config.getFloat(
                "LensDropChance",
                "terraria",
                0.23F,
                0.0F,
                1.0F,
                "Chance (0.0-1.0) for a Demon Eye to drop a Lens."
        );

        blackLensDropChance = config.getFloat(
                "BlackLensDropChance",
                "terraria",
                0.01F,
                0.0F,
                1.0F,
                "Chance (0.0-1.0) for a Demon Eye to drop a Black Lens."
        );

        demonEyeDropsRequirePlayerKill = config.getBoolean(
                "DemonEyeDropsRequirePlayerKill",
                "terraria",
                true,
                "Require a direct player kill before Demon Eyes drop loot. Non-player kills drop nothing; player kills still use the configured Demon Eye drop chances."
        );

        eyeOfCthulhuDrops = config.getStringList(
                "EyeOfCthulhuDrops",
                "terraria",
                new String[]{
                        "riftflux:glider_red*1|1.0",
                        "riftflux:whoopie_cushion*1|1.0",
                        "riftflux:ice_rod*1|1.0",
                        "riftflux:respecBook@1*1|1.0"
                },
                "Drops for Eye of Cthulhu.\n" +
                        "Format: modid:item[@meta][*count]|chance (chance can be 0-1 or percent)."
        );

        eyeOfCthulhuMusicEnabled = config.getBoolean(
                "EyeOfCthulhuMusicEnabled",
                "terraria",
                true,
                "If true, plays riftflux:eyeofcthulu while an Eye of Cthulhu is within render distance."
        );

        eyeOfCthulhuDemonEyeWaveCount = config.getInt(
                "EyeOfCthulhuDemonEyeWaveCount",
                "terraria",
                3,
                0,
                128,
                "How many Demon Eyes Eye of Cthulhu summons per wave. Set to 0 to disable wave summoning."
        );

        eyeOfCthulhuDemonEyeWaveIntervalSeconds = config.getInt(
                "EyeOfCthulhuDemonEyeWaveIntervalSeconds",
                "terraria",
                12,
                1,
                3600,
                "Seconds between Eye of Cthulhu Demon Eye summon waves."
        );

        eyeOfCthulhuDemonEyeCap = config.getInt(
                "EyeOfCthulhuDemonEyeCap",
                "terraria",
                18,
                0,
                512,
                "Maximum number of Eye of Cthulhu-summoned Demon Eyes alive at once. Set to 0 to disable wave summoning."
        );

        eyeOfCthulhuDespawnNoPlayerDelaySeconds = config.getInt(
                "EyeOfCthulhuDespawnNoPlayerDelaySeconds",
                "terraria",
                6,
                0,
                120,
                "Delay in seconds before Eye of Cthulhu despawns after no alive player remains in range. Set to 0 for instant despawn."
        );

        eyeOfCthulhuDespawnNoPlayerChunkRadius = config.getInt(
                "EyeOfCthulhuDespawnNoPlayerChunkRadius",
                "terraria",
                8,
                1,
                64,
                "Eye of Cthulhu despawns if no alive player is within this many chunks. 10 chunks = 160 blocks."
        );

        eyeOfCthulhuDespawnNoPlayerRadius = config.getInt(
                "EyeOfCthulhuDespawnNoPlayerRadius",
                "terraria",
                160,
                16,
                512,
                "Deprecated fallback block radius for Eye of Cthulhu despawn distance when chunk radius is not set."
        );

        destroyerEnabled = config.getBoolean(
                "DestroyerEnabled",
                "terraria",
                true,
                "If false, disables spawning and keeping The Destroyer alive while leaving the rest of the Terraria module enabled."
        );

        destroyerMusicEnabled = config.getBoolean(
                "DestroyerMusicEnabled",
                "terraria",
                true,
                "If true, plays riftflux:destroyer while The Destroyer boss bar is active."
        );

        destroyerHealth = config.getFloat(
                "DestroyerHealth",
                "terraria",
                2000.0F,
                1.0F,
                100000.0F,
                "Max health for The Destroyer. Body segment hits are forwarded to this shared health pool."
        );

        destroyerExperience = config.getInt(
                "DestroyerExperience",
                "terraria",
                6000,
                0,
                100000,
                "Total XP dropped by The Destroyer on death."
        );

        destroyerSegmentCount = config.getInt(
                "DestroyerSegmentCount",
                "terraria",
                119,
                1,
                160,
                "Number of body segments spawned behind The Destroyer head."
        );

        destroyerSegmentDistance = config.getFloat(
                "DestroyerSegmentDistance",
                "terraria",
                1.9F,
                0.5F,
                8.0F,
                "Target spacing in blocks between Destroyer segments."
        );

        destroyerDiveDepth = config.getFloat(
                "DestroyerDiveDepth",
                "terraria",
                10.0F,
                1.0F,
                80.0F,
                "Blocks below local terrain The Destroyer dives during its brief burrowing attack."
        );

        destroyerDiveCycleTicks = config.getInt(
                "DestroyerDiveCycleTicks",
                "terraria",
                160,
                40,
                1200,
                "Ticks The Destroyer normally remains above ground between brief burrowing attacks."
        );

        destroyerArmoredHealthThreshold = config.getFloat(
                "DestroyerArmoredHealthThreshold",
                "terraria",
                400.0F,
                0.0F,
                100000.0F,
                "The Destroyer uses its gold armored texture and reduced projectile damage at or below this health."
        );

        destroyerHeadContactDamage = config.getFloat(
                "DestroyerHeadContactDamage",
                "terraria",
                100.0F,
                0.0F,
                10000.0F,
                "Contact damage dealt by The Destroyer head."
        );

        destroyerHeadContactHealthPercent = config.getFloat(
                "DestroyerHeadContactHealthPercent",
                "terraria",
                0.10F,
                0.0F,
                100.0F,
                "Extra head contact damage as a fraction of the target current health. Original value is 0.10 for 10%."
        );

        destroyerBodyContactDamage = config.getFloat(
                "DestroyerBodyContactDamage",
                "terraria",
                16.0F,
                0.0F,
                10000.0F,
                "Contact damage dealt by each Destroyer body segment."
        );

        destroyerBodyContactHealthPercent = config.getFloat(
                "DestroyerBodyContactHealthPercent",
                "terraria",
                0.04F,
                0.0F,
                100.0F,
                "Extra body segment contact damage as a fraction of the target current health. Original value is 0.04 for 4%."
        );

        destroyerProbeContactDamage = config.getFloat(
                "DestroyerProbeContactDamage",
                "terraria",
                12.0F,
                0.0F,
                10000.0F,
                "Contact damage dealt by Destroyer Probes."
        );

        destroyerProbeContactHealthPercent = config.getFloat(
                "DestroyerProbeContactHealthPercent",
                "terraria",
                0.03333334F,
                0.0F,
                100.0F,
                "Extra probe contact damage as a fraction of the target current health. Original value is 0.03333334 for 1/30."
        );

        destroyerHeadLaserDamage = config.getFloat(
                "DestroyerHeadLaserDamage",
                "terraria",
                6.0F,
                0.0F,
                10000.0F,
                "Damage dealt by The Destroyer head laser."
        );

        destroyerHeadLaserMaxHealthPercent = config.getFloat(
                "DestroyerHeadLaserMaxHealthPercent",
                "terraria",
                0.0F,
                0.0F,
                100.0F,
                "Extra head laser damage as a fraction of target max health. Original Destroyer laser damage is flat, so default is 0."
        );

        destroyerBodyLaserDamage = config.getFloat(
                "DestroyerBodyLaserDamage",
                "terraria",
                4.5F,
                0.0F,
                10000.0F,
                "Damage dealt by body segment lasers."
        );

        destroyerProbeLaserDamage = config.getFloat(
                "DestroyerProbeLaserDamage",
                "terraria",
                4.0F,
                0.0F,
                10000.0F,
                "Damage dealt by Destroyer Probe lasers."
        );

        destroyerHeadLaserCooldownTicks = config.getInt(
                "DestroyerHeadLaserCooldownTicks",
                "terraria",
                30,
                1,
                1200,
                "Ticks between head laser shots."
        );

        destroyerBodyLaserCooldownTicks = config.getInt(
                "DestroyerBodyLaserCooldownTicks",
                "terraria",
                30,
                1,
                1200,
                "Ticks between laser shots for body segments that can fire."
        );

        destroyerProbeLaserCooldownTicks = config.getInt(
                "DestroyerProbeLaserCooldownTicks",
                "terraria",
                40,
                1,
                1200,
                "Ticks between Destroyer Probe laser shots."
        );

        destroyerBodyLaserEverySegments = config.getInt(
                "DestroyerBodyLaserEverySegments",
                "terraria",
                1,
                1,
                160,
                "Only every Nth body segment can fire body lasers. The original Destroyer allows every segment to fire."
        );

        destroyerLaserLifetimeTicks = config.getInt(
                "DestroyerLaserLifetimeTicks",
                "terraria",
                100,
                20,
                600,
                "Maximum lifetime for Destroyer laser projectiles in ticks."
        );

        destroyerProbesEnabled = config.getBoolean(
                "DestroyerProbesEnabled",
                "terraria",
                true,
                "If true, The Destroyer can spawn Probe adds during the fight."
        );

        destroyerProbeHealth = config.getFloat(
                "DestroyerProbeHealth",
                "terraria",
                32.0F,
                1.0F,
                10000.0F,
                "Max health for Destroyer Probes."
        );

        destroyerProbeChance = config.getInt(
                "DestroyerProbeChance",
                "terraria",
                110,
                1,
                100000,
                "One-in-N chance for the head to spawn a Probe after firing a head laser."
        );

        destroyerProbeCooldownTicks = config.getInt(
                "DestroyerProbeCooldownTicks",
                "terraria",
                0,
                0,
                12000,
                "Minimum ticks between Probe spawns. Original behavior has no separate cooldown beyond the spawn chance."
        );

        destroyerProbeLifetimeTicks = config.getInt(
                "DestroyerProbeLifetimeTicks",
                "terraria",
                1200,
                20,
                24000,
                "Maximum lifetime for Destroyer Probes in ticks."
        );

        destroyerDespawnNoPlayerDelaySeconds = config.getInt(
                "DestroyerDespawnNoPlayerDelaySeconds",
                "terraria",
                6,
                0,
                120,
                "Delay in seconds before The Destroyer despawns after no alive player remains in range. Set to 0 for instant despawn."
        );

        destroyerDespawnNoPlayerChunkRadius = config.getInt(
                "DestroyerDespawnNoPlayerChunkRadius",
                "terraria",
                10,
                1,
                64,
                "The Destroyer despawns if no alive player is within this many chunks."
        );

        destroyerDrops = config.getStringList(
                "DestroyerDrops",
                "terraria",
                new String[]{
                        "minecraft:diamond*8|1.0",
                        "minecraft:redstone*32|1.0",
                        "minecraft:gold_ingot*16|0.75"
                },
                "Drops for The Destroyer.\n" +
                        "Format: modid:item[@meta][*count]|chance (chance can be 0-1 or percent)."
        );

        iceRodBlockLifetimeSeconds = config.getFloat(
                "IceRodBlockLifetimeSeconds",
                "terraria",
                16.0F,
                0.05F,
                300.0F,
                "How long Ice Rod summoned blocks last before disappearing."
        );

        iceRodDurability = config.getInt(
                "IceRodDurability",
                "terraria",
                1024,
                0,
                32767,
                "Max durability for Ice Rod. Set to 0 for infinite durability."
        );

        iceRodSpawnDistance = config.getFloat(
                "IceRodSpawnDistance",
                "terraria",
                3.0F,
                1.0F,
                16.0F,
                "Distance in blocks in front of the player where Ice Rod places Magic Ice when no block is targeted. Supports decimals (for example 2.5)."
        );

        iceRodPlacementPreviewEnabled = config.getBoolean(
                "IceRodPlacementPreviewEnabled",
                "terraria",
                true,
                "If true, holding the Ice Rod shows a preview box of the block position that will be placed."
        );

        iceRodUseLegendGearMana = config.getBoolean(
                "IceRodUseLegendGearMana",
                "terraria",
                true,
                "If true, Ice Rod uses LegendGear mana (shows mana HUD while held and consumes IceRodLegendGearManaCost mana units per cast)."
        );

        iceRodLegendGearManaCost = config.getFloat(
                "IceRodLegendGearManaCost",
                "terraria",
                0.25F,
                0.0F,
                40.0F,
                "LegendGear mana consumed per Ice Rod cast when IceRodUseLegendGearMana is enabled. 1.0 = half a mana star."
        );

        magicIceRequireSilkTouch = config.getBoolean(
                "MagicIceRequireSilkTouch",
                "terraria",
                true,
                "If true, temporary Magic Ice only drops permanent Magic Ice when broken with Silk Touch."
        );

        magicPowderPermanentBlockConversionEnabled = config.getBoolean(
                "MagicPowderPermanentBlockConversionEnabled",
                "terraria",
                true,
                "If true, right-clicking temporary Bubble, Magic Ice, or Somaria blocks with Magic Powder makes them permanent."
        );

        caneOfSomariaBlockLifetimeSeconds = config.getFloat(
                "CaneOfSomariaBlockLifetimeSeconds",
                "terraria",
                24.0F,
                0.05F,
                300.0F,
                "How long Cane of Somaria summoned blocks last before disappearing."
        );

        caneOfSomariaDurability = config.getInt(
                "CaneOfSomariaDurability",
                "terraria",
                1024,
                0,
                32767,
                "Max durability for Cane of Somaria. Set to 0 for infinite durability."
        );

        caneOfSomariaSpawnDistance = config.getFloat(
                "CaneOfSomariaSpawnDistance",
                "terraria",
                4.0F,
                1.0F,
                16.0F,
                "Distance in blocks in front of the player where Cane of Somaria places Somaria Blocks when no block is targeted. Supports decimals (for example 2.5)."
        );

        caneOfSomariaPlacementPreviewEnabled = config.getBoolean(
                "CaneOfSomariaPlacementPreviewEnabled",
                "terraria",
                true,
                "If true, holding the Cane of Somaria shows a preview box of the block position that will be placed."
        );

        caneOfSomariaUseLegendGearMana = config.getBoolean(
                "CaneOfSomariaUseLegendGearMana",
                "terraria",
                true,
                "If true, Cane of Somaria uses LegendGear mana (shows mana HUD while held and consumes CaneOfSomariaLegendGearManaCost mana units per cast)."
        );

        caneOfSomariaLegendGearManaCost = config.getFloat(
                "CaneOfSomariaLegendGearManaCost",
                "terraria",
                0.5F,
                0.0F,
                40.0F,
                "LegendGear mana consumed per Cane of Somaria cast when CaneOfSomariaUseLegendGearMana is enabled. 1.0 = half a mana star."
        );

        somariaBlockRequireSilkTouch = config.getBoolean(
                "SomariaBlockRequireSilkTouch",
                "terraria",
                true,
                "If true, temporary Somaria Blocks only drop Somaria Blocks when broken with Silk Touch."
        );

        somariaBlockRequirePickaxeToDrop = config.getBoolean(
                "SomariaBlockRequirePickaxeToDrop",
                "terraria",
                true,
                "If true, temporary Somaria Blocks require a pickaxe to drop as an item when mined."
        );

        whoopieCushionKnockbackEnabled = config.getBoolean(
                "WhoopieCushionKnockbackEnabled",
                "terraria",
                true,
                "If true, right-clicking Whoopie Cushion knocks nearby mobs upward and away."
        );

        whoopieCushionKnockbackRadius = config.getFloat(
                "WhoopieCushionKnockbackRadius",
                "terraria",
                2.5F,
                0.0F,
                16.0F,
                "Radius around the player to affect mobs when using Whoopie Cushion."
        );

        whoopieCushionKnockbackStrength = config.getFloat(
                "WhoopieCushionKnockbackStrength",
                "terraria",
                2.5F,
                0.0F,
                10.0F,
                "Knockback strength multiplier for Whoopie Cushion mob launch."
        );
        whoopieCushionLegendGearManaCost = config.getFloat(
                "WhoopieCushionLegendGearManaCost",
                "terraria",
                0.25F,
                0.0F,
                20.0F,
                "LegendGear mana consumed per Whoopie Cushion use when LegendGear is enabled. 2.0 = one full mana icon."
        );

        terraMushroomSpawnAttempts = config.getInt(
                "TerraMushroomSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Terra Mushroom generation (surface). 1 = always, 0 = disabled."
        );

        daybloomSpawnAttempts = config.getInt(
                "DaybloomSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Daybloom generation (surface). 1 = always, 0 = disabled."
        );

        blinkrootSpawnAttempts = config.getInt(
                "BlinkrootSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Blinkroot generation (underground). 1 = always, 0 = disabled."
        );

        waterleafSpawnAttempts = config.getInt(
                "WaterleafSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Waterleaf generation (underground). 1 = always, 0 = disabled."
        );

        deathweedSpawnAttempts = config.getInt(
                "DeathweedSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Deathweed generation (underground). 1 = always, 0 = disabled."
        );

        fireblossomSpawnAttempts = config.getInt(
                "FireblossomSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Fireblossom generation (underground). 1 = always, 0 = disabled."
        );

        jungleSporeSpawnAttempts = config.getInt(
                "JungleSporeSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Jungle Spore generation (underground jungle). 1 = always, 0 = disabled."
        );

        moonglowSpawnAttempts = config.getInt(
                "MoonglowSpawnAttempts",
                "terraria",
                33,
                0,
                10000,
                "1 in N chance per chunk to attempt Moonglow generation (underground jungle). 1 = always, 0 = disabled."
        );

        terraMushroomRequireShears = config.getBoolean(
                "TerraMushroomRequireShears",
                "terraria",
                false,
                "If true, Terra Mushroom only drops itself when harvested with shears."
        );

        daybloomRequireShears = config.getBoolean(
                "DaybloomRequireShears",
                "terraria",
                false,
                "If true, Daybloom only drops itself when harvested with shears."
        );

        blinkrootRequireShears = config.getBoolean(
                "BlinkrootRequireShears",
                "terraria",
                false,
                "If true, Blinkroot only drops itself when harvested with shears."
        );

        waterleafRequireShears = config.getBoolean(
                "WaterleafRequireShears",
                "terraria",
                false,
                "If true, Waterleaf only drops itself when harvested with shears."
        );

        deathweedRequireShears = config.getBoolean(
                "DeathweedRequireShears",
                "terraria",
                false,
                "If true, Deathweed only drops itself when harvested with shears."
        );

        fireblossomRequireShears = config.getBoolean(
                "FireblossomRequireShears",
                "terraria",
                false,
                "If true, Fireblossom only drops itself when harvested with shears."
        );

        jungleSporeRequireShears = config.getBoolean(
                "JungleSporeRequireShears",
                "terraria",
                false,
                "If true, Jungle Spore only drops itself when harvested with shears."
        );

        moonglowRequireShears = config.getBoolean(
                "MoonglowRequireShears",
                "terraria",
                false,
                "If true, Moonglow only drops itself when harvested with shears."
        );

        enableLegendGearModule = config.getBoolean(
                "EnableLegendGearModule",
                "legendgear",
                true,
                "Master switch for integrated LegendGear content (items, blocks, entities, rituals, mana, and worldgen)."
        );

        legendGearManaArmorOverlayEnabled = config.getBoolean(
                "ShowArmorOnManaBar",
                "legendgear",
                false,
                "Client-side display option. If true, armor is shown on the LegendGear mana bar with orange/mixed icons. If false, the mana bar uses its normal blue icons regardless of equipped armor."
        );

        enableLocalLooksModule = config.getBoolean(
                "EnableLocalLooksModule",
                "locallooks",
                true,
                "If true, crouch-right-clicking the LegendGear Magic Mirror opens the LocalLooks per-server skin editor while normal right-click teleportation remains enabled."
        );
        localLooksKillTrophies = config.getBoolean(
                "KillTrophies",
                "locallooks",
                true,
                "If true, killing another player adds their current skin to your Magic Mirror trophy collection. Collections are stored in the server world, so each server keeps its own."
        );
        localLooksKillTrophyLimit = config.getInt(
                "KillTrophyLimit",
                "locallooks",
                32,
                1,
                256,
                "Maximum skins kept in each player's trophy collection. Killing the same player again refreshes their entry; the oldest entry is dropped when full."
        );
        localLooksKillTrophyLostOnDeath = config.getBoolean(
                "KillTrophyLostOnDeath",
                "locallooks",
                true,
                "If true, being killed by a player removes that player's skin from your trophy collection."
        );

        legendGearEnableLegacyLegendGear = config.getBoolean(
                "EnableLegacyLegendGear",
                "legendgear",
                true,
                "If true, restores the missing 1.5.2 LegendGear legacy items and blocks inside the integrated LegendGear module."
        );

        legendGearSoulTetherEnabled = config.getBoolean(
                "EnableSoulTether",
                "legendgear",
                true,
                "If false, disables both the legacy Soul Tether enchantment and the ritual-applied Soul Tether item effect."
        );

        legendGearLegacyFocusEnchantmentId = getEnchantmentId(
                "legacyFocusEnchantmentId",
                "legendgear",
                246,
                "Enchantment ID for the legacy LegendGear Focus enchantment."
        );

        legendGearLegacySoulTetherEnchantmentId = getEnchantmentId(
                "legacySoulTetherEnchantmentId",
                "legendgear",
                247,
                "Enchantment ID for the legacy LegendGear Soul Tether enchantment."
        );

        legendGearLegacyBombBagCapacity = clampInt(
                config.getInt(
                        "legacyBombBagCapacity",
                        "legendgear",
                        50,
                        0,
                        999,
                        "Maximum bomb capacity for the legacy Bomb Bag."
                ),
                0,
                999
        );

        legendGearLegacyBombMaxStackSize = clampInt(
                config.getInt(
                        "legacyBombMaxStackSize",
                        "legendgear",
                        16,
                        1,
                        64,
                        "Maximum inventory stack size for legacy Bomb items."
                ),
                1,
                64
        );

        legendGearLegacyBombDamage = config.getInt(
                "legacyBombDamage",
                "legendgear",
                5,
                0,
                1024,
                "Damage dealt by legacy bombs and bomb flowers."
        );

        legendGearLegacyBombFuseTimeTicks = clampInt(
                config.getInt(
                        "legacyBombFuseTimeTicks",
                        "legendgear",
                        120,
                        1,
                        12000,
                        "Fuse time in ticks for legacy bombs before they explode."
                ),
                1,
                12000
        );

        legendGearLegacyBombExplosionStrength = config.getFloat(
                "legacyBombExplosionStrength",
                "legendgear",
                4.0F,
                0.0F,
                128.0F,
                "Explosion strength used for legacy bomb blast radius, knockback, and bombable block reach."
        );

        legendGearLegacyBombsIgniteExplosiveBlocks = config.getBoolean(
                "legacyBombsIgniteExplosiveBlocks",
                "legendgear",
                true,
                "If true, legacy bomb blasts ignite TNT and compatible explosive blocks in their blast radius. If false, explosive blocks are not triggered by legacy bomb blasts."
        );

        legendGearLegacyBombFlowerPlaceAnywhere = config.getBoolean(
                "legacyBombFlowerPlaceAnywhere",
                "legendgear",
                true,
                "If true, legacy Bomb Flowers can be placed on nearly any non-air support block without requiring lava adjacency."
        );

        legendGearLegacyBombFlowerPlaceOnAnyBlockNearLava = config.getBoolean(
                "legacyBombFlowerPlaceOnAnyBlockNearLava",
                "legendgear",
                false,
                "If true, legacy Bomb Flowers can be placed on any non-air support block as long as they still have their lava adjacency."
        );

        legendGearLegacyBombFlowerPickupWithShears = config.getBoolean(
                "legacyBombFlowerPickupWithShears",
                "legendgear",
                true,
                "If true, legacy Bomb Flowers can be picked up intact with shears."
        );

        legendGearLegacyBombFlowerPickupWithSilkTouch = config.getBoolean(
                "legacyBombFlowerPickupWithSilkTouch",
                "legendgear",
                true,
                "If true, legacy Bomb Flowers can be picked up intact when broken with Silk Touch."
        );
        legendGearLegacyBombFlowerMobTrigger = config.getBoolean(
                "legacyBombFlowerMobTrigger",
                "legendgear",
                true,
                "If true, non-player living mobs that walk into a live legacy Bomb Flower will trigger its bomb."
        );

        legendGearLegacyClayJarItemCapacity = config.getInt(
                "legacyClayJarItemCapacity",
                "legendgear",
                512,
                1,
                32767,
                "Maximum number of one stackable item type that a legacy Clay Jar can store. Unstackable items are always limited to 1."
        );

        legendGearLegacyClayJarSneakPickupEnabled = config.getBoolean(
                "legacyClayJarSneakPickupEnabled",
                "legendgear",
                true,
                "If true, sneak-right-clicking an empty-handed legacy Clay Jar picks it up intact with all contents preserved."
        );

        legendGearLegacyClayJarUndergroundGenEnabled = config.getBoolean(
                "legacyClayJarUndergroundGenEnabled",
                "legendgear",
                true,
                "If true, legacy Clay Jars can generate underground on cave floors."
        );

        legendGearLegacyClayJarUndergroundSpawnChance = config.getInt(
                "legacyClayJarUndergroundSpawnChance",
                "legendgear",
                2,
                0,
                256,
                "Underground legacy Clay Jar spawn attempts per chunk when enabled."
        );

        legendGearLegacyClayJarUndergroundMinY = config.getInt(
                "legacyClayJarUndergroundMinY",
                "legendgear",
                16,
                1,
                255,
                "Minimum Y level for underground legacy Clay Jar generation."
        );

        legendGearLegacyClayJarUndergroundMaxY = config.getInt(
                "legacyClayJarUndergroundMaxY",
                "legendgear",
                64,
                1,
                255,
                "Maximum Y level for underground legacy Clay Jar generation."
        );

        legendGearLegacyClayJarNaturalLootEntries = config.getStringList(
                "legacyClayJarNaturalLootEntries",
                "legendgear",
                new String[]{
                        "minecraft:clay_ball*4-32",
                        "minecraft:sand*16-64",
                        "minecraft:sandstone*4-24"
                },
                "Potential contents for naturally generated legacy Clay Jars. Format: modid:item[*count or *min-max][@meta]. Example: minecraft:sandstone*1-256"
        );

        legendGearLegacyBombableBlocks = config.getStringList(
                "legacyBombableBlocks",
                "legendgear",
                new String[]{"minecraft:cobblestone", "minecraft:tnt"},
                "Block registry names that legacy bombs can break, for example minecraft:cobblestone. Specific metadata is supported with modid:block:meta or modid:block@meta. Ore dictionary entries are also supported with an ore: prefix, for example ore:stone."
        );

        legendGearLegacyMysticShrubDropEntries = config.getStringList(
                "legacyMysticShrubDropEntries",
                "legendgear",
                DEFAULT_LEGACY_MYSTIC_SHRUB_DROP_ENTRIES,
                "Independent normal legacy Mystic Shrub drop rolls.\n" +
                        "Syntax: item_or_alias[*count or *min-max][@meta]|chance\n" +
                        "Chance accepts 0.05 or 5 for 5%.\n" +
                        "Examples: riftflux:heartPickup*1|20  or  minecraft:arrow*1-3|0.5."
        );
        if (Arrays.equals(legendGearLegacyMysticShrubDropEntries, OLD_DEFAULT_LEGACY_MYSTIC_SHRUB_DROP_ENTRIES)) {
            legendGearLegacyMysticShrubDropEntries = DEFAULT_LEGACY_MYSTIC_SHRUB_DROP_ENTRIES.clone();
            config.getCategory("legendgear").get("legacyMysticShrubDropEntries").set(legendGearLegacyMysticShrubDropEntries);
        }

        legendGearLegacyMysticShrubChargedPrizeEntries = config.getStringList(
                "legacyMysticShrubChargedPrizeEntries",
                "legendgear",
                DEFAULT_LEGACY_MYSTIC_SHRUB_CHARGED_PRIZE_ENTRIES,
                "Weighted charged legacy Mystic Shrub prize table.\n" +
                        "Syntax: item_or_alias[*count or *min-max][@meta]|weight\n" +
                        "Exactly one valid entry is chosen when a charged shrub pays out.\n" +
                        "Examples: heartPickup*3|20  or  itemBomb*1-3|5."
        );

        legendGearLegacyMysticShrubGenStarChance = config.getFloat(
                "legacyMysticShrubGenStarChance",
                "legendgear",
                0.3F,
                0.0F,
                1.0F,
                "Chance for a legacy Mystic Shrub cluster to generate in a star shape."
        );

        legendGearLegacyMysticShrubJackpotChance = config.getFloat(
                "legacyMysticShrubJackpotChance",
                "legendgear",
                0.05F,
                0.0F,
                1.0F,
                "Chance for a charged legacy Mystic Shrub to trigger a jackpot prize."
        );

        legendGearLegacyMysticShrubRarity = config.getInt(
                "legacyMysticShrubRarity",
                "legendgear",
                48,
                1,
                1024,
                "Average chunk rarity for legacy Mystic Shrub generation. 1 means every chunk."
        );

        legendGearLegacyMysticShrubBiomeWhitelist = config.getStringList(
                "legacyMysticShrubBiomeWhitelist",
                "legendgear",
                new String[0],
                "Biome IDs, names, or Forge biome dictionary types where legacy Mystic Shrubs may generate. Leave empty to allow every Overworld biome unless blacklisted. Entries are resolved once at startup; generation checks numeric biome IDs only. Special token: wheatfield. Prefixes type: and biometype: are accepted but not required."
        );

        legendGearLegacyMysticShrubBiomeBlacklist = config.getStringList(
                "legacyMysticShrubBiomeBlacklist",
                "legendgear",
                DEFAULT_LEGACY_MYSTIC_SHRUB_BIOME_BLACKLIST,
                "Biome IDs, names, or Forge biome dictionary types where legacy Mystic Shrubs must not generate. This blacklist takes precedence over the whitelist. Entries are resolved once at startup; generation checks numeric biome IDs only. Special token: wheatfield. Prefixes type: and biometype: are accepted but not required."
        );
        if (Arrays.equals(legendGearLegacyMysticShrubBiomeBlacklist, OLD_DEFAULT_LEGACY_MYSTIC_SHRUB_BIOME_BLACKLIST)) {
            legendGearLegacyMysticShrubBiomeBlacklist = DEFAULT_LEGACY_MYSTIC_SHRUB_BIOME_BLACKLIST.clone();
            config.getCategory("legendgear").get("legacyMysticShrubBiomeBlacklist").set(legendGearLegacyMysticShrubBiomeBlacklist);
        }

        legendGearAzuriteBiomeWhitelist = config.getStringList(
                "azuriteBiomeWhitelist",
                "legendgear",
                new String[]{"Hot Springs"},
                "Biomes where Azurite Ore may generate. Default: Hot Springs. Leave empty to allow every Overworld biome unless blacklisted.\n" +
                        "Entries may be biome IDs, exact biome names, name:<name>, or biome dictionary types such as type:HILLS.\n" +
                        "The biome blacklist always takes precedence."
        );

        legendGearAzuriteBiomeBlacklist = config.getStringList(
                "azuriteBiomeBlacklist",
                "legendgear",
                new String[0],
                "Biomes where Azurite Ore must never generate. Uses the same entry format as azuriteBiomeWhitelist and always takes precedence."
        );

        legendGearLegacyMysticShrubDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "legacyMysticShrubDimensionWhitelist",
                "legendgear",
                new String[]{"0", "7"},
                "Dimension IDs where legacy Mystic Shrubs may generate. Default: 0 and 7."
        ));

        legendGearLegacyBombFlowerDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "legacyBombFlowerDimensionWhitelist",
                "legendgear",
                new String[]{"0", "-1"},
                "Dimension IDs where legacy Bomb Flowers may generate. Default: 0 and -1."
        ));

        legendGearLegacyQuiverMaxCapacity = clampInt(
                config.getInt(
                        "legacyQuiverMaxCapacity",
                        "legendgear",
                        999,
                        0,
                        999,
                        "Maximum arrow capacity for the legacy Quiver."
                ),
                0,
                999
        );

        legendGearLegacyQuiverArrowIconX = config.getInt(
                "legacyQuiverArrowIconX",
                "legendgear",
                0,
                -16,
                16,
                "Horizontal pixel offset for the stored arrow icon in the legacy Quiver inventory icon."
        );
        legendGearLegacyQuiverArrowIconY = config.getInt(
                "legacyQuiverArrowIconY",
                "legendgear",
                8,
                -16,
                16,
                "Vertical pixel offset for the stored arrow icon in the legacy Quiver inventory icon."
        );

        legendGearLegacyAllowCandy = config.getBoolean(
                "legacyAllowCandy",
                "legendgear",
                true,
                "If true, legacy Rock Candy items and recipes are enabled."
        );

        legendGearLegacyBombsAllowed = config.getBoolean(
                "legacyBombsAllowed",
                "legendgear",
                true,
                "If true, legacy bombs, bomb bags, and bomb flowers remain active."
        );

        legendGearLegacyEmeraldShardsAllowed = config.getBoolean(
                "legacyEmeraldShardsAllowed",
                "legendgear",
                true,
                "If true, legacy emerald shards stay obtainable (Mystic Shrub rewards; mob drops also need allowEmeraldDrops)."
        );

        legendGearLegacyHeartsAllowed = config.getBoolean(
                "legacyHeartsAllowed",
                "legendgear",
                true,
                "If true, legacy hearts can drop from monsters and Mystic Shrubs."
        );

        legendGearLegacyMagicMirrorAllowed = config.getBoolean(
                "legacyMagicMirrorAllowed",
                "legendgear",
                true,
                "If true, the legacy Magic Mirror recipe and behavior remain enabled."
        );

        legendGearLegacyMagicMirrorDurability = config.getInt(
                "legacyMagicMirrorDurability",
                "legendgear",
                0,
                0,
                32767,
                "Durability for the legacy Magic Mirror. Set to 0 for unlimited uses."
        );

        legendGearLegacyMagicMirrorInventoryOnly = config.getBoolean(
                "legacyMagicMirrorInventoryOnly",
                "legendgear",
                true,
                "Server-authoritative Magic Mirror rule. If true, position capture, use, and teleportation only work while the exact mirror stack is in the player's main inventory, Backhand offhand, Satchels satchel/pouch storage, or equipped RiftFlux rucksack storage."
        );

        legendGearLegacyMagicMirrorInventoryScanIntervalTicks = config.getInt(
                "legacyMagicMirrorInventoryScanIntervalTicks",
                "legendgear",
                400,
                20,
                72000,
                "Server-side interval between Magic Mirror scans of supported extended inventories, in ticks. 20 ticks = 1 second; default 400 ticks = 20 seconds."
        );

        legendGearLegacyMagicMirrorManaEnabled = config.getBoolean(
                "legacyMagicMirrorManaEnabled",
                "legendgear",
                true,
                "If true, holding the legacy Magic Mirror drains LegendGear mana continuously during its 70-tick use. The teleport is cancelled when the configured cost cannot be paid."
        );

        legendGearLegacyMagicMirrorManaCost = config.getFloat(
                "legacyMagicMirrorManaCost",
                "legendgear",
                20.0F,
                0.0F,
                20.0F,
                "Total LegendGear mana drained over one Magic Mirror use. 20 is a full mana bar; 10 is half a bar; 0 disables the cost."
        );

        legendGearLegacyMagicMirrorTeleportEffectsEnabled = config.getBoolean(
                "legacyMagicMirrorTeleportEffectsEnabled",
                "legendgear",
                true,
                "If true, the legacy Magic Mirror shows its charging and teleport particles and sounds. If false, it still drains mana and teleports normally, but without those effects."
        );

        legendGearFortuneCookiePotionEffects = config.getStringList(
                "fortuneCookiePotionEffects",
                "legendgear",
                new String[0],
                "Potion effects Fortune Cookies can apply at random when eaten.\n" +
                        "Format per entry: potionNameOrId,level,durationSeconds.\n" +
                        "Examples: speed,2,30  or  regeneration,1,10.\n" +
                        "Leave empty to keep Fortune Cookies as chat-only."
        );

        legendGearSweetSnackPotionEffects = config.getStringList(
                "sweetSnackPotionEffects",
                "legendgear",
                new String[]{
                        "legendgearManaRegen,2,20",
                        "speed,3,20"
                },
                "Potion effects Star Candy and Poptarts can apply at random when eaten.\n" +
                        "Format per entry: potionNameOrId,level,durationSeconds.\n" +
                        "Examples: legendgearManaRegen,2,20  or  speed,3,20.\n" +
                        "Leave empty to disable random potion effects from those snacks."
        );

        legendGearLegacyMedallionsAllowed = config.getBoolean(
                "legacyMedallionsAllowed",
                "legendgear",
                true,
                "If true, legacy medallions, amulets, and related recipes remain enabled."
        );

        legendGearLegacyMysticShrubAllowed = config.getBoolean(
                "legacyMysticShrubAllowed",
                "legendgear",
                true,
                "If true, legacy Mystic Shrubs remain enabled and can generate in the world."
        );

        legendGearLegacyMysticShrubSuperPrizes = config.getBoolean(
                "legacyMysticShrubSuperPrizes",
                "legendgear",
                true,
                "If true, charged legacy Mystic Shrubs can drop their stronger storm prizes."
        );

        legendGearLegacyQuiverAllowed = config.getBoolean(
                "legacyQuiverAllowed",
                "legendgear",
                true,
                "If true, the legacy Quiver and its loading behavior remain enabled."
        );

        legendGearLegacyHookshotAnyBlock = config.getBoolean(
                "legacyHookshotAnyBlock",
                "legendgear",
                true,
                "If true, the legacy Hookshot can attach to any solid block instead of only wood plus the compatibility list."
        );

        legendGearLegacyHookshotBlocks = config.getStringList(
                "legacyHookshotBlocks",
                "legendgear",
                new String[0],
                "Extra blocks the legacy Hookshot can attach to when legacyHookshotAnyBlock=false. Use registry names such as minecraft:stone or modid:block_name. Wood blocks are always allowed."
        );

        legendGearLegacyHookshotDurability = config.getInt(
                "legacyHookshotDurability",
                "legendgear",
                256,
                0,
                65535,
                "Durability for the legacy Hookshot. Set to 0 for infinite durability."
        );

        legendGearLegacyAeroAmuletDurability = config.getInt(
                "legacyAeroAmuletDurability",
                "legendgear",
                500,
                0,
                65535,
                "Durability for the legacy Aero Amulet. Set to 0 for infinite durability."
        );

        legendGearLegacyGeoAmuletDurability = config.getInt(
                "legacyGeoAmuletDurability",
                "legendgear",
                500,
                0,
                65535,
                "Durability for the legacy Geo Amulet. Set to 0 for infinite durability."
        );

        legendGearLegacyGeoAmuletQuakeDamageMultiplier = config.getFloat(
                "legacyGeoAmuletQuakeDamageMultiplier",
                "legendgear",
                1.2F,
                0.0F,
                1024.0F,
                "Multiplier applied to the fall damage the legacy Geo Amulet prevented when calculating quake damage. Examples: 0.5 halves quake damage, 2.0 doubles it."
        );

        legendGearLegacyPyroAmuletDurability = config.getInt(
                "legacyPyroAmuletDurability",
                "legendgear",
                500,
                0,
                65535,
                "Durability for the legacy Pyro Amulet. Set to 0 for infinite durability."
        );

        legendGearLegacyAmuletsUseBaublesSlot = config.getBoolean(
                "legacyAmuletsUseBaublesSlot",
                "legendgear",
                true,
                "If true and Baubles is installed, legacy amulets work from the Baubles amulet slot."
        );

        legendGearLegacyMedallionEffectsAffectPlayer = config.getBoolean(
                "legacyMedallionEffectsAffectPlayer",
                "legendgear",
                true,
                "If true, legacy medallion effect entities can also affect the player who cast them."
        );

        legendGearLegacyWhirlwindBootsDashSound = config.getBoolean(
                "legacyWhirlwindBootsDashSound",
                "legendgear",
                false,
                "If true, Whirlwind Boots play their legacy dash sound while sprinting."
        );

        legendGearLegacyWhirlwindBootsUseDurability = config.getBoolean(
                "legacyWhirlwindBootsUseDurability",
                "legendgear",
                true,
                "If true, Whirlwind Boots lose durability while sprinting. Set to false for infinite sprint use."
        );

        legendGearLegacyStarbeamRailLaunchStrength = config.getFloat(
                "legacyStarbeamRailLaunchStrength",
                "legendgear",
                1.2F,
                0.0F,
                10.0F,
                "Velocity applied when jumping off a legacy Starbeam Rail."
        );

        legendGearLegacyStarbeamRailConnectionRange = config.getInt(
                "legacyStarbeamRailConnectionRange",
                "legendgear",
                64,
                1,
                256,
                "Maximum block distance for legacy Starbeam Rails to connect to each other."
        );

        legendGearLegacyStarbeamRailNoSlowdown = config.getBoolean(
                "legacyStarbeamRailNoSlowdown",
                "legendgear",
                true,
                "If true, legacy Starbeam Rails do not reduce rider speed from drag or uphill travel."
        );

        legendGearLegacyStarbeamRailNoFallDamage = config.getBoolean(
                "legacyStarbeamRailNoFallDamage",
                "legendgear",
                true,
                "If true, jumping off a legacy Starbeam Rail prevents the fall damage from that launch."
        );

        legendGearLegacyStarbeamRailConnectAcrossTypes = config.getBoolean(
                "legacyStarbeamRailConnectAcrossTypes",
                "legendgear",
                false,
                "If true, legacy Starbeam Rails and placed Infused Star Pieces can connect directly to each other while grinding."
        );

        legendGearLegacyStarbeamRailRightClickAnyDirection = config.getBoolean(
                "legacyStarbeamRailRightClickAnyDirection",
                "legendgear",
                true,
                "If true, right-clicking a legacy Starbeam Rail or Infused Star Piece can start travel even when you are not facing one of its connected rail nodes."
        );

        legendGearLegacyTitanBandBlockBossPickup = config.getBoolean(
                "legacyTitanBandBlockBossPickup",
                "legendgear",
                false,
                "If true, the legacy Titan Band cannot pick up boss entities."
        );

        legendGearLegacyTitanBandPickupBlacklist = config.getStringList(
                "legacyTitanBandPickupBlacklist",
                "legendgear",
                new String[0],
                "Entities the legacy Titan Band cannot pick up. Accepts entity ids, display names, simple class names, or full class names. Examples: Zombie, minecraft:zombie, net.minecraft.entity.monster.EntityZombie."
        );

        legendGearLegacyTitanBandKeepPassengerOnCarrierHurt = config.getBoolean(
                "legacyTitanBandKeepPassengerOnCarrierHurt",
                "legendgear",
                true,
                "If true, taking damage will not force the legacy Titan Band to drop the mob you are carrying."
        );

        legendGearLegacyTitanBandDurability = config.getInt(
                "legacyTitanBandDurability",
                "legendgear",
                150,
                0,
                32767,
                "Durability for the legacy Titan Band. Set to 0 for unlimited durability."
        );

        legendGearLegacyHeadbandOfValorDamageBonusWithArmor = config.getBoolean(
                "legacyHeadbandOfValorDamageBonusWithArmor",
                "legendgear",
                true,
                "If true, the Headband of Valor keeps its damage bonus even while you are wearing other armor."
        );

        legendGearLegacyHeadbandOfValorHeadBaubleDamageBonus = config.getBoolean(
                "legacyHeadbandOfValorHeadBaubleDamageBonus",
                "legendgear",
                true,
                "If true, the Headband of Valor can be equipped in the Baubles head slot and still grants its damage bonus regardless of worn armor."
        );

        legendGearLegacyHeadbandOfValorDurability = config.getInt(
                "legacyHeadbandOfValorDurability",
                "legendgear",
                150,
                0,
                32767,
                "Durability for the Headband of Valor. Set to 0 for unlimited durability."
        );

        legendGearLegacyHeadbandOfValorBonusDamage = config.getFloat(
                "legacyHeadbandOfValorBonusDamage",
                "legendgear",
                3.0F,
                0.0F,
                1024.0F,
                "Flat extra damage granted by the Headband of Valor."
        );

        legendGearLegacyStarbeamRailRightClickTravel = config.getBoolean(
                "legacyStarbeamRailRightClickTravel",
                "legendgear",
                true,
                "If true, right-clicking a legacy Starbeam Rail starts rail travel without needing to jump onto it."
        );

        legendGearMagicProtectionId = getEnchantmentId(
                "magicProtectionID",
                "legendgear",
                110,
                "Enchantment ID for Magic Protection."
        );

        legendGearSpellReachId = getEnchantmentId(
                "spellReachID",
                "legendgear",
                111,
                "Enchantment ID for Reach."
        );

        legendGearSpellSpreadId = getEnchantmentId(
                "spellSpreadID",
                "legendgear",
                112,
                "Enchantment ID for Spread."
        );

        legendGearSpellArmoredId = getEnchantmentId(
                "spellArmoredID",
                "legendgear",
                113,
                "Enchantment ID for Fortitude."
        );

        legendGearAllowEmeraldDrops = config.getBoolean(
                "allowEmeraldDrops",
                "legendgear",
                false,
                "Allow emerald shard drops from mobs and grass, for both the newer and the legacy Legend Gear content."
        );

        legendGearAllowHeartDrops = config.getBoolean(
                "allowHeartDrops",
                "legendgear",
                true,
                "Allow heart drops from mobs and grass."
        );

        legendGearItemSoundVolume = config.getFloat(
                "itemSoundVolume",
                "legendgear",
                0.3F,
                0.0F,
                1.0F,
                "Volume of heart and emerald pickup sounds."
        );

        legendGearFancyExperience = config.getBoolean(
                "fancyExperience",
                "legendgear",
                true,
                "Render fancy rainbow experience orbs."
        );

        legendGearMaxStarwellRetries = config.getInt(
                "maxStarwellRetries",
                "legendgear",
                16,
                0,
                16,
                "Times to retry placing a starwell in a chunk if invalid."
        );

        legendGearStarwellGenerationRarity = config.getInt(
                "starwellGenerationRarity",
                "legendgear",
                200,
                1,
                1000000,
                "Average chunk rarity for Starwell generation. 1 attempts generation in every chunk; 200 preserves the original frequency."
        );

        legendGearStarwellMinY = config.getInt(
                "starwellMinY",
                "legendgear",
                2,
                2,
                255,
                "Minimum inclusive surface Y level where Starwells may generate."
        );

        legendGearStarwellMaxY = config.getInt(
                "starwellMaxY",
                "legendgear",
                255,
                2,
                255,
                "Maximum inclusive surface Y level where Starwells may generate."
        );

        legendGearStarwellBiomeWhitelist = config.getStringList(
                "starwellBiomeWhitelist",
                "legendgear",
                new String[0],
                "Biomes where Starwells may generate. Leave empty to allow every biome unless blacklisted. Entries may be biome IDs, exact biome names, name:<name>, or biome dictionary types such as type:PLAINS."
        );

        legendGearStarwellBiomeBlacklist = config.getStringList(
                "starwellBiomeBlacklist",
                "legendgear",
                new String[0],
                "Biomes where Starwells must never generate. Uses the same entry format as starwellBiomeWhitelist and always takes precedence."
        );

        legendGearFallingStarDamageEnabled = config.getBoolean(
                "fallingStarDamageEnabled",
                "legendgear",
                true,
                "If true, Falling Stars can deal damage on impact and while descending."
        );

        legendGearFallingStarDamage = config.getFloat(
                "fallingStarDamage",
                "legendgear",
                25.0F,
                0.0F,
                2048.0F,
                "Damage dealt by Falling Stars to entities hit mid-air and in the 3x3x3 impact area."
        );
        legendGearNightFallingStarFrequency = config.getFloat(
                "nightFallingStarFrequency",
                "legendgear",
                1.0F,
                0.0F,
                64.0F,
                "Multiplier for natural Falling Star frequency while under open sky at night. 0 disables them, 1 keeps current behavior, 2 makes them happen about twice as often."
        );
        legendGearAprilFoolsBananaFallingStars = config.getBoolean(
                "aprilFoolsBananaFallingStars",
                "legendgear",
                true,
                "If true, Falling Stars render as bananas on April 1."
        );

        legendGearMagicBoomerangInfiniteDurability = config.getBoolean(
                "magicBoomerangInfiniteDurability",
                "legendgear",
                true,
                "If true, the Magic Boomerang does not lose durability."
        );

        legendGearMagicBoomerangDamage = config.getFloat(
                "magicBoomerangDamage",
                "legendgear",
                12.0F,
                0.0F,
                1024.0F,
                "Damage dealt by a direct Magic Boomerang hit."
        );

        legendGearMagicBoomerangBreakPlants = config.getBoolean(
                "magicBoomerangBreakPlants",
                "legendgear",
                false,
                "If true, a thrown Magic Boomerang breaks plant/vine blocks it hits."
        );

        legendGearMagicBoomerangActivateLegacyPlants = config.getBoolean(
                "magicBoomerangActivateLegacyPlants",
                "legendgear",
                true,
                "If true, a thrown Magic Boomerang activates LegendGear Bomb Flowers and Mystic Shrubs even when magicBoomerangBreakPlants is false."
        );

        legendGearMagicBoomerangPickupBombFlowerBombs = config.getBoolean(
                "magicBoomerangPickupBombFlowerBombs",
                "legendgear",
                true,
                "If true, a thrown Magic Boomerang defuses grounded unowned LegendGear bombs, such as bombs spawned by Bomb Flowers, and carries the bomb item back."
        );

        legendGearScytheWindPlantShearingEnabled = config.getBoolean(
                "scytheWindPlantShearingEnabled",
                "legendgear",
                false,
                "If true, Scythewind can shear shearable plant blocks and drop their sheared items. If false, Scythewind does not affect plant blocks."
        );

        legendGearSpellsProtectOwnedPets = config.getBoolean(
                "spellsProtectOwnedPets",
                "legendgear",
                true,
                "If true, LegendGear spell damage cannot hurt pets owned by the spell caster."
        );

        legendGearEnableBadBow = config.getBoolean(
                "enableBadBow",
                "legendgear",
                true,
                "If false, disables registration and recipes for riftflux:badBow."
        );

        legendGearDashRingMaxAirJumps = config.getInt(
                "dashRingMaxAirJumps",
                "legendgear",
                2,
                0,
                8,
                "Maximum extra mid-air jumps granted by the dash ring behavior."
        );

        legendGearDashRingUseOriginalBehavior = config.getBoolean(
                "dashRingUseOriginalBehavior",
                "legendgear",
                false,
                "If true, restores the original dash ring behavior (unlimited mid-air dashes) and ignores dashRingMaxAirJumps."
        );

        legendGearDashRingAirJumpsRequireSprinting = config.getBoolean(
                "dashRingAirJumpsRequireSprinting",
                "legendgear",
                false,
                "If true, dash ring mid-air jumps only trigger while the player is sprinting."
        );

        legendGearDashRingAirJumpManaCost = config.getFloat(
                "dashRingAirJumpManaCost",
                "legendgear",
                2.0F,
                0.0F,
                1024.0F,
                "Mana fatigue cost for each Dash Ring mid-air jump. 2.0 equals 1 full mana star."
        );

        legendGearDescentRingManaCost = config.getFloat(
                "descentRingManaCost",
                "legendgear",
                0.75F,
                0.0F,
                1024.0F,
                "Mana cost per excess fall block prevented by the Descent Ring."
        );

        legendGearSprinkleStardustRequireSneak = config.getBoolean(
                "sprinkleStardustRequireSneak",
                "legendgear",
                true,
                "If true, Infused Stardust only sprinkles when crouch right-clicking."
        );

        legendGearStarryBlockDurationSeconds = config.getInt(
                "starryBlockDurationSeconds",
                "legendgear",
                10,
                1,
                86400,
                "How many seconds starry block effects from Twinkle spells and falling stars last before reverting."
        );
        legendGearStarryBlocksPermanent = config.getBoolean(
                "starryBlocksPermanent",
                "legendgear",
                false,
                "If true, starry block effects from Twinkle spells and falling stars never expire."
        );

        legendGearSpottingScopeConsumesMana = config.getBoolean(
                "spottingScopeConsumesMana",
                "legendgear",
                false,
                "If false, the spotting scope ping does not consume mana and can be used at zero mana."
        );
        legendGearLoginSparkleEffectEnabled = config.getBoolean(
                "loginSparkleEffectEnabled",
                "legendgear",
                true,
                "If true, LegendGear sparkle burst plays when the local player logs in."
        );
        legendGearDimensionChangeSparkleEffectEnabled = config.getBoolean(
                "dimensionChangeSparkleEffectEnabled",
                "legendgear",
                true,
                "If true, LegendGear sparkle burst plays when the local player changes dimension."
        );
        legendGearTwinkleStaffDurability = config.getInt(
                "twinkleStaffDurability",
                "legendgear",
                128,
                0,
                32767,
                "Durability for the Twinkle Staff. Set to 0 for unlimited durability."
        );
        legendGearFireStaffDurability = config.getInt(
                "fireStaffDurability",
                "legendgear",
                128,
                0,
                32767,
                "Durability for the Ember Staff. Set to 0 for unlimited durability."
        );
        legendGearZapStaffDurability = config.getInt(
                "zapStaffDurability",
                "legendgear",
                128,
                0,
                32767,
                "Durability for the Zap Staff. Set to 0 for unlimited durability."
        );
        legendGearIceStaffDurability = config.getInt(
                "iceStaffDurability",
                "legendgear",
                128,
                0,
                32767,
                "Durability for the Ice Staff. Set to 0 for unlimited durability."
        );
        legendGearTwinkleStaffManaCost = config.getFloat(
                "twinkleStaffManaCost",
                "legendgear",
                4.0F,
                0.0F,
                1024.0F,
                "Mana cost per Twinkle Staff cast."
        );
        legendGearFireStaffManaCost = config.getFloat(
                "fireStaffManaCost",
                "legendgear",
                5.0F,
                0.0F,
                1024.0F,
                "Mana cost per Ember Staff cast."
        );
        legendGearZapStaffManaCost = config.getFloat(
                "zapStaffManaCost",
                "legendgear",
                5.0F,
                0.0F,
                1024.0F,
                "Mana cost per Zap Staff cast."
        );
        legendGearIceStaffManaCost = config.getFloat(
                "iceStaffManaCost",
                "legendgear",
                5.0F,
                0.0F,
                1024.0F,
                "Mana cost per Ice Staff cast."
        );
        legendGearStarPieceInfuseLevels = config.getInt(
                "starPieceInfuseLevels",
                "legendgear",
                3,
                0,
                1000,
                "XP levels required to infuse a Star Piece into an Infused Star Piece."
        );
        legendGearPlaceableStarPieces = config.getBoolean(
                "placeableStarPieces",
                "legendgear",
                true,
                "If true, Star Piece and Infused Star Piece can be placed as decorative star blocks."
        );
        legendGearInfusedStarPiecesActAsStarbeamRails = config.getBoolean(
                "infusedStarPiecesActAsStarbeamRails",
                "legendgear",
                true,
                "If true, placed Infused Star Pieces act as Starbeam Rails and connect to legacy Starbeam Rail paths."
        );
        legendGearStarInJarLightLevel = config.getInt(
                "starInJarLightLevel",
                "legendgear",
                8,
                0,
                15,
                "Light level of the Star in a Jar block while active."
        );
        legendGearPlacedStarPiecesLightLevel = config.getInt(
                "placedStarPiecesLightLevel",
                "legendgear",
                8,
                0,
                15,
                "Light level for placed Star Piece and Infused Star Piece blocks."
        );
        legendGearFulguriteRequiresSilkTouch = config.getBoolean(
                "fulguriteRequiresSilkTouch",
                "legendgear",
                true,
                "If true, harvesting lightning-struck sand with a shovel only yields Fulgurite when Silk Touch is applied."
        );

        legendGearEmberStaffFireSeconds = config.getFloat(
                "emberStaffFireSeconds",
                "legendgear",
                3.0F,
                0.0F,
                600.0F,
                "How long Ember Staff fire spells ignite entities for (in seconds, fractional allowed). Set to 0 to disable burning."
        );
        legendGearManaRegenPotionId = config.getInt(
                "manaRegenPotionId",
                "legendgear",
                24,
                0,
                ENDLESS_IDS_POTION_MAX_ID,
                "Configured potion ID for the LegendGear Mana Regen effect. Vanilla Minecraft supports IDs 0-31; Forge 1.7.10 commonly exposes IDs 0-255. IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically."
        );
        legendGearGroundedPotionId = config.getInt(
                "groundedPotionId",
                "legendgear",
                25,
                0,
                ENDLESS_IDS_POTION_MAX_ID,
                "Configured potion ID for the LegendGear Grounded jump-penalty effect. Vanilla Minecraft supports IDs 0-31; Forge 1.7.10 commonly exposes IDs 0-255. IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically."
        );
        legendGearManaRegenPotionManaPerSecond = config.getFloat(
                "manaRegenPotionManaPerSecond",
                "legendgear",
                0.5F,
                0.0F,
                100.0F,
                "Mana restored per second by the LegendGear Mana Regen potion effect at amplifier 0."
        );
        legendGearStoneskinResistancePotionId = getLegendGearPotionId(
                "stoneskinResistancePotionId",
                VANILLA_POTION_ID_RESISTANCE,
                "Potion ID used for the Stoneskin ritual."
        );
        legendGearCaltropsBreakOnTrigger = config.getBoolean(
                "caltropsBreakOnTrigger",
                "legendgear",
                false,
                "If true, caltrops break when triggered. If false, they stay placed and can trigger again after a short cooldown."
        );
        legendGearCaltropsTriggerDropEnabled = config.getBoolean(
                "caltropsTriggerDropEnabled",
                "legendgear",
                false,
                "If true, caltrops have their normal random chance to drop as an item when triggered and broken."
        );
        legendGearCaltropsMobDamageHearts = config.getFloat(
                "caltropsMobDamageHearts",
                "legendgear",
                1.5F,
                0.0F,
                1024.0F,
                "Damage dealt by caltrops to non-player living entities, measured in hearts."
        );
        legendGearCaltropsPlayerDamagePercent = config.getFloat(
                "caltropsPlayerDamagePercent",
                "legendgear",
                20.0F,
                0.0F,
                1000.0F,
                "Percent of a player's max health dealt by caltrops."
        );
        legendGearCaltropsIronBarsMiningSpeed = config.getBoolean(
                "caltropsIronBarsMiningSpeed",
                "legendgear",
                true,
                "If true, caltrops take about as long to mine as iron bars. If false, they use their original instant-break speed."
        );
        legendGearCaltropsRequirePickaxeToDrop = config.getBoolean(
                "caltropsRequirePickaxeToDrop",
                "legendgear",
                true,
                "If true, placed caltrops require a pickaxe to drop as an item when mined."
        );
        legendGearCaltropsUndergroundGenEnabled = config.getBoolean(
                "caltropsUndergroundGenEnabled",
                "legendgear",
                true,
                "If true, caltrops may generate underground in caves."
        );
        legendGearCaltropsUndergroundSpawnChance = config.getInt(
                "caltropsUndergroundSpawnChance",
                "legendgear",
                6,
                0,
                256,
                "Underground caltrops spawn attempts per chunk when enabled. Higher values try more random cave-floor placements and can place multiple caltrops in one chunk."
        );
        legendGearCaltropsUndergroundMinY = config.getInt(
                "caltropsUndergroundMinY",
                "legendgear",
                12,
                1,
                255,
                "Minimum Y level for underground caltrops generation."
        );
        legendGearCaltropsUndergroundMaxY = config.getInt(
                "caltropsUndergroundMaxY",
                "legendgear",
                48,
                1,
                255,
                "Maximum Y level for underground caltrops generation."
        );
        legendGearCaltropsSlownessPotionId = getLegendGearPotionId(
                "caltropsSlownessPotionId",
                VANILLA_POTION_ID_SLOWNESS,
                "Potion ID used by caltrops for movement slowdown."
        );
        legendGearExitConfusionPotionId = getLegendGearPotionId(
                "exitConfusionPotionId",
                VANILLA_POTION_ID_CONFUSION,
                "Potion ID used for the Exit spell side effect."
        );
        legendGearIceSpellSlownessPotionId = getLegendGearPotionId(
                "iceSpellSlownessPotionId",
                VANILLA_POTION_ID_SLOWNESS,
                "Potion ID used by critical Ice spell hits for slowdown."
        );
        legendGearPhoenixReviveResistancePotionId = getLegendGearPotionId(
                "phoenixReviveResistancePotionId",
                VANILLA_POTION_ID_RESISTANCE,
                "Potion ID used by phoenix revival effects for resistance."
        );
        legendGearPhoenixReviveRegenerationPotionId = getLegendGearPotionId(
                "phoenixReviveRegenerationPotionId",
                VANILLA_POTION_ID_REGENERATION,
                "Potion ID used by phoenix revival effects for regeneration."
        );
        legendGearPhoenixReviveFireResistancePotionId = getLegendGearPotionId(
                "phoenixReviveFireResistancePotionId",
                VANILLA_POTION_ID_FIRE_RESISTANCE,
                "Potion ID used by phoenix revival effects for fire resistance."
        );
        legendGearPhoenixFeatherReviveEnabled = config.getBoolean(
                "phoenixFeatherReviveEnabled",
                "legendgear",
                true,
                "If true, Phoenix Feathers revive the player on death. If false, they behave as crafting materials again."
        );
        legendGearThiefRingInvisibilityPotionId = getLegendGearPotionId(
                "thiefRingInvisibilityPotionId",
                VANILLA_POTION_ID_INVISIBILITY,
                "Potion ID used while the Thief Ring is active."
        );
        legendGearPhoenixEmblemFireResistancePotionId = getLegendGearPotionId(
                "phoenixEmblemFireResistancePotionId",
                VANILLA_POTION_ID_FIRE_RESISTANCE,
                "Potion ID used by Phoenix Emblem interventions for fire resistance."
        );

        enableAsgardShieldModule = config.getBoolean(
                "EnableAsgardShieldModule",
                "asgardshield",
                true,
                "Master switch for integrated Asgard Shield content (core + addon shields/swords, guard logic, and HUD)."
        );

        asgardShieldEquipmentDurabilityMultiplier = config.getInt(
                "EquipmentDurabilityMultiplier",
                "asgardshield",
                1,
                1,
                64,
                "Multiplier applied to Asgard shield and giant sword durability."
        );

        asgardShieldHarkenVitalityAugmentId = getEnchantmentId(
                "HarkenScytheVitalityAugmentID",
                "asgardshield",
                206,
                "Enchantment ID used for Harken Scythe Vitality augment compatibility."
        );

        asgardShieldHarkenExudeAugmentId = getEnchantmentId(
                "HarkenScytheExudeAugmentID",
                "asgardshield",
                207,
                "Enchantment ID used for Harken Scythe Exude augment compatibility."
        );

        asgardShieldHarkenWardAugmentId = getEnchantmentId(
                "HarkenScytheWardAugmentID",
                "asgardshield",
                210,
                "Enchantment ID used for Harken Scythe Ward augment compatibility."
        );

        asgardShieldHarkenSanguinaryAugmentId = getEnchantmentId(
                "HarkenScytheSanguinaryAugmentID",
                "asgardshield",
                211,
                "Enchantment ID used for Harken Scythe Sanguinary augment compatibility."
        );

        asgardShieldEnableVanguard = config.getBoolean(
                "EnableVanguard",
                "asgardshield",
                true,
                "If true, the Vanguard charge/activation mechanic is enabled."
        );

        asgardShieldHudVanguardYOffset = config.getInt(
                "HudVanguardYOffset",
                "asgardshield",
                0,
                -32,
                32,
                "Vertical offset for the Vanguard HUD icon. Value is in 16px steps."
        );

        asgardShieldHudGuardGaugeYOffset = config.getInt(
                "HudGuardGaugeYOffset",
                "asgardshield",
                0,
                -32,
                32,
                "Vertical offset for the Guard Gauge HUD bar. Value is in 9px steps."
        );

        asgardShieldColorWood = config.getInt(
                "ColorWood",
                "asgardshield",
                10454093,
                0,
                0xFFFFFF,
                "Default tint color for Wooden shields."
        );

        asgardShieldColorStone = config.getInt(
                "ColorStone",
                "asgardshield",
                0xCDCDCD,
                0,
                0xFFFFFF,
                "Default tint color for Stone shields."
        );

        asgardShieldColorIron = config.getInt(
                "ColorIron",
                "asgardshield",
                0xC6C6C6,
                0,
                0xFFFFFF,
                "Default tint color for Iron shields."
        );

        asgardShieldColorDiamond = config.getInt(
                "ColorDiamond",
                "asgardshield",
                3402699,
                0,
                0xFFFFFF,
                "Default tint color for Diamond shields."
        );

        asgardShieldColorNether = config.getInt(
                "ColorNether",
                "asgardshield",
                15065046,
                0,
                0xFFFFFF,
                "Default tint color for Nether Quartz shields."
        );

        asgardShieldColorEnder = config.getInt(
                "ColorEnder",
                "asgardshield",
                6314865,
                0,
                0xFFFFFF,
                "Default tint color for Ender shields."
        );

        asgardShieldColorSkull = config.getInt(
                "ColorSkull",
                "asgardshield",
                16184280,
                0,
                0xFFFFFF,
                "Default tint color for Skull shields."
        );

        asgardShieldColorPatchwork = config.getInt(
                "ColorPatchwork",
                "asgardshield",
                44975,
                0,
                0xFFFFFF,
                "Default tint color for Patchwork shields."
        );

        asgardShieldColorLivingmetal = config.getInt(
                "ColorLivingmetal",
                "asgardshield",
                12905471,
                0,
                0xFFFFFF,
                "Default tint color for Livingmetal shields."
        );

        asgardShieldColorBiomass = config.getInt(
                "ColorBiomass",
                "asgardshield",
                13136249,
                0,
                0xFFFFFF,
                "Default tint color for Biomass shields."
        );

        enableSoulHeartsModule = config.getBoolean(
                "EnableSoulHeartsModule",
                "soulhearts",
                true,
                "Master switch for integrated Soul Hearts content."
        );

        soulHeartsDamageMultiplier = config.getFloat(
                "SoulDamageMultiplier",
                "soulhearts",
                2.0F,
                1.0F,
                5.0F,
                "Legacy soul-damage multiplier for non-per-hit behavior."
        );

        soulHeartsConsumeOneHeartPerHit = config.getBoolean(
                "SoulHeartsConsumeOneHeartPerHit",
                "soulhearts",
                true,
                "If true, any incoming damage consumes exactly 1 soul heart (2 points) to absorb damage."
        );

        enableHeartCrystalModule = config.getBoolean(
                "EnableHeartCrystalModule",
                "heartcrystal",
                true,
                "Master switch for integrated Heart Crystal content."
        );

        heartCrystalHeartsPerCrystal = config.getInt(
                "HeartsPerCrystal",
                "heartcrystal",
                2,
                1,
                20,
                "How many hearts (2 HP each) one Heart Crystal grants."
        );

        heartCrystalMiningLevel = config.getInt(
                "MiningLevel",
                "heartcrystal",
                2,
                0,
                10,
                "Required pickaxe harvest level for Heart Crystals. 2 = iron pickaxe."
        );

        heartCrystalMaxHearts = config.getInt(
                "MaxHearts",
                "heartcrystal",
                10,
                0,
                Integer.MAX_VALUE,
                "How many extra hearts a player can gain from heart crystals."
        );

        heartCrystalGenHeight = config.getInt(
                "GenHeight",
                "heartcrystal",
                45,
                1,
                256,
                "Generation height ceiling for heart crystals."
        );

        heartCrystalGenChunkRarity = config.getInt(
                "GenChunkRarity",
                "heartcrystal",
                33,
                0,
                100000,
                "One heart crystal generation attempt per X chunks on average. If the attempt finds no valid cave floor, nothing generates. Set to 0 to disable generation."
        );

        waterlogHeartCrystals = config.getBoolean(
                "WaterlogHeartCrystals",
                "heartcrystal",
                true,
                "Allow heart crystals to be liquid-logged with water, lava, Hotspring Water, and modded Forge fluids. Requires restart."
        );

        heartCrystalOldModel = config.getBoolean(
                "OldModel",
                "heartcrystal",
                false,
                "If true, use the old 3D heart crystal model."
        );

        heartCrystalEnchantmentGlint = config.getBoolean(
                "HeartCrystalEnchantmentGlint",
                "heartcrystal",
                false,
                "If true, Heart Crystals use the enchantment glint in item form, when placed, and inside Heart Lanterns."
        );

        heartCrystalHeartPetDropChance = config.getFloat(
                "HeartPetDropChance",
                "heartcrystal",
                0.01F,
                0.0F,
                1.0F,
                "Chance for a naturally generated Heart Crystal to also drop a Heart pet when broken.\n" +
                        "1.0 = 100%, 0.01 = 1%."
        );

        heartCrystalGenerationColorChanceEntries = config.getStringList(
                "GenerationColorChances",
                "heartcrystal",
                DEFAULT_HEART_CRYSTAL_GENERATION_COLOR_CHANCES,
                "Alternate Heart Crystal colours for natural generation. Format: colour=chance, where colour accepts a name or RRGGBB and chance is 0.0-1.0. "
                        + "Chances are cumulative probabilities; any remaining chance generates the normal red crystal."
        );
        parseHeartCrystalGenerationColorChances(heartCrystalGenerationColorChanceEntries);

        heartLanternAuraEnabled = config.getBoolean(
                "HeartLanternAuraEnabled",
                "heartcrystal",
                true,
                "If true, heart lanterns apply configurable potion effects to players inside the configured radius."
        );

        heartLanternAuraRadius = config.getFloat(
                "HeartLanternAuraRadius",
                "heartcrystal",
                12.0F,
                0.0F,
                64.0F,
                "Radius around a heart lantern that receives the configured aura effects."
        );

        heartLanternAuraEffects = config.getStringList(
                "HeartLanternAuraEffects",
                "heartcrystal",
                new String[]{"regeneration,2,4"},
                "Potion effects applied by heart lanterns.\n" +
                        "Format per entry: potionNameOrId,level,durationSeconds\n" +
                        "Examples: regeneration,2,4  or  moveSpeed,1,10"
        );

        starLanternAuraEnabled = config.getBoolean(
                "StarLanternAuraEnabled",
                "heartcrystal",
                true,
                "If true, star lanterns apply configurable potion effects to players inside the configured radius."
        );

        starLanternAuraRadius = config.getFloat(
                "StarLanternAuraRadius",
                "heartcrystal",
                12.0F,
                0.0F,
                64.0F,
                "Radius around a star lantern that receives the configured aura effects."
        );

        starLanternAuraEffects = config.getStringList(
                "StarLanternAuraEffects",
                "heartcrystal",
                new String[]{"legendgearManaRegen,1,4"},
                "Potion effects applied by star lanterns.\n" +
                        "Format per entry: potionNameOrId,level,durationSeconds\n" +
                        "Examples: legendgearManaRegen,1,4  or  moveSpeed,1,10"
        );

        enableWheatfieldBiome = config.getBoolean(
                "EnableWheatfieldBiome",
                "wheatfield",
                true,
                "Master switch for Wheatfield biome and its barley block."
        );

        wheatfieldBiomeId = config.getInt(
                "BiomeId",
                "wheatfield",
                192,
                0,
                ENDLESS_IDS_BIOME_MAX_ID,
                "Configured biome ID for Wheatfield. Vanilla/Forge supports IDs 0-255; IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically; startup stops if it is occupied."
        );

        wheatfieldBiomeWeight = config.getInt(
                "BiomeWeight",
                "wheatfield",
                8,
                0,
                1000,
                "Generation weight for Wheatfield in the warm biome list. Set to 0 to stop natural generation without disabling the biome entirely."
        );

        wheatfieldAllowVillage = config.getBoolean(
                "AllowVillages",
                "wheatfield",
                false,
                "If true, villages may generate in the Wheatfield biome."
        );

        climateControlForgeBiomes = config.getBoolean(
                "AddForgeBiomes",
                "climatecontrol",
                true,
                "Climate Control ignores Forge's biome lists, so mod biomes registered the standard Forge way (Wheatfield, "
                        + "Hot Springs, Salt Marsh, ...) never generate in Climate Control worlds. If true, every biome in "
                        + "Forge's Overworld biome lists that Climate Control does not already generate is added to it, "
                        + "using the biome's Forge weight as incidence. Only affects worlds created while this is on; the "
                        + "choice is saved in the world. Requires restart."
        );

        wheatfieldTreeChunkChance = config.getInt(
                "TreeChunkChance",
                "wheatfield",
                7,
                1,
                1000,
                "Chance for Wheatfield tree generation per chunk, expressed as 1 in N chunks. Higher numbers make trees rarer. Default 7 is about 30% rarer than the old hardcoded 1 in 5 chance."
        );

        wheatfieldPumpkinChunkChance = config.getInt(
                "PumpkinChunkChance",
                "wheatfield",
                64,
                1,
                1000,
                "Chance for Wheatfield pumpkin generation per chunk, expressed as 1 in N chunks. Higher numbers make pumpkins rarer. Default 64 is half as common as the old hardcoded 1 in 32 chance."
        );

        wheatfieldBarleyFistDropChancePercent = config.getInt(
                "BarleyFistDropChancePercent",
                "wheatfield",
                20,
                0,
                100,
                "Percent chance for barley to drop when broken, unless harvested with shears or silk touch."
        );

        wheatfieldBarleyOnlyDropsWhenSheared = config.getBoolean(
                "BarleyOnlyDropsWhenSheared",
                "wheatfield",
                false,
                "If true, barley only drops when harvested with shears."
        );

        enableHotSpringsModule = config.getBoolean(
                "EnableHotSpringsModule",
                "hotsprings",
                true,
                "Master switch for the Hot Springs biome, spring water, and bucket. Requires restart."
        );

        hotSpringsBiomeId = config.getInt(
                "BiomeId",
                "hotsprings",
                193,
                0,
                ENDLESS_IDS_BIOME_MAX_ID,
                "Configured biome ID for Hot Springs. Vanilla/Forge supports IDs 0-255; IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically; startup stops if it is occupied."
        );

        hotSpringsBiomeWeight = config.getInt(
                "BiomeWeight",
                "hotsprings",
                4,
                0,
                1000,
                "Generation weight for Hot Springs in the cool biome list. Set to 0 to stop natural generation without disabling the biome."
        );

        hotSpringsAllowVillages = config.getBoolean(
                "AllowVillages",
                "hotsprings",
                false,
                "If true, villages may generate in the Hot Springs biome."
        );

        hotSpringsPotionEffects = config.getStringList(
                "PotionEffects",
                "hotsprings",
                new String[]{"regeneration,3,3"},
                "Potion effects applied to living entities in spring water.\n" +
                        "Format per entry: potionNameOrId,level,durationSeconds\n" +
                        "Example: regeneration,3,3. Leave empty to disable spring-water effects."
        );

        hotSpringsManaRegenLevel = config.getInt(
                "ManaRegenLevel",
                "hotsprings",
                1,
                0,
                255,
                "One-based level of the LegendGear Mana Regen effect applied by Hotspring Water. " +
                        "The effect lasts while touching the water and refreshes automatically; 0 disables it."
        );

        hotSpringsSteamParticleChancePercent = config.getFloat(
                "SteamParticleChancePercent",
                "hotsprings",
                100.0F,
                0.0F,
                100.0F,
                "Chance that an exposed Hotspring Water block emits steam during each client display tick. Set to 0 to disable steam particles."
        );

        hotSpringsSteamParticlesPerDisplayTick = config.getInt(
                "SteamParticlesPerDisplayTick",
                "hotsprings",
                1,
                0,
                32,
                "Steam particles emitted when an exposed Hotspring Water block passes its chance roll. Higher values create denser steam; 0 disables it."
        );

        hotSpringsSteamParticleRenderDistance = config.getFloat(
                "SteamParticleRenderDistance",
                "hotsprings",
                16.0F,
                0.0F,
                16.0F,
                "Maximum distance in blocks from a player at which Hotspring Water emits steam. Minecraft's block display-tick system caps this at 16 blocks. Set to 0 to disable steam particles."
        );

        hotSpringsSpringLakesPerChunk = config.getInt(
                "SpringLakesPerChunk",
                "hotsprings",
                32,
                0,
                32,
                "Visible surface spring-water lake attempts per Hot Springs chunk. Higher values create a much wetter biome."
        );
        hotSpringsLavaLakesPerChunk = config.getInt(
                "LavaLakesPerChunk",
                "hotsprings",
                4,
                0,
                32,
                "Underground lava-lake attempts per Hot Springs chunk."
        );

        hotSpringsLakeRarity = config.getInt(
                "LakeRarity",
                "hotsprings",
                512,
                1,
                1000000,
                "Independent hotsprings water lake generation attempt per this many eligible chunks. 1 means every eligible chunk; 512 is quite rare."
        );

        hotSpringsLakeBiomeWhitelist = config.getStringList(
                "LakeBiomeWhitelist",
                "hotsprings",
                new String[0],
                "Biomes where independent hotsprings water lakes may generate. Leave empty to allow every biome in an allowed dimension.\n" +
                        "Entries may be biome IDs, exact biome names, name:<name>, or biome dictionary types such as type:FOREST.\n" +
                        "The biome blacklist always takes precedence."
        );

        hotSpringsLakeBiomeBlacklist = config.getStringList(
                "LakeBiomeBlacklist",
                "hotsprings",
                new String[0],
                "Biomes where independent hotsprings water lake must never generate. Uses the same entry format as LakeBiomeWhitelist and takes precedence over it."
        );

        hotSpringsLakeDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "LakeDimensionWhitelist",
                "hotsprings",
                new String[]{"0"},
                "Dimension IDs where independent spring-water lakes may generate. Leave empty to allow every dimension. Default: 0 (Overworld).\n" +
                        "The dimension blacklist always takes precedence."
        ));

        hotSpringsLakeDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "LakeDimensionBlacklist",
                "hotsprings",
                new String[0],
                "Dimension IDs where independent spring-water lakes must never generate. Takes precedence over LakeDimensionWhitelist."
        ));

        lapisOnlyUnderOceans = config.getBoolean(
                "LapisOnlyUnderOceans",
                "worldgen",
                true,
                "If true, vanilla lapis ore generates only at vein starts in biomes tagged as OCEAN. Requires restart."
        );

        configurableWaterLakeYLevels = config.getBoolean(
                "ConfigurableWaterLakeYLevels",
                "worldgen",
                false,
                "If true, vanilla overworld water lake attempts use the configured Y range instead of vanilla Y selection. Requires restart."
        );

        waterLakeMinY = config.getInt(
                "WaterLakeMinY",
                "worldgen",
                5,
                5,
                255,
                "Minimum Y level passed to vanilla overworld water lake generation when ConfigurableWaterLakeYLevels is enabled. Values below 5 cannot generate vanilla lakes. Requires restart."
        );

        waterLakeMaxY = config.getInt(
                "WaterLakeMaxY",
                "worldgen",
                255,
                5,
                255,
                "Maximum Y level passed to vanilla overworld water lake generation when ConfigurableWaterLakeYLevels is enabled. If this is below WaterLakeMinY, the mixin swaps them at runtime. Requires restart."
        );

        legendGearStardustRemovalItem = config.getString(
                "stardustRemovalItem",
                "legendgear",
                "riftflux:itemMagicPowder",
                "Item used to remove an applied stardust overlay from a block. Format: modid:itemName. The item is consumed and the stardust is returned."
        );

        enableLushTreeCaves = config.getBoolean(
                "Enabled",
                "lush tree caves",
                true,
                "Generate underground caves with grass floors, normal and large oak trees, and vegetation. Requires restart."
        );

        lushTreeCaveChance = config.getInt(
                "ChunkChance",
                "lush tree caves",
                66,
                1,
                1000000,
                "Chance per eligible chunk, expressed as 1 in N. Default: 1 in 66 (about 1.5%). Requires restart."
        );

        lushTreeCaveMinY = config.getInt(
                "MinCenterY",
                "lush tree caves",
                15,
                1,
                254,
                "Minimum cave center Y. Final center also respects sphere radius and surface clearance. Requires restart."
        );

        lushTreeCaveMaxY = config.getInt(
                "MaxCenterY",
                "lush tree caves",
                64,
                1,
                254,
                "Maximum cave center Y. Final center also respects sphere radius and surface clearance. Requires restart."
        );

        lushTreeCaveDimensionHeightRanges = config.getStringList(
                "DimensionHeightRanges",
                "lush tree caves",
                new String[0],
                "Optional per-dimension cave center Y ranges. Format: dimensionId|minY|maxY, one entry per dimension (example: -1|20|48). Overrides MinCenterY and MaxCenterY for listed dimensions. DimensionWhitelist, sphere radius, world height, and surface clearance still apply. Empty uses global center Y settings. Reversed ranges are accepted and normalized. Requires restart."
        );

        lushTreeCaveMinSurfaceClearance = config.getInt(
                "MinSurfaceClearance",
                "lush tree caves",
                15,
                0,
                128,
                "Minimum blocks between terrain surface and cave center. Requires restart."
        );

        lushTreeCaveMinSpheres = config.getInt(
                "MinSpheres",
                "lush tree caves",
                4,
                1,
                32,
                "Minimum overlapping spheres carved for each cave. Requires restart."
        );

        lushTreeCaveMaxSpheres = config.getInt(
                "MaxSpheres",
                "lush tree caves",
                8,
                1,
                32,
                "Maximum overlapping spheres carved for each cave. Values below MinSpheres are swapped. Requires restart."
        );

        lushTreeCaveMinSphereRadius = config.getInt(
                "MinSphereRadius",
                "lush tree caves",
                5,
                2,
                16,
                "Minimum radius of each cave sphere. Requires restart."
        );

        lushTreeCaveMaxSphereRadius = config.getInt(
                "MaxSphereRadius",
                "lush tree caves",
                7,
                2,
                16,
                "Maximum radius of each cave sphere. Values below MinSphereRadius are swapped. Sphere centers stay inside the safe population region so cave walls are never cut flat. Requires restart."
        );

        lushTreeCaveDecorationAttempts = config.getInt(
                "DecorationAttempts",
                "lush tree caves",
                8,
                0,
                128,
                "Normal or large oak tree placement attempts after carving each cave. Requires restart."
        );

        lushTreeCaveFoliageAttempts = config.getInt(
                "FoliageAttempts",
                "lush tree caves",
                48,
                0,
                512,
                "Vanilla grass-growth attempts spread across the full cave floor. Higher values produce more tall grass and flowers. Requires restart."
        );

        lushTreeCaveWoodChestChance = config.getFloat(
                "WoodChestSpawnChance",
                "lush tree caves",
                0.6F,
                0.0F,
                1.0F,
                "Chance (0.0-1.0) for each lush cave to contain one wooden TerraArts chest on a grass floor. Default 0.6 (60%). Requires restart."
        );

        lushTreeCaveGenerateTrees = config.getBoolean(
                "GenerateTrees",
                "lush tree caves",
                true,
                "Generate normal and large vanilla oak trees on cave grass floors. Requires restart."
        );

        lushTreeCaveGenerateVegetation = config.getBoolean(
                "GenerateVegetation",
                "lush tree caves",
                true,
                "Use vanilla grass growth to add tall grass and occasional flowers on cave floors. Requires restart."
        );

        lushTreeCaveWallBlocks = config.getStringList(
                "WallBlocks",
                "lush tree caves",
                new String[]{"riftflux:volcanic_sparklestone"},
                "Blocks embedded into exposed cave ceilings and walls as flowing surface veins. Floor-only surfaces are excluded.\n"
                        + "Format: modid:block[:metadata]. One entry is chosen randomly for each vein; duplicate entries add weight. Leave empty to disable. Requires restart."
        );

        lushTreeCaveWallBlocksPerCave = config.getInt(
                "WallBlocksPerCave",
                "lush tree caves",
                24,
                0,
                4096,
                "Minimum number of exposed solid ceiling and wall blocks replaced in each cave. Coverage settings normally place more. Set this and both coverage settings to 0 to disable without clearing WallBlocks. Requires restart."
        );

        lushTreeCaveCeilingCoveragePercent = config.getInt(
                "CeilingCoveragePercent",
                "lush tree caves",
                70,
                0,
                100,
                "Percentage of exposed lush cave ceiling blocks replaced with configured WallBlocks. Requires restart."
        );

        lushTreeCaveWallCoveragePercent = config.getInt(
                "WallCoveragePercent",
                "lush tree caves",
                50,
                0,
                100,
                "Percentage of exposed lush cave wall blocks replaced with configured WallBlocks. Ceiling blocks use CeilingCoveragePercent instead. Requires restart."
        );

        lushTreeCaveGenerateInFlatWorlds = config.getBoolean(
                "GenerateInFlatWorlds",
                "lush tree caves",
                false,
                "Allow lush tree caves in flat world types. Requires restart."
        );

        lushTreeCaveBiomeWhitelist = config.getStringList(
                "BiomeWhitelist",
                "lush tree caves",
                new String[0],
                "Biomes where lush tree caves may generate. Leave empty to allow every biome in allowed dimensions. Entries may be biome IDs, exact names, name:<name>, or dictionary types such as type:FOREST. Requires restart."
        );

        lushTreeCaveBiomeBlacklist = config.getStringList(
                "BiomeBlacklist",
                "lush tree caves",
                new String[0],
                "Biomes where lush tree caves must never generate. Same format as BiomeWhitelist; blacklist takes precedence. Requires restart."
        );

        lushTreeCaveDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "DimensionWhitelist",
                "lush tree caves",
                new String[]{"0"},
                "Dimension IDs where lush tree caves may generate. Leave empty to allow every dimension. Default: 0 (Overworld). Requires restart."
        ));

        lushTreeCaveDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "DimensionBlacklist",
                "lush tree caves",
                new String[0],
                "Dimension IDs where lush tree caves must never generate. Takes precedence over DimensionWhitelist. Requires restart."
        ));

        enableErebusGlowshrooms = config.getBoolean(
                "Enabled",
                "erebus glowshrooms",
                true,
                "Places single Erebus glowshrooms on the surface during world generation. Does nothing unless The Erebus is installed. Requires restart."
        );

        erebusGlowshroomChunkChance = config.getInt(
                "ChunkChance",
                "erebus glowshrooms",
                12,
                1,
                1000,
                "One in this many chunks attempts glowshrooms. 1 tries every chunk. Requires restart."
        );

        erebusGlowshroomAttemptsPerChunk = config.getInt(
                "AttemptsPerChunk",
                "erebus glowshrooms",
                1,
                1,
                64,
                "Placement attempts in a chunk that passes ChunkChance. Each attempt picks one column and places on the first grass-type ground (grass, modded grass, mycelium) under leaves and plants, never under water. Requires restart."
        );

        erebusGlowshroomBiomeWhitelist = config.getStringList(
                "BiomeWhitelist",
                "erebus glowshrooms",
                new String[]{"type:LUSH", "type:PLAINS", "type:FOREST", "type:SWAMP", "type:MUSHROOM", "type:JUNGLE"},
                "Biomes where glowshrooms may generate. Leave empty to allow every biome in allowed dimensions. Entries may be biome IDs, exact names, name:<name>, or dictionary types such as type:FOREST. Requires restart."
        );

        erebusGlowshroomBiomeBlacklist = config.getStringList(
                "BiomeBlacklist",
                "erebus glowshrooms",
                new String[]{"type:SANDY", "type:DRY", "type:BEACH"},
                "Biomes where glowshrooms must never generate. Same format as BiomeWhitelist; blacklist takes precedence. Requires restart."
        );

        erebusGlowshroomDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "DimensionWhitelist",
                "erebus glowshrooms",
                new String[]{"0"},
                "Dimension IDs where glowshrooms may generate. Leave empty to allow every dimension. Default: 0 (Overworld). Requires restart."
        ));

        erebusGlowshroomDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "DimensionBlacklist",
                "erebus glowshrooms",
                new String[0],
                "Dimension IDs where glowshrooms must never generate. Takes precedence over DimensionWhitelist. Requires restart."
        ));

        enableWitchesAndMoreModule = config.getBoolean(
                "EnableWitchesAndMoreModule",
                "witchesandmore",
                true,
                "Master switch for integrated Witches and More content, including mobs, spawn eggs, events, and structures."
        );

        enableCyclopsMob = config.getBoolean(
                "EnableCyclops",
                "witchesandmore",
                true,
                "If true, Cyclops are registered and may spawn from eggs, natural spawning, and structures."
        );

        cyclopsMaxHealth = config.getInt(
                "CyclopsMaxHealth",
                "witchesandmore",
                60,
                1,
                2048,
                "Base max health for Cyclops. The eyeless state still scales down from this value."
        );

        enableFlowerManMob = config.getBoolean(
                "EnableFlowerMan",
                "witchesandmore",
                true,
                "If true, Flower Men are registered and may spawn from eggs, natural spawning, and structures."
        );

        flowerManMaxHealth = config.getInt(
                "FlowerManMaxHealth",
                "witchesandmore",
                4,
                1,
                2048,
                "Base max health for Flower Men."
        );

        enableEnderTrollMob = config.getBoolean(
                "EnableEnderTroll",
                "witchesandmore",
                true,
                "If true, Ender Trolls are registered and may spawn from eggs, natural spawning, and structures."
        );

        enderTrollMaxHealth = config.getInt(
                "EnderTrollMaxHealth",
                "witchesandmore",
                80,
                1,
                2048,
                "Base max health for Ender Trolls."
        );

        enderTrollMovementSpeed = config.getFloat(
                "EnderTrollMovementSpeed",
                "witchesandmore",
                0.33F,
                0.0F,
                10.0F,
                "Base movement speed for Ender Trolls."
        );

        enderTrollAttackDamage = config.getFloat(
                "EnderTrollAttackDamage",
                "witchesandmore",
                12.0F,
                0.0F,
                2048.0F,
                "Base attack damage for Ender Trolls."
        );

        enableJaxxMob = config.getBoolean(
                "EnableJaxx",
                "witchesandmore",
                true,
                "If true, JAXX are registered and may spawn from eggs, natural spawning, and structures."
        );

        jaxxMaxHealth = config.getInt(
                "JaxxMaxHealth",
                "witchesandmore",
                140,
                1,
                2048,
                "Base max health for JAXX."
        );

        enableBlackWidowMob = config.getBoolean(
                "EnableBlackWidow",
                "witchesandmore",
                true,
                "If true, Black Widows are registered and may spawn from eggs, natural spawning, and structures."
        );

        blackWidowMaxHealth = config.getInt(
                "BlackWidowMaxHealth",
                "witchesandmore",
                24,
                1,
                2048,
                "Base max health for Black Widows."
        );
        wamCyclopsDropEntries = config.getStringList(
                "CyclopsDropEntries",
                "witchesandmore",
                DEFAULT_WAM_CYCLOPS_DROPS,
                "Independent Cyclops drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%."
        );
        wamFlowerManDropEntries = config.getStringList(
                "FlowerManDropEntries",
                "witchesandmore",
                DEFAULT_WAM_FLOWER_MAN_DROPS,
                "Independent Flower Man drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%.\n" +
                        "Use flowerman_flower for the Flower Man's color-specific flower."
        );
        wamEnderTrollDropEntries = config.getStringList(
                "EnderTrollDropEntries",
                "witchesandmore",
                DEFAULT_WAM_ENDER_TROLL_DROPS,
                "Independent Ender Troll drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%."
        );
        wamJaxxDropEntries = config.getStringList(
                "JaxxDropEntries",
                "witchesandmore",
                DEFAULT_WAM_JAXX_DROPS,
                "Independent JAXX drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%."
        );
        wamBlackWidowDropEntries = config.getStringList(
                "BlackWidowDropEntries",
                "witchesandmore",
                DEFAULT_WAM_BLACK_WIDOW_DROPS,
                "Independent Black Widow drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%."
        );

        enableOffLawnModule = config.getBoolean(
                "EnableOffLawnModule",
                "offlawn",
                true,
                "Master switch for integrated OffLawn content."
        );

        offLawnEnableSunflowerWorldgen = config.getBoolean(
                "EnableSunflowerWorldgen",
                "offlawn",
                true,
                "If true, sunflower bushes naturally generate in forest/plains style biomes."
        );

        offLawnSunflowerPatchChance = config.getInt(
                "SunflowerPatchChance",
                "offlawn",
                1,
                1,
                1000,
                "Base one-in-N chance for a large OffLawn sunflower patch cell to spawn a patch. Higher values make patches rarer."
        );

        offLawnSunflowerAttemptsPerChunk = config.getInt(
                "SunflowerAttemptsPerChunk",
                "offlawn",
                1,
                0,
                128,
                "Target sunflower placements per full OffLawn sunflower patch. The generator clamps this to a sane patch size to avoid carpet coverage."
        );

        offLawnSunflowerPatchRadiusBlocks = config.getInt(
                "SunflowerPatchRadiusBlocks",
                "offlawn",
                12,
                4,
                128,
                "Approximate radius in blocks for a full OffLawn sunflower spiral patch. Larger values spread patches across multiple chunks."
        );

        offLawnSunflowerBiomeTypes = config.getStringList(
                "SunflowerBiomeTypes",
                "offlawn",
                new String[] { "PLAINS", "FOREST" },
                "Biome dictionary types that OffLawn sunflower patches may spawn in.\n"
                        + "Examples: PLAINS, FOREST. Leave empty to only use SunflowerBiomeList."
        );

        offLawnSunflowerBiomeList = config.getStringList(
                "SunflowerBiomeList",
                "offlawn",
                new String[] { "Wheatfield" },
                "Specific biomes where OffLawn sunflower patches may spawn.\n"
                        + "Accepted entries: biome id (4), biome name (Wheatfield), name:Wheatfield, or biome dictionary tag (type:PLAINS)."
        );

        offLawnEnableBrightSunflowerWorldgen = config.getBoolean(
                "EnableBrightSunflowerWorldgen",
                "offlawn",
                true,
                "If true, Bright Sunflower patches naturally generate using their own OffLawn worldgen settings."
        );

        offLawnBrightSunflowerPatchChance = config.getInt(
                "BrightSunflowerPatchChance",
                "offlawn",
                1,
                1,
                1000,
                "Base one-in-N chance for a large Bright Sunflower patch cell to spawn a patch. Higher values make patches rarer."
        );

        offLawnBrightSunflowerAttemptsPerChunk = config.getInt(
                "BrightSunflowerAttemptsPerChunk",
                "offlawn",
                1,
                0,
                128,
                "Target Bright Sunflower placements per full patch. The generator clamps this to a sane patch size to avoid carpet coverage."
        );

        offLawnBrightSunflowerPatchRadiusBlocks = config.getInt(
                "BrightSunflowerPatchRadiusBlocks",
                "offlawn",
                12,
                4,
                128,
                "Approximate radius in blocks for a full Bright Sunflower spiral patch. Larger values spread patches across multiple chunks."
        );

        offLawnBrightSunflowerBiomeTypes = config.getStringList(
                "BrightSunflowerBiomeTypes",
                "offlawn",
                new String[] { "PLAINS", "FOREST" },
                "Biome dictionary types that Bright Sunflower patches may spawn in.\n"
                        + "Examples: PLAINS, FOREST. Leave empty to only use BrightSunflowerBiomeList."
        );

        offLawnBrightSunflowerBiomeList = config.getStringList(
                "BrightSunflowerBiomeList",
                "offlawn",
                new String[] { "Wheatfield" },
                "Specific biomes where Bright Sunflower patches may spawn.\n"
                        + "Accepted entries: biome id (4), biome name (Wheatfield), name:Wheatfield, or biome dictionary tag (type:PLAINS)."
        );

        offLawnEnableMixedSunflowerWorldgen = config.getBoolean(
                "EnableMixedSunflowerWorldgen",
                "offlawn",
                true,
                "If true, mixed OffLawn sunflower patches naturally generate with both sunflower types in the same patch."
        );

        offLawnMixedSunflowerPatchChance = config.getInt(
                "MixedSunflowerPatchChance",
                "offlawn",
                4,
                1,
                1000,
                "Base one-in-N chance for a large mixed sunflower patch cell to spawn. Higher values make the mixed patches rarer."
        );

        offLawnMixedSunflowerAttemptsPerChunk = config.getInt(
                "MixedSunflowerAttemptsPerChunk",
                "offlawn",
                1,
                0,
                128,
                "Target sunflower placements per full mixed patch. The generator clamps this to a sane patch size to avoid carpet coverage."
        );

        offLawnMixedSunflowerPatchRadiusBlocks = config.getInt(
                "MixedSunflowerPatchRadiusBlocks",
                "offlawn",
                12,
                4,
                128,
                "Approximate radius in blocks for a full mixed sunflower spiral patch. Larger values spread patches across multiple chunks."
        );

        offLawnMixedSunflowerBiomeTypes = config.getStringList(
                "MixedSunflowerBiomeTypes",
                "offlawn",
                new String[] { "PLAINS", "FOREST" },
                "Biome dictionary types that mixed sunflower patches may spawn in.\n"
                        + "Examples: PLAINS, FOREST. Leave empty to only use MixedSunflowerBiomeList."
        );

        offLawnMixedSunflowerBiomeList = config.getStringList(
                "MixedSunflowerBiomeList",
                "offlawn",
                new String[] { "Wheatfield" },
                "Specific biomes where mixed sunflower patches may spawn.\n"
                        + "Accepted entries: biome id (4), biome name (Wheatfield), name:Wheatfield, or biome dictionary tag (type:PLAINS)."
        );

        offLawnBeanstalkMaxGrowthLevel = config.getInt(
                "BeanstalkMaxGrowthLevel",
                "offlawn",
                256,
                1,
                256,
                "Maximum contiguous beanstalk height from the base block. 256 preserves the previous effectively-unlimited growth behavior."
        );

        offLawnSunflowerAuraEnabled = config.getBoolean(
                "SunflowerAuraEnabled",
                "offlawn",
                true,
                "If true, Sunflower Bushes apply their configured potion effects to nearby players. The default effect list is empty."
        );

        offLawnSunflowerAuraRadius = config.getFloat(
                "SunflowerAuraRadius",
                "offlawn",
                12.0F,
                0.0F,
                64.0F,
                "Radius around a Sunflower Bush that receives its configured aura effects."
        );

        offLawnSunflowerAuraEffects = config.getStringList(
                "SunflowerAuraEffects",
                "offlawn",
                new String[0],
                "Potion effects applied by Sunflower Bushes.\n"
                        + "Format per entry: potionNameOrId,level,durationSeconds\n"
                        + "Examples: regeneration,1,4  or  moveSpeed,2,10. Empty by default."
        );

        offLawnBrightSunflowerAuraEnabled = config.getBoolean(
                "BrightSunflowerAuraEnabled",
                "offlawn",
                true,
                "If true, Bright Sunflowers apply their separately configured potion effects to nearby players. The default effect list is empty."
        );

        offLawnBrightSunflowerAuraRadius = config.getFloat(
                "BrightSunflowerAuraRadius",
                "offlawn",
                12.0F,
                0.0F,
                64.0F,
                "Radius around a Bright Sunflower that receives its configured aura effects."
        );

        offLawnBrightSunflowerAuraEffects = config.getStringList(
                "BrightSunflowerAuraEffects",
                "offlawn",
                new String[0],
                "Potion effects applied by Bright Sunflowers.\n"
                        + "Format per entry: potionNameOrId,level,durationSeconds\n"
                        + "Examples: regeneration,1,4  or  moveSpeed,2,10. Empty by default."
        );

        offLawnBrightSunflowerSpeedBoostEnabled = config.getBoolean(
                "BrightSunflowerSpeedBoostEnabled",
                "offlawn",
                true,
                "If true, Bright Sunflowers grant a separate movement-speed attribute boost that stacks with potion effects."
        );

        offLawnBrightSunflowerSpeedBoostPercent = config.getFloat(
                "BrightSunflowerSpeedBoostPercent",
                "offlawn",
                15.0F,
                0.0F,
                1000.0F,
                "Stacking movement speed increase from Bright Sunflowers, as a percentage. 15 = 15%."
        );

        offLawnBrightSunflowerHappyPotionId = config.getInt(
                "BrightSunflowerHappyPotionId",
                "offlawn",
                27,
                0,
                65535,
                "Configured potion ID for the Bright Sunflower Happy! speed effect. Vanilla Minecraft supports IDs 0-31; Forge 1.7.10 commonly exposes IDs 0-255. IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically; startup stops if it is occupied."
        );

        offLawnBrightSunflowerSpeedBoostRadius = config.getFloat(
                "BrightSunflowerSpeedBoostRadius",
                "offlawn",
                12.0F,
                0.0F,
                64.0F,
                "Radius around a Bright Sunflower that grants its stacking speed boost."
        );

        offLawnBrightSunflowerSpeedBoostDurationSeconds = config.getInt(
                "BrightSunflowerSpeedBoostDurationSeconds",
                "offlawn",
                4,
                1,
                60,
                "How long the Bright Sunflower stacking speed boost remains after its last refresh, in seconds."
        );

        offLawnBrightSunflowerSeedChance = config.getFloat(
                "BrightSunflowerSeedChance",
                "offlawn",
                0.10F,
                0.0F,
                1.0F,
                "Chance that planting a Sunflower Seed creates a Bright Sunflower. 0.10 = 10%; remaining chance creates a Sunflower Bush."
        );

        enableCarvablePumpkinsModule = config.getBoolean(
                "EnableCarvablePumpkinsModule", "Carvable Pumpkins", true,
                "Enable carving directly on vanilla pumpkins, including naturally generated pumpkins and stem-grown pumpkins. No separate pumpkin block or item is registered. Vanilla jack-o'-lanterns remain separate. Requires restart.");
        pumpkinCarvingItems = config.getStringList(
                "CarvingItems", "Carvable Pumpkins", new String[] {"gravestone:Chisel", "minecraft:shears", "chisel:chisel", "chisel:diamondChisel", "chisel:obsidianChisel", "chisel:netherStarChisel"},
                "Items that open the clicked horizontal face editor. Defaults include the Gravestone chisel, shears, and Chisel carving tools. Format: modid:item or modid:item@metadata; @* matches all metadata. gravestone:Chisel resolves the integrated Gravestone chisel. Unknown entries are ignored. The first change in an editing session uses one durability point; subsequent live edits do not. Requires restart.");
        pumpkinLightingItems = config.getStringList(
                "LightingItems", "Carvable Pumpkins", new String[] {"minecraft:glowstone_dust", "minecraft:glowstone", "minecraft:torch"},
                "Right-click a carved pumpkin with one of these items to light it (light level 15). One item is consumed outside creative mode. Same syntax as CarvingItems. Glint runes tint lit carvings; a blank rune restores their normal colour. Requires restart.");

        enablePumpkinPasturesModule = config.getBoolean(
                "EnablePumpkinPasturesModule",
                "pumpkinpastures",
                true,
                "Master switch for integrated Pumpkin Pastures content."
        );

        pumpkinPasturesCreeperExplosionStrength = config.getFloat(
                "PumpkinCreeperExplosionStrength",
                "pumpkinpastures",
                3.0F,
                0.0F,
                1024.0F,
                "Explosion strength for Pumpkin Creepers. Vanilla creepers use 3.0; powered Pumpkin Creepers double this value."
        );

        pumpkinPasturesCreeperDamageMultiplier = config.getFloat(
                "PumpkinCreeperDamageMultiplier",
                "pumpkinpastures",
                1.0F,
                0.0F,
                1024.0F,
                "Multiplier applied to Pumpkin Creeper explosion damage compared to normal explosion damage."
        );

        pumpkinPasturesCreeperKnockbackMultiplier = config.getFloat(
                "PumpkinCreeperKnockbackMultiplier",
                "pumpkinpastures",
                1.0F,
                0.0F,
                1024.0F,
                "Multiplier applied to Pumpkin Creeper explosion knockback compared to normal explosion knockback."
        );

        pumpkinPasturesCreeperExplosionDamagesEnvironment = config.getBoolean(
                "PumpkinCreeperExplosionDamagesEnvironment",
                "pumpkinpastures",
                false,
                "If false, Pumpkin Creeper explosions still damage living entities but do not destroy blocks or non-living entities such as item frames."
        );

        enableGravestoneModule = config.getBoolean(
                "EnableGravestoneModule",
                "gravestone",
                true,
                "Master switch for integrated Gravestone content. Requires restart."
        );
        waterlogGravestones = config.getBoolean(
                "WaterlogGravestones",
                "gravestone",
                true,
                "Allow gravestones to be liquid-logged with water, lava, Hotspring Water, and modded Forge fluids. Requires restart."
        );
        registerGravestoneConfigSchema();

        enableInvasionModule = config.getBoolean(
                "EnableInvasionModule",
                "invasion",
                true,
                "Master switch for integrated Invasion content. Requires restart."
        );
        registerInvasionConfigSchema();
        registerEntityDamageProtectionConfigSchema();

        xaeroMinimapImmediateWaypointDelete = config.getBoolean(
                "ImmediateWaypointDelete",
                "xaerominimap",
                true,
                "Delete selected Xaero's Minimap waypoints immediately when Delete is used. When false, Xaero's normal two-step temporary/confirm behavior is retained. Requires restart."
        );

        xaeroWorldMapThrottleVramQuery = config.getBoolean(
                "ThrottleVramQuery",
                "xaeroworldmap",
                true,
                "Query free GPU memory for Xaero's World Map at most once per second instead of every frame. The query is a synchronous driver call on the render thread. When false, Xaero's per-frame query is retained. Requires restart."
        );

        optimizeNetherliciousFogColour = config.getBoolean(
                "OptimizeFogColour",
                "netherlicious",
                true,
                "If true, Netherlicious' per-frame biome-blended fog colour is only computed in hell (Nether) worlds, where its biomes generate. Outside them it sampled every biome in the blend radius each frame without changing anything. Requires restart."
        );

        optimizeLightsabersLivingUpdate = config.getBoolean(
                "OptimizeLivingUpdate",
                "lightsabers",
                true,
                "If true, the Lightsabers living-update handler skips its stun/speed modifier work for entities with no Lightsabers status effects and neither modifier applied (it parsed two UUIDs and built two modifiers for every mob every tick). Requires restart."
        );

        optimizeTragicMCAmuletTick = config.getBoolean(
                "OptimizeAmuletTick",
                "tragicmc",
                true,
                "If true, TragicMC's per-tick amulet update only sends the amulet inventory to the player when it changed (it was sent every tick), and removes amulet attribute modifiers by UUID instead of copying every attribute's modifier set each tick. Requires restart."
        );

        enableGokiStatsModule = config.getBoolean(
                "EnableGokiStatsModule",
                "gokistats",
                true,
                "Master switch for integrated GokiStats content."
        );

        enableRiftExplorerModule = config.getBoolean(
                "EnableRiftExplorerModule",
                "riftexplorer",
                true,
                "Master switch for integrated Rift Explorer content."
        );
        riftExplorerLongbowArrowsFromScreenCenter = config.getBoolean(
                "LongbowArrowsFromScreenCenter",
                "riftexplorer",
                true,
                "If true, arrows fired from the Rift Explorer longbow start at the shooter's eye/crosshair center instead of the normal offset position."
        );
        riftExplorerLongbowProjectileRenderDistance = config.getFloat(
                "LongbowProjectileRenderDistance",
                "riftexplorer",
                1.5F,
                0.0F,
                16.0F,
                "Distance in blocks a centered Rift Explorer longbow arrow must travel before its model is rendered in first person. Set to 0 to render immediately."
        );
        riftExplorerBlowdartsFromScreenCenter = config.getBoolean(
                "BlowdartsFromScreenCenter",
                "riftexplorer",
                true,
                "If true, darts fired from the Rift Explorer blowpipe start at the shooter's eye/crosshair center instead of the original offset position."
        );
        riftExplorerBlowdartProjectileRenderDistance = config.getFloat(
                "BlowdartProjectileRenderDistance",
                "riftexplorer",
                0.5F,
                0.0F,
                16.0F,
                "Distance in blocks a centered Rift Explorer blowdart must travel before its model is rendered in first person. Set to 0 to render immediately."
        );
        riftExplorerEnablePebbleRecipes = config.getBoolean(
                "EnablePebbleRecipes",
                "riftexplorer",
                true,
                "If true, enables pebble to cobblestone and cobblestone to pebble conversion recipes."
        );
        riftExplorerPebblesDropFromGrass = config.getBoolean(
                "PebblesDropFromGrass",
                "riftexplorer",
                true,
                "If true, Rift Explorer pebbles can drop when tall grass is broken."
        );
        riftExplorerSlingshotAmmoItems = config.getStringList(
                "SlingshotAmmoItems",
                "riftexplorer",
                new String[]{"minecraft:cobblestone:0", "riftflux:pebble"},
                "Exact item stacks accepted as slingshot ammo. Format: modid:item or modid:item:meta. Use minecraft:cobblestone:0 for normal cobblestone only."
        );
        riftExplorerSlingshotEnableOreDictionaryAmmo = config.getBoolean(
                "SlingshotEnableOreDictionaryAmmo",
                "riftexplorer",
                true,
                "If true, slingshot ammo also matches SlingshotAmmoOreDictionary entries in addition to SlingshotAmmoItems."
        );
        riftExplorerSlingshotAmmoOreDictionary = config.getStringList(
                "SlingshotAmmoOreDictionary",
                "riftexplorer",
                new String[]{"cobblestone", "stone"},
                "OreDictionary names accepted as additional slingshot ammo when SlingshotEnableOreDictionaryAmmo is true."
        );
        riftExplorerSlingshotSpecialAmmoEntries = config.getStringList(
                "SlingshotSpecialAmmoEntries",
                "riftexplorer",
                new String[]{
                        "minecraft:obsidian|8",
                        "minecraft:tnt|12|0|4",
                        "ore:blockIron|12",
                        "minecraft:hay_block|1|3",
                        "minecraft:ender_chest|0|0|0|capture",
                        "minecraft:ender_pearl|6|0|0|enderpearl",
                        "minecraft:ender_eye|9|0|0|teleport",
                        "minecraft:diamond_block|21|0|0||15|2"
                },
                "Special slingshot ammo behavior entries. Format: match|damage|knockback|explosionStrength|action|multiplierChance|damageMultiplier. The last two fields are optional; multiplierChance accepts 0-1 or 0-100 values, and damageMultiplier is applied to the special damage when the chance succeeds. Example: minecraft:diamond_block|21|0|0||15|2. You can also use \"ore:name : damage\" for a damage-only ore dictionary entry. Damage is exact for special ammo before enchantment and ranged blessing bonuses. Actions: capture, teleport, enderpearl. teleport randomly teleports hit mobs; enderpearl teleports the shooter to block hits and swaps the shooter with hit mobs. A positive explosionStrength makes the ammo explode on impact and damage terrain."
        );
        riftExplorerSlingshotDisabledAmmoItems = config.getStringList(
                "SlingshotDisabledAmmoItems",
                "riftexplorer",
                new String[0],
                "Ammo entries that are blocked even if they appear in SlingshotAmmoItems, SlingshotAmmoOreDictionary, or SlingshotSpecialAmmoEntries. Format: modid:item, modid:item:meta, or ore:name."
        );
        riftExplorerSlingshotSkeletonAmmoEntries = config.getStringList(
                "SlingshotSkeletonAmmoEntries",
                "riftexplorer",
                new String[]{
                        "riftflux:pebble|70",
                        "minecraft:cobblestone|70",
                        "minecraft:stone:0|70",
                        "minecraft:iron_block|15",
                        "minecraft:ender_eye|15",
                        "minecraft:ender_pearl|15",
                        "minecraft:obsidian|15"
                },
                "Ammo entries that slingshot skeletons can spawn with. Format: match|chance. match accepts modid:item, modid:item:meta, or ore:name. chance accepts 0-1 or 0-100 values and each entry is rolled independently; one successful entry is chosen at random. Capture ammo is always excluded."
        );
        riftExplorerSlingshotAmmoIconCorner = config.getString(
                "SlingshotAmmoIconCorner",
                "riftexplorer",
                "top_right",
                "Corner used for the slingshot's selected-ammo icon in the inventory. Accepted values: top_right, bottom_right, top_left, bottom_left. Spaces and hyphens are also accepted."
        );
        riftExplorerSlingshotBlockBossCapture = config.getBoolean(
                "SlingshotBlockBossCapture",
                "riftexplorer",
                true,
                "If true, slingshot capture ammo cannot capture boss entities."
        );
        riftExplorerSlingshotCaptureMobBlacklist = config.getStringList(
                "SlingshotCaptureMobBlacklist",
                "riftexplorer",
                new String[0],
                "Entities that slingshot capture ammo cannot capture. Accepts entity ids, display names, simple class names, or full class names. Examples: Zombie, minecraft:zombie, net.minecraft.entity.monster.EntityZombie."
        );
        riftExplorerSlingshotBaseDamage = config.getFloat(
                "SlingshotBaseDamage",
                "riftexplorer",
                3.0F,
                0.0F,
                1000.0F,
                "Base damage for normal slingshot ammo before projectile speed, Power enchantment, and ranged blessing bonuses. Special ammo with configured damage uses its own damage value."
        );
        riftExplorerSlingshotCriticalHits = config.getBoolean(
                "SlingshotCriticalHits",
                "riftexplorer",
                true,
                "If true, fully charged normal slingshot ammo can critically hit. Special ammo with configured damage is unaffected."
        );
        riftExplorerSlingshotCriticalDamageMin = config.getInt(
                "SlingshotCriticalDamageMin",
                "riftexplorer",
                0,
                0,
                1000,
                "Minimum bonus damage added by a fully charged normal slingshot critical hit, inclusive."
        );
        riftExplorerSlingshotCriticalDamageMax = config.getInt(
                "SlingshotCriticalDamageMax",
                "riftexplorer",
                2,
                0,
                1000,
                "Maximum bonus damage added by a fully charged normal slingshot critical hit, inclusive."
        );
        riftExplorerDisabledLongbowArrows = config.getStringList(
                "DisabledLongbowArrows",
                "riftexplorer",
                new String[] {"obsidian_arrow"},
                "Longbow special arrow tiers disabled from creative listing, crafting recipes, and longbow ammo use. Accepts names like obsidian_arrow or metadata numbers like 5."
        );
        riftExplorerLongbowDurability = config.getInt(
                "LongbowDurability",
                "riftexplorer",
                512,
                0,
                32767,
                "Durability for the Rift Explorer Longbow. Set to 0 for unlimited durability."
        );
        riftExplorerSlingshotDurability = config.getInt(
                "SlingshotDurability",
                "riftexplorer",
                192,
                0,
                32767,
                "Durability for the Rift Explorer Slingshot. Set to 0 for unlimited durability."
        );
        riftExplorerBoomerangDurability = config.getInt(
                "BoomerangDurability",
                "riftexplorer",
                256,
                0,
                32767,
                "Durability for the Rift Explorer Boomerang. Set to 0 for unlimited durability."
        );
        riftExplorerBoomerangImpactModifierItems = config.getStringList(
                "BoomerangImpactModifierItems",
                "riftexplorer",
                new String[]{"minecraft:gunpowder|5"},
                "Items that add Impact Modifier to the Rift Explorer Boomerang. Format per entry: modid:item|percent"
        );
        riftExplorerBoomerangCapacityModifierItems = config.getStringList(
                "BoomerangCapacityModifierItems",
                "riftexplorer",
                new String[]{"minecraft:slime_ball|1"},
                "Items that add Capacity Modifier to the Rift Explorer Boomerang. Format per entry: modid:item|stacks"
        );
        riftExplorerBoomerangPowerModifierItems = config.getStringList(
                "BoomerangPowerModifierItems",
                "riftexplorer",
                new String[]{"minecraft:glowstone_dust|2", "minecraft:glowstone|18"},
                "Items that add Power Modifier to the Rift Explorer Boomerang. Format per entry: modid:item|percent"
        );
        riftExplorerBoomerangReachModifierItems = config.getStringList(
                "BoomerangReachModifierItems",
                "riftexplorer",
                new String[]{"minecraft:redstone|0.25", "minecraft:redstone_block|2.25"},
                "Items that add Reach Modifier to the Rift Explorer Boomerang. Format per entry: modid:item|blocks"
        );
        riftExplorerBoomerangEnderModifierItems = config.getStringList(
                "BoomerangEnderModifierItems",
                "riftexplorer",
                new String[]{"minecraft:ender_pearl|5", "minecraft:ender_eye|15"},
                "Items that add Ender Modifier to the Rift Explorer Boomerang. Format per entry: modid:item|percent"
        );
        riftExplorerBoomerangUnbreakingModifierItems = config.getStringList(
                "BoomerangUnbreakingModifierItems",
                "riftexplorer",
                new String[]{"minecraft:obsidian|10"},
                "Items that add Unbreaking Modifier to the Rift Explorer Boomerang. Format per entry: modid:item|percent"
        );
        riftExplorerBoomerangImpactModifierMaxPercent = config.getFloat(
                "BoomerangImpactModifierMaxPercent",
                "riftexplorer",
                300.0F,
                0.0F,
                100000.0F,
                "Maximum total Impact Modifier percent on a Rift Explorer Boomerang. Set to 0 for no cap."
        );
        riftExplorerBoomerangCapacityModifierMaxStacks = config.getInt(
                "BoomerangCapacityModifierMaxStacks",
                "riftexplorer",
                8,
                0,
                32767,
                "Maximum extra stacks from Capacity Modifier on a Rift Explorer Boomerang. Set to 0 for no cap."
        );
        riftExplorerBoomerangPowerModifierMaxPercent = config.getFloat(
                "BoomerangPowerModifierMaxPercent",
                "riftexplorer",
                120.0F,
                0.0F,
                100000.0F,
                "Maximum total Power Modifier percent on a Rift Explorer Boomerang. Set to 0 for no cap."
        );
        riftExplorerBoomerangReachModifierMaxPercent = config.getFloat(
                "BoomerangReachModifierMaxPercent",
                "riftexplorer",
                300.0F,
                0.0F,
                100000.0F,
                "Maximum total Reach Modifier percent on a Rift Explorer Boomerang. Set to 0 for no cap."
        );
        riftExplorerBoomerangEnderModifierMaxPercent = config.getFloat(
                "BoomerangEnderModifierMaxPercent",
                "riftexplorer",
                100.0F,
                0.0F,
                100000.0F,
                "Maximum total Ender Modifier percent on a Rift Explorer Boomerang. Set to 0 to use the hard 100 percent cap."
        );
        riftExplorerBoomerangUnbreakingModifierMaxPercent = config.getFloat(
                "BoomerangUnbreakingModifierMaxPercent",
                "riftexplorer",
                100.0F,
                0.0F,
                100000.0F,
                "Maximum total Unbreaking Modifier percent on a Rift Explorer Boomerang. Set to 0 to use the hard 100 percent cap."
        );
        riftExplorerBoomerangMaxModifierTypes = config.getInt(
                "BoomerangMaxModifierTypes",
                "riftexplorer",
                5,
                0,
                64,
                "Maximum number of distinct modifier types allowed on a Rift Explorer Boomerang. Set to 0 for no cap."
        );
        riftExplorerBoomerangStarInfusedItems = config.getStringList(
                "BoomerangStarInfusedItems",
                "riftexplorer",
                new String[]{"minecraft:nether_star", "worldexplorer:raregem"},
                "Items that can Star-Infuse a Rift Explorer Boomerang once. Format per entry: modid:item or modid:item:meta"
        );
        riftExplorerBoomerangStarInfusedBonusModifierTypes = config.getInt(
                "BoomerangStarInfusedBonusModifierTypes",
                "riftexplorer",
                1,
                0,
                64,
                "Additional distinct modifier types allowed after Star-Infusing a Rift Explorer Boomerang once. Set to 0 to disable the bonus."
        );
        riftExplorerBoomerangStarInfusedBonusPercent = config.getFloat(
                "BoomerangStarInfusedBonusPercent",
                "riftexplorer",
                50.0F,
                0.0F,
                100000.0F,
                "Percent increase to Rift Explorer Boomerang modifier caps after Star-Infusing it once. This applies to modifier caps and the combined modifier percent cap. Ender and Unbreaking are still hard-capped at 100 percent. Set to 0 to disable the bonus."
        );
        riftExplorerBoomerangMaxCombinedModifierPercent = config.getFloat(
                "BoomerangMaxCombinedModifierPercent",
                "riftexplorer",
                450.0F,
                0.0F,
                100000.0F,
                "Maximum combined percent from Impact, Power, Reach, Ender, and Unbreaking Modifier on a Rift Explorer Boomerang. Capacity Modifier does not count toward this cap. Set to 0 for no cap."
        );
        riftExplorerBlowpipeDurability = config.getInt(
                "BlowpipeDurability",
                "riftexplorer",
                350,
                0,
                32767,
                "Durability for the Rift Explorer Blowpipe. Set to 0 for unlimited durability."
        );
        riftExplorerDartDamage = config.getFloat(
                "DartDamage",
                "riftexplorer",
                1.0F,
                0.0F,
                1000.0F,
                "Base damage dealt by Rift Explorer darts before enchantment bonuses."
        );
        riftExplorerDartMaxPotionModifiers = config.getInt(
                "DartMaxPotionModifiers",
                "riftexplorer",
                3,
                0,
                64,
                "Maximum number of extra non-poison potion modifiers a dart stack can hold. The built-in poison effect does not count toward this cap. Set to 0 to allow poison-only darts."
        );
        riftExplorerDartPotionDurationSeconds = config.getFloat(
                "DartPotionDurationSeconds",
                "riftexplorer",
                3.0F,
                0.1F,
                3600.0F,
                "Duration, in seconds, for all potion effects applied by Rift Explorer darts. Potion item durations are normalized to this value."
        );
        riftExplorerDartPotionEffectFilterWhitelistMode = config.getBoolean(
                "DartPotionEffectFilterWhitelistMode",
                "riftexplorer",
                false,
                "If false, DartPotionEffectFilter is a blacklist.\n" +
                        "If true, DartPotionEffectFilter is a whitelist."
        );
        riftExplorerDartPotionEffectFilter = config.getStringList(
                "DartPotionEffectFilter",
                "riftexplorer",
                new String[0],
                "Potion effects allowed or blocked for dart infusion.\n" +
                        "Entries can be potion IDs or names like heal, harm, moveSpeed, or Instant Health."
        );
        riftExplorerDartPotionLevelCap = config.getInt(
                "DartPotionLevelCap",
                "riftexplorer",
                2,
                0,
                64,
                "Maximum potion level allowed on extra dart effects. Set to 0 for no cap. A value of 2 allows up to level II."
        );

        enableMoreBowsModule = config.getBoolean(
                "EnableMoreBowsModule",
                "morebows",
                true,
                "Master switch for integrated More Bows content. The original steel ingot and steel crafting content is not included."
        );

        pumpkinPasturesEnderflameSwordDamage = config.getFloat(
                "EnderflameSwordDamage",
                "pumpkinpastures",
                12.0F,
                0.0F,
                1000.0F,
                "Base attack damage for Enderflame Sword."
        );
        pumpkinPasturesEnderflameSwordDurability = config.getInt(
                "EnderflameSwordDurability",
                "pumpkinpastures",
                350,
                0,
                32767,
                "Durability for Enderflame Sword. Set to 0 for unlimited durability."
        );
        pumpkinPasturesEnderflamePickaxeDurability = config.getInt(
                "EnderflamePickaxeDurability",
                "pumpkinpastures",
                350,
                0,
                32767,
                "Durability for Enderflame Pickaxe. Set to 0 for unlimited durability."
        );
        pumpkinPasturesEnderflameShaxDurability = config.getInt(
                "EnderflameShaxDurability",
                "pumpkinpastures",
                350,
                0,
                32767,
                "Durability for Enderflame Shax. Set to 0 for unlimited durability."
        );
        pumpkinPasturesEnderflameToolEfficiency = config.getFloat(
                "EnderflameToolEfficiency",
                "pumpkinpastures",
                10.64F,
                0.1F,
                1000.0F,
                "Mining speed (efficiency) for Enderflame tools. Diamond is 8.0, so 10.64 is ~33% faster."
        );
        pumpkinPasturesEnderflamePickaxeAutoSmelt = config.getBoolean(
                "EnderflamePickaxeAutoSmelt",
                "pumpkinpastures",
                true,
                "If true, Enderflame Pickaxe smelts harvested drops after fortune is applied."
        );
        pumpkinPasturesEnderflameShaxAutoSmelt = config.getBoolean(
                "EnderflameShaxAutoSmelt",
                "pumpkinpastures",
                true,
                "If true, Enderflame Shax smelts harvested drops after fortune is applied."
        );
        pumpkinPasturesCorruptedSoulDropEntries = config.getStringList(
                "CorruptedSoulDropEntries",
                "pumpkinpastures",
                new String[]{
                        "RiftFluxPumpkinZombie|0.5",
                        "RiftFluxPumpkinSkeleton|0.5",
                        "RiftFluxPumpkinCreeper|0.5"
                },
                "Corrupted soul drop table. Format: mob_id|chance_percent. Example: RiftFluxPumpkinZombie|0.5"
        );
        pumpkinPasturesPumpkinSoulDropEntries = config.getStringList(
                "PumpkinSoulDropEntries",
                "pumpkinpastures",
                new String[]{
                        "RiftFluxPumpkinZombie|2.0",
                        "RiftFluxPumpkinSkeleton|2.0",
                        "RiftFluxPumpkinCreeper|2.0"
                },
                "Pumpkin soul drop table. Format: mob_id|chance_percent. Example: RiftFluxPumpkinZombie|2.0"
        );
        pumpkinPasturesEnderflameStaffCastsSpell = config.getBoolean(
                "EnderflameStaffCastsSpell",
                "pumpkinpastures",
                true,
                "If true, Enderflame Staff right-click charges and casts the Ember Staff fire spell. If false, it behaves like a normal blocking weapon."
        );
        pumpkinPasturesEnderflameStaffManaCost = config.getFloat(
                "EnderflameStaffManaCost",
                "pumpkinpastures",
                7.0F,
                0.0F,
                1000.0F,
                "Mana cost per Enderflame Staff cast."
        );
        pumpkinPasturesEnderflameStaffDurability = config.getInt(
                "EnderflameStaffDurability",
                "pumpkinpastures",
                512,
                0,
                32767,
                "Durability for Enderflame Staff. Set to 0 for unlimited durability."
        );
        pumpkinPasturesEnderflameStaffFireSeconds = config.getFloat(
                "EnderflameStaffFireSeconds",
                "pumpkinpastures",
                4.5F,
                0.0F,
                600.0F,
                "How long Enderflame Staff fire spells ignite entities for (in seconds)."
        );
        pumpkinPasturesEnderflameStaffSpellDamage = config.getFloat(
                "EnderflameStaffSpellDamage",
                "pumpkinpastures",
                14.0F,
                0.0F,
                1000.0F,
                "Base spell damage power for Enderflame Staff casts."
        );

        enablePalariaModule = config.getBoolean(
                "EnablePalariaModule",
                PALARIA_CATEGORY,
                true,
                "If false, disables all Palaria mob, item, egg, render, and spawn registration."
        );
        enablePalariaCowasaurus = config.getBoolean(
                "EnableCowasaurus",
                PALARIA_CATEGORY,
                true,
                "If true, the Palaria Cowasaurus mob and spawn egg are registered."
        );
        palariaCowasaurusMaxHealth = config.getFloat(
                "CowasaurusMaxHealth",
                PALARIA_CATEGORY,
                140.0F,
                1.0F,
                10000.0F,
                "Base max health for Cowasaurus."
        );
        enablePalariaCreeptile = config.getBoolean(
                "EnableCreeptile",
                PALARIA_CATEGORY,
                true,
                "If true, the Palaria Creeptile mob and spawn egg are registered."
        );
        palariaCreeptileMaxHealth = config.getFloat(
                "CreeptileMaxHealth",
                PALARIA_CATEGORY,
                40.0F,
                1.0F,
                10000.0F,
                "Base max health for Creeptiles."
        );
        palariaCreeptileExplosionStrength = config.getFloat(
                "CreeptileExplosionStrength",
                PALARIA_CATEGORY,
                6.0F,
                0.0F,
                100.0F,
                "Explosion strength for Creeptiles. Vanilla creepers use 3.0; 6.0 is double vanilla."
        );
        palariaCreeptileDamageMultiplier = config.getFloat(
                "CreeptileDamageMultiplier",
                PALARIA_CATEGORY,
                1.5F,
                0.0F,
                100.0F,
                "Multiplier applied to Creeptile explosion damage compared to normal explosion damage."
        );
        palariaCreeptileKnockbackMultiplier = config.getFloat(
                "CreeptileKnockbackMultiplier",
                PALARIA_CATEGORY,
                1.5F,
                0.0F,
                100.0F,
                "Multiplier applied to Creeptile explosion knockback compared to normal explosion knockback."
        );
        palariaCreeptileExplosionDamagesEnvironment = config.getBoolean(
                "CreeptileExplosionDamagesEnvironment",
                PALARIA_CATEGORY,
                true,
                "If false, Creeptile explosions still damage living entities but do not destroy blocks or non-living entities such as item frames."
        );
        enablePalariaRaptorChicken = config.getBoolean(
                "EnableRaptorChicken",
                PALARIA_CATEGORY,
                true,
                "If true, the Palaria Raptor Chicken mob and spawn egg are registered."
        );
        palariaRaptorChickenMaxHealth = config.getFloat(
                "RaptorChickenMaxHealth",
                PALARIA_CATEGORY,
                50.0F,
                1.0F,
                10000.0F,
                "Base max health for Raptor Chickens."
        );
        enablePalariaEnderWalker = config.getBoolean(
                "EnableEnderWalker",
                PALARIA_CATEGORY,
                true,
                "If true, the Palaria Ender Walker mob and spawn egg are registered."
        );
        palariaEnderWalkerMaxHealth = config.getFloat(
                "EnderWalkerMaxHealth",
                PALARIA_CATEGORY,
                80.0F,
                1.0F,
                10000.0F,
                "Base max health for Ender Walkers."
        );
        enablePalariaNimatin = config.getBoolean(
                "EnableNimatin",
                PALARIA_CATEGORY,
                true,
                "If true, the Palaria Nimatin mob and spawn egg are registered."
        );
        palariaNimatinTameable = config.getBoolean(
                "NimatinTameable",
                PALARIA_CATEGORY,
                true,
                "If true, Nimatins can be tamed with the configured NimatinTameItems."
        );
        palariaNimatinTameChance = config.getFloat(
                "NimatinTameChance",
                PALARIA_CATEGORY,
                0.33F,
                0.0F,
                1.0F,
                "Chance for a valid tame attempt to tame a Nimatin. 0.33 is 1 in 3."
        );
        palariaNimatinMaxHealth = config.getFloat(
                "NimatinMaxHealth",
                PALARIA_CATEGORY,
                100.0F,
                1.0F,
                10000.0F,
                "Base max health for untamed Nimatins."
        );
        palariaNimatinTamedMaxHealth = config.getFloat(
                "NimatinTamedMaxHealth",
                PALARIA_CATEGORY,
                200.0F,
                1.0F,
                10000.0F,
                "Base max health for tamed Nimatins."
        );
        palariaNimatinTamedDamage = config.getFloat(
                "NimatinTamedDamage",
                PALARIA_CATEGORY,
                40.0F,
                0.0F,
                10000.0F,
                "Attack damage dealt by tamed Nimatins."
        );
        palariaNimatinRidingSpeed = config.getFloat(
                "NimatinRidingSpeed",
                PALARIA_CATEGORY,
                0.4F,
                0.0F,
                10.0F,
                "Movement speed used while directly riding a Nimatin."
        );
        palariaNimatinMaxJumpHeight = config.getFloat(
                "NimatinMaxJumpHeight",
                PALARIA_CATEGORY,
                7.0F,
                0.5F,
                100.0F,
                "Maximum jump height in blocks for a fully charged ridden Nimatin jump."
        );
        palariaNimatinDoubleJumpEnabled = config.getBoolean(
                "NimatinDoubleJumpEnabled",
                PALARIA_CATEGORY,
                true,
                "If true, a ridden Nimatin can perform one configurable mid-air double jump per airborne sequence with a quick jump-key tap."
        );
        palariaNimatinDoubleJumpHeight = config.getFloat(
                "NimatinDoubleJumpHeight",
                PALARIA_CATEGORY,
                6.0F,
                0.5F,
                100.0F,
                "Jump height in blocks for Nimatin's mid-air double jump."
        );
        palariaNimatinTeleportDistance = config.getFloat(
                "NimatinTeleportDistance",
                PALARIA_CATEGORY,
                48.0F,
                0.0F,
                256.0F,
                "Distance in blocks before a tamed Nimatin teleports to its owner while following. Set to 0 to disable follow-owner teleporting."
        );
        palariaNimatinTalkInterval = config.getInt(
                "NimatinTalkInterval",
                PALARIA_CATEGORY,
                123,
                1,
                10000,
                "Ticks between Nimatin ambient purr attempts while tamed. Higher values make purring less frequent."
        );
        palariaNimatinKillHealAmount = config.getFloat(
                "NimatinKillHealAmount",
                PALARIA_CATEGORY,
                4.0F,
                0.0F,
                10000.0F,
                "Health a Nimatin restores after killing a target. Set to 0 to disable kill healing."
        );
        palariaNimatinOwnerKillHealMultiplier = config.getFloat(
                "NimatinOwnerKillHealMultiplier",
                PALARIA_CATEGORY,
                0.5F,
                0.0F,
                100.0F,
                "Multiplier applied to NimatinKillHealAmount and healed to the owner when the Nimatin gets a kill. 0 disables owner healing; 0.5 gives half."
        );
        palariaNimatinTameItems = config.getStringList(
                "NimatinTameItems",
                PALARIA_CATEGORY,
                DEFAULT_PALARIA_NIMATIN_TAME_ITEMS,
                "Items that can tame Nimatins. Use registry ids, optionally with @meta, for example riftflux:creeptile_eye."
        );
        palariaNimatinAllowMobPassengers = config.getBoolean(
                "NimatinAllowMobPassengers",
                PALARIA_CATEGORY,
                true,
                "If true, tamed Nimatins can auto-seat nearby allowed non-player mobs in the rear passenger seat while standing still. If false, only players can use the passenger seat."
        );
        palariaNimatinMobPassengerBlacklist = config.getStringList(
                "NimatinMobPassengerBlacklist",
                PALARIA_CATEGORY,
                DEFAULT_PALARIA_NIMATIN_PASSENGER_BLACKLIST,
                "Entity IDs/class names used to block which mobs can ride Nimatin's passenger seat.\n" +
                        "Matches entity ID, class simple name, or full class name.\n" +
                        "Default blocks Nimatin from mounting itself."
        );
        palariaNimatinMobPassengerBlacklist = sanitizeNimatinPassengerFilter(palariaNimatinMobPassengerBlacklist);
        config.getCategory(PALARIA_CATEGORY)
                .get("NimatinMobPassengerBlacklist")
                .set(palariaNimatinMobPassengerBlacklist);
        palariaNimatinMobPassengerScanIntervalTicks = config.getInt(
                "NimatinMobPassengerScanIntervalTicks",
                PALARIA_CATEGORY,
                5,
                1,
                100,
                "Ticks between tamed Nimatin's nearby-mob passenger searches while standing still. Lower values detect passengers sooner but perform more AABB queries."
        );
        enablePalariaEnderRaptorChicken = config.getBoolean(
                "EnableEnderRaptorChicken",
                PALARIA_CATEGORY,
                true,
                "If true, the Palaria Ender Raptor Chicken mob and spawn egg are registered."
        );
        palariaEnderRaptorChickenMaxHealth = config.getFloat(
                "EnderRaptorChickenMaxHealth",
                PALARIA_CATEGORY,
                100.0F,
                1.0F,
                10000.0F,
                "Base max health for Ender Raptor Chickens."
        );
        enablePalariaMagmaRaptorChicken = config.getBoolean(
                "EnableMagmaRaptorChicken",
                PALARIA_CATEGORY,
                true,
                "If true, the Palaria Magma Raptor Chicken mob and spawn egg are registered."
        );
        palariaMagmaRaptorChickenMaxHealth = config.getFloat(
                "MagmaRaptorChickenMaxHealth",
                PALARIA_CATEGORY,
                80.0F,
                1.0F,
                10000.0F,
                "Base max health for Magma Raptor Chickens."
        );
        palariaMagmaRaptorChickenPlaceFire = config.getBoolean(
                "MagmaRaptorChickenPlaceFire",
                PALARIA_CATEGORY,
                false,
                "If true, Magma Raptor Chickens place fire blocks around where they stand."
        );
        palariaNimatinDropEntries = config.getStringList(
                "NimatinDropEntries",
                PALARIA_CATEGORY,
                DEFAULT_PALARIA_NIMATIN_DROPS,
                "Independent Nimatin drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%. Tamed Nimatins drop nothing."
        );
        palariaCowasaurusDropEntries = config.getStringList(
                "CowasaurusDropEntries",
                PALARIA_CATEGORY,
                DEFAULT_PALARIA_COWASAURUS_DROPS,
                "Independent Cowasaurus drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%."
        );
        palariaCreeptileDropEntries = config.getStringList(
                "CreeptileDropEntries",
                PALARIA_CATEGORY,
                DEFAULT_PALARIA_CREEPTILE_DROPS,
                "Independent Creeptile drop rolls. Syntax: item_or_alias*min-max|chance. Chance accepts 0.05 or 5 for 5%."
        );

        satisforestryLizardDoggoAllowNametagRename = config.getBoolean(
                "LizardDoggoAllowNametagRename",
                "general",
                true,
                "If true, Satisforestry Lizard Doggos use their vanilla custom name tag instead of always displaying Lizard Doggo."
        );
        satisforestryLizardDoggoDisableRandomItemFinding = config.getBoolean(
                "LizardDoggoDisableRandomItemFinding",
                "general",
                true,
                "If true, Satisforestry Lizard Doggos no longer generate random found items over time."
        );

        enableWitchHouseStructure = config.getBoolean(
                "EnableWitchHouse",
                "witchesandmore",
                true,
                "If true, witch houses may generate in Wheatfield biomes."
        );

        witchHouseGenerateEnchantingTable = config.getBoolean(
                "WitchHouseGenerateEnchantingTable",
                "witchesandmore",
                false,
                "If true, newly generated Wheatfield witch houses include an enchanting table."
        );
        witchHouseGenerateBrewingStand = config.getBoolean(
                "WitchHouseGenerateBrewingStand",
                "witchesandmore",
                false,
                "If true, newly generated Wheatfield witch houses include a brewing stand."
        );

        witchHouseChunkChance = config.getInt(
                "WitchHouseChunkChance",
                "witchesandmore",
                48,
                1,
                100000,
                "One witch house generation attempt per this many chunks in Wheatfield."
        );

        witchHouseMinDistanceBlocks = config.getInt(
                "WitchHouseMinDistanceBlocks",
                "witchesandmore",
                256,
                0,
                100000,
                "Minimum distance in blocks between witch house placements. Set to 0 to disable spacing enforcement."
        );

        witchHouseInsideMobCount = config.getInt(
                "WitchHouseInsideMobCount",
                "witchesandmore",
                7,
                0,
                32,
                "How many configured mobs to spawn inside each witch house."
        );

        witchHouseOutsideMobCount = config.getInt(
                "WitchHouseOutsideMobCount",
                "witchesandmore",
                1,
                0,
                32,
                "How many configured mobs to spawn outside each witch house."
        );

        witchHouseInsideMobIds = config.getStringList(
                "WitchHouseInsideMobIds",
                "witchesandmore",
                new String[]{"black_widow"},
                "Mob ids that may spawn inside witch houses.\n" +
                        "Accepted ids: WAM aliases (cyclops, flower_man, ender_troll, jaxx, black_widow) or any registered EntityLiving name/class alias such as Witch, Zombie, EntityWitch, RiftFluxCyclops, etc."
        );

        witchHouseOutsideMobIds = config.getStringList(
                "WitchHouseOutsideMobIds",
                "witchesandmore",
                new String[]{"cyclops"},
                "Mob ids that may spawn outside witch houses.\n" +
                        "Accepted ids: WAM aliases (cyclops, flower_man, ender_troll, jaxx, black_widow) or any registered EntityLiving name/class alias such as Witch, Zombie, EntityWitch, RiftFluxCyclops, etc."
        );

        witchHouseChestLootEntries = config.getStringList(
                "WitchHouseChestLootEntries",
                "witchesandmore",
                new String[]{
                        "riftflux:as_shield_patchwork|15",
                        "riftflux:as_shield_patchwork_gilded|15",
                        "riftflux:as_giant_sword_patchwork|15",
                        "riftflux:as_shield_skull|15",
                        "riftflux:as_shield_skull_gilded|15",
                        "riftflux:as_giant_sword_skull|15"
                },
                "Potential loot entries for witch house chests.\n" +
                        "Format per entry: modid:item*count@meta|chance\n" +
                        "Examples: riftflux:as_shield_patchwork|15  or  minecraft:gold_ingot*3|0.25\n" +
                        "Chance values above 1 are treated as percentages."
        );

        slimeyEnchantmentEnabled = config.getBoolean(
                "EnableSlimeyEnchantment",
                "specialarmor",
                true,
                "Enable Slimey for helmets and boots. Requires restart."
        );
        slimeyEnchantmentId = getEnchantmentId(
                "SlimeyEnchantmentId",
                "specialarmor",
                115,
                "Numeric ID for the Slimey enchantment. Must be unused by another enchantment."
        );

        specialArmorLootSlimeHelmet = config.getBoolean(
                "LootSlimeHelmet",
                "specialarmor",
                true,
                "If true, Slime Helmet can appear in dungeon chests."
        );

        specialArmorLootDoubleJumpBoots = config.getBoolean(
                "LootDoubleJumpBoots",
                "specialarmor",
                true,
                "If true, Double Jump Boots can appear in dungeon chests."
        );

        specialArmorLootSkates = config.getBoolean(
                "LootSkates",
                "specialarmor",
                true,
                "If true, Skates can appear in dungeon chests."
        );

        specialArmorLootHeavyBoots = config.getBoolean(
                "LootHeavyBoots",
                "specialarmor",
                true,
                "If true, Heavy Boots can appear in dungeon chests."
        );

        enableInventoryPetsModule = config.getBoolean(
                "EnableInventoryPetsModule",
                "inventorypets",
                true,
                "Master switch for integrated Inventory Pets content."
        );

        inventoryPetsHideFromNEI = config.getBoolean(
                "HidePetsFromNEI",
                "inventorypets",
                true,
                "If true, hide registered Inventory Pets from NEI unless listed in NEIWhitelist."
        );

        inventoryPetsNEIWhitelist = config.getStringList(
                "NEIWhitelist",
                "inventorypets",
                DEFAULT_INVENTORY_PET_NEI_WHITELIST,
                "Inventory Pets that remain visible in NEI when HidePetsFromNEI is true. " +
                        "Valid names: " + INVENTORY_PET_DUNGEON_LOOT_COMMENT
        );

        inventoryPetsNEIBlacklist = config.getStringList(
                "NEIBlacklist",
                "inventorypets",
                DEFAULT_INVENTORY_PET_NEI_BLACKLIST,
                "Inventory Pets that never show in NEI. Blacklist takes priority over the whitelist. " +
                        "Valid names: " + INVENTORY_PET_DUNGEON_LOOT_COMMENT
        );

        inventoryPetsEnabledEntries = config.getStringList(
                "EnabledPets",
                "inventorypets",
                DEFAULT_INVENTORY_PET_DUNGEON_LOOT,
                "Inventory Pets that will register in the game.\n" +
                        "Remove names from this list to stop those pets from registering at all.\n" +
                        "Valid names: " + INVENTORY_PET_DUNGEON_LOOT_COMMENT
        );

        inventoryPetsDungeonLootEntries = config.getStringList(
                "DungeonLootPets",
                "inventorypets",
                DEFAULT_INVENTORY_PET_DUNGEON_LOOT,
                "Inventory Pets that may appear in dungeon chests.\n" +
                        "Remove names from this list to stop those pets from spawning in dungeon loot.\n" +
                        "Valid names: " + INVENTORY_PET_DUNGEON_LOOT_COMMENT
        );

        Property inventoryPetsDungeonLootChanceProperty = config.get(
                "inventorypets",
                "DungeonLootChance",
                77,
                "One-in-N chance for the entire eligible Inventory Pets list to add one pet to each dungeon chest.\n" +
                        "This is one shared roll for the complete list, not one roll per pet. Set to 0 to disable all Inventory Pet dungeon loot. Requires restart."
        );
        inventoryPetsDungeonLootChanceProperty.setMinValue(0);
        inventoryPetsDungeonLootChanceProperty.setMaxValue(Integer.MAX_VALUE);
        inventoryPetsDungeonLootChanceProperty.setRequiresMcRestart(true);
        inventoryPetsDungeonLootChance = inventoryPetsDungeonLootChanceProperty.getInt(77);

        inventoryPetsBananaDamage = config.getFloat(
                "BananaDamage",
                "inventorypets",
                6.0F,
                0.0F,
                1024.0F,
                "Damage dealt by the Banana Pet boomerang."
        );

        enableFurnitureModule = config.getBoolean(
                "EnableFurnitureModule",
                "furniture",
                true,
                "Master switch for integrated furniture content."
        );

        enableKimchiModule = config.getBoolean(
                "EnableKimchiModule",
                "kimchi",
                false,
                "Enable Kimchi and his creative spawn egg. Requires a restart."
        );

        enableChesterModule = config.getBoolean(
                "EnableChesterModule",
                "chester",
                true,
                "Master switch for integrated Chester content."
        );

        enableChesterBaubleSlot = config.getBoolean(
                "EnableBaubleSlot",
                "chester",
                true,
                "If true, allows Rift Flux to register the dedicated chester_staff slot listed in baubles.CustomBaubleSlots.\n" +
                        "This does not disable Eyebone Bauble support when the Eyebone is mapped to an existing slot type."
        );

        baubleItemSlotMappings = config.getStringList(
                "BaubleItemSlotMappings",
                "baubles",
                new String[]{
                        "chester:eyebone=chester_staff",
                        "riftflux:rucksack=rucksack",
                        "riftflux:satchel=satchel",
                        "riftflux:pouch=pouch",
                        "riftflux:gluttonycharm=gem_charm",
                        "twilightforest:charmoflife1=gem_charm",
                        "twilightforest:charmoflife2=gem_charm",
                        "twilightforest:charmofkeeping1=gem_charm",
                        "twilightforest:charmofkeeping2=gem_charm",
                        "twilightforest:charmofkeeping3=gem_charm",
                        "legendgear:charmpendant@0=gem_charm",
                        "legendgear:charmpendant@3=gem_charm",
                        "legendgear:charmpendant@4=gem_charm"
                },
                "Bauble slot types accepted by configured Bauble items from any mod. Format: item_id[@metadata]=slot_type,slot_type.\n" +
                        "Known Baubles Expanded types include amulet, ring, belt, head, body, charm, cape, shield, quiver, gauntlet, earring, wings, and universal.\n" +
                        "Example: riftflux:rucksack=wings,body. Metadata-specific entries override a generic item entry. Leave the right side empty to disable Bauble equipping for that item. Requires restart."
        );

        baubleSlotTypeMappings = config.getStringList(
                "BaubleSlotTypeMappings",
                "baubles",
                new String[0],
                "Makes one Baubles slot type accept items from another slot type. Format: existing_type=additional_type,additional_type.\n" +
                        "Example: ring=charm means items for ring slots can also use charm slots, and charm items can use ring slots. The relationship works both ways, so charm=ring has the same result.\n" +
                        "Use slot type names on both sides, not item IDs. This affects all items using those types; it does not create slots. RPGInventory gem_* slots remain separate unless explicitly mapped. Requires restart."
        );

        customBaubleSlots = config.getStringList(
                "CustomBaubleSlots",
                "baubles",
                new String[]{
                        "chester_staff=1",
                        "rucksack=1",
                        "satchel=1",
                        "pouch=2",
                        "accessories=6",
                        "gem_amulet=1",
                        "gem_ring=2",
                        "gem_shield=1",
                        "gem_cape=1",
                        "gem_gauntlet=1",
                        "gem_charm=1"
                },
                        "Custom Baubles Expanded slot types Rift Flux should register. Format: slot_type=count.\n" +
                        "TerraArts artifacts use the accessories type; the default is six Accessory Slots. RPGInventory keeps distinct gem_* storage types, while BaubleSlotTypeMappings controls cross-family item acceptance. No custom type, including gem_*, is created unless it appears in this list. Rift Flux supports more than Baubles Expanded's original 20-slot table. Requires restart."
        );

        baublesSlotsInInventoryEnabled = config.getBoolean(
                "ShowSlotsInPlayerInventory",
                "baubles",
                true,
                "Show all assigned Baubles Expanded slots directly in the normal player inventory. "
                        + "The slots remain usable there; disabling this restores the normal vanilla inventory layout. Requires restart."
        );
        baublesPreventDuplicates = config.getBoolean(
                "PreventDuplicateBaubles",
                "baubles",
                true,
                "Prevent equipping a Bauble when the same Bauble is already equipped in any slot. "
                        + "Items with metadata variants count by item and metadata, so two different Thaumcraft rings may be worn together, "
                        + "but not two of the same ring. Damage, charge, enchantments, and names do not make items different. "
                        + "Already-equipped duplicates are not removed."
        );

        baublesSlotsAlwaysVisible = config.getBoolean(
                "AlwaysShowSlotsInGui",
                "baubles",
                true,
                "Keep the Baubles slot panel visible over other container GUIs, including chests. "
                        + "NEI recipe screens are excluded. This is a visual overlay; slots remain interactive in the player inventory."
        );
        baublesSlotsColumns = config.getInt(
                "PlayerInventorySlotColumns",
                "baubles",
                10,
                1,
                20,
                "Preferred number of Baubles slot columns in the normal player inventory."
        );
        baublesSlotsRows = config.getInt(
                "PlayerInventorySlotRows",
                "baubles",
                3,
                1,
                20,
                "Preferred number of Baubles slot rows when arranging slots in the normal player inventory. "
                        + "The grid grows automatically when needed; slots stay bottom-aligned against the NEI bar."
        );
        baublesSlotsX = config.getInt(
                "PlayerInventorySlotsX",
                "baubles",
                0,
                -10000,
                10000,
                "Horizontal pixel offset from the centered Baubles slot grid."
        );
        baublesSlotsY = config.getInt(
                "PlayerInventorySlotsY",
                "baubles",
                4,
                -10000,
                10000,
                "Vertical gap in pixels between the Baubles slot grid and the bottom NEI search bar. "
                        + "Positive values move the grid upward."
        );
        baublesSlotsBackgroundEnabled = config.getBoolean(
                "ShowSlotBackground",
                "baubles",
                true,
                "Draw a configurable translucent square behind each Rift Flux Baubles slot in the player inventory."
        );
        baublesSlotsBackgroundRed = config.getInt(
                "SlotBackgroundRed",
                "baubles",
                150,
                0,
                255,
                "Red channel (0-255) for the Baubles slot background."
        );
        baublesSlotsBackgroundGreen = config.getInt(
                "SlotBackgroundGreen",
                "baubles",
                245,
                0,
                255,
                "Green channel (0-255) for the Baubles slot background."
        );
        baublesSlotsBackgroundBlue = config.getInt(
                "SlotBackgroundBlue",
                "baubles",
                230,
                0,
                255,
                "Blue channel (0-255) for the Baubles slot background."
        );
        baublesSlotsBackgroundOpacity = config.getInt(
                "SlotBackgroundOpacity",
                "baubles",
                30,
                0,
                100,
                "Opacity percentage (0-100) for the Baubles slot background."
        );

        battlegearBlacklistThaumometer = config.getBoolean(
                "BlacklistThaumometer", "battlegear", true,
                "Prevent thaumometers from being inserted into either Battlegear weapon slot. Requires restart.");
        battlegearSlotsInInventoryEnabled = config.getBoolean(
                "ShowSlotsInPlayerInventory",
                "battlegear",
                true,
                "Show Battlegear's six weapon slots beside the Baubles slot panel in the player inventory. "
                        + "These are the real Battlegear slots, so Battlegear's item validation and equipment renders remain active. Requires restart."
        );
        battlegearHideInventoryTab = config.getBoolean(
                "HideInventoryTab",
                "battlegear",
                true,
                "Hide all Battlegear inventory buttons and tabs, including Sigil, when its weapon slots are shown beside the Baubles panel. Requires restart."
        );
        battlegearSlotsAlwaysVisible = config.getBoolean(
                "AlwaysShowSlotsInGui",
                "battlegear",
                true,
                "Keep Battlegear's six weapon slots visible beside the Baubles panel over other container GUIs, including chests. "
                        + "NEI recipe screens are excluded. The same canonical Battlegear slots are attached to the open container so they remain interactive."
        );
        battlegearInventoryArrowsEnabled = config.getBoolean(
                "AllowInventoryArrows",
                "battlegear",
                true,
                "Allow registered Battlegear/compatible special arrows to fire from the player's main inventory when no loaded quiver supplies one. A registered special arrow takes priority over ordinary vanilla arrows."
        );
        battlegearExplosiveArrowUsesTnt = config.getBoolean(
                "ExplosiveArrowUsesTnt",
                "battlegear",
                true,
                "Make Battlegear's explosive arrows use TNT-strength explosions and require TNT instead of gunpowder in their crafting recipe. Requires restart."
        );
        battlegearExplosiveArrowTntStrength = config.getFloat(
                "ExplosiveArrowTntStrength",
                "battlegear",
                3.0F,
                0.0F,
                64.0F,
                "Explosion strength for Battlegear's explosive arrows when ExplosiveArrowUsesTnt is enabled. Vanilla TNT uses 4.0; the default is 3.0."
        );
        battlegearNumberKeysSelectInventory = config.getBoolean(
                "NumberKeysSelectInventory",
                "battlegear",
                true,
                "While Battlegear mode is active, number keys 1-9 select the matching normal hotbar slot instead of a Battlegear weapon slot. "
                        + "In inventory screens, hovered Battlegear slots also swap with the matching normal hotbar slot. "
                        + "Set false to restore Battlegear's native number-key weapon-slot selection."
        );
        battlegearShieldFirstPersonLowering = config.getFloat(
                "ShieldFirstPersonLowering", "battlegear", 0.45F, -1.0F, 1.0F,
                "Client-side first-person shield vertical offset. Positive values lower the shield; negative values raise it. 0 restores Battlegear's original height."
        );
        battlegearAsgardShieldFirstPersonLowering = config.getFloat(
                "AsgardShieldFirstPersonLowering", "battlegear", 0.45F, -1.0F, 1.0F,
                "Client-side first-person Asgard shield vertical offset in Battlegear mode. Positive values lower the shield; negative values raise it. 0 restores the original height. Independent of ShieldFirstPersonLowering."
        );
        battlegearShieldBashOnAttack = config.getBoolean(
                "ShieldBashOnAttack",
                "battlegear",
                true,
                "Remove Battlegear's Special keybind and trigger shield bash by left-clicking while holding right click with a shield in Battlemode. Requires restart."
        );
        battlegearRightClickOffhandAttack = config.getBoolean(
                "RightClickOffhandAttack",
                "battlegear",
                true,
                "When both selected Battlegear slots hold melee weapons, right-click swings the offhand and attacks the targeted entity instead of blocking or interacting. Alternating hands uses DualWieldAttackIFrames. Shields, bows, food, and other use items retain their normal controls. Must be enabled on the server as well as the client."
        );
        battlegearDualWieldAttackIFrames = config.getInt(
                "DualWieldAttackIFrames",
                "battlegear",
                15,
                0,
                20,
                "Maximum hurt-resistance ticks when alternating attacks with both Battlegear weapon slots against the same target. Lower values let the two weapons hit more quickly; 20 is vanilla and 15 matches the Backhand PR default."
        );
        battlegearDisableQuiver = config.getBoolean(
                "DisableQuiver",
                "battlegear",
                true,
                "Disable Battlegear's quiver item, recipe, and dispenser integration. The separate LegendGear quiver is unaffected. Requires restart."
        );
        battlegearDisableChainItem = config.getBoolean(
                "DisableChainItem",
                "battlegear",
                true,
                "Disable Battlegear's chain item and all recipes that use it. Requires restart."
        );
        battlegearDisableFlagPoles = config.getBoolean(
                "DisableFlagPoles",
                "battlegear",
                true,
                "Disable Battlegear's flag pole block and its recipes. Requires restart."
        );
        battlegearDisableFlagSystem = config.getBoolean(
                "DisableFlagSystem",
                "battlegear",
                true,
                "Disable Battlegear's flag pole and heraldry crest system, including its recipes and runtime hooks. Requires restart."
        );
        battlegearDisableIronBow = config.getBoolean(
                "DisableIronBow",
                "battlegear",
                true,
                "Disable Battlegear's iron bow and its recipes. Requires restart."
        );
        battlegearDisableDiamondBow = config.getBoolean(
                "DisableDiamondBow",
                "battlegear",
                true,
                "Disable Battlegear's diamond bow and its recipes. Requires restart."
        );
        battlegearSlotsBackgroundEnabled = config.getBoolean(
                "ShowSlotBackground",
                "battlegear",
                true,
                "Draw a configurable translucent light-red square behind each Battlegear weapon slot."
        );
        battlegearSlotsBackgroundRed = config.getInt(
                "SlotBackgroundRed",
                "battlegear",
                245,
                0,
                255,
                "Red channel (0-255) for the Battlegear slot background."
        );
        battlegearSlotsBackgroundGreen = config.getInt(
                "SlotBackgroundGreen",
                "battlegear",
                150,
                0,
                255,
                "Green channel (0-255) for the Battlegear slot background."
        );
        battlegearSlotsBackgroundBlue = config.getInt(
                "SlotBackgroundBlue",
                "battlegear",
                150,
                0,
                255,
                "Blue channel (0-255) for the Battlegear slot background."
        );
        battlegearSlotsBackgroundOpacity = config.getInt(
                "SlotBackgroundOpacity",
                "battlegear",
                30,
                0,
                100,
                "Opacity percentage (0-100) for the Battlegear slot background."
        );

        chesterTeleportDistance = config.getFloat(
                "ChesterTeleportDistance",
                "chester",
                24.0F,
                0.0F,
                256.0F,
                "Distance in blocks before Chester teleports to the player carrying his Eyebone. Set to 0 to disable follow-owner teleporting."
        );

        chesterInventoryColor = config.getString(
                "InventoryColor",
                "chester",
                "5A3825",
                "Normal Chester inventory tint. Use a six-digit RGB hex value, optional #/0x prefix, or a supported color name.\n" +
                        "Leave empty to use the default Minecraft inventory color."
        );

        shadowChesterInventoryColor = config.getString(
                "ShadowInventoryColor",
                "chester",
                "51485C",
                "Shadow Chester inventory tint. Use a six-digit RGB hex value, optional #/0x prefix, or a supported color name.\n" +
                        "Leave empty to use the default Minecraft inventory color."
        );

        enableBubbleWand = config.getBoolean(
                "EnableBubbleWand",
                "supplementaries",
                true,
                "Master switch for the Bubble Blower, soap, Stasis enchantment, and temporary bubble blocks. Requires restart."
        );

        bubbleWandSlowMovementWhileUsing = config.getBoolean(
                "BubbleWandSlowMovementWhileUsing",
                "supplementaries",
                true,
                "Slow players to vanilla item-use speed while they are blowing bubbles."
        );

        bubbleWandBlowMobsBack = config.getBoolean(
                "BubbleWandBlowMobsBack",
                "supplementaries",
                true,
                "Let a Bubble Blower push back the mob directly under the player's crosshair."
        );

        bubbleWandInfiniteUses = config.getBoolean(
                "BubbleWandInfiniteUses",
                "supplementaries",
                false,
                "Give Bubble Blowers infinite uses so they consume no soap charges."
        );

        bubbleWandStasisEnchantmentId = getEnchantmentId(
                "StasisEnchantmentId",
                "supplementaries",
                177,
                "Numeric ID for the Bubble Blower's Stasis enchantment."
        );

        bubbleWandDurability = config.getInt(
                "BubbleWandDurability",
                "supplementaries",
                250,
                1,
                32767,
                "Maximum soap charges stored by a Bubble Blower. Requires restart."
        );

        bubbleWandStasisDurabilityCost = config.getInt(
                "BubbleWandStasisDurabilityCost",
                "supplementaries",
                5,
                0,
                32767,
                "Soap charges consumed whenever a Stasis Bubble Blower places a bubble block."
        );

        bubbleWandStasisBlockLifetimeSeconds = config.getFloat(
                "BubbleWandStasisBlockLifetimeSeconds",
                "supplementaries",
                60.0F,
                0.05F,
                3600.0F,
                "How long bubble blocks placed by a Stasis Bubble Blower remain before disappearing."
        );

        bubbleWandStasisSpawnDistance = config.getFloat(
                "BubbleWandStasisSpawnDistance",
                "supplementaries",
                3.0F,
                1.0F,
                16.0F,
                "Distance where a Stasis Bubble Blower places a bubble when aiming into empty air."
        );

        bubbleWandStasisPlacementPreviewEnabled = config.getBoolean(
                "BubbleWandStasisPlacementPreviewEnabled",
                "supplementaries",
                true,
                "Show an Ice Rod-style preview for the Stasis Bubble Blower's target position."
        );

        bubbleWandStasisUseLegendGearMana = config.getBoolean(
                "BubbleWandStasisUseLegendGearMana",
                "supplementaries",
                true,
                "Consume LegendGear mana when a Stasis Bubble Blower places a bubble block."
        );

        bubbleWandStasisLegendGearManaCost = config.getFloat(
                "BubbleWandStasisLegendGearManaCost",
                "supplementaries",
                0.25F,
                0.0F,
                40.0F,
                "LegendGear mana consumed per Stasis bubble placement. 1.0 = half a mana star."
        );

        bubbleBlocksDropWhenBroken = config.getBoolean(
                "BubbleBlocksDropWhenBroken",
                "supplementaries",
                true,
                "Allow broken bubble blocks to drop as placeable, permanent bubble-block items."
        );

        bubbleBlocksRequireSilkTouch = config.getBoolean(
                "BubbleBlocksRequireSilkTouch",
                "supplementaries",
                true,
                "Require Silk Touch for bubble blocks to drop themselves when drops are enabled."
        );

        enableBookPiles = config.getBoolean(
                "EnableBookPiles",
                "supplementaries",
                true,
                "Allow books to be placed and stacked into decorative book piles, including on top of vanilla and modded chests. Requires restart."
        );

        bookPileEnchantingPowerPerBook = config.getFloat(
                "BookPileEnchantingPowerPerBook",
                "supplementaries",
                0.25F,
                0.0F,
                15.0F,
                "Enchanting-table power supplied by each book in a pile. Four books at the default equal one bookshelf."
        );

        bookPileInstantPickup = config.getBoolean(
                "BookPileInstantPickup",
                "supplementaries",
                true,
                "Immediately try to pick up books removed from a pile. When disabled, removed books appear as item drops."
        );

        bookPileBreakWhenUnsupported = config.getBoolean(
                "BookPileBreakWhenUnsupported",
                "supplementaries",
                true,
                "Break normal book piles and drop their books when the block beneath them is removed. Floating book piles never require support."
        );

        bookPileMagicFloatEnabled = config.getBoolean(
                "BookPileMagicFloatEnabled",
                "supplementaries",
                true,
                "Allow right-clicking a placed book pile with Magic Powder to enchant it, separating its books so they float, bob, and sway in place. Consumes one Magic Powder outside Creative mode."
        );

        config.addCustomCategoryComment(
                "fishing",
                "RiftFlux Toontown-style fishing. The server owns shadows, casts, catches, durability, loot, event bonuses, and GUI retraction.\n" +
                        "Player flow: hold a fishing rod near configured water or fluid, hold right-click to charge, release to cast, then keep the hook aligned with a shadow for AlignmentSeconds.\n" +
                        "Normal defaults: 10 shadows, a 24-block horizontal search radius, a 24-block downward search depth, 0.6 seconds of alignment, and a 4-20 block cast range.\n" +
                        "SearchVerticalRadius is downward depth from the player's head; SearchIntervalTicks limits expensive surface searches (60 ticks = 3 seconds by default).\n" +
                        "SpotCount is the normal maximum number of shadows. EventRules can change that maximum and can add extra loot rolls.\n" +
                        "PullMaximumMultiplier controls charged pulls on latched entities: green starts at vanilla 1.0x and red reaches this value (3.0x by default).\n" +
                        "Jellybeans are consumed only when a cast hook settles in a configured fishable liquid/block; casts that only hit mobs or ordinary blocks do not consume them.\n" +
                        "LootPools use add for extra entries or strict/replace for a dimension/liquid-specific pool. Fluid selectors use Forge fluid IDs; block selectors remain supported.\n" +
                        "LootPoolNames maps a pool ID to a language key. RodRules selects that pool, and its translated name is shown in the rod tooltip.\n" +
                "RodRules can give each supported rod its own jellybean cost, cast range, selector speed, shadow radius, shadow count, loot mode, loot pool, maximum hook count, multi-hook cast threshold, multi-hook jellybean cost, secondary-hook range reduction, and hook texture. ItemFishingRod implementations are supported by default; BlacklistedRods wins and leaves those rods vanilla/native."
        );
        enableFishingModule = config.getBoolean(
                "Enabled",
                "fishing",
                true,
                "Enable RiftFlux's Toontown-style fishing module. Requires restart."
        );
        fishingRequireJellybeans = config.getBoolean(
                "RequireJellybeansForFishing",
                "fishing",
                true,
                "Server-side authority: if true, supported rods require their configured Jellybeans cost to cast. If false, rods cast without consuming or checking Jellybeans and the client hides the Jellybeans Required tooltip line. Requires restart."
        );
        fishingJellybeanLaceDurability = config.getInt(
                "JellybeanLaceDurability",
                "fishing",
                0,
                0,
                32767,
                "Server-side maximum durability for Jellybean Lace. 0 means infinite durability. Finite values spend one durability point per cast, including casts that latch onto mobs. Requires restart."
        );
        fishingJellybeanBlockSolidByDefault = config.getBoolean(
                "JellybeanBlockSolidByDefault",
                "fishing",
                false,
                "If false, placed Jellybean Blocks are soft like a ball pit (entities sink in, no fall damage, sneak to sink through) and Magic Powder makes them solid. "
                        + "If true, placed Jellybean Blocks are solid and Magic Powder makes them soft. Changing this flips existing blocks too. "
                        + "Magic Powder conversion also requires the shared Magic Powder block conversion option."
        );
        explosionScreenShake = config.getBoolean(
                "ExplosionScreenShake",
                "screenshake",
                true,
                "Client-side: shake the camera when an explosion happens within 50 blocks. Larger and closer explosions shake harder. Requires restart."
        );
        fishingHideFromNEI = config.getBoolean(
                "HideFromNEI",
                "fishing",
                true,
                "If true, hide every RiftFlux fishing fish variant from NotEnoughItems. This only affects NEI display."
        );
        fishingRetractOnGuiOpen = config.getBoolean(
                "RetractOnGuiOpen",
                "fishing",
                true,
                "Server-side authority: if true, opening an inventory or any other GUI retracts the live fishing hook. It does not remove nearby shadows."
        );
        fishingRemoveShadowOnCatch = config.getBoolean(
                "RemoveShadowOnCatch",
                "fishing",
                true,
                "Server-side authority: if true, a caught shadow may be removed according to ShadowDisappearChancePercent. If false, the chance setting is ignored."
        );
        fishingShadowDisappearChancePercent = config.getFloat(
                "ShadowDisappearChancePercent",
                "fishing",
                33.0F,
                0.0F,
                100.0F,
                "Server-side authority: percentage chance for a caught shadow to disappear when RemoveShadowOnCatch is true. A replacement shadow is spawned when possible."
        );
        fishingAlignmentSeconds = config.getFloat(
                "AlignmentSeconds",
                "fishing",
                0.6F,
                0.05F,
                30.0F,
                "Seconds the vanilla hook must remain inside ShadowHitRadius of one shadow before a catch is awarded. Default 0.6 seconds."
        );
        fishingPullMaximumMultiplier = config.getFloat(
                "PullMaximumMultiplier",
                "fishing",
                3.0F,
                1.0F,
                16.0F,
                "Server-side maximum pull strength for an entity latched by a RiftFlux fishing hook. Pull starts at 1.0x vanilla at the close/green end and scales smoothly to this value at the far/red end. Default: 3.0x."
        );
        fishingVanillaLootChancePercent = config.getFloat(
                "VanillaLootChancePercent",
                "fishing",
                30.0F,
                0.0F,
                100.0F,
                "Fallback chance per reward roll to use Forge's vanilla fishing table, including loot registered by other mods, instead of the normal RiftFlux fish catalog. Strict LootPools override this fallback."
        );
        fishingCastMinimumRange = config.getFloat(
                "CastMinimumRange",
                "fishing",
                4.0F,
                1.0F,
                64.0F,
                "Hook range in blocks at the close/green end of the charge-cast bar."
        );
        fishingCastMaximumRange = config.getFloat(
                "CastMaximumRange",
                "fishing",
                20.0F,
                1.0F,
                128.0F,
                "Hook range in blocks at the far/red end of the charge-cast bar."
        );
        fishingCastChargeTicks = config.getInt(
                "CastChargeTicks",
                "fishing",
                20,
                1,
                100,
                "Ticks for the selector to travel one way across the charge bar. The selector then travels back and repeats while right-click is held."
        );
        fishingHookRenderDistance = config.getFloat(
                "FishingHookRenderDistance",
                "fishing",
                0.75F,
                0.0F,
                16.0F,
                "First-person distance in blocks from the local player at which a fishing hook starts rendering after launch. This matches BowProjectileRenderDistance's centered-projectile behavior; set to 0 to render the hook immediately."
        );
        fishingSpotCount = config.getInt(
                "SpotCount",
                "fishing",
                10,
                1,
                64,
                "Base maximum number of shadows around each rod user during normal conditions. EventRules can replace this maximum for a matching event. Default normal-day value: 10."
        );
        fishingSearchRadius = config.getInt(
                "SearchRadius",
                "fishing",
                24,
                1,
                Integer.MAX_VALUE,
                "Horizontal radius in blocks. Shadows may roam anywhere in this radius; when they leave it, the server despawns them and clients fade them out. The server view distance is the effective maximum. Default: 24."
        );
        fishingSearchVerticalRadius = config.getInt(
                "SearchVerticalRadius",
                "fishing",
                24,
                1,
                32,
                "Maximum depth in blocks searched downward from the player's head for a fishable surface. No blocks above the player's head are searched. Default: 24."
        );
        fishingSearchIntervalTicks = config.getInt(
                "SearchIntervalTicks",
                "fishing",
                60,
                1,
                1200,
                "Minimum delay between expensive server-side searches for fishable surfaces while a rod is held. The initial search is immediate; refills, movement refreshes, and no-water retries wait this many ticks. 20 ticks = 1 second. Default: 60 (3 seconds)."
        );
        fishingSpotMovementSpeed = config.getFloat(
                "SpotMovementSpeed",
                "fishing",
                0.12F,
                0.0F,
                2.0F,
                "Base horizontal movement speed in blocks per tick for roaming shadows. Shadows move smoothly between server-selected water targets."
        );
        fishingSpotPauseMinimumTicks = config.getInt(
                "SpotPauseMinimumTicks",
                "fishing",
                20,
                0,
                1200,
                "Minimum pause at a movement destination. 20 ticks = 1 second. This creates the still moments between smooth movements."
        );
        fishingSpotPauseMaximumTicks = config.getInt(
                "SpotPauseMaximumTicks",
                "fishing",
                100,
                0,
                1200,
                "Maximum pause at a movement destination. 20 ticks = 1 second. A random pause between the minimum and maximum is chosen per movement."
        );
        fishingShadowHitRadius = config.getFloat(
                "ShadowHitRadius",
                "fishing",
                0.9F,
                0.1F,
                4.0F,
                "Maximum distance in blocks between the hook and a shadow for alignment. Lower values require more accurate casts."
        );
        fishingWaterBlocks = config.getStringList(
                "WaterBlocks",
                "fishing",
                DEFAULT_FISHING_WATER_BLOCKS,
                "Fishable liquids. One entry can be a block ID such as minecraft:water or modid:block@metadata, or a Forge fluid selector such as fluid:water or fluid:modid:oil. Fluid selectors match the registered Forge Fluid identity. Vanilla flowing water (flowing_water and non-source water metadata) is never fishable."
        );
        fishingFish = config.getStringList(
                "Fish",
                "fishing",
                DEFAULT_FISHING_FISH,
                "Fish catalog entries use id|rarity|weight. Names are translated in en_US.lang, not here. Weight belongs to that individual fish; weight 0 disables it. RiftFlux also creates the alternate sprite variant internally with the same displayed name."
        );
        fishingRarityColors = config.getStringList(
                "RarityColors",
                "fishing",
                DEFAULT_FISHING_RARITY_COLORS,
                "Fish tooltip/name colors use rarity|Minecraft color name. Rarity itself is written on each Fish row. Default groups: common white, uncommon light green (Minecraft green), rare blue, exquisite gold, legendary red."
        );
        fishingLootPools = config.getStringList(
                "LootPools",
                "fishing",
                DEFAULT_FISHING_LOOT_POOLS,
                "Optional named loot pools. Preferred format: poolId|mode|dimension|liquid|type|value|weight|min count|max count. poolId must match a LootPoolNames ID. mode add appends entries to that pool's normal fish/vanilla pool; mode strict, replace, or override makes that pool use only the most-specific matching strict entries. Legacy rows without poolId remain in the standard pool: mode|dimension|liquid|type|value|weight|min count|max count, or dimension|liquid|type|value|weight|min count|max count. Use * for any dimension/liquid. Liquid is a block ID[@metadata] or fluid:<Forge fluid id>. type is fish, item, vanilla, or entity. For entity, value is the name /summon uses, in any letter case and with or without minecraft: (Zombie, zombie, minecraft:zombie, or a mod's entity such as TwilightForest.Hydra). Counts are how many spawn; caught entities fly out of the water toward the player and are named in the catch message. Several entity rows in one pool give different mobs, each as common as its weight. Unknown entity names log a warning once and then catch nothing. Bosses that expect their own summoning setup may misbehave, so test them first. For other types, counts are item stack counts, not fish size or ounces. Examples: exquisite|add|0|fluid:water|fish|dog_fish|5|1|1 and dream|strict|7|fluid:oil|item|minecraft:coal|1|1|1."
        );
        fishingLootPoolNames = config.getStringList(
                "LootPoolNames",
                "fishing",
                DEFAULT_FISHING_LOOT_POOL_NAMES,
                "Named pool display entries use poolId|language key. The language key is resolved from the lang file, so the displayed text can be edited without changing RodRules. Example: exquisite|riftflux.fishing.pool.exquisite. Every pool selected by a rod should have a name entry."
        );
        fishingRodRules = config.getStringList(
                "RodRules",
                "fishing",
                DEFAULT_FISHING_ROD_RULES,
                "Per-rod settings use item|jellybeans|min cast|max cast|selector ticks|shadow radius|shadow count|loot mode|loot pool|max hooks|multi-hook threshold|multi-hook jellybeans|secondary range reduction percent|hook texture. Threshold is normalized 0.0-1.0: 0.75 means the cast must release at 75% or farther into the red half. A rod below its threshold casts one hook and uses the normal jellybean cost; at/above it, it casts max hooks and uses the multi-hook jellybean cost. The secondary range reduction applies equally to each extra hook (15 means every extra hook is 15% shorter than the main hook). Hook texture is a client resource location such as riftflux:textures/entity/fishing_hook_jellybean.png; global, default, or empty keeps vanilla's hook texture. Example: riftflux:jellybean_lace|1|global|global|global|global|global|global|global|2|0.75|2|15|riftflux:textures/entity/fishing_hook_jellybean.png. The optional * row applies to every ItemFishingRod, including vanilla; if no * row exists, ordinary rods keep their native fishing behavior. Global values can be kept with the word global. Jellybeans accepts a fixed count (1) or a multiplier such as x2. Loot mode is the fallback catch source, used only when the rod's loot pool has no LootPools row matching the current dimension and liquid: mixed = RiftFlux fish, with VanillaLootChancePercent chance of vanilla/Forge fishing loot instead; catalog = RiftFlux fish only; forge = vanilla/Forge fishing loot only (including loot other mods add to it). Matching LootPools rows always decide the catch instead of loot mode. The loot pool must match a LootPoolNames ID. Explicit rows can opt in compatible non-vanilla rods; standard rods must expose a normal EntityFishHook."
        );
        fishingRodBlacklist = config.getStringList(
                "BlacklistedRods",
                "fishing",
                DEFAULT_FISHING_ROD_BLACKLIST,
                "Registry IDs of rods that must keep their original mod behavior and never use RiftFlux fishing. Use * to disable RiftFlux fishing for every rod. The blacklist wins over RodRules."
        );
        fishingEventRules = config.getStringList(
                "EventRules",
                "fishing",
                DEFAULT_FISHING_EVENT_RULES,
                "Event rules use event|loot multiplier|maximum shadows. Use -1 for the base SpotCount. A multiplier of 2.0 gives two reward rolls per catch; 3.0 gives three. A positive maximum replaces SpotCount for that event. Supported conditions: normal, day, night, rain (rain without thunder), thunder (thunderstorms), weather (rain or thunder), fog, mist, day_fog, night_fog, day_mist, night_mist, sun_event, and moon_event. Conditions can stack: matching multipliers multiply together, while the highest matching shadow maximum wins. Target a specific sun/moon event with sun_event|namespace:path|multiplier|max shadows or moon_event|namespace:path|multiplier|max shadows; the path must exactly match the corresponding celestial texture list. An event name from CelestialSunEventNames/CelestialMoonEventNames also works in place of the path, for example sun_event:sunspiked|2.0|16. Example: sun_event|riftflux:textures/environment/sun_event.png|2.0|16."
        );

        enableAxolotlModule = config.getBoolean(
                "EnableAxolotlModule",
                "axolotl",
                true,
                "Master switch for integrated axolotl content."
        );

        axolotlMaxHealth = config.getFloat(
                "MaxHealth",
                "axolotl",
                14.0F,
                1.0F,
                1024.0F,
                "Base max health for axolotls."
        );

        axolotlPerryNaturalVariantChancePercent = config.getFloat(
                "PerryNaturalVariantChancePercent",
                "axolotl",
                1.0F,
                0.0F,
                100.0F,
                "Percent chance for a naturally/randomly generated axolotl to use the Perry variant as its real stored variant. Perry axolotls keep the skin even after renaming."
        );

        axolotlPerryNames = config.getStringList(
                "PerryNames",
                "axolotl",
                DEFAULT_PERRY_NAMES,
                "Custom names that make an axolotl render with the Perry skin. Matching ignores case and surrounding whitespace. Leave empty to disable name-based Perry skins."
        );

        axolotlSplayedLoafLegs = config.getBoolean(
                "SplayedLoafLegs",
                "axolotl",
                true,
                "A sitting axolotl lays its legs flat, splayed out on the diagonals like a loafing pig (front legs forward and out, back legs backward and out). Off: legs stretched straight out to the sides."
        );

        axolotlTameItems = config.getStringList(
                "TameItems",
                "axolotl",
                new String[]{"minecraft:fish@*|33", "ore:*fish*|33"},
                "Items that can tame a wild axolotl; each one fed rolls its chance (hearts on success, smoke on a miss). Format: modid:item[@meta]|chance or ore:name|chance, chance in percent (33) or as a fraction 0-1. @* matches any metadata; an ore name may use * as a wildcard (ore:*fish* matches every ore dictionary name containing fish)."
        );

        enableFerretsModule = config.getBoolean(
                "EnableModule",
                FERRETS_CATEGORY,
                true,
                "Enables RiftFlux's native Ferrets module. Requires restart."
        );
        ferretSplayedLoafLegs = config.getBoolean(
                "SplayedLoafLegs",
                FERRETS_CATEGORY,
                true,
                "A sitting ferret lays its legs flat, splayed out on the diagonals like a loafing pig (front legs forward and out, back legs backward and out). Off: legs tucked under the body."
        );

        ferretNoFallDamage = config.getBoolean(
                "NoFallDamage",
                FERRETS_CATEGORY,
                true,
                "If true, ferrets never take fall damage."
        );

        enableFoxesModule = config.getBoolean(
                "EnableModule",
                "foxes",
                true,
                "Enables the Foxes module (ported from D-Mod): 1.16 foxes that spawn in coniferous biomes, can be bred and tamed, and join the pet roster (sit, follow, wander, ghosts). Requires restart."
        );

        foxSpawnWeight = config.getInt(
                "SpawnWeight",
                "foxes",
                8,
                0,
                100,
                "Natural spawn weight of foxes (groups of 2-4) in coniferous biomes and their mutated variants. 0 disables natural spawning. Requires restart."
        );

        foxBreedingItems = config.getStringList(
                "BreedingItems",
                "foxes",
                new String[]{"etfuturum:sweet_berries"},
                "Items that put two foxes in love. A fox bred by a player trusts that player (and the other parent's breeder): the first one becomes its owner. Format: modid:item[@meta] or ore:name; @* matches any metadata, an ore name may use * as a wildcard."
        );

        foxBreedingFallbackItem = config.getString(
                "BreedingFallbackItem",
                "foxes",
                "minecraft:wheat",
                "Breeding item used when none of BreedingItems exists in the pack (for example without Et Futurum Requiem)."
        );

        foxTamingItems = config.getStringList(
                "TamingItems",
                "foxes",
                new String[]{"minecraft:bone|33"},
                "Items that tame a wild adult fox when fed to it; each one fed rolls its chance (hearts on success, smoke on a miss). Wild foxes flee from players who are not sneaking. A tamed fox trusts its owner as a bred fox does and joins the pet roster. Format: modid:item[@meta]|chance or ore:name|chance, chance in percent (33) or as a fraction 0-1. Keep these different from BreedingItems; taming is checked first."
        );

        foxMouthItems = config.getStringList(
                "MouthItems",
                "foxes",
                new String[]{"minecraft:emerald|5", "minecraft:egg|15", "etfuturum:rabbit_foot|10", "etfuturum:rabbit_hide|10",
                        "minecraft:wheat|20", "minecraft:leather|20", "minecraft:feather|20"},
                "Items a naturally spawned fox may carry in its mouth (20% of foxes), with relative weights. Format: modid:item[@meta]|weight. Unknown items are skipped."
        );

        foxRabbitEntities = config.getStringList(
                "RabbitEntities",
                "foxes",
                new String[]{"etfuturum.rabbit"},
                "Entities foxes hunt like chickens (entity ID or class name)."
        );

        foxAbilityMode = config.getString(
                "AbilityMode",
                "foxes",
                "NORMAL",
                "NORMAL: foxes unlock abilities as they gain experience from kills. UNLOCK_ALL: every ability from the start. UNLOCK_NONE: no abilities. Changing this does not change a fox's stored experience.",
                new String[]{"NORMAL", "UNLOCK_ALL", "UNLOCK_NONE"}
        );

        foxExpModifier = config.getFloat(
                "ExperienceModifier",
                "foxes",
                1.0F,
                0.0F,
                1000.0F,
                "Multiplier for the experience foxes earn from kills."
        );

        foxWolvesTargetFoxes = config.getBoolean(
                "WolvesTargetFoxes",
                "foxes",
                true,
                "If true, untamed wolves hunt foxes. Requires restart."
        );

        foxLootingFromWeapon = config.getBoolean(
                "LootingFromWeapon",
                "foxes",
                true,
                "If true, a fox's kills use its looting level (from a held Looting weapon, or its intrinsic looting ability) like a player's. Requires restart."
        );

        enableBattleCatsModule = config.getBoolean(
                "EnableModule",
                "battlecats",
                true,
                "Enables Battle Cats: tamed ocelots fight like tamed wolves (they defend their owner, attack what the owner attacks and fight back), with more health. Roster sit, follow and wander apply to them like other tameable pets. Requires restart."
        );

        battleCatsTamedMaxHealth = config.getFloat(
                "TamedMaxHealth",
                "battlecats",
                20.0F,
                1.0F,
                1024.0F,
                "Max health of a tamed cat (vanilla 10, a tamed wolf has 20). Wild ocelots keep 10."
        );

        battleCatsTamedAttackDamage = config.getFloat(
                "TamedAttackDamage",
                "battlecats",
                4.0F,
                0.0F,
                1024.0F,
                "Damage of a tamed cat's attack (vanilla ocelots deal 3, tamed wolves 4). Wild ocelots keep 3."
        );

        battleCatsPounce = config.getBoolean(
                "Pounce",
                "battlecats",
                true,
                "If true, ocelots and cats (wild or tamed) pounce on what they hunt or fight: they crouch, then leap at a target 2.5-6 blocks away and strike once if they reach it, with a 3-5 second cooldown. Requires restart."
        );

        battleCatsNoBlockSitting = config.getBoolean(
                "NoBlockSitting",
                "battlecats",
                true,
                "If true, tamed cats no longer walk off to sit on chests, furnaces and beds, which pulls them out of the pet roster's follow, sit and wander modes. Wild ocelots are unaffected. Requires restart."
        );

        loadNotEnoughPetsConfig(config);

        enableBundlesModule = config.getBoolean(
                "EnableModule",
                "bundles",
                true,
                "Enables the Bundles module (ported from D-Mod): the 1.17 bundle, which holds a mix of items up to one stack's worth. Right-click with or on it in an inventory to fill or empty it; use it to drop its contents. Requires restart."
        );

        bundleCraftingItems = config.getStringList(
                "CraftingItems",
                "bundles",
                new String[]{"etfuturum:rabbit_hide"},
                "Items used for the bundle body in its recipe (string on the top corners). Each one adds a recipe. Format: modid:item. Requires restart."
        );

        bundleCraftingFallbackItem = config.getString(
                "CraftingFallbackItem",
                "bundles",
                "minecraft:leather",
                "Bundle body item used when none of CraftingItems exists in the pack. Requires restart."
        );

        bundleItemBlacklist = config.getStringList(
                "ItemBlacklist",
                "bundles",
                new String[]{"etfuturum:shulker_box", "riftflux:satchel", "riftflux:pouch", "riftflux:pouch_upgrade", "riftflux:rucksack"},
                "Items that cannot be put in bundles" + RucksackConfigHelper.CONFIG_DESCRIPTION_SUFFIX
        );

        bundleCompactTooltip = config.getBoolean(
                "CompactTooltip",
                "bundles",
                false,
                "Remove the extra spacing between rows in the NEI bundle contents tooltip."
        );

        bundleBarColor = config.getBoolean(
                "FillBarColor",
                "bundles",
                true,
                "Draw the bundle's fill bar in blue instead of the durability colours. Requires restart."
        );

        enableDucklingModule = config.getBoolean(
                "EnableGhibliModule",
                "ghibli",
                true,
                "Master switch for integrated Ghibli content."
        );

        ghibliStarCandyRecipeEnabled = config.getBoolean(
                "EnableStarCandyRecipe",
                "ghibli",
                false,
                "If true, the Star Candy crafting recipe is registered."
        );

        ducklingAgentDNaturalVariantChancePercent = config.getFloat(
                "DuckAgentDNaturalVariantChancePercent",
                "ghibli",
                1.0F,
                0.0F,
                100.0F,
                "Percent chance for a naturally/randomly generated duck to use the Agent D variant as its real stored variant. Agent D ducks keep the skin even after renaming."
        );

        ducklingAgentDNames = config.getStringList(
                "DuckAgentDNames",
                "ghibli",
                DEFAULT_PERRY_NAMES,
                "Custom names that make a duck render with the Agent D skin. Matching ignores case and surrounding whitespace. Leave empty to disable name-based Agent D skins."
        );

        ghibliSootSpriteCoalOreSpawnChancePercent = config.getFloat(
                "SootSpriteCoalOreSpawnChancePercent",
                "ghibli",
                10.0F,
                0.0F,
                100.0F,
                "Percent chance for breaking coal ore to spawn Soot Sprites."
        );

        int[] sootSpriteCoalOreSpawns = getIntRange(
                "SootSpriteCoalOreSpawns",
                "ghibli",
                "1-4",
                0,
                64,
                "Number of Soot Sprites spawned when coal ore spawning triggers, as min-max, for example 1-3."
        );
        ghibliSootSpriteCoalOreMinSpawns = sootSpriteCoalOreSpawns[0];
        ghibliSootSpriteCoalOreMaxSpawns = sootSpriteCoalOreSpawns[1];

        ghibliSootSpriteChirpIntervalTicks = config.getInt(
                "SootSpriteChirpIntervalTicks",
                "ghibli",
                600,
                0,
                12000,
                "Base interval between Soot Sprite ambient chirps, in ticks. 20 ticks = 1 second. Set to 0 to disable ambient chirps."
        );

        ghibliSootSpriteMaxHealth = config.getFloat(
                "SootSpriteMaxHealth",
                "ghibli",
                6.0F,
                1.0F,
                1024.0F,
                "Base max health for Soot Sprites."
        );

        ghibliSootSpriteHealingItems = config.getStringList(
                "SootSpriteHealingItems",
                "ghibli",
                DEFAULT_SOOT_SPRITE_HEALING_ITEMS,
                "Items that can heal Soot Sprites when fed to them. Syntax: modid:item or modid:item@meta. If meta is omitted, all metadata values match."
        );

        ducklingQuacklingMaxHealth = config.getFloat(
                "QuacklingMaxHealth",
                "ghibli",
                40.0F,
                1.0F,
                4096.0F,
                "Base max health for Quacklings."
        );

        ducklingQuacklingTradingEnabled = config.getBoolean(
                "EnableQuacklingTrading",
                "ghibli",
                true,
                "If false, Quacklings cannot open their trade GUI."
        );

        ducklingQuacklingTradeOnlyWhileFishing = config.getBoolean(
                "QuacklingTradeOnlyWhileFishing",
                "ghibli",
                true,
                "If true, players can only trade with Quacklings while they are sitting and actively fishing."
        );

        ducklingQuacklingTrades = config.getStringList(
                "QuacklingTrades",
                "ghibli",
                DEFAULT_DUCKLING_QUACKLING_TRADES,
                "Trades Quacklings can offer. Leave this list empty to disable Quackling trading. Syntax: buy_item[*count or *min-max][@meta][ + second_buy_item[*count or *min-max][@meta]] -> sell_item[*count or *min-max][@meta][; chance=percent]. Examples: minecraft:emerald*1-4 -> minecraft:fish*1-4, minecraft:emerald*1 + minecraft:fish*2 -> riftflux:duck_egg*1, or minecraft:emerald*4 -> riftflux:duck_egg*1; chance=35. Meta defaults to 0; use 32767 for wildcard input meta. If no trades pass their chance rolls, one valid trade is still guaranteed."
        );

        ducklingQuacklingRefreshTradesDaily = config.getBoolean(
                "QuacklingRefreshTradesDaily",
                "ghibli",
                true,
                "If true, each Quackling rerolls its offers at the start of every in-game day."
        );

        ducklingQuacklingBreedItems = config.getStringList(
                "QuacklingBreedItems",
                "ghibli",
                DEFAULT_DUCKLING_QUACKLING_BREED_ITEMS,
                "Item registry names that can breed and tempt Quacklings. Syntax: modid:item or modid:item@meta. If meta is omitted, all metadata values match. Entries starting with ore: are treated as ore dictionary names."
        );

        ducklingQuacklingBreedOreDictionary = config.getStringList(
                "QuacklingBreedOreDictionary",
                "ghibli",
                DEFAULT_DUCKLING_QUACKLING_BREED_ORE_DICTIONARY,
                "Ore dictionary names that can breed and tempt Quacklings."
        );

        ducklingQuacklingFishingCatchDelayTicks = getIntRangeConfig(
                "ghibli",
                "QuacklingFishingCatchDelayTicks",
                1200,
                3600,
                20,
                72000,
                "Random delay range in ticks before a fishing Quackling pulls up a fish. Format: [minimum, maximum]. 20 ticks = 1 second."
        );

        ducklingQuacklingFishingCatchesBeforeStop = getIntRangeConfig(
                "ghibli",
                "QuacklingFishingCatchesBeforeStop",
                6,
                12,
                1,
                1024,
                "Random catch-count range before a Quackling ends one autonomous fishing session. Format: [minimum, maximum]."
        );

        ducklingQuacklingFishingSessionsPerDay = getIntRangeConfig(
                "ghibli",
                "QuacklingFishingSessionsPerDay",
                0,
                2,
                0,
                64,
                "Random daily autonomous fishing session range for each Quackling. Format: [minimum, maximum]."
        );

        ducklingQuacklingFishingBumpRecoveryTicks = config.getInt(
                "QuacklingFishingBumpRecoveryTicks",
                "ghibli",
                300,
                20,
                72000,
                "How long a bumped or displaced Quackling keeps trying to return to its fishing session before giving up. 20 ticks = 1 second."
        );

        protectCircuitryFromWater = config.getBoolean(
                "ProtectCircuitryFromWater",
                "general",
                true,
                "If true, water will not wash away redstone dust, repeaters, comparators, buttons, rails, and similar circuitry."
        );

        preventWaterGrassDecay = config.getBoolean(
                "PreventWaterGrassDecay",
                "general",
                true,
                "If true, grass blocks with water directly above them skip vanilla grass update ticks, so water does not turn them into dirt. Requires restart."
        );

        enableArmorOverlayModule = config.getBoolean(
                "EnableArmorOverlayModule",
                "armoroverlay",
                true,
                "Master switch for integrated Armor Overlay rendering."
        );

        armorOverlayLevels = config.getInt(
                "OverlayLevels",
                "armoroverlay",
                3,
                3,
                20,
                "Max armor icon tiers: 3, 5, 10, or 20."
        );
        if (armorOverlayLevels <= 3) {
            armorOverlayLevels = 3;
        } else if (armorOverlayLevels <= 5) {
            armorOverlayLevels = 5;
        } else if (armorOverlayLevels <= 10) {
            armorOverlayLevels = 10;
        } else {
            armorOverlayLevels = 20;
        }

        armorOverlayArmorPieces = config.getInt(
                "ArmorPieces",
                "armoroverlay",
                2,
                1,
                4,
                "Number of armor points to make 1 full armor icon. can be 1, 2 or 4"
        );
        if (armorOverlayArmorPieces == 3 || armorOverlayArmorPieces > 4) {
            armorOverlayArmorPieces = 4;
        }
        if (armorOverlayArmorPieces < 1) {
            armorOverlayArmorPieces = 1;
        }

        armorOverlayShowNumbers = config.getBoolean(
                "DisplayNumber",
                "armoroverlay",
                false,
                "If true, show raw armor values next to the overlay."
        );

        persistConfigIntValue(
                "armoroverlay",
                "OverlayLevels",
                armorOverlayLevels,
                "Max armor icon tiers: 3, 5, 10, or 20."
        );
        persistConfigIntValue(
                "armoroverlay",
                "ArmorPieces",
                armorOverlayArmorPieces,
                "Number of armor points to make 1 full armor icon. can be 1, 2 or 4"
        );

        divineRpgDisableHaliteExtraArmorPieceRender = config.getBoolean(
                "DisableHaliteExtraArmorPieceRender",
                "divinerpg",
                true,
                "If true, disables DivineRPG's extra Halite full-set half-armor HUD piece rendering."
        );

        Property goblinTinkererUndergroundSpawning = config.get(
                "terraarts",
                "GoblinTinkererUndergroundSpawning",
                true,
                "If true, once per Minecraft day per player, during daytime, TerraArts' Goblin Tinkerer may visit: he is placed in a cave in a random "
                        + "loaded chunk within that player's view distance (see GoblinTinkererDailySpawnChance) and leaves at sunset unless traded with (GoblinTinkererStaysAfterTrade). "
                        + "He is not added to any natural spawn list. Tinkerers from village generation are turned back into regular villagers either way. Requires restart."
        );
        goblinTinkererUndergroundSpawning.setRequiresMcRestart(true);
        terraArtsGoblinTinkererUndergroundSpawning = goblinTinkererUndergroundSpawning.getBoolean(true);

        terraArtsGoblinTinkererDailySpawnChance = config.getInt(
                "GoblinTinkererDailySpawnChance",
                "terraarts",
                66,
                0,
                100,
                "Percent chance each Minecraft day, per player, that a Goblin Tinkerer visits a cave in a loaded chunk around them (within the server view distance). "
                        + "Checked every two minutes during daytime only; if no cave spot is found it tries again on the next check, and once that player's visit is settled for the day they are not checked again until the next day."
        );

        terraArtsGoblinTinkererStaysAfterTrade = config.getBoolean(
                "GoblinTinkererStaysAfterTrade",
                "terraarts",
                true,
                "If true, a visiting Goblin Tinkerer that has been traded with at least once stays permanently instead of leaving at sunset."
        );

        terraArtsGoblinTinkererCaveSpawnMinY = config.getInt(
                "GoblinTinkererCaveSpawnMinY",
                "terraarts",
                5,
                1,
                255,
                "Lowest Y level at which the daily Goblin Tinkerer is placed underground."
        );

        terraArtsGoblinTinkererCaveSpawnMaxY = config.getInt(
                "GoblinTinkererCaveSpawnMaxY",
                "terraarts",
                48,
                1,
                255,
                "Highest Y level at which the daily Goblin Tinkerer is placed underground."
        );

        zyinQuickDepositEnabled = config.getBoolean(
                "EnableQuickDeposit",
                "quickdeposit",
                true,
                "Enables Quick Deposit."
        );

        zyinQuickDepositIgnoreHotbar = config.getBoolean(
                "IgnoreItemsInHotbar",
                "quickdeposit",
                false,
                "Determines if items in your hotbar will be deposited into chests."
        );

        zyinQuickDepositCloseChest = config.getBoolean(
                "CloseChestAfterDepositing",
                "quickdeposit",
                false,
                "Closes the chest GUI after you deposit your items in it."
        );

        zyinQuickDepositBlacklistTorch = config.getBoolean(
                "BlacklistTorch",
                "quickdeposit",
                false,
                "Stop Quick Deposit from putting torches in chests?"
        );

        zyinQuickDepositBlacklistWeapons = config.getBoolean(
                "BlacklistWeapons",
                "quickdeposit",
                false,
                "Stop Quick Deposit from putting swords and bows in chests?"
        );

        zyinQuickDepositBlacklistArrow = config.getBoolean(
                "BlacklistArrow",
                "quickdeposit",
                false,
                "Stop Quick Deposit from putting arrows in chests?"
        );

        zyinQuickDepositBlacklistEnderPearl = config.getBoolean(
                "BlacklistEnderPearl",
                "quickdeposit",
                false,
                "Stop Quick Deposit from putting ender pearls in chests?"
        );

        zyinQuickDepositBlacklistFood = config.getBoolean(
                "BlacklistFood",
                "quickdeposit",
                false,
                "Stop Quick Deposit from putting food in chests?"
        );

        zyinQuickDepositBlacklistWaterBucket = config.getBoolean(
                "BlacklistWaterBucket",
                "quickdeposit",
                false,
                "Stop Quick Deposit from putting water buckets in chests?"
        );

        zyinQuickDepositBlacklistClockCompass = config.getBoolean(
                "BlacklistClockCompass",
                "quickdeposit",
                false,
                "Stop Quick Deposit from putting clocks and compasses in chests?"
        );

        zyinItemSelectorEnabled = config.getBoolean(
                "EnableItemSelector",
                "itemselector",
                true,
                "Enable/disable using mouse wheel scrolling to swap the selected hotbar item."
        );

        zyinItemSelectorTimeout = config.getInt(
                "ItemSelectorTimeout",
                "itemselector",
                1200,
                0,
                2000,
                "How many ticks the item selector overlay stays visible before it disappears."
        );

        zyinItemSelectorSideButtons = config.getBoolean(
                "ItemSelectorSideButtons",
                "itemselector",
                false,
                "Enable/disable use of side buttons for item selection."
        );

        zyinItemSelectorHudOffsetY = config.getInt(
                "ItemSelectorHudOffsetY",
                "itemselector",
                33,
                -2000,
                2000,
                "Pixels to move the item selector overlay up (positive moves up)."
        );

        zyinItemSelectorIncludeHotbar = config.getBoolean(
                "ItemSelectorIncludeHotbar",
                "itemselector",
                true,
                "If true, include hotbar rows in the item selector overlay and selection."
        );

        dualHotbarEnable = config.getBoolean(
                "Enable",
                "dualhotbar",
                true,
                "Enable DualHotbar. Requires restart."
        );
        config.get("dualhotbar", "Enable", true).setRequiresMcRestart(true);

        dualHotbarEnablePickBlockImplementation = config.getBoolean(
                "Enable Pick Block Implementation",
                "dualhotbar",
                true,
                "If true, RiftFlux replaces vanilla pick block behavior to support DualHotbar slot swapping. Disable this to leave pick block behavior vanilla. Requires restart."
        );
        config.get("dualhotbar", "Enable Pick Block Implementation", true).setRequiresMcRestart(true);

        dualHotbarLongHotbar = config.getBoolean(
                "Long Hotbar",
                "dualhotbar",
                false,
                "If enabled with two hotbar rows configured, render all 18 slots in one row."
        );

        dualHotbarDoubleTap = config.getBoolean(
                "Enable Double Tap",
                "dualhotbar",
                true,
                "Double tap the inventory key to select the upper layer item."
        );

        dualHotbarKeyCombo = config.getBoolean(
                "Enable Key Combo",
                "dualhotbar",
                false,
                "Use key combo to select the upper layer item."
        );

        dualHotbarDoubleTapTime = config.getInt(
                "Double Tap Time",
                "dualhotbar",
                900,
                0,
                2000,
                "Time (in milliseconds) for double tapping."
        );

        dualHotbarNumHotbars = config.getInt(
                "Number of Hotbars",
                "dualhotbar",
                2,
                1,
                2,
                "How many hotbar rows (9 slots each). Requires restart."
        );
        config.get("dualhotbar", "Number of Hotbars", 2).setRequiresMcRestart(true);

        dualHotbarHeldItemTooltipAboveBars = config.getBoolean(
                "HeldItemTooltipAboveBars",
                "dualhotbar",
                true,
                "If true, the held-item tooltip is raised to stay above the armor bar and LegendGear mana bar when visible."
        );

        dualHotbarHeldItemTooltipPadding = config.getInt(
                "HeldItemTooltipPadding",
                "dualhotbar",
                2,
                0,
                32,
                "Extra pixels of vertical padding between the held-item tooltip and the top-most armor/mana bar."
        );

        dualHotbarShowMountedHealth = config.getBoolean(
                "ShowMountedHealth",
                "dualhotbar",
                true,
                "If false, hides the mounted creature health bar and keeps the normal HUD layout while riding."
        );

        dualHotbarUseCustomMountOnboardPrompt = config.getBoolean(
                "UseCustomMountOnboardPrompt",
                "dualhotbar",
                true,
                "If true, RiftFlux renders the mount dismount prompt itself so it can share the same font, fade timing, and positioning rules as the rest of the centered HUD overlays."
        );

        // --- Satchels ---
        satchelsHotSwap = config.getBoolean(
                "SatchelsHotSwap", "satchels", false,
                "Apply changes made in the config file immediately.\n" +
                        "Off by default because it could potentially cause poor performance on certain platforms.\n" +
                        "Useful for tweaking the GUI."
        );


        satchelsPouchBgColor = config.getString(
                "SatchelsPouchBgColor", "satchels_gui", "A06540",
                "Default RGB colour of undyed pouches and their GUI slots. Individually dyed pouches override this."
        );


        satchelsSatchelBgColor = config.getString(
                "SatchelsSatchelBgColor", "satchels_gui", "A06540",
                "Default RGB colour of undyed satchels and their GUI slots. Individually dyed satchels override this."
        );

        satchelsSidebarTextureSource = config.getString(
                "SatchelsSidebarTextureSource", "satchels_gui", "custom",
                "Texture source used by Satchels' pouch sidebars and Satchel row. Valid values: inventory, chest, custom.\n" +
                        "All sources retain the Satchel row's original position and dimensions. Custom uses " +
                        "custom_sidebar.png and custom_satchel_row.png. Sidebar corners always use custom_sidebar_corners.png."
        );

        satchelsTopLeftCornerColor = config.getString("SatchelsTopLeftCornerColor", "satchels_gui", "inherit",
                "Hex RGB colour for the top-left custom sidebar corner, or inherit to use that pouch's dye colour.");
        satchelsTopRightCornerColor = config.getString("SatchelsTopRightCornerColor", "satchels_gui", "inherit",
                "Hex RGB colour for the top-right custom sidebar corner, or inherit to use that pouch's dye colour.");
        satchelsBottomLeftCornerColor = config.getString("SatchelsBottomLeftCornerColor", "satchels_gui", "inherit",
                "Hex RGB colour for the bottom-left custom sidebar corner, or inherit to use that pouch's dye colour.");
        satchelsBottomRightCornerColor = config.getString("SatchelsBottomRightCornerColor", "satchels_gui", "inherit",
                "Hex RGB colour for the bottom-right custom sidebar corner, or inherit to use that pouch's dye colour.");

        satchelsPouchUpgradeWeight = config.getInt(
                "SatchelsPouchUpgradeWeight", "satchels_worldgen", 7, 0, Integer.MAX_VALUE,
                "The weight of the pouch upgrade in the dungeon loot table.\n" +
                        "Increase this to make them more common, or decrease to make them rarer.\n" +
                        "For reference, saddles have a weight of 10 while golden apples have a weight of 1.\n" +
                        "Based on testing, a weight of 10 with no other mods present roughly corresponds to an average of 1 item per dungeon, and it scales linearly from there.\n" +
                        "You might want to bump this up if you have many other mods adding loot, or if this is a multiplayer server.\n" +
                        "Ignored if SatchelsEnablePouchUpgradeLoot is false."
        );

        satchelsEnablePouchUpgrades = config.getBoolean(
                "SatchelsEnablePouchUpgrades", "satchels", true,
                "If false, pouch upgrades no longer increase pouch slot count.\n" +
                        "Existing upgrades can still be removed."
        );

        satchelsEnablePouchUpgradeLoot = config.getBoolean(
                "SatchelsEnablePouchUpgradeLoot", "satchels_worldgen", true,
                "If false, pouch upgrades will not appear in dungeon loot."
        );

        satchelsDrawSatchel = config.getBoolean(
                "SatchelsDrawSatchel", "satchels_player_model", true,
                "Draw the satchel on the player model."
        );

        satchelsDrawSatchelStrap = config.getBoolean(
                "SatchelsDrawSatchelStrap", "satchels_player_model", true,
                "Draw the satchel strap on the player model."
        );

        satchelsDrawLeftPouch = config.getBoolean(
                "SatchelsDrawLeftPouch", "satchels_player_model", true,
                "Draw the left pouch on the player model."
        );

        satchelsDrawRightPouch = config.getBoolean(
                "SatchelsDrawRightPouch", "satchels_player_model", true,
                "Draw the right pouch on the player model."
        );

        satchelsIngredient1 = config.getString(
                "SatchelsIngredient1", "satchels_recipes", "diamond_block",
                "The ingredient in the center of the bottom row of the satchel crafting recipe."
        );

        satchelsIngredient2 = config.getString(
                "SatchelsIngredient2", "satchels_recipes", "slime_ball",
                "The ingredient in the left and right of the center row of the satchel crafting recipe."
        );

        satchelsCompatTechguns = config.getBoolean(
                "SatchelsCompatTechguns", "satchels_compat", true,
                "Force Techguns to use vertical tabs (using TConstruct's API) even if TConstruct is not present."
        );

        satchelsItemBlacklist = config.getStringList(
                "SatchelsItemBlacklist", "satchels_inventory",
                RucksackConfigHelper.NON_NESTABLE_RUCKSACK_BLACKLIST,
                "Items that aren't allowed in satchels or pouches" + RucksackConfigHelper.CONFIG_DESCRIPTION_SUFFIX
        );

        enablePickupNotifier = config.getBoolean(
                "EnablePickupNotifier", "general", true,
                "Show a bottom-right popup (icon + name + amount) when you pick up items."
        );

        pickupNotifyDurationSeconds = config.getInt(
                "PickupNotifierDurationSeconds", "general", 6, 1, 20,
                "How long (in seconds) each popup stays on screen."
        );

        pickupNotifyMergeWindowSeconds = config.getInt(
                "PickupNotifierMergeWindowSeconds", "general", 2, 0, 10,
                "If you pick up the same item again within this window, merge into one entry."
        );

        pickupNotifyFadeSeconds = config.getFloat(
                "PickupNotifierFadeSeconds", "general", 2.5f, 0.05f, 10f,
                "Seconds to fade out the pickup notification (time-based, not FPS-based)."
        );

        pickupNotifyMaxEntries = config.getInt(
                "PickupNotifierMaxEntries", "general", 25, 1, 200,
                "Max number of pickup notifications kept on-screen at once."
        );

        compactEndlessIdsFireData = config.get("general", "CompactEndlessIDsFireData", true,
                        "When EndlessIDs is present, store fire spread and flammability using Forge''s per-block data "
                                + "instead of allocating fire tables for every possible block ID. Requires restart.")
                .getBoolean(true);

        enableSafeEntityTick = config.get("general", "EnableSafeEntityTick", false,
                        "Defensive opt-in: catch NullPointerExceptions from entity ticks and temporarily skip those entities. " +
                                "Disabled by default because it wraps every server entity tick.")
                .getBoolean(true);

        safeEntityTickLog = config.get("general", "SafeEntityTickLog", false,
                        "Log when an entity tick NPE is suppressed and a cooldown is applied.")
                .getBoolean(false);

        float skipSeconds = config.getFloat(
                "SafeEntityTickSkipSeconds", "general", 2.0f, 0.05f, 60f,
                "How long to skip updating a faulting entity after an NPE (in seconds).");
        safeEntityTickSkipTicks = Math.max(1, Math.round(skipSeconds * 20f));

        safeEntityTickMaxErrorsBeforeRemove = config.get("general",
                        "SafeEntityTickMaxErrorsBeforeRemove", 0,
                        "If > 0, entities that throw this many consecutive NPEs during tick will be removed.\n" +
                                "Set to 0 to never remove (only skip).")
                .getInt(0);

        disableFalseCrashImprover = config.get("general", "DisableFalseCrashImprover", true,
                        "If true, prevents FalsePatternLib from appending the full latest FML log to crash reports.")
                .getBoolean(true);

        protectItemsFromExplosions = config.get("general", "protectItemsFromExplosions", true,
                "Stops explosions from deleting items").getBoolean(true);

        enableClientPacketDrain = config.getBoolean(
                "EnableClientPacketDrain",
                "client",
                true,
                "Reduce apparent hit/interaction delay by applying already-received server packets at client-tick and render-tick boundaries. "
                        + "This can make hurt, knockback, block, inventory, chunk, and other server updates appear sooner. It does not create, duplicate, "
                        + "or modify packets, reach, damage, server hit registration, or server TPS. Outbound flushing and network maintenance stay on vanilla ticks; "
                        + "only queued incoming packets are applied early on the client thread. Disable if large packet bursts cause render stutter."
        );

        enableDroppedItemRenderTweaks = config.get("client", "EnableDroppedItemRenderTweaks", true,
                        "Client only. If true, enables the dropped item render limiter (droppedItemLimit and droppedItemMaxRenderDistance). "
                                + "Replaces Angelica's dropped item limiter: while this is true, Angelica's limiter code is removed at startup, and Angelica's "
                                + "Dynamic Item Render Distance video option becomes the in-game on/off switch for this one (off disables the feature entirely). "
                                + "Angelica's config file is not changed. Same per-item cost as Angelica's, but its distance bands cover the whole render distance "
                                + "instead of stopping at 32 blocks, and droppedItemMaxRenderDistance can also extend item render distance. "
                                + "Set false to use Angelica's own limiter instead. Requires restart.")
                .getBoolean(true);

        droppedItemLimit = config.get("client", "droppedItemLimit", 512,
                        "Client only. Maximum number of dropped items rendered per frame; the nearest ones are kept and farther ones are hidden. "
                                + "Only items on screen count. 2048 = unlimited.")
                .getInt(512);

        droppedItemMaxRenderDistance = config.get("client", "droppedItemMaxRenderDistance", 64,
                        "Client only. Render distance for dropped items, in blocks. Items farther away are never rendered, and items vanilla would skip "
                                + "as too far (for example after another mod lowers entity render distance) are still rendered within this distance when on screen. "
                                + "0 or negative = vanilla's distance.")
                .getInt(64);

        woolRequireShears = config.get("general", "woolRequireShears", true,
                        "If true, wool blocks only drop when harvested with shears.")
                .getBoolean(true);

        shearsDamageOnAnyBlock = config.get("general", "shearsDamageOnAnyBlock", true,
                        "If true, shears lose 1 durability when breaking any block (excluding the vanilla shears targets to avoid double damage).")
                .getBoolean(true);

        disableBonemeal = config.getBoolean(
                "OverrideBonemealBehavior",
                "general",
                true,
                "If true, overrides bonemeal so that it only works on grass and doesn't grow crops or trees anymore, " +
                        "it also now spawns biome-correct foliage instead of just tall grass."
        );

        bonemealFlowerChance = config.getFloat(
                "BonemealFlowerChance",
                "general",
                0.11F,   // default
                0.0F,    // min
                1.0F,    // max
                "Chance between 0.0 and 1.0 that bonemeal on grass will spawn flowers.\n" +
                        "0.0 = never, 1.0 = always when used on grass."
        );

        allowPlantsOnAnyBlock = config.getBoolean(
                "AllowPlantsOnAnyBlock",
                "general",
                true,
                "If true, tall grass and all BlockBush-based plants can be placed on any block instead of only on grass/dirt/farmland."
        );

        allowPumpkinsOnAnyBlock = config.getBoolean(
                "AllowPumpkinsOnAnyBlock",
                "general",
                true,
                "If true, pumpkins, jack o'lanterns, and BlockPumpkin subclasses such as Haunted Pumpkins can be placed on any non-air block, including leaves. Requires restart."
        );

        allowSugarcaneOnAnyBlock = config.getBoolean(
                "AllowSugarcaneOnAnyBlock",
                "general",
                true,
                "If true, sugar cane can be placed on and stay on any non-air block, but it only grows upward when the root block has adjacent water like vanilla. Requires restart."
        );

        allowSugarcaneInWater = config.getBoolean(
                "AllowSugarcaneInWater",
                "general",
                true,
                "If true, sugar cane can be placed into and grow through water, lava, Hotspring Water, and modded Forge fluids. Requires restart."
        );

        sugarcaneGeneratesOnRiverFloors = config.getBoolean(
                "SugarcaneGeneratesOnRiverFloors",
                "general",
                true,
                "If true, natural sugar cane generation can start on vanilla-valid or compatible modded river/lake floor blocks underwater and grow up through the water surface. If false, natural sugar cane generation follows vanilla surface rules. Requires AllowSugarcaneInWater for underwater generation. Requires restart."
        );

        sugarcaneRiverFloorRarity = config.getInt(
                "SugarcaneRiverFloorRarity",
                "general",
                4,
                1,
                1000000,
                "1 in N chance for each underwater river/lake floor sugar cane generation attempt. 1 = every valid attempt, 4 = four times rarer than the original water generation. Requires SugarcaneGeneratesOnRiverFloors. Requires restart."
        );

        sugarcaneRiverFloorMinHeightAboveWater = config.getInt(
                "SugarcaneRiverFloorMinHeightAboveWater",
                "general",
                0,
                0,
                255,
                "Minimum number of generated sugar cane blocks above the top water block when SugarcaneGeneratesOnRiverFloors is enabled. Default is 0. Requires restart."
        );

        sugarcaneRiverFloorMaxHeightAboveWater = config.getInt(
                "SugarcaneRiverFloorMaxHeightAboveWater",
                "general",
                2,
                0,
                255,
                "Maximum number of generated sugar cane blocks above the top water block when SugarcaneGeneratesOnRiverFloors is enabled. Default is 2. Values below the minimum are clamped up at runtime. Requires restart."
        );

        sugarcaneMaxHeight = config.getInt(
                "SugarcaneMaxHeight",
                "general",
                3,
                1,
                255,
                "Maximum total height sugar cane can naturally grow to. Vanilla is 3. Requires restart."
        );

        sugarcaneMaxHeightAboveTopWaterBlock = config.getInt(
                "SugarcaneMaxHeightAboveTopWaterBlock",
                "general",
                3,
                0,
                255,
                "Maximum number of sugar cane blocks that can grow above the highest nearby water block in the cane column. 0 keeps growth at or below the water surface. Vanilla-like default is 3. Requires AllowSugarcaneInWater for water-column growth. Requires restart."
        );

        allowHangingSugarcane = config.getBoolean(
                "AllowHangingSugarcane",
                "general",
                true,
                "If true, sugar cane can hang from blocks above it. Requires restart."
        );

        hangingSugarcaneGrowsWithWaterAboveSupport = config.getBoolean(
                "HangingSugarcaneGrowsWithWaterAboveSupport",
                "general",
                true,
                "If true, hanging sugar cane can grow downward when water is one block above the block it is hanging from. Requires AllowHangingSugarcane. Requires restart."
        );

        sugarcaneGrowsWhenSupportHasBlockBelow = config.getBoolean(
                "SugarcaneGrowsWhenSupportHasBlockBelow",
                "general",
                true,
                "If true, standing sugar cane can grow upward when there is a non-air block underneath the block it is standing on, even without adjacent water. Requires restart."
        );

        directionalCrossedPlantRenderingByPlacement = config.getBoolean(
                "DirectionalCrossedPlantRenderingByPlacement",
                "client",
                true,
                "If true, crossed-plant rendering (flowers, tall grass, mushrooms, etc.) uses fixed world orientation based on player placement direction instead of the default crossed layout."
        );
        directionalCrossedPlantFacePlayerOnPlacement = config.getBoolean(
                "DirectionalCrossedPlantFacePlayerOnPlacement",
                "client",
                true,
                "If true, player-placed crossed plants store and use the player's facing direction at placement time. If false, directional crossed-plant rendering falls back to deterministic position-based orientation."
        );
        allowTorchesOnAnyBlock = config.getBoolean(
                "AllowTorchesOnAnyBlock",
                "general",
                true,
                "If true, vanilla torches, blocks extending BlockTorch, and Gravestone candles can be placed on any non-air support block, including leaves. Requires restart."
        );
        doubleSidedTorchRendering = config.getBoolean(
                "DoubleSidedTorchRendering",
                "client",
                true,
                "If true, torch-style renders keep their normal torch geometry but do not hide back faces when viewed from the opposite side."
        );
        billboardTorchRendering = config.getBoolean(
                "BillboardTorchRendering",
                "client",
                false,
                "If true, torch-style renders listed in BillboardTorchRenderingWhitelist or not using ModernTorchRendering render with RiftFlux's camera-facing billboard technique. This supersedes DoubleSidedTorchRendering for matching torch blocks."
        );
        billboardTorchRenderingBlacklist = config.getStringList(
                "BillboardTorchRenderingBlacklist",
                "client",
                new String[0],
                "Entries blocked from BillboardTorchRendering unless also listed in BillboardTorchRenderingWhitelist. Entries can be a mod id (example: divinerpg), a mod wildcard (example: divinerpg:*), a block id (example: divinerpg:edenTorch), a block path/name (example: starRail), or a block class name."
        );
        billboardTorchRenderingWhitelist = config.getStringList(
                "BillboardTorchRenderingWhitelist",
                "client",
                new String[0],
                "Entries forced to use BillboardTorchRendering even when ModernTorchRendering would otherwise apply."
        );
        modernTorchRendering = config.getBoolean(
                "ModernTorchRendering",
                "client",
                true,
                "If true, torch-render blocks render with RiftFlux's modern redstone-torch-inspired model unless blocked by ModernTorchRenderingBlacklist."
        );
        betterTorchTexture = config.getBoolean(
                "BetterTorchTexture",
                "client",
                true,
                "If true, vanilla torches use RiftFlux's custom torch texture.\n" +
                        "This is usually only used with ModernTorchRendering turned on as it will make it emulate the style of redstone torches"
        );
        modernTorchRenderingBlacklist = config.getStringList(
                "ModernTorchRenderingBlacklist",
                "client",
                new String[] {
                        "chisel",
                        "netherlicious",
                },
                "Entries blocked from ModernTorchRendering. Entries can be a mod id (example: divinerpg), a mod wildcard (example: divinerpg:*), a block id (example: divinerpg:edenTorch), a block path/name (example: starRail), or a block class name."
        );
        modernTorchRenderingWhitelist = config.getStringList(
                "ModernTorchRenderingWhitelist",
                "client",
                new String[0],
                "Entries forced to use ModernTorchRendering even if their mod is blocked by ModernTorchRenderingBlacklist. Use this for per-block exceptions such as divinerpg:edenTorch."
        );
        asyncWorldSelection = config.getBoolean(
                "AsyncWorldSelection",
                "client",
                true,
                "If true, preload the save list on a daemon background loader when client startup finishes. The singleplayer world selection screen opens immediately with cached results and refreshes them in the background."
        );
        asyncNeiWorldSaveReload = config.getBoolean(
                "AsyncNeiWorldSaveReload",
                "client",
                true,
                "Testing. Requires AsyncWorldSelection and NotEnoughItems. If true, NEI's save reload when the singleplayer world selection screen opens no longer parses every level.dat on the client thread; its cleanup of saves/NEI/local data for missing worlds runs on the world selection loader instead."
        );
        asyncServerUtilitiesBackupScan = config.getBoolean(
                "AsyncServerUtilitiesBackupScan",
                "client",
                true,
                "Testing. Requires ServerUtilities. If true, ServerUtilities' scan of every backup archive for its world selection Restore button runs on a background thread instead of blocking the client thread. The Restore button enables once the scan finishes."
        );
        saveWorldBeforeWindowClose = config.getBoolean(
                "SaveWorldBeforeWindowClose",
                "client",
                true,
                "If true, clicking the game window X waits for the integrated server to save and stop before the client exits."
        );
        preventBlockBreakingResetOnHeldItemChange = config.getBoolean(
                "PreventBlockBreakingResetOnHeldItemChange",
                "general",
                true,
                "If true, changing held item while mining the same block keeps the accumulated block-breaking progress on both the client and server. Requires restart."
        );
        movementSpeedFovFactorMax = config.getFloat(
                "MovementSpeedFovFactorMax",
                "client",
                1.15F,
                0.0F,
                10.0F,
                "Maximum movement-speed FOV multiplier before other FOV modifiers are reapplied. Set to 1.15 to cap speed FOV around vanilla sprinting, or 0 to disable the cap."
        );

        strictMobSpawnsZeroBlockLight = config.getBoolean(
                "StrictMobSpawnsZeroBlockLight",
                "general",
                true,
                "If true, natural hostile mobs (EntityMob and IMob, including modded ones) may only spawn where BLOCK light is 0, like modern Minecraft (1.18+), "
                        + "so a single torch keeps an area safe instead of only reducing spawns.\n"
                        + "Sky light is not part of this rule; the normal darkness check still runs on top, so unlit surface spawning at night is unaffected.\n"
                        + "Checked before a mob is built, so lit areas also cost less during spawning. Spawn eggs, mob spawners, structures, commands, "
                        + "and scripted boss/minion spawns are not affected."
        );

        wrongUseSingleDurability = config.getBoolean(
                "wrongUseSingleDurability",
                "general",
                true,
                "If true, items only lose 1 durability instead of 2 " +
                        "when used for the wrong purpose (e.g. tools hitting mobs, swords breaking blocks)."
        );

        invincibleOwnedMobs = config.getBoolean(
                "invincibleOwnedMobs",
                "general",
                false,
                "If true, all pets owned by players (IEntityOwnable with a player owner) " +
                        "are completely invincible."
        );

        invincibleOwnedAllMobs  = config.getBoolean(
                "invincibleOwnedAllMobs",
                "general",
                false,
                "If true, ALL IEntityOwnable mobs with a player owner are invincible (includes modded summons).\n" +
                        "If false, ONLY tamed pets (EntityTameable.isTamed and EntityHorse.isTame) owned by players are invincible."
        );

        invincibleRideableEntities  = config.getBoolean(
                "invincibleRideableEntities",
                "general",
                true,
                "If true, any entity currently being ridden by a player is completely invincible."
        );

        rideableDamageTransfersToRider = config.getBoolean(
                "rideableDamageTransfersToRider",
                "general",
                true,
                "If true, damage dealt to an entity being ridden by a player is redirected to the rider instead. " +
                        "The mount takes no damage; the rider is hurt through normal damage handling, so the rider's " +
                        "invulnerability frames, armor, and potions still apply. Damage the rider deals to their own mount is " +
                        "simply cancelled. Independent of invincibleRideableEntities."
        );

        rideableDamageTransferMultiplier = config.getFloat(
                "rideableDamageTransferMultiplier",
                "general",
                0.66F,
                0.0F,
                100.0F,
                "Multiplier applied to damage redirected to the rider by rideableDamageTransfersToRider (0.66 = 66%)."
        );

        dismountMobsWhenAttackedByPlayer = config.getBoolean(
                "dismountMobsWhenAttackedByPlayer",
                "general",
                true,
                "If true, attacking a mounted mob as a player dismounts it before damage or pet protection is processed. " +
                        "Applies to Appa seats, boats, minecarts, and modded mounts. Players are never forcibly dismounted by this option."
        );

        playerAttackDismountMobBlacklist = config.getStringList(
                "playerAttackDismountMobBlacklist",
                "general",
                new String[0],
                "Mounted mobs that should not be dismounted when attacked by a player. " +
                        "Accepts registered entity ids, simple class names, or full class names. " +
                        "Examples: Pig, EntityHorse, net.minecraft.entity.passive.EntityWolf."
        );

        enablePetKnockdownSystem = config.getBoolean(
                "enablePetKnockdownSystem",
                "pets",
                true,
                "If true, tamed player-owned pets can never die. At 1 health they become knocked down:\n" +
                        "immune to damage, unable to move or attack, unable to follow-owner teleport, and rendered lying down.\n" +
                        "Any healing that raises health above 1 immediately revives the pet."
        );

        enablePetRosterSystem = config.getBoolean(
                "enablePetRosterSystem",
                "pets",
                true,
                "Track every living player-owned tamed pet, add colored ocarinas, pet homes, behavior modes, and the inventory Pet Roster."
        );

        petHomeConfirmationSeconds = config.getInt(
                "petHomeConfirmationSeconds",
                "pets",
                5,
                1,
                60,
                "Seconds allowed to confirm a pet home by sneak-right-clicking the same block again with its linked ocarina."
        );

        petDefaultWanderRadius = config.getInt(
                "petDefaultWanderRadius",
                "pets",
                24,
                1,
                64,
                "Default home/following radius for newly registered pets. Each pet can override this in the Pet Roster."
        );

        petHealthMultiplier = config.getFloat(
                "petHealthMultiplier",
                "pets",
                2.0F,
                0.1F,
                100.0F,
                "Max health multiplier a mob gets when it becomes a player's pet, applied to the max health it has at that moment (a tamed wolf's 20, a pig's 10). 1 = unchanged. Mobs listed in petMaxHealth use that value instead."
        );

        petMaxHealth = config.getStringList(
                "petMaxHealth",
                "pets",
                new String[0],
                "Exact max health (half-hearts) per pet type, overriding petHealthMultiplier: mob|health, for example Wolf|40 or Pig|30. Entries are entity ids or class names."
        );

        petTeleportRequiresLinkedOcarina = config.getBoolean(
                "petTeleportRequiresLinkedOcarina",
                "pets",
                true,
                "Require the pet's linked ocarina in the player's inventory for Pet Roster summon and send-home buttons. Disable to always allow roster teleports."
        );

        petTeleportCooldownSeconds = config.getInt(
                "petTeleportCooldownSeconds",
                "pets",
                60,
                0,
                86400,
                "Cooldown in seconds after summoning a pet or sending it home. Zero disables the cooldown."
        );

        petTeleportCooldownPerPet = config.getBoolean(
                "petTeleportCooldownPerPet",
                "pets",
                false,
                "Use an independent teleport cooldown for each pet. If false, one cooldown is shared by all of the owner's pets."
        );

        preventKnockedDownPetTeleport = config.getBoolean(
                "preventKnockedDownPetTeleport",
                "pets",
                true,
                "Prevent unconscious pets from being summoned to their owner or teleported home."
        );

        allowKnockedDownPetTeleportHome = config.getBoolean(
                "allowKnockedDownPetTeleportHome",
                "pets",
                false,
                "Allow unconscious pets to be teleported home while still preventing them from being summoned to their owner. Only applies when preventKnockedDownPetTeleport is enabled."
        );

        allowPetRosterRenaming = config.getBoolean(
                "allowPetRosterRenaming",
                "pets",
                true,
                "Allow owners to rename pets for free from the Pet Roster name field."
        );

        notifyOwnerWhenPetDies = config.getBoolean(
                "notifyOwnerWhenPetDies",
                "pets",
                true,
                "Send the owner a chat notification with coordinates and dimension when a tracked pet dies."
        );

        petKnockdownAllOwnedMobs = config.getBoolean(
                "petKnockdownAllOwnedMobs",
                "pets",
                false,
                "If true, knockdown protection also applies to any IEntityOwnable mob with a live player owner.\n" +
                        "If false, only tamed EntityTameable and EntityHorse pets with an owner are protected."
        );

        petKnockdownMobWhitelist = config.getStringList(
                "petKnockdownMobWhitelist",
                "pets",
                new String[0],
                "Entities allowed to use pet knockdown protection. Entries force matching mobs to be eligible even if they are not ownable or tamed.\n" +
                        "Empty uses the normal owned/tamed pet rules.\n" +
                        "Accepts registered entity ids, simple class names, or full class names. Examples: Wolf, EntityWolf, net.minecraft.entity.passive.EntityWolf."
        );

        petKnockdownMobBlacklist = config.getStringList(
                "petKnockdownMobBlacklist",
                "pets",
                new String[0],
                "Entities that must never use pet knockdown protection. Uses the same entry format as petKnockdownMobWhitelist.\n" +
                        "Blacklist always takes precedence over whitelist."
        );

        showPetKnockdownRedTint = config.getBoolean(
                "showPetKnockdownRedTint",
                "pets",
                false,
                "If true, knocked-down pets render with the vanilla death red tint. Set false to remove the tint."
        );

        showPetKnockdownParticles = config.getBoolean(
                "showPetKnockdownParticles",
                "pets",
                false,
                "If true, knocked-down pets emit slowness-colored potion particles. Set false to remove them."
        );

        petKnockdownParticleHeightOffset = config.getFloat(
                "petKnockdownParticleHeightOffset",
                "pets",
                0.0F,
                -16.0F,
                16.0F,
                "Vertical offset in blocks for knocked-down pet particles. Positive values raise them; negative values lower them."
        );

        silenceKnockedDownPets = config.getBoolean(
                "silenceKnockedDownPets",
                "pets",
                true,
                "If true, knocked-down pets cannot emit ambient, hurt, step, or other entity sounds."
        );

        enablePetKnockdownPickupAndThrow = config.getBoolean(
                "enablePetKnockdownPickupAndThrow",
                "pets",
                true,
                "If true, right-click picks up a knocked-down mob and another right-click throws it."
        );
        petKnockdownCarryRequiresEmptyHand = config.getBoolean(
                "petKnockdownCarryRequiresEmptyHand",
                "pets",
                true,
                "If true, picking up and throwing knocked-down mobs needs an empty hand. If false, any held item works."
        );

        spinThrownKnockedDownPets = config.getBoolean(
                "spinThrownKnockedDownPets",
                "pets",
                true,
                "If true, knocked-down mobs visibly spin while airborne after being thrown. They stop spinning when they land."
        );

        thrownKnockedDownPetSpinSpeed = config.getFloat(
                "thrownKnockedDownPetSpinSpeed",
                "pets",
                72.0F,
                0.0F,
                360.0F,
                "Thrown knocked-down mob spin speed in degrees per tick. Minecraft normally runs at 20 ticks per second."
        );

        enablePrimedTntPickupAndThrow = config.getBoolean(
                "enablePrimedTntPickupAndThrow",
                "general",
                true,
                "If true, empty-hand right-click picks up primed vanilla or modded EntityTNTPrimed entities and another right-click throws them."
        );

        punchTntToIgnite = config.getBoolean(
                "punchTntToIgnite",
                "general",
                true,
                "If true, punching a placed vanilla TNT block ignites it instead of breaking it. The required hand is controlled by punchTntRequiresEmptyHand."
        );

        punchTntRequiresEmptyHand = config.getBoolean(
                "punchTntRequiresEmptyHand",
                "general",
                false,
                "If true, punchTntToIgnite only works with an empty main hand (fist). If false, it also works while holding any main-hand item or tool."
        );

        shearsDefusePrimedTnt = config.getBoolean(
                "shearsDefusePrimedTnt",
                "general",
                true,
                "If true (default), using shears on a primed TNT entity stops its fuse and drops a TNT item."
        );

        shearsBreakTntDropsItem = config.getBoolean(
                "shearsBreakTntDropsItem",
                "general",
                true,
                "If true, breaking a placed TNT block with shears drops a TNT item instead of igniting it."
        );

        primedTntDefuseItems = config.getStringList(
                "primedTntDefuseItems",
                "general",
                new String[0],
                "Additional item registry names that can defuse a primed TNT entity. Use the standard item-list syntax modid:item or modid:item@metadata; omit @metadata to match every variant. Vanilla and modded shears remain allowed separately when shearsDefusePrimedTnt is true."
        );

        spinThrownPrimedTnt = config.getBoolean(
                "spinThrownPrimedTnt",
                "general",
                true,
                "If true, thrown primed TNT spins while airborne and stops when it lands."
        );

        thrownPrimedTntSpinSpeed = config.getFloat(
                "thrownPrimedTntSpinSpeed",
                "general",
                16.0F,
                0.0F,
                360.0F,
                "Thrown primed TNT spin speed in degrees per tick. Minecraft normally runs at 20 ticks per second."
        );

        showPetKnockdownDizzyStars = config.getBoolean(
                "showPetKnockdownDizzyStars",
                "pets",
                true,
                "If true, knocked-down pets display spinning pickup-star sprites orbiting above them."
        );

        rotatePetKnockdownDizzyStars = config.getBoolean(
                "rotatePetKnockdownDizzyStars",
                "pets",
                false,
                "If true, each knocked-down pet star spins as a texture. The stars still orbit when this is false."
        );

        petKnockdownDizzyStarHeightOffset = config.getFloat(
                "petKnockdownDizzyStarHeightOffset",
                "pets",
                -0.2F,
                -16.0F,
                16.0F,
                "Height in blocks above the mob's normal top position for knocked-down dizzy stars."
        );

        enablePetKnockdownTimeout = config.getBoolean(
                "enablePetKnockdownTimeout",
                "pets",
                true,
                "If true, configured knocked-down pets die when their revive timer expires."
        );

        petKnockdownTimeoutSeconds = config.getInt(
                "petKnockdownTimeoutSeconds",
                "pets",
                3600,
                0,
                31536000,
                "Global revive timeout in seconds. Default is 3600 seconds (1 hour). Set to 0 for no global timeout.\n" +
                        "Positive per-mob overrides can still enable timers when this is 0."
        );

        petKnockdownTimeoutOverrides = config.getStringList(
                "petKnockdownTimeoutOverrides",
                "pets",
                new String[0],
                "Optional per-mob revive timers. Format: entitySelector|seconds. First matching entry wins.\n" +
                        "Selectors accept registered entity ids, simple class names, or full class names.\n" +
                        "Examples: Wolf|3600, ZombieMinion|30. A value of 0 disables the timer for that mob."
        );

        petKnockdownTimeoutMobWhitelist = config.getStringList(
                "petKnockdownTimeoutMobWhitelist",
                "pets",
                new String[0],
                "Entities allowed to use the knockdown timeout. Empty allows every knocked-down pet."
        );

        petKnockdownTimeoutMobBlacklist = config.getStringList(
                "petKnockdownTimeoutMobBlacklist",
                "pets",
                new String[0],
                "Entities that never expire while knocked down. Uses the same selectors as petKnockdownTimeoutMobWhitelist.\n" +
                        "Blacklist always takes precedence over whitelist and per-mob overrides."
        );

        showPetKnockdownTimeoutAboveHead = config.getBoolean(
                "showPetKnockdownTimeoutAboveHead",
                "pets",
                true,
                "If true, clients render the remaining revive time above timed knocked-down pets."
        );

        showPetKnockdownTimeoutTextBackground = config.getBoolean(
                "showPetKnockdownTimeoutTextBackground",
                "pets",
                false,
                "If true, revive countdown text has a translucent black background. Disabled by default."
        );

        petKnockdownReviveTextHeightOffset = config.getFloat(
                "petKnockdownReviveTextHeightOffset",
                "pets",
                0.77F,
                -2.0F,
                10.0F,
                "Vertical offset in blocks above the pet's full height for the revive countdown text."
        );

        showEntityNameTagBackground = config.getBoolean(
                "showEntityNameTagBackground",
                "pets",
                false,
                "If false, removes the translucent black background from vanilla entity and player nametags."
        );

        enablePetOwnerMeleeProtection = config.getBoolean(
                "enablePetOwnerMeleeProtection",
                "pets",
                true,
                "If true, players cannot directly melee damage pets they own. Projectiles and attacks from other players are unaffected."
        );

        petOwnerMeleeProtectionAllOwnedMobs = config.getBoolean(
                "petOwnerMeleeProtectionAllOwnedMobs",
                "pets",
                true,
                "If true, owner melee protection applies to any IEntityOwnable mob owned by the attacking player.\n" +
                        "If false, only tamed EntityTameable mobs and tamed EntityHorse mobs are protected."
        );

        petOwnerMeleeProtectionMobWhitelist = config.getStringList(
                "petOwnerMeleeProtectionMobWhitelist",
                "pets",
                new String[0],
                "Entities allowed to use owner melee protection. Empty allows every eligible pet.\n" +
                        "Accepts registered entity ids, simple class names, or full class names. Examples: Wolf, EntityHorse, net.minecraft.entity.passive.EntityWolf."
        );

        petOwnerMeleeProtectionMobBlacklist = config.getStringList(
                "petOwnerMeleeProtectionMobBlacklist",
                "pets",
                new String[0],
                "Entities that owners may still melee damage. Uses the same entry format as petOwnerMeleeProtectionMobWhitelist.\n" +
                        "Blacklist always takes precedence over whitelist."
        );

        teleportOwnedPetsFromUnloadedChunks = config.getBoolean(
                "teleportOwnedPetsFromUnloadedChunks",
                "general",
                true,
                "If true, tamed player-owned EntityTameable pets that are not sitting or leashed " +
                        "will snap to a safe spot near their owner before their old chunk unloads.\n" +
                        "This helps pets keep up after long-distance teleports in the same dimension.\n" +
                        "Knocked-down pets never use this recovery teleport."
        );

        teleportOwnedPetsMinimumDistance = config.getFloat(
                "teleportOwnedPetsMinimumDistance",
                "general",
                12.0F,
                0.0F,
                256.0F,
                "Minimum distance in blocks before unloaded-chunk pet recovery teleporting is allowed.\n" +
                        "Uses the same default 12 block threshold as vanilla follow-owner teleporting."
        );

        preventLeadsBreaking = config.getBoolean(
                "preventLeadsBreaking",
                "general",
                true,
                "If true, loads an early mixin that prevents EntityLiving leash maintenance from automatically breaking leads.\n" +
                        "Players can still remove leads through normal interaction."
        );

        preventLeashedMobFallDamage = config.getBoolean(
                "preventLeashedMobFallDamage",
                "general",
                true,
                "If true, leashed EntityLiving mobs ignore fall damage while attached to a live leash holder."
        );

        unsilenceCoveredNoteBlocks = config.getBoolean(
                "UnsilenceCoveredNoteBlocks",
                "general",
                true,
                "If true, note blocks can play even when a solid block is above them. Requires restart."
        );

        enableNewBlockHighlight = config.get("client", "enableNewBlockHighlight", true,
                        "If true, replaces the original block highlight with a white pulsating cuboid highlight.")
                .getBoolean(true);

        blockHighlightRenderAfterPostProcessing = config.get(
                POST_PROCESSING_CATEGORY,
                "BlockHighlightRenderAfterPostProcessing",
                false,
                "If true, renders the custom block highlight after world bloom so bloom does not affect it. "
                        + "Supports live updates when EnablePostProcessingConfigHotSwap is enabled."
        ).getBoolean(false);

        blockHighlightBloomStrengthPercent = config.getFloat(
                "BlockHighlightBloomStrengthPercent",
                POST_PROCESSING_CATEGORY,
                6.6F,
                0.0F,
                100.0F,
                "How much world bloom affects the custom block highlight. 0 = none, 100 = full. "
                        + "BlockHighlightRenderAfterPostProcessing overrides this to 0. "
                        + "Supports live updates when EnablePostProcessingConfigHotSwap is enabled."
        );

        THICKNESS = config.getFloat(
                "BlockHighlightThickness",
                "client",
                0.033F,
                0.0F,
                1.0F,
                "Edge thickness in world units (half in / half out around the block edges)."
        );

        ALPHA_BASE = config.getFloat(
                "BlockHighlightBaseAlpha",
                "client",
                1.0F,
                0.0F,
                1.0F,
                "Base alpha for the block highlight (1.0 = fully opaque)."
        );

        PULSE_ENABLED = config.get(
                "client",
                "BlockHighlightPulseEnabled",
                true,
                "If false, the block highlight will not pulsate (constant alpha)."
        ).getBoolean(true);

        PULSE_SPEED_HZ = config.getFloat(
                "BlockHighlightPulseSpeedHz",
                "client",
                0.44F,
                0.0F,
                5.0F,
                "Pulse speed in cycles per second. 0 = no pulsation (but PULSE_ENABLED must also be false to fully disable)."
        );


        disableTintedSugarcane = config.getBoolean(
                "disableTintedSugarcane",
                "general",
                true,
                "If true, disables the tinting of sugarcane, returning them to how they look in beta minecraft."
        );

        enableNetherrackTweak = config.getBoolean(
                "enableNetherrackTweak",
                "general",
                true,
                "If true, Netherrack ONLY drops when you're in the Nether."
        );

        allowOwnerPlacedNetherrackDrops = config.getBoolean(
                "allowOwnerPlacedNetherrackDrops",
                "general",
                true,
                "If true (and enableNetherrackTweak is on), Netherrack you placed yourself outside the Nether drops when you mine it. Other players' or naturally generated Netherrack still drops nothing."
        );

        netherliciousBigNetherTopY = config.getInt(
                "BigNetherTopY",
                "netherlicious",
                250,
                128,
                255,
                "Highest Y used by Netherlicious' Bigger Nether / double tall Nether option. 255 matches Netherlicious' default; 250 moves the Nether roof to Y=250."
        );

        enableDoorAirPlacement = config.getBoolean(
                "enableDoorAirPlacement",
                "general",
                true,
                "If true, doors can be placed without a solid block below and will not break if their support is removed, this allows you to place doors ontop of things like stairs."
        );

        enablePodzolDirtTexture = config.getBoolean(
                "enablePodzolDirtTexture",
                "general",
                false,
                "If true, podzol uses riftflux:dirt on the bottom, and when a podzol block is below another podzol it uses riftflux:dirt on all faces. Mycelium also uses riftflux:dirt on the bottom."
        );

        enableCustomPaintings = config.getBoolean(
                "EnableCustomPaintings",
                "general",
                true,
                "If true, RiftFlux can add extra painting motives from CustomPaintingEntries while keeping all vanilla motives."
        );

        enablePaintingSelection = config.getBoolean(
                "EnablePaintingSelection",
                "general",
                true,
                "If true, sneak + right-click with a painting opens a selector GUI to choose the exact motive to place."
        );

        enablePaintingAirPlacement = config.getBoolean(
                "EnablePaintingAirPlacement",
                "general",
                true,
                "If true, paintings can be placed and remain without solid blocks behind them (only collisions and other hangings are checked)."
        );

        customPaintingDefaultTexture = config.getString(
                "CustomPaintingDefaultTexture",
                "general",
                "riftflux:textures/painting/custom_paintings.png",
                "Default texture used by custom paintings when an entry does not provide a texture.\n" +
                        "Format: namespace:path"
        );

        String[] defaultCustomPaintingEntries = new String[]{
                "SeaGlow;32;32;0;128",
                "PinkPath;32;32;32;128",
                "GoldenField;32;32;64;128",
                "BluePeak;32;32;96;128",
                "SunsetMount;32;32;128;128",
                "MistyRange;32;32;160;128",
                "CloudValley;64;64;0;192",
                "GreenBridge;64;64;64;192",
                "NightSky;64;64;128;192",
                "CityPath;64;48;0;0;riftflux:textures/painting/CityPath.png",
                "AutumnRoad;64;48;192;112",
                "FrostRelic;32;32;0;0;riftflux:textures/painting/imported/FrostRelic.png",
                "BlueStamp;16;16;0;0;riftflux:textures/painting/imported/BlueStamp.png",
                "CinderBloom;32;32;0;0;riftflux:textures/painting/imported/CinderBloom.png",
                "MushroomChips;16;16;0;0;riftflux:textures/painting/imported/MushroomChips.png",
                "CreepingFlowers;16;32;0;0;riftflux:textures/painting/imported/CreepingFlowers.png",
                "CrackedSun;32;32;0;0;riftflux:textures/painting/imported/CrackedSun.png",
                "PotionShelf;16;16;0;0;riftflux:textures/painting/imported/PotionShelf.png",
                "FrostGlyph;32;32;0;0;riftflux:textures/painting/imported/FrostGlyph.png",
                "GoldMoss;32;32;0;0;riftflux:textures/painting/imported/GoldMoss.png",
                "Oddities;16;16;0;0;riftflux:textures/painting/imported/Oddities.png",
                "Toolrack;32;32;0;0;riftflux:textures/painting/imported/Toolrack.png",
                "Dusk;32;16;0;0;riftflux:textures/painting/imported/Dusk.png",
                "Unicorn;32;16;0;0;riftflux:textures/painting/Unicorn.png",
                "StarrySky;96;64;0;0;riftflux:textures/painting/StarrySky.png",
                "ButterflyCollection;32;16;0;0;riftflux:textures/painting/imported/ButterflyCollection.png",
                "EchoesOfLove;32;32;0;0;riftflux:textures/painting/imported/EchoesOfLove.png",
                "SkullMark;32;32;0;0;riftflux:textures/painting/imported/SkullMark.png",
                "JollySquid;16;16;0;0;riftflux:textures/painting/imported/JollySquid.png",
                "Noteboard;32;16;0;0;riftflux:textures/painting/imported/Noteboard.png",
                "PondPixel;16;16;0;0;riftflux:textures/painting/imported/PondPixel.png",
                "HushBloom;32;32;0;0;riftflux:textures/painting/imported/HushBloom.png",
                "Bloid;32;32;0;0;riftflux:textures/painting/imported/Bloid.png",
                "VelvetRune;32;32;0;0;riftflux:textures/painting/imported/VelvetRune.png",
                "pack.png;16;16;0;0;riftflux:textures/painting/pack.png",
                "stylized.png;32;32;0;0;riftflux:textures/painting/imported/stylized.png",
                "Pegboard;16;16;0;0;riftflux:textures/painting/imported/Pegboard.png",
                "CopperKnot;32;32;0;0;riftflux:textures/painting/imported/CopperKnot.png",
                "SeedlingBloom;32;32;0;0;riftflux:textures/painting/imported/SeedlingBloom.png",
                "KelpSpark;32;32;0;0;riftflux:textures/painting/imported/KelpSpark.png",
                "BrightSpark;32;32;0;0;riftflux:textures/painting/imported/BrightSpark.png",
                "FogToken;32;32;0;0;riftflux:textures/painting/imported/FogToken.png",
                "UmbralBanner;32;32;0;0;riftflux:textures/painting/imported/UmbralBanner.png",
                "SoftRibbon;32;16;0;0;riftflux:textures/painting/imported/SoftRibbon.png",
                "WarmEcho;32;16;0;0;riftflux:textures/painting/imported/WarmEcho.png",
                "NorthGlyph;16;16;0;0;riftflux:textures/painting/imported/NorthGlyph.png",
                "StarHaze;96;64;0;0;riftflux:textures/painting/StarHaze.png",
                "SilentStem;16;32;0;0;riftflux:textures/painting/imported/SilentStem.png",
                "BurningSkele;32;32;0;0;riftflux:textures/painting/BurningSkele.png",
                "SkyBadge;16;16;16;0;riftflux:textures/painting/imported/SkyBadge.png",
                "Meeseeks;16;16;32;0;riftflux:textures/painting/imported/Meeseeks.png",
                "TornNote;16;16;48;0;riftflux:textures/painting/imported/TornNote.png",
                "IvoryMark;16;16;64;0;riftflux:textures/painting/imported/IvoryMark.png",
                "Shield;16;16;80;0;riftflux:textures/painting/imported/Shield.png",
                "Knives;16;16;96;0;riftflux:textures/painting/imported/Knives.png",
                "WineRack;32;16;0;32;riftflux:textures/painting/imported/WineRack.png",
                "Axe;32;16;32;32;riftflux:textures/painting/imported/Axe.png",
                "Utensils;32;16;64;32;riftflux:textures/painting/imported/Utensils.png",
                "ForestDawn;32;16;96;32;riftflux:textures/painting/imported/ForestDawn.png",
                "Dust;32;16;128;32;riftflux:textures/painting/imported/Dust.png",
                "Clouds;96;64;0;0;riftflux:textures/painting/Clouds.png",
                "Sun;64;64;0;0;riftflux:textures/painting/Sun.png",
                "AtlasBannerGreen;16;32;0;64;riftflux:textures/painting/imported/AtlasBannerGreen.png",
                "AtlasBannerBlue;16;32;16;64;riftflux:textures/painting/imported/AtlasBannerBlue.png",
                "Celestial;32;32;64;128;riftflux:textures/painting/imported/Celestial.png",
                "Flowering;32;32;96;128;riftflux:textures/painting/imported/Flowering.png",
                "CrossedBlades;32;32;128;128;riftflux:textures/painting/imported/CrossedBlades.png",
                "AtlasBlades;32;32;160;128;riftflux:textures/painting/imported/AtlasBlades.png",
                "SummitCliff;64;48;192;64;riftflux:textures/painting/imported/SummitCliff.png",
                "ForestPath;64;48;192;112;riftflux:textures/painting/imported/ForestPath.png",
                "Harbor;64;64;0;192;riftflux:textures/painting/imported/Harbor.png",
                "Lighthouse;64;64;64;192;riftflux:textures/painting/imported/Lighthouse.png",
                "Slowpoke;32;32;0;0;riftflux:textures/painting/Slowpoke.png",
                "AtlasNote;64;32;0;96;riftflux:textures/painting/imported/AtlasNote.png",
                "DarkForest;32;32;0;128;riftflux:textures/painting/imported/DarkForest.png",
                "SnowCoral;16;16;0;0;riftflux:textures/painting/imported/SnowCoral.png",
                "CreepyMint;16;16;0;0;riftflux:textures/painting/imported/CreepyMint.png",
                "PuppyHeart;16;16;0;0;riftflux:textures/painting/imported/PuppyHeart.png",
                "SkullFrog;16;16;0;0;riftflux:textures/painting/imported/SkullFrog.png",
                "BearPaw;16;16;0;0;riftflux:textures/painting/imported/BearPaw.png",
                "LunarEye;16;16;0;0;riftflux:textures/painting/imported/LunarEye.png",
                "NeonPearl;16;16;0;0;riftflux:textures/painting/imported/NeonPearl.png",
                "SpinedCoil;16;16;0;0;riftflux:textures/painting/imported/SpinedCoil.png",
                "SpiralingSeed;16;16;0;0;riftflux:textures/painting/imported/SpiralingSeed.png",
                "MugShine;16;16;0;0;riftflux:textures/painting/imported/MugShine.png",
                "VoidGlyph;16;16;0;0;riftflux:textures/painting/imported/VoidGlyph.png",
                "Umbra;16;16;0;0;riftflux:textures/painting/imported/Umbra.png",
                "DarkStorm;32;32;32;128;riftflux:textures/painting/imported/DarkStorm.png",
                "UnityKebab;16;16;0;0;riftflux:textures/painting/atlas_unity/UnityKebab.png",
                "UnityAztec;16;16;0;0;riftflux:textures/painting/atlas_unity/UnityAztec.png",
                "UnityAlban;16;16;0;0;riftflux:textures/painting/atlas_unity/UnityAlban.png",
                "UnityPool;32;16;0;0;riftflux:textures/painting/atlas_unity/UnityPool.png",
                "UnityCourbet;32;16;0;0;riftflux:textures/painting/atlas_unity/UnityCourbet.png",
                "UnitySea;32;16;0;0;riftflux:textures/painting/atlas_unity/UnitySea.png",
                "UnityWanderer;16;32;0;0;riftflux:textures/painting/atlas_unity/UnityWanderer.png",
                "UnityGraham;16;32;0;0;riftflux:textures/painting/atlas_unity/UnityGraham.png",
                "UnityFighters;64;32;0;0;riftflux:textures/painting/atlas_unity/UnityFighters.png",
                "UnityPointer;64;64;0;0;riftflux:textures/painting/atlas_unity/UnityPointer.png",
                "GalleryKebab;16;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryKebab.png",
                "GalleryAztec;16;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryAztec.png",
                "GalleryAlban;16;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryAlban.png",
                "GalleryAztec2;16;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryAztec2.png",
                "GalleryBomb;16;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryBomb.png",
                "GalleryPlant;16;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryPlant.png",
                "GalleryWasteland;16;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryWasteland.png",
                "GalleryPool;32;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryPool.png",
                "GalleryCourbet;32;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryCourbet.png",
                "GallerySea;32;16;0;0;riftflux:textures/painting/atlas_gallery/GallerySea.png",
                "GallerySunset;32;16;0;0;riftflux:textures/painting/atlas_gallery/GallerySunset.png",
                "GalleryCreebet;32;16;0;0;riftflux:textures/painting/atlas_gallery/GalleryCreebet.png",
                "GalleryWanderer;16;32;0;0;riftflux:textures/painting/atlas_gallery/GalleryWanderer.png",
                "GalleryGraham;16;32;0;0;riftflux:textures/painting/atlas_gallery/GalleryGraham.png",
                "GalleryFighters;64;32;0;0;riftflux:textures/painting/atlas_gallery/GalleryFighters.png",
                "GalleryBust;32;32;0;0;riftflux:textures/painting/atlas_gallery/GalleryBust.png",
                "GalleryVoid;32;32;0;0;riftflux:textures/painting/atlas_gallery/GalleryVoid.png",
                "GalleryPointer;64;64;0;0;riftflux:textures/painting/atlas_gallery/GalleryPointer.png",
                "GalleryBurningSkull;64;64;0;0;riftflux:textures/painting/atlas_gallery/GalleryBurningSkull.png",
                "ArcaneKebab;16;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneKebab.png",
                "ArcaneAztec;16;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneAztec.png",
                "ArcaneAlban;16;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneAlban.png",
                "ArcaneAztec2;16;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneAztec2.png",
                "ArcaneBomb;16;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneBomb.png",
                "ArcanePlant;16;16;0;0;riftflux:textures/painting/atlas_arcane/ArcanePlant.png",
                "ArcaneWasteland;16;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneWasteland.png",
                "ArcanePool;32;16;0;0;riftflux:textures/painting/atlas_arcane/ArcanePool.png",
                "ArcaneCourbet;32;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneCourbet.png",
                "ArcaneSea;32;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneSea.png",
                "ArcaneSunset;32;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneSunset.png",
                "ArcaneCreebet;32;16;0;0;riftflux:textures/painting/atlas_arcane/ArcaneCreebet.png",
                "ArcaneWanderer;16;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneWanderer.png",
                "ArcaneGraham;16;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneGraham.png",
                "ArcaneFighters;64;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneFighters.png",
                "ArcaneMatch;32;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneMatch.png",
                "ArcaneBust;32;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneBust.png",
                "ArcaneStage;32;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneStage.png",
                "ArcaneVoid;32;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneVoid.png",
                "ArcaneSkullAndRoses;32;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneSkullAndRoses.png",
                "ArcaneWither;32;32;0;0;riftflux:textures/painting/atlas_arcane/ArcaneWither.png",
                "ArcanePointer;64;64;0;0;riftflux:textures/painting/atlas_arcane/ArcanePointer.png",
                "ArcanePigscene;64;64;0;0;riftflux:textures/painting/atlas_arcane/ArcanePigscene.png",
                "ArcaneBurningSkull;64;64;0;0;riftflux:textures/painting/atlas_arcane/ArcaneBurningSkull.png",
                "ArcaneSkeleton;64;48;0;0;riftflux:textures/painting/atlas_arcane/ArcaneSkeleton.png",
        };

        Property customPaintingProp = config.get(
                "general",
                "CustomPaintingEntries",
                defaultCustomPaintingEntries,
                "List of extra painting entries.\n" +
                        "Format: title;sizeX;sizeY;offsetX;offsetY[;texture]\n" +
                        "- title: motive name stored in world data/network packets\n" +
                        "- sizeX/sizeY: painting size in pixels (must be multiples of 16)\n" +
                        "- offsetX/offsetY: top-left pixel in the texture\n" +
                        "- texture (optional): namespace:path; falls back to CustomPaintingDefaultTexture"
        );
        customPaintingEntries = customPaintingProp.getStringList();
        // --- Boats: configurable legacy buoyancy + fall-breaking ---
        // Used by Rift Flux's boat mixins and intended to apply to vanilla and modded boats.
        legacyBoatBuoyancy = config.getBoolean(
                "legacyBoatBuoyancy",
                "tweaks",
                true,
                "Restores the old Minecraft boat buoyancy; boats will not dismount riders when submerged and will try to rise back up to the water surface if pushed underwater. (applies to modded boats too)"
        );

        legacyBoatBuoyancyStrength = config.getFloat(
                "legacyBoatBuoyancyStrength",
                "tweaks",
                0.33F,
                0.0F,
                Float.MAX_VALUE,
                "When legacyBoatBuoyancy is enabled, controls how strongly boats rise back up toward the water surface. 0 disables the extra buoyancy strength; higher values rise faster."
        );

        boatsFallBreakDistance = config.getFloat(
                "boatsFallBreakDistance",
                "tweaks",
                33.0F,
                0.0F,
                Float.MAX_VALUE,
                "Fall distance (in blocks, roughly) at which boats break when landing on a solid block. Set to 0 to disable fall-breaking."
        );

        // --- Survival progression tweaks ---
        experienceScalingEnabled = config.getBoolean(
                "experienceScalingEnabled",
                "tweaks",
                true,
                "Master toggle for experience scaling. If false, experiencePercentage and experienceSourcePercentages are ignored and all experience is vanilla. Requires restart."
        );
        experiencePercentage = config.getInt(
                "experiencePercentage",
                "tweaks",
                15,
                0,
                10000,
                "Global percentage of experience points players gain from every source, applied when the points are added to the player. "
                        + "Fractions carry over between pickups, so small orbs still add up exactly instead of rounding to nothing. "
                        + "Stacks with the per-source percentages in experienceSourcePercentages. Levels spent on enchanting or anvils are unaffected. 100 = vanilla. Requires restart."
        );
        experienceSourcePercentages = config.getStringList(
                "experienceSourcePercentages",
                "tweaks",
                new String[]{
                        "mobs|100",
                        "players|100",
                        "blocks|100",
                        "smelting|100",
                        "fishing|100",
                        "breeding|100",
                        "trading|100",
                        "bottles|100",
                        "other|100"
                },
                "Extra percentage per experience source, applied on top of experiencePercentage. Format: source|percent. 100 = no extra change, 0 = that source gives no experience.\n"
                        + "Sources: mobs (mob kills), players (player deaths), blocks (ores, spawners, and modded blocks that drop experience), smelting (furnace output), "
                        + "fishing, breeding, trading (villagers), bottles (bottles o' enchanting), other (orbs from any other source, and mods or commands that grant points directly). "
                        + "Unlisted sources use 100. Requires restart."
        );
        blockHardnessMultiplier = config.getFloat(
                "blockHardnessMultiplier",
                "tweaks",
                1.0F,
                0.01F,
                100.0F,
                "Multiplier on how long every block takes to mine by hand or tool. 2 = twice as long. Applied after other mining speed changes, so it stacks with them. "
                        + "Blocks that break instantly stay instant. 1 = vanilla."
        );
        itemLifespanGround = config.getInt(
                "itemLifespanGround",
                "tweaks",
                6000,
                1,
                Integer.MAX_VALUE,
                "Lifespan in ticks of dropped items (20 ticks = 1 second), such as mined blocks and container contents. "
                        + "Items whose mod sets its own lifespan keep theirs. Set once when the item is created, so it costs nothing per tick. 6000 = vanilla (5 minutes). Requires restart."
        );
        itemLifespanMobDeath = config.getInt(
                "itemLifespanMobDeath",
                "tweaks",
                6000,
                1,
                Integer.MAX_VALUE,
                "Lifespan in ticks of items dropped when a mob dies. 6000 = vanilla."
        );
        itemLifespanPlayerDeath = config.getInt(
                "itemLifespanPlayerDeath",
                "tweaks",
                6000,
                1,
                Integer.MAX_VALUE,
                "Lifespan in ticks of items dropped when a player dies. 6000 = vanilla."
        );
        itemLifespanTossed = config.getInt(
                "itemLifespanTossed",
                "tweaks",
                6000,
                1,
                Integer.MAX_VALUE,
                "Lifespan in ticks of items a player throws out. 6000 = vanilla."
        );
        itemLifespanExplosion = config.getInt(
                "itemLifespanExplosion",
                "tweaks",
                6000,
                1,
                Integer.MAX_VALUE,
                "Lifespan in ticks of block drops created by explosions other than TNT and creepers (beds in the Nether, ghast fireballs, withers, modded explosions). "
                        + "A short value clears blast debris sooner, reducing item entities. Set once per drop, no per-tick cost. 6000 = vanilla. Requires restart."
        );
        itemLifespanTnt = config.getInt(
                "itemLifespanTnt",
                "tweaks",
                6000,
                1,
                Integer.MAX_VALUE,
                "Lifespan in ticks of block drops created by TNT, including modded TNT that extends vanilla primed TNT. 6000 = vanilla. Requires restart."
        );
        itemLifespanCreeper = config.getInt(
                "itemLifespanCreeper",
                "tweaks",
                6000,
                1,
                Integer.MAX_VALUE,
                "Lifespan in ticks of block drops created by creeper explosions, including modded creepers that extend the vanilla creeper. 6000 = vanilla. Requires restart."
        );
        xpOrbLifespan = config.getInt(
                "xpOrbLifespan",
                "tweaks",
                3000,
                1,
                38000,
                "Lifespan in ticks of experience orbs. Set once when the orb is created, so it costs nothing per tick. "
                        + "6000 = vanilla. The maximum is 38000 because orb age is saved as a short. Requires restart."
        );
        armorSpeedPenaltyPerPoint = config.getFloat(
                "armorSpeedPenaltyPerPoint",
                "tweaks",
                0.9F,
                0.0F,
                5.0F,
                "Percentage of movement speed lost per armor point (half-shield) worn, capped at 100%. Full diamond is 20 points, so 0.9 = 18% slower. "
                        + "Applied as a movement speed modifier, so it stacks with speed potions and accessories, and only recalculated when equipment changes. "
                        + "Creative players are exempt. 0 = disabled. Requires restart."
        );
        armorWeightAppliesTo = config.getString(
                "armorWeightAppliesTo",
                "tweaks",
                "both",
                "Who armorSpeedPenaltyPerPoint slows down: players, mobs, or both. Requires restart.",
                new String[]{"both", "players", "mobs"}
        );
        lessObviousSilverfish = config.getBoolean(
                "lessObviousSilverfish",
                "tweaks",
                false,
                "If true, silverfish blocks mine like stone (same hardness, sound, and pickaxe requirement), so they cannot be spotted by mining speed. Requires restart."
        );
        droppedItemDetailDistance = config.getInt(
                "droppedItemDetailDistance",
                "tweaks",
                0,
                0,
                256,
                "Client only. Dropped item stacks farther than this many blocks render as a single copy instead of up to five stacked copies, "
                        + "cutting item render cost in farms and mob grinders. Works alongside Angelica's dropped item limit. 0 = vanilla (always full detail). Requires restart."
        );

        // --- Hanging ladders & ladder movement tweaks ---
        enableLaddersModule = config.getBoolean("EnableLaddersModule", "ladders", true,
                "Enables this module. Requires restart.");
        render3DLadders = config.getBoolean("Render3DLadders", "ladders", false,
                "Draw ladders as textured 3D shapes. Requires restart.") && enableLaddersModule;
        ladderThickness = config.getFloat("LadderThickness", "ladders", 1.0F, 0.25F, 4.0F,
                "Depth of 3D ladders in texture pixels.");
        enableHangingLadders = config.getBoolean("enableHangingLadders", "ladders", true,
                "Enables the hanging ladder gameplay tweaks in this section. Requires restart.") && enableLaddersModule;

        useVanillaHangingLadders = config.getBoolean(
                "useVanillaHangingLadders", "ladders", true,
                "Use vanilla ladders for downward extension, thin contact climbing and placement on non-air side faces. Removes the separate Hanging Ladder block and item. Enable only in worlds that do not use the separate block. Requires restart."
        );

        extendLaddersDownward = config.getBoolean("extendLaddersDownward", "ladders", true,
                "Right-click with the matching ladder item to extend a ladder column downward.");
        laddersOnAnySurface = config.getBoolean("laddersOnAnySurface", "ladders", true,
                "In vanilla mode, allow ladders on non-air side faces, excluding ladders.");
        doubleSidedLadders = config.getBoolean("doubleSidedLadders", "ladders", true,
                "Draw both faces of flat hanging ladders or flat vanilla ladders in vanilla mode.");
        ladderContactClimbing = config.getBoolean("ladderContactClimbing", "ladders", true,
                "Use contact-based climbing without vanilla's whole-block movement clamp. Uses thin collision to detect contact on all sides.");
        thinLadderCollision = config.getBoolean("thinLadderCollision", "ladders", true,
                "Use the inset solid ladder slab even when contact climbing is disabled.");
        ladderJumpClimb = config.getBoolean("ladderJumpClimb", "ladders", true,
                "With contact climbing, hold the jump key to ascend.");
        ladderSneakHold = config.getBoolean("ladderSneakHold", "ladders", true,
                "With contact climbing, hold sneak to stop vertical movement.");
        clampLadderDescent = config.getBoolean("clampLadderDescent", "ladders", false,
                "With contact climbing, cap descent at the vanilla ladder speed.");

        enableFasterLadders = config.getBoolean(
                "enableFasterLadders",
                "ladders",
                true,
                "With contact climbing enabled, looking upward increases hanging-ladder climb speed, scaled by pitch. Applies to jump and movement into the ladder."
        );

        enableForwardLadderClimb = config.getBoolean(
                "enableForwardLadderClimb",
                "ladders",
                true,
                "With contact climbing enabled, movement input into a hanging ladder climbs it from either side. Moving parallel to the ladder does not climb."
        );

        floatingLaddersRequireSneak = config.getBoolean(
                "floatingLaddersRequireSneak",
                "ladders",
                false,
                "If true, you must be sneaking while right-clicking the ladder to extend it downward."
        );

        floatingLaddersMaxScan = config.getInt(
                "floatingLaddersMaxScan",
                "ladders",
                256,
                0,
                256,
                "Maximum number of ladder blocks to scan downward when finding the bottom of a ladder column."
        );

        // --- Hanging vines & vine movement tweaks (vanilla vines and modded BlockVine subclasses) ---
        enableVinesModule = config.getBoolean("EnableVinesModule", "vines", true,
                "Enables this module. Applies to vanilla vines and modded vines that extend the vanilla vine block. Requires restart.");
        render3DVines = config.getBoolean("Render3DVines", "vines", false,
                "Draw vines as textured 3D shapes. Requires restart.") && enableVinesModule;
        vineThickness = config.getFloat("VineThickness", "vines", 1.0F, 0.25F, 4.0F,
                "Depth of 3D vines in texture pixels.");
        enableHangingVines = config.getBoolean("enableHangingVines", "vines", true,
                "Enables the hanging vine gameplay tweaks in this section. Requires restart.") && enableVinesModule;
        extendVinesDownward = config.getBoolean("extendVinesDownward", "vines", true,
                "Right-click a vine with the same vine item to extend its column downward, copying the bottom vine's faces.");
        vinesOnAnySurface = config.getBoolean("vinesOnAnySurface", "vines", true,
                "Allow vines on non-air side faces, excluding vines. Natural vine spreading still requires full blocks.");
        vineContactClimbing = config.getBoolean("vineContactClimbing", "vines", true,
                "Use contact-based climbing without vanilla's whole-block movement clamp. Uses thin collision on each vine face to detect contact on all sides. Ceiling-only vines keep vanilla climbing.");
        thinVineCollision = config.getBoolean("thinVineCollision", "vines", true,
                "Give each vine face an inset solid slab even when contact climbing is disabled.");
        vineJumpClimb = config.getBoolean("vineJumpClimb", "vines", true,
                "With contact climbing, hold the jump key to ascend.");
        vineSneakHold = config.getBoolean("vineSneakHold", "vines", true,
                "With contact climbing, hold sneak to stop vertical movement.");
        clampVineDescent = config.getBoolean("clampVineDescent", "vines", false,
                "With contact climbing, cap descent at the vanilla ladder speed.");
        enableFasterVines = config.getBoolean("enableFasterVines", "vines", true,
                "With contact climbing enabled, looking upward increases vine climb speed, scaled by pitch. Applies to jump and movement into the vine.");
        enableForwardVineClimb = config.getBoolean("enableForwardVineClimb", "vines", true,
                "With contact climbing enabled, movement input into a vine face climbs it from either side. Moving parallel to the face does not climb.");
        hangingVinesRequireSneak = config.getBoolean("hangingVinesRequireSneak", "vines", false,
                "If true, you must be sneaking while right-clicking the vine to extend it downward.");
        hangingVinesMaxScan = config.getInt("hangingVinesMaxScan", "vines", 256, 0, 256,
                "Maximum number of vine blocks to scan downward when finding the bottom of a vine column.");

        // disable specific potions on players
        disableSpecificPotions = config.getBoolean(
                "DisableSpecificPotions",
                "general",
                false,
                "If true, potion effects IDs that are listed in 'DisabledPotionIds' will never be applied to players."
        );

        String disabledPotionIdsRaw = config.get(
                "general",
                "DisabledPotionIds",
                "",
                "Comma-separated list of potion IDs to block on players.\n" +
                        "Example: 14 disables invisibility; '14,12' disables invisibility and fire resistance."
        ).getString();

        parseDisabledPotionIds(disabledPotionIdsRaw);

        //vortex configs

        Property vortexGearModule = config.get(
                "vortex",
                "EnableVortexGearModule",
                true,
                "Enables RiftFlux's VortexGear content and armour-set ability. Requires restart."
        );
        vortexGearModule.setRequiresMcRestart(true);
        enableVortexGearModule = vortexGearModule.getBoolean(true);

        Property riftRosesProperty = config.get(
                "vortex",
                "EnableRiftRoses",
                true,
                "If true, registers the Rift Rose block with the Rift Flux purple texture and enables rare natural Rift Rose patches. Requires restart."
        );
        riftRosesProperty.setRequiresMcRestart(true);
        enableRiftRoses = riftRosesProperty.getBoolean(true);

        Property riftRoseNaturalSpawnRarityProperty = config.get(
                "vortex",
                "RiftRoseNaturalSpawnRarity",
                66,
                "One-in-N chance for a naturally generated poppy patch to become a Rift Rose patch. 66 means Rift Roses generate 66 times less often than vanilla poppy patches. Requires restart."
        );
        riftRoseNaturalSpawnRarityProperty.setMinValue(1);
        riftRoseNaturalSpawnRarityProperty.setMaxValue(Integer.MAX_VALUE);
        riftRoseNaturalSpawnRarityProperty.setRequiresMcRestart(true);
        riftRoseNaturalSpawnRarity = riftRoseNaturalSpawnRarityProperty.getInt(66);

        enableUnloader = config.getBoolean("EnableUnloader", "unloader", true,
                "Enable the Unloader port.");

        unloaderBlacklistedDimensions = config.get("unloader", "UnloaderBlacklistedDimensions",
                new int[]{-1, 0, 1},
                "Dimension IDs that should never be unloaded. Default: -1 (Nether), 0 (Overworld), 1 (End)").getIntList();

        enablePlacedItem = config.getBoolean(
                "EnablePlacedItem",
                "vortex",
                true,
                "If true, you can place the held item into the world using the Place Item keybind."
        );

        enablePlaceableGunpowder = config.getBoolean(
                "EnablePlaceableGunpowder",
                "placeable_gunpowder",
                true,
                "Master switch for the integrated Placeable Gunpowder block and placement behavior."
        );

        enableGlowstoneDust = config.getBoolean(
                "EnableGlowstoneDust",
                "glowstone_dust",
                true,
                "Master switch for the integrated placeable Glowstone Dust block and placement behavior."
        );

        glowstoneDustLightLevel = config.getInt(
                "LightLevel",
                "glowstone_dust",
                8,
                0,
                15,
                "Light level emitted by placed Glowstone Dust. Vanilla torch is 14 and glowstone block is 15."
        );

        glowCarpetLightLevel = config.getInt(
                "GlowCarpetLightLevel",
                "vortex",
                6,
                0,
                15,
                "Light level emitted by Glow Carpet. Vanilla torch is 14 and glowstone block is 15."
        );

        randomizeGlowCarpetTextureOnPlacement = config.getBoolean(
                "RandomizeGlowCarpetTextureOnPlacement",
                "vortex",
                true,
                "If true, newly added Glow Carpet randomizes into one of the hidden glow_carpet block variants. If false, new placements stay glow_carpet."
        );

        randomizeGlowCarpetRotation = config.getBoolean(
                "RandomizeGlowCarpetRotation",
                "vortex",
                true,
                "If true, newly added Glow Carpet randomly chooses and stores one of four texture rotations."
        );

        sparklestoneLightLevel = config.getInt(
                "LightLevel",
                "sparklestone",
                7,
                0,
                15,
                "Light level emitted by Sparklestone. Set to 0 for no emitted light; vanilla torch is 14 and glowstone block is 15."
        );

        randomizeSparklestoneTextureOnPlacement = config.getBoolean(
                "RandomizeTextureOnPlacement",
                "sparklestone",
                true,
                "If true, newly added Sparklestone randomly chooses a glow variant. If false, new placements choose a repeatable coordinate-based variant."
        );

        randomizeSparklestoneRotationOnPlacement = config.getBoolean(
                "RandomizeRotationOnPlacement",
                "sparklestone",
                true,
                "If true, newly added Sparklestone randomly rotates its glow overlays in 90-degree increments."
        );

        int[] sparklestoneGlowLayerRange = getIntRange(
                "GlowLayerCountRange",
                "sparklestone",
                "1-4",
                1,
                8,
                "Inclusive minimum-maximum number of distinct glow layers rendered on each Sparklestone block. Example: 2-4. Valid range: 1-8."
        );
        sparklestoneMinGlowLayers = sparklestoneGlowLayerRange[0];
        sparklestoneMaxGlowLayers = sparklestoneGlowLayerRange[1];

        voidFluxLightLevel = config.getInt(
                "VoidFluxLightLevel",
                "vortex",
                6,
                0,
                15,
                "Light level emitted by Void Flux. Vanilla torch is 14 and glowstone block is 15."
        );

        petRosterWhitelist = config.getStringList(
                "petRosterWhitelist",
                "pets",
                new String[0],
                "Additional entity types whose existing player ownership is recognized by the Pet Roster. Normal supported pets remain included. This does not tame or claim mobs.\n" +
                        "Use registered entity ids. Matching is case-insensitive; restart to change. Additional mobs must expose getOwnerUUID, getOwnerUuid, getOwnerId, getOwnerName, or getOwner returning a UUID, player, or owner string."
        );

        petRosterInstilledLoyalty = config.getBoolean(
                "petRosterInstilledLoyalty", "pets", true,
                "Recognize mobs owned through Thaumic Horizons Instilled Loyalty as pets. Requires Pet Roster; restart to change."
        );

        petRosterBlacklist = config.getStringList(
                "petRosterBlacklist",
                "pets",
                new String[]{"magianaturalis.ferocious_revenant"},
                "Pet Roster entity blacklist. Matching entities are excluded from pet tracking, the roster, pet death messages, and pet graves. Blacklist takes priority over the whitelist.\n" +
                        "Use registered entity ids such as Wolf or riftflux.Bison. Matching is case-insensitive."
        );

        voidLotusBiomeWhitelist = config.getStringList(
                "voidLotusBiomeWhitelist", "vortex", new String[0],
                "Biome entries where Void Lotus and Moonlit Void Lotus may generate. Empty allows every biome. "
                        + "Entries accept biome IDs, names, types, or dictionary tags."
        );
        voidLotusBiomeBlacklist = config.getStringList(
                "voidLotusBiomeBlacklist", "vortex", new String[0],
                "Biome entries where Void Lotus and Moonlit Void Lotus must never generate. Blacklist takes precedence."
        );
        voidLotusDimensionWhitelist = config.get(
                "vortex", "voidLotusDimensionWhitelist", new int[0],
                "Dimension IDs where Void Lotus and Moonlit Void Lotus may generate. Empty allows every dimension."
        ).getIntList();
        voidLotusDimensionBlacklist = config.get(
                "vortex", "voidLotusDimensionBlacklist", new int[0],
                "Dimension IDs where Void Lotus and Moonlit Void Lotus must never generate. Blacklist takes precedence."
        ).getIntList();
        moonlitVoidLotusBiomeWhitelist = config.getStringList(
                "moonlitVoidLotusBiomeWhitelist", "vortex", new String[0],
                "Biome entries where Moonlit Void Lotus may generate. Empty allows every biome. "
                        + "Entries accept biome IDs, names, types, or dictionary tags."
        );
        moonlitVoidLotusBiomeBlacklist = config.getStringList(
                "moonlitVoidLotusBiomeBlacklist", "vortex", new String[0],
                "Biome entries where Moonlit Void Lotus must never generate. Blacklist takes precedence."
        );
        moonlitVoidLotusDimensionWhitelist = config.get(
                "vortex", "moonlitVoidLotusDimensionWhitelist", new int[0],
                "Dimension IDs where Moonlit Void Lotus may generate. Empty allows every dimension."
        ).getIntList();
        moonlitVoidLotusDimensionBlacklist = config.get(
                "vortex", "moonlitVoidLotusDimensionBlacklist", new int[0],
                "Dimension IDs where Moonlit Void Lotus must never generate. Blacklist takes precedence."
        ).getIntList();
        voidLotusGenerationRarity = config.getInt(
                "voidLotusGenerationRarity", "vortex", 150, 1, Integer.MAX_VALUE,
                "Literal 1 in N chance per newly generated chunk for Void Lotus, after biome and dimension filters. The default 150 is approximately 33% less likely than the original 1-in-100 rate."
        );
        moonlitVoidLotusGenerationRarity = config.getInt(
                "moonlitVoidLotusGenerationRarity", "vortex", 150, 1, Integer.MAX_VALUE,
                "Literal 1 in N chance per newly generated chunk for Moonlit Void Lotus, after biome and dimension filters."
        );
        voidLotusDropChancePercent = config.getInt(
                "voidLotusDropChancePercent", "vortex", 33, 0, 100,
                "Percent chance for a Void Lotus to drop Void Essence when broken."
        );
        moonlitVoidLotusDropChancePercent = config.getInt(
                "moonlitVoidLotusDropChancePercent", "vortex", 66, 0, 100,
                "Percent chance for a Moonlit Void Lotus to drop Void Essence when broken."
        );

        placeableGunpowderSetsFireBelow = config.getBoolean(
                "SetsFireBelow",
                "placeable_gunpowder",
                true,
                "If true, exploding placeable gunpowder can ignite flammable blocks directly below it."
        );

        placeableGunpowderEmitsRedstone = config.getBoolean(
                "EmitsRedstoneWhileLit",
                "placeable_gunpowder",
                true,
                "If true, ignited placeable gunpowder emits a weak redstone signal until it detonates."
        );

        placeableGunpowderIgnitesHbmBarrels = config.getBoolean(
                "IgniteHbmExplosiveBarrels",
                "placeable_gunpowder",
                true,
                "If true, ignited placeable gunpowder directly ignites adjacent HBM NTM explosive barrels, which normally only react to fire."
        );

        arrowsDetonateExplosives = config.getBoolean(
                "ArrowsDetonateExplosives",
                "projectile_detonation",
                true,
                "If true, any arrow instantly detonates TNT, HBM NTM explosive blocks (including barrels) it hits, and bomb flowers it flies through."
        );

        flansBulletsDetonateExplosives = config.getBoolean(
                "FlansBulletsDetonateExplosives",
                "projectile_detonation",
                true,
                "If true, Flan's Mod bullets instantly detonate TNT, HBM NTM explosive blocks (including barrels) they hit, and bomb flowers they fly through."
        );

        hbmBulletsDetonateExplosives = config.getBoolean(
                "HbmBulletsDetonateExplosives",
                "projectile_detonation",
                true,
                "If true, HBM NTM bullets instantly detonate TNT, bomb flowers, and every HBM NTM explosive block (including barrels) they hit."
        );

        projectilesDetonateBombs = config.getBoolean(
                "ProjectilesDetonateBombs",
                "projectile_detonation",
                true,
                "If true, arrows and gun bullets that hit a LegendGear bomb (such as one popped from a bomb flower) detonate it instantly."
        );

        butterflyKnifeDurability = config.getInt(
                "butterflyKnifeDurability",
                "vortex",
                0,
                0,
                32767,
                "Max durability for the butterfly knife. Set to 0 for infinite durability."
        );

        butterflyKnifeDamage = config.getFloat(
                "butterflyKnifeDamage",
                "vortex",
                4.0F,
                0.0F,
                Float.MAX_VALUE,
                "Normal melee damage dealt by the butterfly knife (+1 base damage before enchantments)."
        );

        butterflyKnifeBackstabDamage = config.getFloat(
                "butterflyKnifeBackstabDamage",
                "vortex",
                45.0F,
                0.0F,
                Float.MAX_VALUE,
                "Damage dealt on a successful backstab (sneak attack from behind, ignores armor)."
        );

        butterflyKnifeBackstabManaRegen = config.getFloat(
                "butterflyKnifeBackstabManaRegen",
                "vortex",
                7.0F,
                0.0F,
                Float.MAX_VALUE,
                "Mana restored by a successful butterfly-knife backstab. Set to 0 to disable the reward."
        );

        butterflyKnifeStaminaBoost = config.getBoolean(
                "butterflyKnifeStaminaBoost",
                "Darwin Sprinting System",
                true,
                "If true and DSS is enabled, restore stamina when flicking shortly after a successful backstab."
        );

        butterflyKnifeStaminaBoostAmount = config.getFloat(
                "butterflyKnifeStaminaBoostAmount",
                "Darwin Sprinting System",
                2.0F,
                0.0F,
                Float.MAX_VALUE,
                "Amount of stamina (in DSS seconds) restored when flicking within the backstab window."
        );

        butterflyKnifeShowBackstabCounter = config.getBoolean(
                "butterflyKnifeShowBackstabCounter",
                "vortex",
                true,
                "If true, show a BackTrak counter tooltip on the butterfly knife."
        );

        butterflyKnifeBackstabCounterLabel = config.getString(
                "butterflyKnifeBackstabCounterLabel",
                "vortex",
                "BackTrak: %d",
                "Tooltip format for the backstab counter. Use %d for the number."
        );

        butterflyKnifeFlickBoostEffects = config.getStringList(
                "butterflyKnifeFlickBoostEffects",
                "vortex",
                new String[]{"speed,5,1.0"},
                "Potion effects applied when flicking shortly after a successful backstab.\n" +
                        "Format per entry: potionNameOrId,level,durationSeconds.\n" +
                        "Example: speed,5,1.0"
        );

        butterflyKnifeNormalFlickBoostEffects = config.getStringList(
                "butterflyKnifeNormalFlickBoostEffects",
                "vortex",
                new String[]{"speed,5,1.0"},
                "Potion effects applied when flicking shortly after a successful normal hit.\n" +
                        "Format per entry: potionNameOrId,level,durationSeconds.\n" +
                        "The default copies butterflyKnifeFlickBoostEffects."
        );

        float backstabFlickWindowSeconds = config.getFloat(
                "butterflyKnifeBackstabFlickBoostWindowSeconds",
                "vortex",
                1.0F,
                0.0F,
                60.0F,
                "Time window (in seconds) after a successful backstab in which a flick grants the backstab boost."
        );
        butterflyKnifeBackstabFlickBoostWindowTicks = Math.max(0, Math.round(backstabFlickWindowSeconds * 20.0F));

        float normalFlickWindowSeconds = config.getFloat(
                "butterflyKnifeNormalFlickBoostWindowSeconds",
                "vortex",
                1.0F,
                0.0F,
                60.0F,
                "Time window (in seconds) after a successful normal hit in which a flick grants the normal-hit boost."
        );
        butterflyKnifeNormalFlickBoostWindowTicks = Math.max(0, Math.round(normalFlickWindowSeconds * 20.0F));

        butterflyKnifeNormalFlickManaCost = config.getFloat(
                "butterflyKnifeNormalFlickManaCost",
                "vortex",
                5.0F,
                0.0F,
                Float.MAX_VALUE,
                "LegendGear Mana Cost for the normal-hit flick boost. Set to 0 for a free activation."
        );

        butterflyKnifeBackstabFlickManaCost = config.getFloat(
                "butterflyKnifeBackstabFlickManaCost",
                "vortex",
                0.0F,
                0.0F,
                Float.MAX_VALUE,
                "LegendGear Mana Cost for the backstab flick boost. Defaults to 0 (free); set above 0 to charge mana."
        );

        butterflyKnifeFlickParry = config.getBoolean(
                "butterflyKnifeFlickParry",
                "vortex",
                true,
                "If true, damage received during the configured opening window of a butterfly knife flick is parried."
        );

        butterflyKnifeFlickParryWindowTicks = config.getInt(
                "butterflyKnifeFlickParryWindowTicks",
                "vortex",
                4,
                1,
                12,
                "Number of ticks after right-clicking during which the butterfly knife can parry."
        );

        butterflyKnifeFlickCooldownTicks = config.getInt(
                "butterflyKnifeFlickCooldownTicks",
                "vortex",
                20,
                0,
                1200,
                "Cooldown between butterfly knife flicks, in ticks. 20 ticks equals 1 second; 0 disables the cooldown."
        );

        rucksackStorage = config.getBoolean("rucksackStorage", "vortex", true,
                "Allows the rucksack to be unequipped while containing items.");

        rucksackBaubleEnabled = config.getBoolean("rucksackBaubleEnabled", "vortex", true,
                "If true, the rucksack equips as a Bauble and its armor points and durability settings are disabled.\n" +
                        "If false, the rucksack cannot equip as a Bauble and instead equips in the chest armor slot.");

        rucksackDurability = config.getBoolean("rucksackDurability", "vortex", false,
                "If true, the rucksack uses durability. The max durability is exactly rucksackDurabilityAmount.\n" +
                        "Only used when rucksackBaubleEnabled is false. If false, the rucksack has no durability.");

        rucksackDurabilityAmount = config.getInt("rucksackDurabilityAmount", "vortex", 512, 1, 4096,
                "Exact max durability for the rucksack when rucksackDurability is true (e.g., 1234). Default: 512.");

        rucksackArmorPoints = config.getInt("rucksackArmorPoints", "vortex", 0, 0, 20,
                "Armor points granted by the rucksack when rucksackBaubleEnabled is false.");

        poptartFoodValue = config.getInt(
                "poptartFoodValue",
                "vortex",
                6,
                0,
                20,
                "Hunger restored by the Poptart."
        );

        poptartSaturation = config.getFloat(
                "poptartSaturation",
                "vortex",
                0.6F,
                0.0F,
                20.0F,
                "Saturation modifier for the Poptart."
        );

        poptartLegendGearManaRestore = config.getFloat(
                "poptartLegendGearManaRestore",
                "vortex",
                4.0F,
                0.0F,
                20.0F,
                "LegendGear mana restored by the Poptart. 2.0 = one full mana icon (default 4.0 = two full icons)."
        );

        poptartDungeonLootWeight = config.getInt(
                "poptartDungeonLootWeight",
                "vortex",
                4,
                0,
                1000,
                "Dungeon chest weight for the Poptart. Set to 0 to disable dungeon loot."
        );


        vortexGlintRuneDungeonLoot = config.getBoolean(
                "glintRuneDungeonLoot",
                "vortex",
                true,
                "If true, all Glint Rune colors can appear in dungeon chests."
        );

        glintRuneColoredTorches = config.getBoolean(
                "glintRuneColoredTorches",
                "vortex",
                true,
                "If true, using a Glint Rune on a placed torch colours its flame. A null rune restores a normal torch. Coloured torches drop normal torches. Restart required."
        );

        glintRuneStarbeamNodes = config.getBoolean(
                "glintRuneStarbeamNodes",
                "vortex",
                true,
                "If true, Glint Runes colour legacy Starbeam Rails and placed star pieces. Coloured nodes only connect to nodes of the same colour; uncoloured nodes only connect to uncoloured ones."
        );

        randomizeEnchantedGlintColors = config.getBoolean(
                "randomizeEnchantedGlintColors",
                "vortex",
                true,
                "If true, enchanted items without a custom glint rune color get a random Quark-style glint color when they are first enchanted or generated as loot."
        );

        translucentItemRuneGlint = config.getBoolean(
                "translucentItemRuneGlint",
                "vortex",
                true,
                "Use rune-coloured enchantment glints with a neutral copy of the resource pack's glint pattern, eliminating purple texture bias. Preserve vanilla/Angelica/Beddium animation, blending, batching and depth handling. False restores the old additive/subtractive method. Ordinary and armour glints are unchanged. Restart required."
        );
        glintRuneIntensity = config.getFloat(
                "glintRuneIntensity", "vortex", 1.5F, 0.25F, 2.5F,
                "Coloured item glint strength multiplier. Rune brightness is preserved, not normalised. Only applies when translucentItemRuneGlint is true. Restart required."
        );
        glintRuneAnvilCost = config.getInt(
                "glintRuneAnvilCost", "vortex", 15, 1, 39,
                "Experience levels charged to apply a Glint Rune in an anvil, including null runes. Consumes one rune. Range 1-39 keeps the result below vanilla's Too Expensive limit."
        );
        glintRuneOnUnenchantedItems = config.getBoolean(
                "glintRuneOnUnenchantedItems",
                "vortex",
                true,
                "If true, Glint Runes can be applied to items with no enchantments. If false, the anvil rejects Glint Runes on unenchanted items."
        );

        starSparkleEnchantmentId = getEnchantmentId(
                "starSparkleEnchantmentId",
                "vortex",
                114,
                "Enchantment ID for Star Sparkle. Must be unused by another enchantment."
        );

        starSparkleFallingStarChancePercent = config.getFloat(
                "starSparkleFallingStarChancePercent",
                "vortex",
                5.0F,
                0.0F,
                100.0F,
                "Chance per successful hit for Star Sparkle to call a falling star onto the target."
        );

        starSparkleExplosionRadius = config.getFloat(
                "starSparkleExplosionRadius",
                "vortex",
                2.5F,
                0.0F,
                Float.MAX_VALUE,
                "Explosion radius for Star Sparkle combat stars. Players are excluded; 0 disables impact damage."
        );

        starSparkleStardustDropChancePercent = config.getFloat(
                "starSparkleStardustDropChancePercent",
                "vortex",
                1.0F,
                0.0F,
                100.0F,
                "Chance per natural block harvest for a Star Sparkle tool to drop Stardust."
        );

        starglassSwordDurability = config.getInt(
                "starglassSwordDurability",
                "vortex",
                1000,
                1,
                2147483647,
                "Maximum durability for the LegendGear Starglass Sword."
        );

        starglassSwordDamage = config.getFloat(
                "starglassSwordDamage",
                "vortex",
                6.0F,
                0.0F,
                Float.MAX_VALUE,
                "Attack damage for the LegendGear Starglass Sword."
        );

        starmetalToolDurability = config.getInt(
                "starmetalToolDurability",
                "vortex",
                3840,
                1,
                2147483647,
                "Maximum durability for Starmetal tools."
        );

        starmetalToolSpeed = config.getFloat(
                "starmetalToolSpeed",
                "vortex",
                7.0F,
                0.0F,
                Float.MAX_VALUE,
                "Mining speed for Starmetal tools."
        );

        starmetalToolDamage = config.getFloat(
                "starmetalToolDamage",
                "vortex",
                6.0F,
                0.0F,
                Float.MAX_VALUE,
                "Attack damage for Starmetal tools."
        );

        GluttonyCharm = config.getBoolean("GluttonyCharm", "vortex", false,
                "Enables Gluttony Charm automatic eating from the player's inventory. When false, automatic eating is disabled; an equipped charm still allows eating while full and applies its speed bonus.");

        gluttonyCharmEatingSpeedPercent = config.getFloat(
                "GluttonyCharmEatingSpeedPercent",
                "vortex",
                33.0F,
                0.0F,
                99.0F,
                "Percent faster food use while the equipped Gluttony Charm is active. This is applied after other food-use modifiers, including Spice of Life."
        );

        gluttonyCharmHungerCheckIntervalSeconds = config.getInt(
                "GluttonyCharmHungerCheckIntervalSeconds",
                "vortex",
                60,
                1,
                3600,
                "How often the equipped, enabled Gluttony Charm checks the player's inventory for food, in seconds."
        );

        highlanderPotionEffectId = config.getInt(
                "HighlanderPotionEffectId",
                "vortex",
                28,
                0,
                ENDLESS_IDS_POTION_MAX_ID,
                "Configured potion ID for the Highland Spirit head buff effect. Vanilla Minecraft supports IDs 0-31; Forge 1.7.10 commonly exposes IDs 0-255. IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically; startup stops if it is occupied."
        );

        config.setCategoryComment(
                LOOT_CATEGORY,
                "Universal weighted loot entries added by RiftFlux to Forge chest pools. "
                        + "Remove an entry to disable it, or add repeated entries to place one item in multiple pools."
        );
        Property riftFluxLootEntriesProperty = config.get(
                LOOT_CATEGORY,
                "Entries",
                getDefaultRiftFluxLootEntries(),
                "Format: pool|item[@metadata]|rarity|minAmount|maxAmount. "
                        + "Pool uses a Forge ChestGenHooks name such as dungeonChest, mineshaftCorridor, "
                        + "pyramidDesertyChest, pyramidJungleChest, strongholdCorridor, strongholdCrossing, "
                        + "strongholdLibrary, villageBlacksmith, bonusChest, or netherFortress; dungeon, village, "
                        + "mineshaft, pyramidDesert, and pyramidJungle are accepted aliases. "
                        + "Use custom:poolName for a TerraArts custom-only pool, or forge:poolName to force a Forge pool. "
                        + "Rarity is a positive relative weight. Amounts are inclusive and capped at 64. "
                        + "Omitted rarity and amount fields default to 1. Explicit zero or invalid numeric fields disable that row. "
                        + "Metadata accepts one value, a comma-separated list, or an inclusive range such as 0-16. "
                        + "Missing item IDs are ignored with a warning. Requires restart."
        );
        riftFluxLootEntriesProperty.setRequiresMcRestart(true);
        riftFluxLootEntries = riftFluxLootEntriesProperty.getStringList();

        DualHotbarConfig.syncFromModConfig();
        zelda.Config.syncFromModConfig();
        de.sanandrew.mods.claysoldiers.util.ModConfig.syncConfig();
        terraWorld.terraArts.Utils.TAConfig.syncFromModConfig();

        saveConfig();
    }

    private static void syncServersideOptimizationsConfig() {
        config.setCategoryComment(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "Dedicated/integrated-server performance features. Worker planners use immutable snapshots and bounded, cancellable "
                        + "queues; snapshot creation and result application remain on the server thread. Packet ingress and result application "
                        + "are budgeted to prevent backlog spikes. Low-TPS compensation is independent. "
                        + "Chunk/dimension caches and constructor/math redirects also require a restart."
        );

        optimizeMobDespawning = config.getBoolean(
                "OptimizeMobDespawning",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                true,
                "Vanilla runs every mob's despawn check every tick and loops over every player to find the closest one. If true, the closest-player "
                        + "distance is replaced by a per-chunk map of how near players are (rebuilt only when a player changes chunk), so each check is one "
                        + "lookup however many players are online, and checks run every MobDespawnCheckInterval ticks. Distances are measured by chunk and "
                        + "ignore height, so the 32 and 128 block despawn bands become roughly 2 and 8 chunks. False = vanilla. Requires restart."
        );
        int despawnInterval = config.getInt(
                "MobDespawnCheckInterval",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                32,
                1,
                32,
                "Only used with OptimizeMobDespawning. Ticks between each mob's despawn check (vanilla checks every tick). "
                        + "Rounded down to a power of two (1, 2, 4, 8, 16, 32) so Forge's despawn event keeps its vanilla timing. The random despawn chance "
                        + "is scaled up to match, so mobs despawn at the same average rate; far mobs just go up to this many ticks later. Requires restart."
        );
        mobDespawnCheckInterval = Integer.highestOneBit(Math.max(1, despawnInterval));
mobDespawnProtectMaxChunks = config.getInt(                "MobDespawnProtectMaxChunks",                SERVERSIDE_OPTIMIZATIONS_CATEGORY,                8,                2,                32,                "Only used with OptimizeMobDespawning. Mobs within this many chunks of a player never despawn (vanilla protects 32 blocks, about 2 chunks). "                        + "Beyond it they despawn at random within the next 6 chunks and at once further out. Distances are by chunk and horizontal. "                        + "A larger radius keeps more mobs loaded, which fills mob caps sooner."        );        mobDespawnProtectMatchViewDistance = config.getBoolean(                "MobDespawnProtectMatchViewDistance",                SERVERSIDE_OPTIMIZATIONS_CATEGORY,                true,                "Only used with OptimizeMobDespawning. Shrinks the MobDespawnProtectMaxChunks radius to the server view distance when that is lower "                        + "(in singleplayer this follows your render distance). False always uses MobDespawnProtectMaxChunks."        );
        optimizeMobEquipmentChecks = config.getBoolean(
                "OptimizeMobEquipmentChecks",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                true,
                "Vanilla compares every living entity's held item and 4 armor slots against last tick's copies every tick (a full NBT comparison for "
                        + "enchanted or modded items) so nearby players see gear changes and item stat bonuses apply. If true, mobs only compare their slots "
                        + "on the tick after their equipment could have changed (picking up items, spawning with gear, loading, or a mod equipping them); "
                        + "a mob that never changes gear never compares again. Players are always checked every tick. False = vanilla. Requires restart."
        );
        mobEquipmentCheckInterval = config.getInt(
                "MobEquipmentSafetyCheckInterval",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                0,
                0,
                1200,
                "Only used with OptimizeMobEquipmentChecks. Adds a staggered check every this many ticks for mods that edit a mob's held stack in place "
                        + "without replacing it, which is otherwise not noticed (for mobs this is usually invisible). 0 = no safety check. Requires restart."
        );
        lowTpsTimerCompensationEnabled = config.getBoolean(
                "EnableLowTpsTimerCompensation",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                true,
                "Preserve selected real-time countdowns when server TPS falls below the configured threshold. "
                        + "This ports TT20's useful timer behavior; it does not reduce server work."
        );
        lowTpsCompensationThreshold = config.getFloat(
                "LowTpsCompensationThreshold",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                18.0F,
                1.0F,
                20.0F,
                "Only compensate timers below this measured TPS."
        );
        lowTpsMaxCompensationTicks = config.getInt(
                "LowTpsMaxCompensationTicksPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                4,
                1,
                20,
                "Hard cap on virtual timer ticks applied in one server tick. Prevents catch-up bursts after stalls."
        );
        lowTpsPotionTimers = config.getBoolean("LowTpsPotionEffectTimers", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate server-side potion effect durations without replaying potion effects or damage.");
        lowTpsBlockBreaking = config.getBoolean("LowTpsBlockBreaking", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate server-side player block-breaking progress.");
        lowTpsMobAgeTimers = config.getBoolean("LowTpsMobGrowthAndBreedingTimers", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate child growth and breeding cooldown timers.");
        lowTpsItemPickupTimers = config.getBoolean("LowTpsItemPickupDelay", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate dropped-item pickup delay.");
        lowTpsItemUseTimers = config.getBoolean("LowTpsItemUseDuration", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate server-side eating, drinking, bow, and other held-item use durations.");
        lowTpsSleepTimers = config.getBoolean("LowTpsSleepTimer", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate player sleep animation/readiness timers.");
        lowTpsPortalTimers = config.getBoolean("LowTpsPortalTimers", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate portal entry and portal cooldown timers.");
        lowTpsTntFuseTimers = config.getBoolean("LowTpsTntFuse", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate vanilla primed TNT fuses. This changes explosion timing during lag and is enabled in the default performance profile.");
        lowTpsWorldTime = config.getBoolean("LowTpsWorldTime", SERVERSIDE_OPTIMIZATIONS_CATEGORY, true,
                "Compensate daylight time when Chronos is not active. Chronos retains ownership when its time-control module is enabled.");
        Property itemDropHorizontalSpread = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "ItemDropHorizontalSpreadMultiplier",
                0.33D,
                "Multiplier for horizontal item-drop position and launch spread when a block is broken. 1.0 preserves vanilla, 0.33 makes the default radius 67% tighter, and 0.0 centers horizontal randomness. Requires restart.");
        itemDropHorizontalSpread.setMinValue(0.0D).setMaxValue(2.0D).setRequiresMcRestart(true);
        itemDropHorizontalSpreadMultiplier = (float) itemDropHorizontalSpread.getDouble(0.33D);
        Property itemDropVerticalSpread = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "ItemDropVerticalSpreadMultiplier",
                0.66D,
                "Multiplier for vertical item-drop position and launch motion when a block is broken. 1.0 preserves vanilla vertical behavior; 0.66 makes the default vertical spread 34% tighter. Requires restart.");
        itemDropVerticalSpread.setMinValue(0.0D).setMaxValue(2.0D).setRequiresMcRestart(true);
        itemDropVerticalSpreadMultiplier = (float) itemDropVerticalSpread.getDouble(0.66D);
        Property itemPickupRangeProperty = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "ItemPickupRange",
                1.0D,
                "Horizontal distance in blocks at which a player can pick up items. Vanilla's default is 1.0. The vanilla vertical pickup padding remains 0.5 blocks. Requires restart.");
        itemPickupRangeProperty.setMinValue(0.0D).setMaxValue(64.0D).setRequiresMcRestart(true);
        itemPickupRange = itemPickupRangeProperty.getDouble(1.0D);
        serverPacketSchedulerMaxActionsPerTick = config.getInt(
                "ServerPacketSchedulerMaxActionsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                2048,
                64,
                16384,
                "Maximum queued server packet actions executed in one tick. Excess actions remain queued for later ticks to prevent packet bursts from monopolizing the server thread."
        );
        serverPacketSchedulerMaxMillisecondsPerTick = config.getInt(
                "ServerPacketSchedulerMaxMillisecondsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                2,
                1,
                20,
                "Server-thread wall-time budget for queued packet actions per tick. A single action may finish after the budget; later actions wait for the next tick."
        );
        serverPacketSchedulerMaxQueueSize = config.getInt(
                "ServerPacketSchedulerMaxQueueSize",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                16384,
                1024,
                262144,
                "Maximum queued server packet actions. New actions are discarded through their onDiscard callback when this bound is reached, preventing unbounded packet backlog memory use."
        );
        asyncOptimizationMaxSnapshotUnitsPerTick = config.getInt(
                "AsyncOptimizationMaxSnapshotUnitsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                1048576,
                16384,
                16777216,
                "Global weighted server-thread snapshot budget shared by pathfinding, target, Soot, Invasion, and fishing planners. "
                        + "A unit is approximately one copied block or a small fixed candidate-work weight."
        );
        asyncOptimizationMaxResultApplicationsPerTick = config.getInt(
                "AsyncOptimizationMaxResultApplicationsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                64,
                8,
                1024,
                "Hard global cap on completed async planner results applied on the server thread in one tick. "
                        + "The shared wall-time budget is enforced first; remaining results stay queued."
        );
        asyncOptimizationMaxResultMillisecondsPerTick = config.getInt(
                "AsyncOptimizationMaxResultMillisecondsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                2,
                1,
                20,
                "Global server-thread wall-time budget for applying completed async planner results."
        );
        Property pathRevisionTracking = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableAsyncPathRevisionTracking",
                true,
                "Track per-chunk block revisions in path snapshots. Unchanged snapshot regions skip the expensive full live-path collision rescan; "
                        + "any hooked block or metadata mutation forces the existing validation gate. Requires restart."
        );
        pathRevisionTracking.setRequiresMcRestart(true);
        asyncOptimizationPathRevisionTrackingEnabled = pathRevisionTracking.getBoolean(true);

        Property threadedPathfinding = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableMultithreadedMobPathfinding",
                true,
                "Run vanilla-style mob A* searches on worker threads using immutable collision snapshots. "
                        + "Workers never access live worlds/entities; completed paths apply on the server thread. Requires restart."
        );
        threadedPathfinding.setRequiresMcRestart(true);
        multithreadedMobPathfindingEnabled = threadedPathfinding.getBoolean(true);
        Property millenairePathfinding = config.get(
                "millenaire", "EnableRiftFluxAsyncPathfinding", true,
                "Use RiftFlux's loaded-chunk snapshot pathfinding for Millénaire villagers. Requires "
                        + "EnableMultithreadedMobPathfinding and a restart."
        );
        millenairePathfinding.setRequiresMcRestart(true);
        millenaireAsyncPathfindingEnabled = millenairePathfinding.getBoolean(true);
        net.minecraftforge.common.config.Property millenaireWorldInfo = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY, "MillenaireServerThreadWorldInfo", true,
                "Run scheduled Millenaire village-map chunk scans on the server thread. Prevents live-world reads "
                        + "and shared map writes from a newly created background thread. Scan work contributes to "
                        + "server tick time. Requires restart.");
        millenaireWorldInfo.setRequiresMcRestart(true);
        millenaireServerThreadWorldInfo = millenaireWorldInfo.getBoolean(true);
        multithreadedMobPathfindingThreads = config.getInt(
                "MultithreadedMobPathfindingThreads",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)),
                1,
                16,
                "Shared worker count for mob path searches and all enabled immutable mob-decision planners. Requires restart."
        );
        multithreadedMobPathfindingQueueSize = config.getInt(
                "MultithreadedMobPathfindingQueueSize",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                256,
                16,
                8192,
                "Bounded shared pending path/decision queue. Full queue defers new searches until a later tick. Requires restart."
        );
        multithreadedMobPathfindingMaxSubmissionsPerTick = config.getInt(
                "MultithreadedMobPathfindingMaxSubmissionsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                8,
                1,
                128,
                "Main-thread snapshot admission budget per tick. Extra requests wait and retry next tick, preventing mob swarms from causing snapshot spikes."
        );
        multithreadedMobPathfindingMaxSubmissionsPerDimensionPerTick = config.getInt(
                "MultithreadedMobPathfindingMaxSubmissionsPerDimensionPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                4,
                1,
                128,
                "Per-dimension path snapshot budget. Keeps one busy dimension from starving other dimensions; does not thread world ticks."
        );
        multithreadedMobPathfindingMaxSnapshotBlocks = config.getInt(
                "MultithreadedMobPathfindingMaxSnapshotBlocks",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                131072,
                4096,
                1048576,
                "Largest immutable collision snapshot accepted. Larger searches fall back to vanilla pathfinding."
        );
        multithreadedMobPathfindingMaxVisitedNodes = config.getInt(
                "MultithreadedMobPathfindingMaxVisitedNodes",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                16384,
                512,
                262144,
                "Per-search A* node budget. Bounds CPU and memory use from pathological targets."
        );
        multithreadedMobPathfindingNoPathBackoffTicks = config.getInt(
                "MultithreadedMobPathfindingNoPathBackoffTicks",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                40,
                0,
                1200,
                "Delay before retrying the same unreachable target. Zero disables backoff."
        );

        Property decisionPlanning = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableMultithreadedMobDecisionPlanning",
                true,
                "Run selected pure mob-decision searches from immutable snapshots. Current implementation covers "
                        + "Quackling fishing-spot selection. Entity and world mutations stay on the server thread. "
                        + "Uses the pathfinding worker sizing/queue settings. Requires restart."
        );
        decisionPlanning.setRequiresMcRestart(true);
        multithreadedMobDecisionPlanningEnabled = decisionPlanning.getBoolean(true);
        multithreadedMobDecisionPlanningMaxSubmissionsPerTick = config.getInt(
                "MultithreadedMobDecisionPlanningMaxSubmissionsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                4,
                1,
                64,
                "Main-thread snapshot admission budget for pure mob-decision searches. Requires restart."
        );
        multithreadedMobDecisionPlanningMaxSubmissionsPerDimensionPerTick = config.getInt(
                "MultithreadedMobDecisionPlanningMaxSubmissionsPerDimensionPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                2,
                1,
                64,
                "Per-dimension pure decision snapshot budget. Keeps one busy dimension from starving others. Requires restart."
        );

        Property sootTargetPlanning = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableMultithreadedSootTargetPlanning",
                true,
                "Run Soot item and inventory target selection from immutable candidate snapshots. "
                        + "World/entity/inventory access and all item transfers remain on the server thread. "
                        + "Requires restart."
        );
        sootTargetPlanning.setRequiresMcRestart(true);
        multithreadedSootTargetPlanningEnabled = sootTargetPlanning.getBoolean(true);
        multithreadedSootTargetPlanningMaxSubmissionsPerTick = config.getInt(
                "MultithreadedSootTargetPlanningMaxSubmissionsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                8,
                1,
                128,
                "Main-thread Soot target snapshot admission budget per tick. Extra requests retry later."
        );
        multithreadedSootTargetPlanningMaxSubmissionsPerDimensionPerTick = config.getInt(
                "MultithreadedSootTargetPlanningMaxSubmissionsPerDimensionPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                4,
                1,
                128,
                "Per-dimension Soot target snapshot budget. Keeps one busy dimension from starving others."
        );
        multithreadedSootTargetPlanningMaxCandidates = config.getInt(
                "MultithreadedSootTargetPlanningMaxCandidates",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                256,
                16,
                4096,
                "Maximum Soot item/inventory candidates copied into one immutable worker snapshot. "
                        + "The nearest candidates are retained exactly; this bounds allocation in item-dense areas."
        );

        Property invasionDensityPlanning = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableMultithreadedInvasionDensityPlanning",
                true,
                "Run Invasion mob-density aggregation from immutable coordinate snapshots. "
                        + "World/entity reads and scaffold, path, spawn, and AI mutations remain on the server thread. "
                        + "Requires restart."
        );
        invasionDensityPlanning.setRequiresMcRestart(true);
        multithreadedInvasionDensityPlanningEnabled = invasionDensityPlanning.getBoolean(true);
        multithreadedInvasionDensityPlanningMaxSubmissionsPerTick = config.getInt(
                "MultithreadedInvasionDensityPlanningMaxSubmissionsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                2,
                1,
                16,
                "Main-thread Invasion mob-density snapshot admission budget per tick."
        );
        multithreadedInvasionDensityPlanningMaxSubmissionsPerDimensionPerTick = config.getInt(
                "MultithreadedInvasionDensityPlanningMaxSubmissionsPerDimensionPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                1,
                1,
                16,
                "Per-dimension Invasion mob-density snapshot budget."
        );
        multithreadedInvasionDensityPlanningMaxMobs = config.getInt(
                "MultithreadedInvasionDensityPlanningMaxMobs",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                2048,
                64,
                16384,
                "Maximum Invasion mob coordinates copied into one immutable density snapshot. "
                        + "This bounds allocation during pathological invasions."
        );

        Property mobTargetSelection = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableMultithreadedMobTargetSelection",
                true,
                "Run vanilla and compatible Invasion nearest-target distance selection on immutable entity snapshots. "
                        + "Entity selectors, visibility, target assignment, and all AI state remain on the server thread. "
                        + "Requires restart."
        );
        mobTargetSelection.setRequiresMcRestart(true);
        multithreadedMobTargetSelectionEnabled = mobTargetSelection.getBoolean(true);
        multithreadedMobTargetSelectionMaxSubmissionsPerTick = config.getInt(
                "MultithreadedMobTargetSelectionMaxSubmissionsPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                8,
                1,
                128,
                "Main-thread nearest-target snapshot admission budget per tick. Extra searches retry later."
        );
        multithreadedMobTargetSelectionMaxSubmissionsPerDimensionPerTick = config.getInt(
                "MultithreadedMobTargetSelectionMaxSubmissionsPerDimensionPerTick",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                4,
                1,
                128,
                "Per-dimension nearest-target snapshot budget. Keeps one busy dimension from starving others."
        );
        multithreadedMobTargetSelectionMaxCandidates = config.getInt(
                "MultithreadedMobTargetSelectionMaxCandidates",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                256,
                16,
                4096,
                "Maximum nearest-target candidates copied into one immutable snapshot. The nearest candidates are retained."
        );

        Property persistentChunkCache = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnablePersistentChunkCache",
                true,
                "Use one direct lookup of Forge's authoritative persistent-chunk view. "
                        + "Avoids a redundant world cache and periodic refresh. Requires restart."
        );
        persistentChunkCache.setRequiresMcRestart(true);
        persistentChunkCacheEnabled = persistentChunkCache.getBoolean(true);

        Property fastDimensionManagerLookups = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableFastDimensionManagerLookups",
                true,
                "Cache loaded DimensionManager worlds and the loaded-dimension ID snapshot using primitive FastUtil collections. "
                        + "The cache is updated by every setWorld call, so dynamically registered/unloaded dimensions remain visible. Requires restart."
        );
        fastDimensionManagerLookups.setRequiresMcRestart(true);
        fastDimensionManagerLookupsEnabled = fastDimensionManagerLookups.getBoolean(true);

        Property fastUuidConstructors = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableFastUuidConstructors",
                true,
                "Use ThreadLocalRandom for vanilla Entity and AttributeModifier UUID construction. This preserves UUID v4/variant bits "
                        + "but is not a cryptographic UUID source; entity and attribute UUIDs are not authentication tokens. Requires restart."
        );
        fastUuidConstructors.setRequiresMcRestart(true);
        fastUuidConstructorsEnabled = fastUuidConstructors.getBoolean(true);

        Property fastUuidStringFormatting = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableFastUuidStringFormatting",
                true,
                "Use allocation-reduced canonical UUID formatting for hot optional-mod paths such as Ars Magica 2. "
                        + "UUID contents and String map/NBT/network formats remain unchanged. Requires restart."
        );
        fastUuidStringFormatting.setRequiresMcRestart(true);
        fastUuidStringFormattingEnabled = fastUuidStringFormatting.getBoolean(true);

        Property fastMathApproximations = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableFastMathApproximations",
                true,
                "Replace selected vanilla server entity/AI Math.atan and Math.atan2 calls with FastCraft-style finite-value polynomial approximations. "
                        + "NaN, infinity, and signed-zero edge cases retain exact Math behavior. Requires restart."
        );
        fastMathApproximations.setRequiresMcRestart(true);
        fastMathApproximationsEnabled = fastMathApproximations.getBoolean(true);

        Property adaptiveServerTickLoop = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableAdaptiveServerTickLoop",
                true,
                "Limit vanilla's post-stall catch-up burst while preserving the normal MinecraftServer tick method and all Forge/RiftFlux tick hooks. "
                        + "This changes how quickly simulation time catches up after a long stall. Requires restart."
        );
        adaptiveServerTickLoop.setRequiresMcRestart(true);
        adaptiveServerTickLoopEnabled = adaptiveServerTickLoop.getBoolean(true);
        adaptiveServerTickLoopCatchUpMilliseconds = config.getInt(
                "AdaptiveServerTickLoopCatchUpMilliseconds",
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                250,
                50,
                2000,
                "Maximum accumulated catch-up budget after vanilla detects a multi-second stall. 50 runs one tick at a time; "
                        + "larger values recover more simulation time but create larger CPU bursts. Requires restart."
        );
        Property isModLoadedCachingTransformer = config.get(
                SERVERSIDE_OPTIMIZATIONS_CATEGORY,
                "EnableIsModLoadedCachingTransformer",
                false,
                "Rewrite literal Loader.isModLoaded calls from every mod to RiftFlux's post-load cache. "
                        + "Calls with dynamic mod IDs remain unchanged. Runtime mod disabling clears the cache. Requires restart."
        );
        isModLoadedCachingTransformer.setRequiresMcRestart(true);
        enableIsModLoadedCachingTransformer = isModLoadedCachingTransformer.getBoolean(false);
    }

    /** Registers every integrated Invasion setting in riftflux.cfg, even when the module is disabled. */
    private static void registerInvasionConfigSchema() {
        final String category = "invasion";

        invasionIncrementalSpawnPointPreparation = config.getBoolean(
                "IncrementalSpawnPointPreparation", category, true,
                "Prepare Nexus invasion spawn points gradually while inactive. False restores the original full synchronous scan when an invasion starts.");
        invasionVoidWyrmContactScanIntervalTicks = config.getInt(
                "VoidWyrmContactScanIntervalTicks", category, 2, 1, 20,
                "Server ticks between Void Wyrm segment contact queries. Lower values preserve more immediate collision checks; 2 reduces repeated spatial-query cost.");
        invasionFinalWaveEnabled = config.getBoolean(
                "final-wave-enabled", category, true,
                "End Nexus invasions by spawning the Destroyer on the configured final wave. False preserves endless original Invasion behavior.");
        invasionFinalWaveNumber = config.getInt(
                "final-wave-number", category, 20, 1, Integer.MAX_VALUE,
                "Wave that becomes the repeating Destroyer wave. Normal invasions end when it dies; wish-item invasions continue past it.");
        invasionVoidWyrmWaveNumber = config.getInt(
                "void-god-final-wave-number", category, 100, 1, Integer.MAX_VALUE,
                "Final wave for wish-item invasions. The Void God of the Cosmic Wish spawns on this wave and its death ends the invasion.");
        invasionVoidWyrmHealth = config.getFloat(
                "void-god-health", category, 2000.0F, 1.0F, 1000000.0F,
                "Maximum health of the Void God of the Cosmic Wish and its shared multipart health pool.");
        invasionVoidWyrmActivationItem = config.getString(
                "void-god-activation-item", category, "legendgear:magicRing@10",
                "Item consumed by the Rift Nexus to start a wave-1 invasion that may continue past the Destroyer to the Void God. Syntax: modid:item or modid:item@metadata. Default is LegendGear's Wish Ring.");
        invasionVoidWyrmDrops = config.getStringList(
                "void-god-drops", category, new String[]{"riftflux:wish_upon_the_void|100"},
                "Void God drop table. Syntax: modid:item[@metadata][*count]|chance. Chance accepts 1.0 or 100 for guaranteed, 0.25 or 25 for 25 percent.");
        invasionVoidSpitIgnoresOwnerPets = config.getBoolean(
                "void-spit-ignore-shooter-owned-pets", category, true,
                "Prevent Void Spit fired by Wish Upon the Void from targeting or damaging pets owned by the player who fired it.");
        invasionVoidSpitIgnoresAllOwnedPets = config.getBoolean(
                "void-spit-ignore-all-owned-pets", category, true,
                "Prevent Void Spit fired by Wish Upon the Void from targeting or damaging any player-owned pet, regardless of owner.");
        invasionVoidSpitPetProtectionBlacklist = sanitizeSimpleStringList(config.getStringList(
                "void-spit-pet-protection-blacklist", category, new String[0],
                "Registered entity IDs excluded from Void Spit owned-pet protection. Blacklist wins, so matching pets may be attacked."));
        invasionVoidSpitPetProtectionWhitelist = sanitizeSimpleStringList(config.getStringList(
                "void-spit-pet-protection-whitelist", category, new String[0],
                "Registered entity IDs eligible for Void Spit owned-pet protection. Empty allows every owned-pet type not blacklisted."));
        invasionEndsWhenNoPlayersAlive = config.getBoolean(
                "end-when-no-players-alive", category, true,
                "End the invasion and despawn its mobs when no living players remain in the Nexus combat area. False preserves the invasion through player death or leaving the area.");
        invasionActivationDimensionWhitelist = ConfigResolver.parseIntegerList(config.getStringList(
                "activation-dimension-whitelist", category, new String[0],
                "Dimension IDs where a Rift Nexus may activate. Empty allows every dimension unless blacklisted."));
        invasionActivationDimensionBlacklist = ConfigResolver.parseIntegerList(config.getStringList(
                "activation-dimension-blacklist", category, new String[0],
                "Dimension IDs where a Rift Nexus may never activate. Blacklist takes precedence over activation-dimension-whitelist."));
        invasionAdditionalMobSpawns = config.getStringList(
                "additional-mob-spawns", category, new String[0],
                "Additional registered mobs independently rolled whenever an Invasion mob spawns. "
                        + "Format: entity-id|chance|min-max. Chance accepts 0.05 or 5 for 5 percent. "
                        + "Example: Zombie|25|1-2. Spawned mobs persist and are linked to this invasion's cleanup.");
        invasionNexusHealth = config.getInt(
                "rift-nexus-health", category, 100, 1, 32767,
                "Maximum health of the Rift Nexus in invasion and continuous modes.");
        invasionDespawnMobsWhenNexusDestroyed = config.getBoolean(
                "despawn-mobs-when-nexus-destroyed", category, false,
                "Despawn Nexus-bound Invasion mobs, configured additional mobs, and the final-wave boss when the Rift Nexus is destroyed.");
        invasionVoidSchismDurability = config.getInt(
                "void-schism-durability", category, 1561, 0, Integer.MAX_VALUE,
                "Durability of Void Schism. Set to 0 to make it unbreakable.");
        invasionVoidSchismDamage = config.getFloat(
                "void-schism-damage", category, 7.0F, 0.0F, 1000.0F,
                "Attack damage modifier applied while holding Void Schism.");
        invasionFluxFissionDurability = config.getInt(
                "flux-fission-durability", category, 384, 0, Integer.MAX_VALUE,
                "Durability of Flux Fission. Set to 0 to make it unbreakable.");
        invasionFluxFissionDamage = config.getFloat(
                "flux-fission-damage", category, 2.0F, 0.0F, 1000.0F,
                "Base damage of each arrow fired by Flux Fission before enchantments and bow effects.");
        invasionFluxFissionOverloadedDamage = config.getFloat(
                "flux-fission-overloaded-damage", category, 5.5F, 0.0F, 1000.0F,
                "Base damage of each overloaded Flux Fission arrow before enchantments and the selected bow effect.");
        invasionFluxFissionArrowCount = config.getInt(
                "flux-fission-arrow-count", category, 4, 1, 32,
                "Normal number of arrows in each Flux Fission volley.");
        invasionFluxFissionBonusArrowCount = config.getInt(
                "flux-fission-bonus-arrow-count", category, 5, 1, 32,
                "Number of arrows fired when Flux Fission's bonus-arrow chance succeeds.");
        invasionFluxFissionBonusArrowChance = config.getFloat(
                "flux-fission-bonus-arrow-chance", category, 10.0F, 0.0F, 100.0F,
                "Percent chance for a Flux Fission volley to use the bonus arrow count.");
        invasionFluxFissionSpecialChargeTicks = config.getInt(
                "flux-fission-special-shot-charge-ticks", category, 60, 1, 72000,
                "Draw time required for Flux Fission's red special shot. 20 ticks equals one second.");
        invasionFluxFissionSpecialArrowCost = config.getInt(
                "flux-fission-special-shot-arrow-cost", category, 3, 0, 64,
                "Arrows consumed by each Flux Fission special shot. Creative mode and an applied Infinity enchantment consume none unless special shots ignore enchantments.");
        invasionFluxFissionSpecialIgnoresEnchantments = config.getBoolean(
                "flux-fission-special-shot-ignores-enchantments", category, false,
                "Make Flux Fission special shots ignore Power, Punch, Flame, and Infinity enchantments.");
        invasionFluxFissionBlazingEffectChance = config.getFloat(
                "flux-fission-blazing-effect-chance", category, 50.0F, 0.0F, 100.0F,
                "Relative chance weight for an overloaded volley to use the Blazing Bow effect.");
        invasionFluxFissionEnderEffectChance = config.getFloat(
                "flux-fission-ender-effect-chance", category, 15.0F, 0.0F, 100.0F,
                "Relative chance weight for an overloaded volley to use the Ender Bow effect.");
        invasionFluxFissionFrostbiteEffectChance = config.getFloat(
                "flux-fission-frostbite-effect-chance", category, 30.0F, 0.0F, 100.0F,
                "Relative chance weight for an overloaded volley to use the Frostbite Bow effect.");
        invasionFluxFissionCrystalEffectChance = config.getFloat(
                "flux-fission-crystal-effect-chance", category, 5.0F, 0.0F, 100.0F,
                "Relative chance weight for an overloaded volley to use the Crystal Bow effect. Weights are normalized when their total is not 100.");
        invasionAllMobsCanDamageNexus = config.getBoolean(
                "all-invasion-mobs-can-damage-nexus", category, true,
                "Allow every Nexus-bound Invasion mob to damage the Rift Nexus on contact, including mobs that cannot mine blocks.");
        invasionRiftFluxGeneratingWaves = config.getStringList(
                "rift-flux-generating-waves", category, new String[]{"6+"},
                "Nexus invasion waves that generate Rift Flux. Entries may be a wave (8), inclusive range (6-10), open range (6+), or * for every wave.");
        invasionDemonEyeStartWave = config.getInt(
                "demon-eye-start-wave", category, 8, 0, Integer.MAX_VALUE,
                "First Nexus invasion wave that spawns Demon Eyes. Set to 0 to disable them.");
        invasionDemonEyeNexusDamage = config.getInt(
                "demon-eye-nexus-damage", category, 2, 0, 100,
                "Rift Nexus HP removed when an invasion Demon Eye completes its dive-bomb attack.");
        invasionDemonEyeT1Health = config.getFloat(
                "demon-eye-t1-health", category, demonEyeHealth, 1.0F, 1000000.0F,
                "Demon Eye T1 maximum health. Defaults to the original Demon Eye's configured base health.");
        invasionDemonEyeT1RarityWeight = config.getFloat(
                "demon-eye-t1-rarity-weight", category, 1.0F, 0.0F, 100000.0F,
                "Relative wave-pool weight for Demon Eye T1. Zero prevents it from being selected.");
        invasionDemonEyeT1DropEntries = config.getStringList(
                "demon-eye-t1-drop-entries", category, new String[]{
                        "riftflux:lens*1|23",
                        "riftflux:black_lens*1|1"
                },
                "Independent Demon Eye T1 drops. Format: modid:item[@meta][*min-max]|chance. Chance accepts 0.05 or 5 for 5 percent.");
        invasionDemonEyeT2StartWave = config.getInt(
                "demon-eye-t2-start-wave", category, 12, 0, Integer.MAX_VALUE,
                "First Nexus invasion wave that may spawn Void Eye T2. Set to 0 to disable it.");
        invasionDemonEyeT2NexusDamage = config.getInt(
                "demon-eye-t2-nexus-damage", category, 4, 0, 100,
                "Rift Nexus HP removed when Void Eye T2 completes its dive-bomb attack.");
        invasionDemonEyeT2Health = config.getFloat(
                "demon-eye-t2-health", category, demonEyeHealth * 2.0F, 1.0F, 1000000.0F,
                "Void Eye T2 maximum health. Defaults to twice the original Demon Eye's configured base health.");
        invasionDemonEyeT2RarityWeight = config.getFloat(
                "demon-eye-t2-rarity-weight", category, 0.5F, 0.0F, 100000.0F,
                "Relative wave-pool weight for Void Eye T2. Zero prevents it from being selected.");
        invasionDemonEyeT2DropEntries = config.getStringList(
                "demon-eye-t2-drop-entries", category, new String[]{
                        "riftflux:riftFlux*1|100",
                        "riftflux:lens*1|23",
                        "riftflux:black_lens*1|1"
                },
                "Independent Void Eye T2 drops. Rift Flux is guaranteed by default. Format: modid:item[@meta][*min-max]|chance.");
        invasionSmallRemnantDropWhitelist = config.getStringList(
                "small-remnant-drop-whitelist", category, new String[0],
                "Invasion mobs allowed to drop Small Remnants. Empty allows every invasion mob unless blacklisted. "
                        + "Match registry ID, class name, species, or tiered internal name such as IMZombie-T2.");
        invasionSmallRemnantDropBlacklist = config.getStringList(
                "small-remnant-drop-blacklist", category, new String[0],
                "Invasion mobs forbidden from dropping Small Remnants. Blacklist takes precedence over whitelist. Natural night variants are controlled separately.");
        config.get(category, "enable-log-file", false, "Write Invasion diagnostic messages to logs/invasion_log.log.");
        config.get(category, "mobs-drop-small-remnants", true, "Allow Invasion mobs to drop Small Remnants.");
        config.get(category, "destructed-blocks-drop", true, "Allow blocks destroyed by Invasion mobs to drop items.");
        config.get(category, "craft-items-enabled", true, "Enable Invasion crafting and smelting recipes.");
        config.get(category, "debug", false, "Enable unfinished Invasion debug content.");
        config.get(category, "guiID-Nexus", 76, "GUI ID used by the Nexus container.");
        config.get(category, "min-days-to-attack", 2, "Minimum delay in days between continuous-mode attacks.");
        config.get(category, "max-days-to-attack", 3, "Maximum delay in days between continuous-mode attacks.");
        config.get(category, "night-spawns-enabled", true, "Allow Invasion mobs to spawn naturally. Their weight, group size, biomes, events, and moon phases are set by the invasion:night_mobs row in the RiftFlux natural mob spawn whitelist.");
        config.get(category, "night-mob-sight-range", 20, "Natural Invasion mob sight range.");
        config.get(category, "night-mob-sense-range", 12, "Natural Invasion mob through-wall sense range.");
        invasionNightMobsBurnInDay = config.getBoolean(
                "night-mobs-burn-in-day", category, true,
                "Make the separate natural night-spawn Invasion mobs burn in direct daylight.");
        invasionNightMobsDropSmallRemnants = config.getBoolean(
                "night-mobs-drop-small-remnants", category, false,
                "Allow the separate natural night-spawn variants to drop Small Remnants.");
        invasionNightMobsCanMineBlocks = config.getBoolean(
                "night-mobs-can-mine-blocks", category, false,
                "Allow natural night-spawn variants to mine blocks with their terrain-digging AI.");
        invasionNightMobsCanDirectlyDestroyBlocks = config.getBoolean(
                "night-mobs-can-directly-destroy-blocks", category, false,
                "Allow natural night-spawn variants such as Throwers to smash blocks directly.");
        invasionNightMobSelfExplosionsCanDestroyBlocks = config.getBoolean(
                "night-mob-self-explosions-can-destroy-blocks", category, false,
                "Allow explosions produced by natural night-spawn mobs themselves, such as Creepers, to destroy blocks.");
        invasionNightMobThrownExplosionsCanDestroyBlocks = config.getBoolean(
                "night-mob-thrown-explosions-can-destroy-blocks", category, false,
                "Allow explosive projectiles thrown by natural night-spawn mobs, including Boulders and TNT, to destroy blocks.");
        invasionBlockDestructionBlacklist = config.getStringList(
                "block-destruction-blacklist", category,
                new String[]{"riftflux:backpack", "betterstorage:backpack"},
                "Blocks no Invasion mob may mine, replace, or destroy with explosions. Use modid:block.");

        String[] mobNames = new String[]{
                "IMCreeper-T1", "IMVulture-T1", "IMImp-T1", "IMPigManEngineer-T1", "IMSkeleton-T1",
                "IMSpider-T1-Spider", "IMSpider-T1-Baby-Spider", "IMSpider-T2-Jumping-Spider",
                "IMSpider-T2-Mother-Spider", "IMThrower-T1", "IMThrower-T2", "IMZombie-T1",
                "IMZombie-T2", "IMZombie-T3", "IMZombiePigman-T1", "IMZombiePigman-T2", "IMZombiePigman-T3"
        };
        int[] mobHealth = new int[]{40, 40, 40, 40, 40, 36, 6, 36, 46, 100, 140, 40, 60, 130, 40, 60, 130};
        for (int i = 0; i < mobNames.length; i++) {
            config.get(category, mobNames[i] + "-invasionSpawn-health", mobHealth[i],
                    "Health for this mob when spawned by a Nexus invasion.");
            config.get(category, mobNames[i] + "-nightSpawn-health", mobHealth[i],
                    "Health for this mob when spawned naturally at night.");
        }
        String[] spawnPatterns = new String[]{
                "zombie_t1_any", "zombie_t2_any_basic", "zombie_t2_plain", "zombie_t2_tar",
                "none", "zombie_t3_any", "zombiePigman_t1_any", "zombiePigman_t2_any",
                "zombiePigman_t3_any", "spider_t1_any", "spider_t2_any", "pigengy_t1_any",
                "skeleton_t1_any", "thrower_t1", "thrower_t2", "creeper_t1_basic", "imp_t1"
        };
        double[] spawnWeights = new double[]{0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D,
                0.0D, 0.45D, 0.3D, 0.0D, 0.65D, 0.0D, 0.0D, 0.0D, 0.0D};
        for (int i = 0; i < spawnPatterns.length; i++) {
            int slot = i + 1;
            config.get(category, "nm-spawnpool1-slot" + slot, spawnPatterns[i],
                    "Mob pattern for natural Invasion spawn-pool slot " + slot + ".");
            config.get(category, "nm-spawnpool1-slot" + slot + "-weight", spawnWeights[i],
                    "Selection weight for natural Invasion spawn-pool slot " + slot + ".");
        }
    }

    public static boolean doesInvasionWaveGenerateRiftFlux(int wave) {
        if (wave < 1) {
            return false;
        }
        if (invasionRiftFluxGeneratingWaves == null || invasionRiftFluxGeneratingWaves.length == 0) {
            return true;
        }
        boolean hasEntry = false;
        for (String rawEntry : invasionRiftFluxGeneratingWaves) {
            if (rawEntry == null) {
                continue;
            }
            String entry = rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }
            hasEntry = true;
            if ("*".equals(entry)) {
                return true;
            }
            try {
                if (entry.endsWith("+")) {
                    int minimum = Integer.parseInt(entry.substring(0, entry.length() - 1).trim());
                    if (wave >= minimum) {
                        return true;
                    }
                } else {
                    int separator = entry.indexOf('-');
                    if (separator > 0) {
                        int minimum = Integer.parseInt(entry.substring(0, separator).trim());
                        int maximum = Integer.parseInt(entry.substring(separator + 1).trim());
                        if (wave >= Math.min(minimum, maximum) && wave <= Math.max(minimum, maximum)) {
                            return true;
                        }
                    } else if (wave == Integer.parseInt(entry)) {
                        return true;
                    }
                }
            } catch (NumberFormatException ignored) {
                // Ignore malformed entries without disabling valid wave definitions.
            }
        }
        return !hasEntry;
    }

    public static boolean isInvasionActivationDimensionAllowed(int dimensionId) {
        if (containsInt(invasionActivationDimensionBlacklist, dimensionId)) {
            return false;
        }
        return invasionActivationDimensionWhitelist == null
                || invasionActivationDimensionWhitelist.length == 0
                || containsInt(invasionActivationDimensionWhitelist, dimensionId);
    }

    /** Registers Gravestone properties during RiftFlux's primary config pass so comments are always serialized. */
    private static void registerGravestoneConfigSchema() {
        final String category = "gravestone";
        curseSpawnerSpeedMultiplier = config.getFloat("CurseSpawnerSpeedMultiplier", category, 1.5F, 1.0F, 10.0F,
                "Speeds up active mob spawner countdowns within 16 blocks of a cursed player. Does not stack or bypass spawner limits. 1.0 disables the boost.");
        curseHostileMobCapBonus = config.getInt("CurseHostileMobCapBonus", category, 40, 0, 1000,
                "Extra natural hostile mob capacity per cursed player spawn area. Requires MobSpawnPerPlayerCap. Players grouped into one area share one bonus. 0 disables it.");
        curseBlackFog = config.getBoolean("CurseBlackFog", category, true,
                "Shows black fog around the local player while cursed. Mist, blindness, and submerged fog keep their own rendering.");
        curseFogDistance = config.getInt("CurseFogDistance", category, 14, 2, 128,
                "Distance in blocks at which Curse fog becomes opaque. Lower values make it thicker. Requires CurseBlackFog.");

        config.get(category, "GenerateCatacombs", true, "Enable or disable catacombs generation.");
        config.get(category, "MaximumCatacombsGenerationHeight", 75, "Maximum ground height at which catacombs are allowed to generate.");
        config.get(category, "CatacombsDimensionWhitelist", new String[]{"0|0.033"}, "Dimensions where catacombs may generate, with a percent chance per newly generated chunk. Format: dimensionId|percent. Example: 0|0.033 is dimension 0 at 0.033% (about 1 chance roll per 3,030 chunks). Empty disables catacombs generation.");
        config.get(category, "CatacombsBiomeWhitelist", new String[0], "Biomes where catacombs may generate, with a percent chance per newly generated chunk. Format: biomeSelector|percent. Selectors may be biome IDs, exact names, name:<name>, or dictionary types such as type:FOREST. A matching biome chance overrides the dimension chance; first match wins. Empty allows every non-blacklisted biome using its dimension chance.");
        config.get(category, "CatacombsBiomeBlacklist", new String[0], "Biomes where catacombs must never generate. Uses biome IDs, exact names, name:<name>, or dictionary types such as type:WATER. Blacklist always takes precedence over both whitelists.");
        config.get(category, "GenerateCatacombsGraveyard", true, "Enable or disable catacombs graveyard generation.");
        config.get(category, "GenerateEyeboneInGraveyards", true, "Add exactly one Chester Eyebone to a random courtyard grave outside each generated catacombs. Requires the Chester module.");
        config.get(category, "GenerateEyeboneInCatacombsGrave", true, "Add exactly one Chester Eyebone to a random underground grave across all levels of each generated catacombs. Requires the Chester module.");
        config.get(category, "GenerateEyeboneChestInLowestCatacombs", true, "Add one Eyebone to a randomly selected existing loot chest on the lowest catacombs level. Requires the Chester module.");
        config.get(category, "GenerateEyeboneChestInRandomCatacombsLayer", true, "Add one Eyebone to an existing loot chest on a randomly selected catacombs level. Requires the Chester module.");
        config.get(category, "GenerateGravesInMushroomBiomes", false, "Enable or disable world-generated graves in Mushroom biomes.");
        config.get(category, "GenerateMemorials", false, "Enable or disable memorial generation.");
        config.get(category, "GenerateSingleGraves", false, "Enable or disable single-grave generation during world generation.");
        config.get(category, "GenerateCemeteries", false, "Enable or disable cemetery generation in villages.");
        config.get(category, "GenerateVillageMemorials", false, "Enable or disable memorial generation in villages.");
        config.get(category, "GenerateUndertaker", true, "Enable or disable undertaker house generation in villages.");
        config.get(category, "undertakerId", 385, "Villager profession ID used by the undertaker.");
        config.get(category, "GeneratePilesOfBones", false, "Enable or disable piles of bones in catacombs. Disable to improve performance.");
        config.get(category, "PileOfBonesDrops", "0-3", "Number of bones dropped when a pile of bones is broken. Use a range such as 0-3, or one number for a fixed amount.");
        config.get(category, "CatacombsMinRoomsCountAt1Level", 30, "Minimum room count on catacombs level 1.");
        config.get(category, "CatacombsMaxRoomsCountAt1Level", 60, "Maximum room count on catacombs level 1.");
        config.get(category, "CatacombsMinRoomsCountAt2Level", 60, "Minimum room count on catacombs level 2.");
        config.get(category, "CatacombsMaxRoomsCountAt2Level", 120, "Maximum room count on catacombs level 2.");
        config.get(category, "CatacombsMinRoomsCountAt3Level", 90, "Minimum room count on catacombs level 3.");
        config.get(category, "CatacombsMaxRoomsCountAt3Level", 180, "Maximum room count on catacombs level 3.");
        config.get(category, "CatacombsMinRoomsCountAt4Level", 160, "Minimum room count on catacombs level 4.");
        config.get(category, "CatacombsMaxRoomsCountAt4Level", 320, "Maximum room count on catacombs level 4.");
        config.get(category, "ChiselDurability", 50, "Maximum durability of the built-in RiftFlux chisel. Crafting consumes 1 durability, editing gravestone text consumes 2, and editing memorial text consumes 5. Minimum: 1.", 1, Integer.MAX_VALUE);
        config.get(category, "ChiselItems", new String[]{"riftflux:Chisel"}, "Items accepted as chisels in all Gravestone crafting recipes. Use modid:item or modid:item:metadata. Remove riftflux:Chisel to disable the built-in chisel in recipes.");

        config.get(category, "CanPlaceGravesEveryWhere", true, "Allows gravestones to be placed on any type of surface.");
        config.get(category, "DeathGravesReplaceFoliage", true, "Allow death graves to replace foliage such as tall grass and Wheatfield barley when the block marks itself replaceable. Does not affect manual placement or world generation.");
        config.getInt("DeathGraveSearchRadius", category, 7, 0, gravestone.config.GraveStoneConfig.MAX_DEATH_GRAVE_SEARCH_RADIUS,
                "Horizontal search radius in blocks for death graves. Each layer searches a square centered on the death position. 0 searches only the death column.");
        config.getInt("DeathGraveSearchDepth", category, 7, 0, 64,
                "Local vertical search distance in blocks for death graves. Search this many layers down first, then the same distance up, before trying fallback placement.");
        config.get(category, "WaterlogGravestones", true, "Allow gravestones to be liquid-logged with water, lava, Hotspring Water, and modded Forge fluids. Requires restart.");
        config.get(category, "EnablePlayerDeathGraves", true, "Enable this module's player-death graves and inventory capture. Disable when another grave mod handles player deaths; all other Gravestone content remains enabled.");
        config.get(category, "EnableXaeroMinimapGraveWaypoints", true, "Make Xaero's Minimap death waypoint use the exact location where the player's gravestone was placed. Disable to retain Xaero's normal death-location waypoint behavior.");
        config.get(category, "KeepArmorOnDeath", false, "Keep equipped vanilla armour on the player after death instead of storing it in the grave or dropping it. No copies are created.");
        config.get(category, "KeepHotbarOnDeath", false, "Keep all nine hotbar slots on the player after death instead of storing them in the grave or dropping them. No copies are created.");
        config.get(category, "KeepItemsOnDeathWhitelist", new String[0], "Registry names of items that stay with the player after death, regardless of whether they are in the main inventory, hotbar, armour, a Baubles slot, or a Traveller's Gear slot. Use modid:item or modid:item:metadata. Empty disables this rule. Compatibility blacklists still take precedence.");
        config.get(category, "KeepBaublesOnDeath", true, "Keep allowed equipped Baubles items on the player after death instead of storing them in the grave or dropping them. This controls satchel, rucksack, and pouch carrier items too; their stored contents are controlled separately by the three carrier-content settings. Blacklists take precedence over all keep rules.");
        config.get(category, "KeepBaubleSlotWhitelist", new String[0], "Baubles Expanded slot types or numeric slot indexes whose items may stay with the player after death. Examples: ring, amulet, head, or slot:4. Empty means all slots unless blacklisted.");
        config.get(category, "KeepBaubleSlotBlacklist", new String[]{"chester_staff"}, "Baubles Expanded slot types or numeric slot indexes whose items must not be kept by KeepBaublesOnDeath. Blacklist takes precedence over the Baubles slot whitelist. Chester's staff slot is blacklisted by default.");
        config.get(category, "KeepSatchelContentsOnDeath", false, "Keep items stored inside equipped RiftFlux satchels when the player dies. If false, contents leave the satchel and follow normal grave or drop handling; KeepBaublesOnDeath independently controls whether the satchel itself stays equipped. Works regardless of its configured Baubles slot type.");
        config.get(category, "KeepRucksackContentsOnDeath", false, "Keep items stored inside equipped RiftFlux rucksacks when the player dies. If false, contents leave the rucksack and follow normal grave or drop handling; KeepBaublesOnDeath independently controls whether the rucksack itself stays equipped. Works regardless of its configured Baubles slot type.");
        config.get(category, "KeepPouchContentsOnDeath", false, "Keep items stored inside equipped RiftFlux pouches when the player dies. If false, contents leave every equipped pouch and follow normal grave or drop handling; KeepBaublesOnDeath independently controls whether the pouches themselves stay equipped. Works regardless of their configured Baubles slot type.");
        config.get(category, "KeepTravellersGearOnDeath", true, "Keep equipped Traveller's Gear items on the player after death instead of storing them in the grave or dropping them. When both Traveller's Gear item lists are empty, every equipped item is kept. The blacklist always takes precedence over all keep-item whitelists.");
        config.get(category, "KeepTravellersGearItemWhitelist", new String[0], "Registry names of equipped Traveller's Gear items that may stay with the player after death. Use modid:item or modid:item:metadata. Empty allows every equipped Traveller's Gear item unless blacklisted.");
        config.get(category, "KeepTravellersGearItemBlacklist", new String[0], "Registry names of equipped Traveller's Gear items that must not stay with the player after death. Use modid:item or modid:item:metadata. Blacklist takes precedence over the Traveller's Gear whitelist and KeepItemsOnDeathWhitelist. Empty blocks no items.");
        config.get(category, "GeneratePlayerGraves", true, "Enable or disable grave generation when players die.");
        config.get(category, "GenerateVillagerGraves", false, "Enable or disable grave generation when villagers die.");
        config.get(category, "GeneratePetGraves", true, "Enable or disable grave generation when pets such as dogs, cats, and horses die.");
        config.get(category, "GhostPetRevivalChance", 33.0D, "Chance in percent that a pet revived at a Necromancy or Demon Altar returns as a translucent light-blue ghost with a configurable model-shaped glow. Set to 0 to disable new ghost pets.", 0.0D, 100.0D);
        config.get(category, "GhostPetInnerOpacity", 0.5D, "Opacity of a ghost pet's original inner textured model. Valid range: 0.0 fully invisible to 1.0 fully opaque. The separately coloured outer glow is unaffected.", 0.0D, 1.0D);
        config.get(category, "GhostPetInnerTint", "FFFFFF", "Default RGB tint for a ghost pet's inner textured model. Accepts #RRGGBB, 0xRRGGBB, RRGGBB, or a named colour. FFFFFF preserves the original texture colours.");
        config.get(category, "GhostPetInnerTintMatchesGlowColor", false, "When enabled, a Glint Rune colours both the outer glow and inner textured model. Pets without a rune continue using GhostPetInnerTint.");
        config.get(category, "GhostPetTransformationItems", new String[]{"riftflux:itemMagicPowder"}, "Registry names of items that turn a ghost pet back into its normal non-ghost form when right-clicked. One item is consumed outside creative mode. Empty disables transformation.");
        config.get(category, "GenerateGravesInLava", true, "Enable or disable grave generation when an entity dies in lava.");
        config.get(category, "GenerateSwordGraves", true, "Allows one sword from the player's inventory to be used as their gravestone when they die.");
        config.get(category, "ConvertGrassToDirtBelowGraves", false, "Convert grass and mycelium directly beneath a newly placed or generated gravestone into dirt. Disable to preserve the original ground block.");
        config.get(category, "PreventGraveDirtFromGrowingGrass", true, "Keep dirt beneath a gravestone from growing into grass or mycelium while the gravestone remains. Works independently from ConvertGrassToDirtBelowGraves, so graves placed on existing grass can leave it unchanged.");
        config.get(category, "AllowFlowersOnAllGraves", true, "Allow supported vanilla and modded flowers to be placed or generated on every gravestone type, including horizontal, statue, and sword graves.");
        config.get(category, "RenderGravesFlowers", true, "Enable grave flower rendering. Disable to improve rendering performance.");
        config.get(category, "RandomizeEnchantedGravestoneGlintColors", true, "Give each newly generated enchanted gravestone one random glint colour instead of the default purple. Existing gravestones and gravestones with an explicitly selected Glint Rune colour are unchanged.");
        config.get(category, "CraftedCandlesTurnGreenAtNight", false, "When enabled, candles made by crafting use the same green flame at night as structure candles. When disabled (default), crafted candles always use an orange flame until Magic Powder is used on them. Structure candles remain night-green.");
        config.get(category, "VanillaRendererForSwordsGraves", true, "Controls sword gravestone rendering mode. The vanilla renderer uses considerably more resources.");
        config.get(category, "SavedItemsCount", 40, "Amount of inventory slots stored in a grave when a player dies. Valid range: 0-40; 40 stores all standard inventory slots.");
        config.get(category, "SpawnRate", 1000, "Amount of ticks between mob spawn attempts by graves. Must be greater than 600.");
        config.get(category, "SpawnMobAtGraveDestruction", false, "Enable or disable mobs spawning when a grave is destroyed.");
        config.get(category, "SpawnChance", 80, "Chance, in percent, for a mob to spawn by a grave.");
        config.get(category, "IsFogEnabled", true, "Enable or disable fog created by graves and cemeteries.");
        config.get(category, "EnableNightStone", true, "Enable or disable the Night Stone's time-changing effect.");
        config.get(category, "EnableThunderStone", true, "Enable or disable the Thunder Stone's weather-changing effect.");
        config.get(category, "ShowNightStoneMessage", true, "Enable or disable messages when the Night Stone changes time.");
        config.get(category, "CursePotionEffectId", 26, "Configured potion effect ID for the Gravestone curse. Vanilla Minecraft supports IDs 0-31; Forge 1.7.10 commonly exposes IDs 0-255. IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535. The configured ID is never changed automatically; startup stops if it is occupied.");
        config.get(category, "EnableCreeperStatuesRecipes", true, "Enable or disable creeper statue crafting recipes.");
        config.get(category, "EnableBossSpawnerCraftingRecipe", false, "Enable or disable the Wither spawner crafting recipe.");
        config.get(category, "EnableMonsterSpawnerCraftingRecipe", false, "Enable or disable monster spawner crafting recipes.");
        config.get(category, "ReplaceHauntedChest", false, "Replace a haunted chest with a normal chest when used.");
        config.get(category, "RemoveEmptyGraves", true, "Automatically remove all empty graves after a random delay.");
        config.get(category, "ShowGravesRemovingMessages", true, "Enable or disable messages when empty graves are automatically removed.");
        config.get(category, "OnlyPlayersCanBreakGraves", true, "Prevent mobs, fake players, mining AI, and compatible mob-griefing mods from breaking gravestones.");
        config.get(category, "ProtectGravesFromExplosions", true, "Prevent creepers and all other explosions from destroying gravestones.");
        config.get(category, "OnlyOwnerCanBreakGraves", false, "Allow only the player whose death created a gravestone to break it. Existing graves without owner data remain breakable.");
        config.get(category, "RestrictGraveGenerationInArea", "", "Disables player-death grave generation within configured areas. Enter dimension ID, start X, start Y, start Z, end X, end Y, and end Z separated by commas. Dimension ID is optional and defaults to 0. Separate multiple areas with semicolons.");
        config.get(category, "HardAltarRecipe", false, "Enable or disable the hard altar recipe.");

        config.get(category, "SpawnZombieDogs", true, "Allow Zombie Dogs to spawn naturally, from gravestones, and from Gravestone spawners. Does not disable spawn eggs or remove existing entities. Requires restart.");
        config.get(category, "SpawnZombieCats", true, "Allow Zombie Cats to spawn naturally, from gravestones, and from Gravestone spawners. Does not disable spawn eggs or remove existing entities. Requires restart.");
        config.get(category, "SpawnSkeletonDogs", true, "Allow Skeleton Dogs to spawn naturally, from gravestones, and from Gravestone spawners. Does not disable spawn eggs or remove existing entities. Requires restart.");
        config.get(category, "SpawnSkeletonCats", true, "Allow Skeleton Cats to spawn naturally, from gravestones, and from Gravestone spawners. Does not disable spawn eggs or remove existing entities. Requires restart.");
        config.get(category, "EnableSkeletonPetTaming", true, "Allow Skeleton Dogs to be tamed with bones and Skeleton Cats to be tamed with raw fish. Tamed skeleton pets follow their owner, stop targeting players, do not despawn, and no longer burn in sunlight.");
        config.get(category, "EnableZombiePetTaming", true, "Allow Zombie Dogs to be tamed with bones and Zombie Cats to be tamed with raw fish. Tamed zombie pets use normal pet ownership, sitting, following, owner defence, persistence, sunlight immunity, and RiftFlux pet knockdown behavior.");
        config.get(category, "SpawnSkullCrawlersAtMobsDeath", true, "Enable or disable Skull Crawlers spawning when mobs die.");
        config.get(category, "SpawnSkullCrawlersOnBoneBlockDestruction", true, "Enable or disable Skull Crawlers spawning when bone blocks are destroyed.");

        config.get(category, "SpawnMoCreaturesMobs", true, "Enable or disable supported Mo' Creatures mobs spawning by graves when the mod is installed.");
        config.get(category, "EnableForestryBackpacks", true, "Enable or disable Forestry backpack crafting recipes when Forestry is installed.");
        config.get(category, "StoreBattlegearItems", true, "Store Mine & Blade Battlegear 2 items in graves.");
        config.get(category, "StoreTheCampingModItems", true, "Store The Camping Mod items in graves.");
        config.get(category, "StoreBaublesItems", true, "Store Baubles mod items in graves.");
        config.get(category, "StoreTravellersGearItems", true, "Store Traveller's Gear slot items, including vambraces and pauldrons, in graves.");
        config.get(category, "StoreMaricultureItems", true, "Store Mariculture mod items in graves.");
        config.get(category, "StoreTinkerConstructItems", true, "Store Tinkers' Construct mod items in graves.");
        config.get(category, "StoreRpgInventoryItems", true, "Store RPG Inventory mod items in graves.");
        config.get(category, "StoreGalacticraftItems", true, "Store Galacticraft mod items in graves.");
        config.get(category, "StoreRucksacksItems", true, "Store Rucksacks mod items in graves.");
        config.get(category, "EnableArsMagicaSoulbound", true, "Prevent items with Ars Magica Soulbound enchantments from being stored in graves.");
        config.get(category, "EnableEnderIOSoulbound", true, "Prevent items with Ender IO Soulbound enchantments from being stored in graves.");
        config.get(category, "EnableTwilightForestCharmsOfKeeping", true, "Prevent affected items from being stored in graves when Twilight Forest Charms of Keeping are used.");
        config.get(category, "EnableAntiqueAtlasDeathMarkers", true, "Add an Antique Atlas death marker when a player grave is created.");
    }

    private static void persistConfigIntValue(String category, String key, int value, String comment) {
        config.get(category, key, value, comment).set(value);
    }

    private static int[] getIntRangeConfig(String category, String key, int defaultMin, int defaultMax,
            int minimumAllowed, int maximumAllowed, String comment) {
        Property property = config.get(category, key, new int[]{defaultMin, defaultMax}, comment);
        int[] range = sanitizeIntRange(property.getIntList(), defaultMin, defaultMax, minimumAllowed, maximumAllowed);
        property.set(range);
        return range;
    }

    private static int[] sanitizeIntRange(int[] values, int defaultMin, int defaultMax, int minimumAllowed,
            int maximumAllowed) {
        int min = defaultMin;
        int max = defaultMax;
        if (values != null && values.length > 0) {
            min = values[0];
            max = values.length > 1 ? values[1] : values[0];
        }
        min = clampInt(min, minimumAllowed, maximumAllowed);
        max = clampInt(max, minimumAllowed, maximumAllowed);
        if (max < min) {
            max = min;
        }
        return new int[]{min, max};
    }

    private static int clampInt(int value, int minimumAllowed, int maximumAllowed) {
        if (value < minimumAllowed) {
            return minimumAllowed;
        }
        if (value > maximumAllowed) {
            return maximumAllowed;
        }
        return value;
    }

    public static int getQuacklingFishingMinCatchDelayTicks() {
        return getRangeMin(ducklingQuacklingFishingCatchDelayTicks, 360);
    }

    public static int getQuacklingFishingMaxCatchDelayTicks() {
        return getRangeMax(ducklingQuacklingFishingCatchDelayTicks, 400);
    }

    public static int getQuacklingFishingMinCatchesBeforeStop() {
        return getRangeMin(ducklingQuacklingFishingCatchesBeforeStop, 8);
    }

    public static int getQuacklingFishingMaxCatchesBeforeStop() {
        return getRangeMax(ducklingQuacklingFishingCatchesBeforeStop, 16);
    }

    public static int getQuacklingFishingMinSessionsPerDay() {
        return getRangeMin(ducklingQuacklingFishingSessionsPerDay, 0);
    }

    public static int getQuacklingFishingMaxSessionsPerDay() {
        return getRangeMax(ducklingQuacklingFishingSessionsPerDay, 64);
    }

    public static boolean hasQuacklingTradesConfigured() {
        if (ducklingQuacklingTrades == null) {
            return false;
        }
        for (String trade : ducklingQuacklingTrades) {
            if (trade == null) {
                continue;
            }
            String trimmed = trade.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                return true;
            }
        }
        return false;
    }

    private static int getRangeMin(int[] range, int fallback) {
        return range != null && range.length > 0 ? range[0] : fallback;
    }

    private static int getRangeMax(int[] range, int fallback) {
        return range != null && range.length > 1 ? range[1] : getRangeMin(range, fallback);
    }

    private static String[] sanitizeMobSpawnRules(String[] values) {
        if (values == null || values.length == 0) {
            return new String[0];
        }

        List<String> sanitized = new ArrayList<String>();
        for (String raw : values) {
            if (raw == null) {
                continue;
            }
            String entry = raw.trim();
            if (entry.isEmpty()) {
                continue;
            }

            String[] parts = entry.split("\\|", -1);
            if (parts.length > 0) {
                parts[0] = sanitizeMobSpawnMobName(parts[0]);
            }
            if (parts.length >= 6) {
                parts[5] = sanitizeMobSpawnBiomeIdField(parts[5]);
            }

            StringBuilder rebuilt = new StringBuilder(entry.length() + 10);
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) {
                    rebuilt.append('|');
                }
                rebuilt.append(parts[i].trim());
            }
            entry = rebuilt.toString();
            sanitized.add(entry);
        }
        return sanitized.toArray(new String[sanitized.size()]);
    }

    private static String sanitizeMobSpawnMobName(String raw) {
        if (raw == null) {
            return "";
        }

        String token = raw.trim();
        if (token.isEmpty()) {
            return "";
        }

        String lowered = token.toLowerCase(Locale.ROOT);
        if (lowered.startsWith("riftflux.")) {
            return token;
        }

        String normalized = ConfigResolver.stripKnownEntityPrefixes(ConfigResolver.normalizeToken(token));
        String riftFluxId = RIFTFLUX_NATURAL_MOB_CONFIG_IDS.get(normalized);
        if (riftFluxId != null) {
            return riftFluxId;
        }
        return token;
    }

    private static String[] sanitizeBiomeNameIdList(String[] values) {
        if (values == null || values.length == 0) {
            return new String[0];
        }

        LinkedHashSet<String> tokens = new LinkedHashSet<String>();
        for (String raw : values) {
            if (raw == null) {
                continue;
            }

            String[] parts = raw.split("[,;]+");
            for (String part : parts) {
                if (part == null) {
                    continue;
                }
                String token = part.trim();
                if (!token.isEmpty()) {
                    tokens.add(token);
                }
            }
        }

        return tokens.toArray(new String[tokens.size()]);
    }

    private static String sanitizeMobSpawnBiomeIdField(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }

        LinkedHashSet<String> tokens = new LinkedHashSet<String>();
        String[] parts = raw.split("[,;]+");
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }

            String lowered = token.toLowerCase(Locale.ROOT);
            if ("name:wheatfield".equals(lowered)) {
                tokens.add("wheatfield");
            } else if ("name:unnamed".equals(lowered) || "unnamed".equals(lowered)) {
                continue;
            } else {
                tokens.add(token);
            }
        }

        StringBuilder out = new StringBuilder(raw.length());
        for (String token : tokens) {
            if (out.length() > 0) {
                out.append(',');
            }
            out.append(token);
        }
        return out.toString();
    }

    private static String[] sanitizeAppaPassengerFilter(String[] values) {
        if (values == null || values.length == 0) {
            return new String[]{"EntityBison", "EntityNimatin", "EntitySootSprite"};
        }
        final String appaEntityClass = "EntityBison";
        final String nimatinEntityClass = "EntityNimatin";
        final String sootSpriteEntityClass = "EntitySootSprite";
        LinkedHashSet<String> unique = new LinkedHashSet<String>();
        HashSet<String> lowered = new HashSet<String>();
        for (String raw : values) {
            if (raw == null) {
                continue;
            }
            String entry = raw.trim();
            if (entry.isEmpty()) {
                continue;
            }
            if ("EntityBison".equalsIgnoreCase(entry)) {
                entry = appaEntityClass;
            } else if ("EntityNimatin".equalsIgnoreCase(entry)) {
                entry = nimatinEntityClass;
            } else if ("EntitySootSprite".equalsIgnoreCase(entry)) {
                entry = sootSpriteEntityClass;
            }
            String key = entry.toLowerCase();
            if (lowered.add(key)) {
                unique.add(entry);
            }
        }
        if (unique.isEmpty() || lowered.add(appaEntityClass.toLowerCase())) {
            unique.add(appaEntityClass);
        }
        if (lowered.add(nimatinEntityClass.toLowerCase())) {
            unique.add(nimatinEntityClass);
        }
        if (lowered.add(sootSpriteEntityClass.toLowerCase())) {
            unique.add(sootSpriteEntityClass);
        }
        return unique.toArray(new String[unique.size()]);
    }

    private static String[] sanitizeNimatinPassengerFilter(String[] values) {
        if (values == null || values.length == 0) {
            return DEFAULT_PALARIA_NIMATIN_PASSENGER_BLACKLIST.clone();
        }
        final String nimatinEntityClass = "EntityNimatin";
        final String appaEntityClass = "EntityBison";
        final String sootSpriteEntityClass = "EntitySootSprite";
        LinkedHashSet<String> unique = new LinkedHashSet<String>();
        HashSet<String> lowered = new HashSet<String>();
        for (String raw : values) {
            if (raw == null) {
                continue;
            }
            String entry = raw.trim();
            if (entry.isEmpty()) {
                continue;
            }
            if ("EntityNimatin".equalsIgnoreCase(entry)) {
                entry = nimatinEntityClass;
            } else if ("EntityBison".equalsIgnoreCase(entry)) {
                entry = appaEntityClass;
            } else if ("EntitySootSprite".equalsIgnoreCase(entry)) {
                entry = sootSpriteEntityClass;
            }
            String key = entry.toLowerCase();
            if (lowered.add(key)) {
                unique.add(entry);
            }
        }
        if (unique.isEmpty() || lowered.add(nimatinEntityClass.toLowerCase())) {
            unique.add(nimatinEntityClass);
        }
        if (lowered.add(appaEntityClass.toLowerCase())) {
            unique.add(appaEntityClass);
        }
        if (lowered.add(sootSpriteEntityClass.toLowerCase())) {
            unique.add(sootSpriteEntityClass);
        }
        return unique.toArray(new String[unique.size()]);
    }

    private static String[] sanitizeCelestialTextureList(String[] values) {
        if (values == null || values.length == 0) {
            return new String[0];
        }
        LinkedHashSet<String> unique = new LinkedHashSet<String>();
        for (String raw : values) {
            if (raw == null) {
                continue;
            }
            String entry = raw.trim();
            if (entry.isEmpty()) {
                continue;
            }
            unique.add(entry);
        }
        return unique.toArray(new String[unique.size()]);
    }

    private static String[] sanitizeCelestialEventNameList(String[] values, int textureCount, String fallbackPrefix) {
        if (textureCount <= 0) {
            return new String[0];
        }
        String[] sanitized = new String[textureCount];
        Set<String> used = new HashSet<String>();
        for (int i = 0; i < textureCount; i++) {
            String name = values != null && i < values.length && values[i] != null
                    ? values[i].trim()
                    : "";
            if (!isValidCelestialEventName(name)) {
                name = fallbackPrefix + i;
            }

            String uniqueKey = name.toLowerCase(Locale.ROOT);
            if (!used.add(uniqueKey)) {
                name = fallbackPrefix + i;
                uniqueKey = name.toLowerCase(Locale.ROOT);
                int suffix = 2;
                while (!used.add(uniqueKey)) {
                    name = fallbackPrefix + i + "_" + suffix++;
                    uniqueKey = name.toLowerCase(Locale.ROOT);
                }
            }
            sanitized[i] = name;
        }
        return sanitized;
    }

    private static int celestialEventTextureCount(String[] textures, String legacyTexture) {
        if (textures != null && textures.length > 0) {
            return textures.length;
        }
        return legacyTexture == null || legacyTexture.trim().isEmpty() ? 0 : 1;
    }

    private static boolean isValidCelestialEventName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char character = name.charAt(i);
            if ((character < 'a' || character > 'z')
                    && (character < 'A' || character > 'Z')
                    && (character < '0' || character > '9')
                    && character != '_'
                    && character != '-') {
                return false;
            }
        }
        return true;
    }

    private static String[] sanitizeSimpleStringList(String[] values) {
        if (values == null || values.length == 0) {
            return new String[0];
        }
        List<String> sanitized = new ArrayList<String>();
        for (String raw : values) {
            if (raw == null) {
                continue;
            }
            String entry = raw.trim();
            if (!entry.isEmpty() && !sanitized.contains(entry)) {
                sanitized.add(entry);
            }
        }
        return sanitized.toArray(new String[sanitized.size()]);
    }

    /** Registers damage-source filtering shared by any configured living entity. */
    private static void registerEntityDamageProtectionConfigSchema() {
        final String category = "entity-damage-protection";

        damageProtectedEntityIds = config.getStringList(
                "protected-entities", category,
                new String[]{
                        "riftflux.VoidGodCosmicWish",
                        "riftflux.EyeOfCthulhu",
                        "riftflux.DestroyerHead"
                },
                "Registered entity IDs whose incoming damage is filtered by this category. Any living mob or boss may be added.");
        protectedEntityDamageSourceBlacklist = config.getStringList(
                "damage-source-blacklist", category, new String[]{"pylon"},
                "DamageSource damageType values that cannot damage protected entities. Blacklist takes precedence over whitelist. "
                        + "The default 'pylon' is ChromatiCraft pylon damage.");
        protectedEntityDamageSourceWhitelist = config.getStringList(
                "damage-source-whitelist", category, new String[0],
                "DamageSource damageType values allowed to damage protected entities. Empty allows every source not blacklisted; "
                        + "when populated, every unlisted source is blocked.");
    }

    private static void parseCelestialStarColorWeights(String[] entries) {
        IntArrayList colors = new IntArrayList();
        IntArrayList cumulativeWeights = new IntArrayList();
        int totalWeight = 0;

        if (entries != null) {
            for (String raw : entries) {
                if (raw == null) {
                    continue;
                }
                int separator = raw.lastIndexOf('=');
                if (separator <= 0 || separator >= raw.length() - 1) {
                    continue;
                }
                Integer color = parseRgbColorOrNull(raw.substring(0, separator));
                int weight;
                try {
                    weight = Integer.parseInt(raw.substring(separator + 1).trim());
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (color == null || weight <= 0 || totalWeight > Integer.MAX_VALUE - weight) {
                    continue;
                }
                totalWeight += weight;
                colors.add(color);
                cumulativeWeights.add(totalWeight);
            }
        }

        if (totalWeight <= 0) {
            celestialStarEventColors = new int[]{0xFFFFFF};
            celestialStarEventCumulativeWeights = new int[]{1};
            celestialStarEventTotalWeight = 1;
            return;
        }

        celestialStarEventColors = colors.toIntArray();
        celestialStarEventCumulativeWeights = cumulativeWeights.toIntArray();
        celestialStarEventTotalWeight = totalWeight;
    }

    private static void parseZeldaHeartColorTiers(String[] entries) {
        IntArrayList thresholds = new IntArrayList();
        IntArrayList colors = new IntArrayList();

        if (entries != null) {
            for (String raw : entries) {
                if (raw == null) {
                    continue;
                }

                int separator = raw.indexOf('=');
                if (separator < 0) {
                    separator = raw.indexOf(':');
                }
                if (separator <= 0 || separator >= raw.length() - 1) {
                    continue;
                }

                int threshold;
                try {
                    threshold = Integer.parseInt(raw.substring(0, separator).trim());
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (threshold < 0) {
                    continue;
                }

                Integer color = parseRgbColorOrNull(raw.substring(separator + 1));
                if (color == null) {
                    continue;
                }

                int insertAt = 0;
                while (insertAt < thresholds.size() && thresholds.getInt(insertAt) < threshold) {
                    insertAt++;
                }
                if (insertAt < thresholds.size() && thresholds.getInt(insertAt) == threshold) {
                    colors.set(insertAt, color.intValue());
                } else {
                    thresholds.add(insertAt, threshold);
                    colors.add(insertAt, color.intValue());
                }
            }
        }

        if (thresholds.isEmpty()) {
            zeldaHeartColorTierThresholds = new int[]{0};
            zeldaHeartColorTierColors = new int[]{0xFFFFFF};
            return;
        }

        zeldaHeartColorTierThresholds = thresholds.toIntArray();
        zeldaHeartColorTierColors = colors.toIntArray();
    }

    private static void parseHeartCrystalGenerationColorChances(String[] entries) {
        IntArrayList colors = new IntArrayList();
        FloatArrayList chances = new FloatArrayList();
        float totalChance = 0.0F;

        if (entries != null) {
            for (String raw : entries) {
                if (raw == null) {
                    continue;
                }

                int separator = raw.lastIndexOf('=');
                if (separator <= 0 || separator >= raw.length() - 1) {
                    continue;
                }

                Integer color = parseRgbColorOrNull(raw.substring(0, separator));
                float chance;
                try {
                    chance = Float.parseFloat(raw.substring(separator + 1).trim());
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (color == null || Float.isNaN(chance) || Float.isInfinite(chance) || chance <= 0.0F) {
                    continue;
                }

                chance = Math.min(1.0F, chance);
                colors.add(color.intValue() & 0xFFFFFF);
                chances.add(chance);
                totalChance += chance;
            }
        }

        if (totalChance > 1.0F) {
            for (int i = 0; i < chances.size(); i++) {
                chances.set(i, chances.getFloat(i) / totalChance);
            }
        }

        heartCrystalGenerationColors = colors.toIntArray();
        heartCrystalGenerationColorChances = chances.toFloatArray();
    }

    private static int parseToroHealthColor(String color, int fallback) {
        return parseRgbColor(color, fallback);
    }

    public static int parseRgbColor(String color, int fallback) {
        Integer parsed = parseRgbColorOrNull(color);
        return parsed == null ? fallback : parsed;
    }

    /** Parses legacy Minecraft tooltip color names into formatting sequences. */
    public static String parseMinecraftChatColor(
            String color,
            String fallback
    ) {
        if (color == null) {
            return fallback;
        }

        String normalized = color.trim().toLowerCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');
        if ("cyan".equals(normalized) || "light_blue".equals(normalized)) {
            return "\u00A7b";
        }
        if ("purple".equals(normalized)) {
            return "\u00A75";
        }

        if ("black".equals(normalized)) return "\u00A70";
        if ("dark_blue".equals(normalized)) return "\u00A71";
        if ("dark_green".equals(normalized)) return "\u00A72";
        if ("dark_aqua".equals(normalized)) return "\u00A73";
        if ("dark_red".equals(normalized)) return "\u00A74";
        if ("dark_purple".equals(normalized)) return "\u00A75";
        if ("gold".equals(normalized)) return "\u00A76";
        if ("gray".equals(normalized)) return "\u00A77";
        if ("dark_gray".equals(normalized)) return "\u00A78";
        if ("blue".equals(normalized)) return "\u00A79";
        if ("green".equals(normalized)) return "\u00A7a";
        if ("aqua".equals(normalized)) return "\u00A7b";
        if ("red".equals(normalized)) return "\u00A7c";
        if ("light_purple".equals(normalized)) return "\u00A7d";
        if ("yellow".equals(normalized)) return "\u00A7e";
        if ("white".equals(normalized)) return "\u00A7f";
        return fallback;
    }

    public static Integer parseRgbColorOrNull(String color) {
        if (color == null) {
            return null;
        }

        String value = color.trim();
        if (value.isEmpty()) {
            return null;
        }

        String hex = value;
        if (hex.charAt(0) == '#') {
            hex = hex.substring(1);
        } else if (hex.length() > 2 && (hex.startsWith("0x") || hex.startsWith("0X"))) {
            hex = hex.substring(2);
        }

        if (hex.matches("(?i)[0-9a-f]{6}")) {
            try {
                return Integer.parseInt(hex, 16);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        String key = value.toUpperCase(Locale.ROOT);
        if ("RED".equals(key)) return 0xFF0000;
        if ("GREEN".equals(key) || "LIME".equals(key)) return 0x00FF00;
        if ("BLUE".equals(key)) return 0x0000FF;
        if ("YELLOW".equals(key)) return 0xFFFF00;
        if ("ORANGE".equals(key)) return 0xFFA500;
        if ("BLACK".equals(key)) return 0x000000;
        if ("PURPLE".equals(key)) return 0x960096;
        if ("WHITE".equals(key)) return 0xFFFFFF;
        if ("GOLD".equals(key)) return 0xFFD700;
        if ("CYAN".equals(key)) return 0x00FFFF;
        if ("MAGENTA".equals(key)) return 0xFF00FF;
        if ("GRAY".equals(key)) return 0x808080;
        if ("LIGHT_GRAY".equals(key)) return 0xC0C0C0;
        return null;
    }

    public static String getNamedRgbColorDisplayName(String color) {
        if (color == null) {
            return null;
        }
        String key = color.trim().toUpperCase(Locale.ROOT);
        if ("RED".equals(key)) return "red";
        if ("GREEN".equals(key)) return "green";
        if ("LIME".equals(key)) return "lime";
        if ("BLUE".equals(key)) return "blue";
        if ("YELLOW".equals(key)) return "yellow";
        if ("ORANGE".equals(key)) return "orange";
        if ("BLACK".equals(key)) return "black";
        if ("PURPLE".equals(key)) return "purple";
        if ("WHITE".equals(key)) return "white";
        if ("GOLD".equals(key)) return "gold";
        if ("CYAN".equals(key)) return "cyan";
        if ("MAGENTA".equals(key)) return "magenta";
        if ("GRAY".equals(key)) return "gray";
        if ("LIGHT_GRAY".equals(key)) return "light gray";
        return null;
    }

    public static String describeRgbColorInput(String colorText, int color) {
        String named = getNamedRgbColorDisplayName(colorText);
        return named == null ? "#" + formatRgbColor(color) : named;
    }

    public static String formatRgbColor(int color) {
        String hex = Integer.toHexString(color & 0xFFFFFF).toUpperCase(Locale.ROOT);
        StringBuilder padded = new StringBuilder();
        for (int i = hex.length(); i < 6; i++) {
            padded.append('0');
        }
        padded.append(hex);
        return padded.toString();
    }

    public static boolean isChatBubblesConfigKey(String setting) {
        return normalizeChatBubblesConfigKey(setting) != null;
    }

    public static String normalizeChatBubblesConfigKey(String setting) {
        if (setting == null) {
            return null;
        }
        String key = setting.trim().toLowerCase(Locale.ROOT)
                .replace("_", "")
                .replace("-", "")
                .replace(" ", "");
        if (key.isEmpty()) return null;
        if ("enabled".equals(key) || "enable".equals(key) || "module".equals(key)) return "enabled";
        if ("showown".equals(key) || "own".equals(key) || "ownmessages".equals(key) || "showownmessages".equals(key)) return "showown";
        if ("background".equals(key) || "showbackground".equals(key) || "bubblebackground".equals(key)) return "background";
        if ("photomode".equals(key) || "renderinphotomode".equals(key) || "photomoderender".equals(key) || "showinphotomode".equals(key) || "photobubbles".equals(key)) return "photomode";
        if ("color".equals(key) || "colour".equals(key) || "owncolor".equals(key) || "owncolour".equals(key) || "bubblecolor".equals(key) || "bubblecolour".equals(key)) return "color";
        if ("text".equals(key) || "textcolor".equals(key) || "textcolour".equals(key) || "owntextcolor".equals(key) || "owntextcolour".equals(key) || "chattextcolor".equals(key) || "chattextcolour".equals(key) || "bubbletextcolor".equals(key) || "bubbletextcolour".equals(key) || "whitetext".equals(key) || "textwhite".equals(key) || "textcolourwhite".equals(key) || "textcolorwhite".equals(key)) return "textcolor";
        if ("randomtextcolor".equals(key) || "randomtextcolour".equals(key) || "randomizetextcolor".equals(key) || "randomisetextcolour".equals(key) || "uuidtextcolor".equals(key) || "uuidtextcolour".equals(key)) return "randomtextcolor";
        if ("gap".equals(key) || "messagegap".equals(key) || "linegap".equals(key)) return "gap";
        if ("blackbar".equals(key) || "blackbackground".equals(key) || "blacktextbackground".equals(key) || "textbackground".equals(key)) return "blackbar";
        if ("blackbaropacity".equals(key) || "blackbackgroundopacity".equals(key) || "blacktextbackgroundopacity".equals(key) || "baropacity".equals(key) || "textbackgroundopacity".equals(key)) return "blackbaropacity";
        if ("size".equals(key) || "textsize".equals(key) || "scale".equals(key) || "textscale".equals(key) || "bubblesize".equals(key)) return "size";
        if ("lifetime".equals(key) || "messagelifetime".equals(key) || "duration".equals(key)) return "lifetime";
        if ("linelength".equals(key) || "maxlength".equals(key) || "maxlinelength".equals(key) || "wrap".equals(key) || "wraplength".equals(key)) return "linelength";
        return null;
    }

    public static String validateChatBubblesConfigValue(String setting, String rawValue) {
        return applyChatBubblesConfigValue(setting, rawValue, false, false);
    }

    public static String applyChatBubblesConfigValue(String setting, String rawValue, boolean save) {
        return applyChatBubblesConfigValue(setting, rawValue, save, true);
    }

    private static String applyChatBubblesConfigValue(String setting, String rawValue, boolean save, boolean updateMemory) {
        String key = normalizeChatBubblesConfigKey(setting);
        if (key == null) {
            throw new IllegalArgumentException("Unknown chat bubbles config: " + setting);
        }

        if ("enabled".equals(key)) {
            boolean value = parseChatBubblesBoolean(rawValue);
            if (updateMemory) {
                enableChatBubblesModule = value;
                if (save) saveChatBubblesBoolean("EnableChatBubblesModule", true, value, "If true, renders chat bubbles above players when their chat messages can be parsed.");
            }
            return "enabled = " + enabledDisabled(value);
        }
        if ("showown".equals(key)) {
            boolean value = parseChatBubblesBoolean(rawValue);
            if (updateMemory) {
                chatBubblesShowOwnMessages = value;
                if (save) saveChatBubblesBoolean("ChatBubblesShowOwnMessages", true, value, "If true, your own parsed chat messages can render above your own head in third-person, including in singleplayer.");
            }
            return "show own messages = " + enabledDisabled(value);
        }
        if ("background".equals(key)) {
            boolean value = parseChatBubblesBoolean(rawValue);
            if (updateMemory) {
                chatBubblesShowBackground = value;
                if (save) saveChatBubblesBoolean("ChatBubblesShowBackground", true, value, "If true, chat bubbles render their speech-bubble background and tail behind the text.");
            }
            return "bubble background = " + enabledDisabled(value);
        }
        if ("photomode".equals(key)) {
            boolean value = parseChatBubblesBoolean(rawValue);
            if (updateMemory) {
                chatBubblesRenderInPhotoMode = value;
                if (save) saveChatBubblesBoolean("ChatBubblesRenderInPhotoMode", true, value, "If true, chat bubbles are rendered while isometric photo mode is active.");
            }
            return "photo mode bubbles = " + enabledDisabled(value);
        }
        if ("color".equals(key)) {
            String value = rawValue == null ? "" : rawValue.trim();
            if (isAutoChatBubbleColorValue(value)) {
                if (updateMemory) {
                    chatBubblesUseCustomOwnBubbleColor = false;
                    chatBubblesOwnBubbleColor = 0xFFD700;
                    if (save) saveChatBubblesString("ChatBubblesOwnBubbleColor", "", "AUTO", "Optional custom color for your own player's chat bubble. Leave blank or set to AUTO to use local gold for yourself and UUID-based colors for others. Accepts #RRGGBB, 0xRRGGBB, or named colors; custom values are advertised to the server so other RiftFlux clients can see them.");
                }
                return "own color = automatic";
            }
            Integer color = parseRgbColorOrNull(value);
            if (color == null) {
                throw new IllegalArgumentException("Unknown chat bubble color: " + value);
            }
            if (updateMemory) {
                chatBubblesUseCustomOwnBubbleColor = true;
                chatBubblesOwnBubbleColor = color.intValue() & 0xFFFFFF;
                if (save) saveChatBubblesString("ChatBubblesOwnBubbleColor", "", value, "Optional custom color for your own player's chat bubble. Leave blank or set to AUTO to use local gold for yourself and UUID-based colors for others. Accepts #RRGGBB, 0xRRGGBB, or named colors; custom values are advertised to the server so other RiftFlux clients can see them.");
            }
            return "own color = " + describeRgbColorInput(value, color.intValue());
        }
        if ("textcolor".equals(key)) {
            String value = rawValue == null ? "" : rawValue.trim();
            if (isAutoChatBubbleColorValue(value)) {
                if (updateMemory) {
                    chatBubblesUseCustomOwnTextColor = false;
                    chatBubblesOwnTextColor = 0xFFFFFF;
                    if (save) saveChatBubblesString("ChatBubblesOwnTextColor", "AUTO", "AUTO", "Optional custom color for your own player's chat bubble text. Leave blank or set to AUTO for the default white text, or UUID-random text if ChatBubblesRandomizeTextColorByUuid is enabled. Accepts #RRGGBB, 0xRRGGBB, or named colors; custom values are advertised to the server so other RiftFlux clients can see them.");
                }
                return "own text color = automatic";
            }
            Integer color = parseRgbColorOrNull(value);
            if (color == null) {
                throw new IllegalArgumentException("Unknown chat bubble text color: " + value);
            }
            if (updateMemory) {
                chatBubblesUseCustomOwnTextColor = true;
                chatBubblesOwnTextColor = color.intValue() & 0xFFFFFF;
                if (save) saveChatBubblesString("ChatBubblesOwnTextColor", "AUTO", value, "Optional custom color for your own player's chat bubble text. Leave blank or set to AUTO for the default white text, or UUID-random text if ChatBubblesRandomizeTextColorByUuid is enabled. Accepts #RRGGBB, 0xRRGGBB, or named colors; custom values are advertised to the server so other RiftFlux clients can see them.");
            }
            return "own text color = " + describeRgbColorInput(value, color.intValue());
        }
        if ("randomtextcolor".equals(key)) {
            boolean value = parseChatBubblesBoolean(rawValue);
            if (updateMemory) {
                chatBubblesRandomizeTextColorByUuid = value;
                if (save) saveChatBubblesBoolean("ChatBubblesRandomizeTextColorByUuid", false, value, "If true, chat bubble text uses a stable UUID-based random color for players who have not set their own synced text color.");
            }
            return "random UUID text color = " + enabledDisabled(value);
        }
        if ("gap".equals(key)) {
            int value = parseChatBubblesInt(rawValue, CHAT_BUBBLES_MESSAGE_GAP_MIN, CHAT_BUBBLES_MESSAGE_GAP_MAX, "message gap");
            if (updateMemory) {
                chatBubblesMessageGap = value;
                if (save) saveChatBubblesInt("ChatBubblesMessageGap", CHAT_BUBBLES_MESSAGE_GAP_DEFAULT, value, CHAT_BUBBLES_MESSAGE_GAP_COMMENT);
            }
            return "message gap = " + value;
        }
        if ("blackbar".equals(key)) {
            boolean value = parseChatBubblesBoolean(rawValue);
            if (updateMemory) {
                chatBubblesBlackTextBackground = value;
                if (save) saveChatBubblesBoolean("ChatBubblesBlackTextBackground", false, value, "If true, draws a solid black bar behind each chat bubble text line.");
            }
            return "black text bar = " + enabledDisabled(value);
        }
        if ("blackbaropacity".equals(key)) {
            float value = parseChatBubblesFloat(rawValue, CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MIN, CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MAX, "black text bar opacity");
            if (updateMemory) {
                chatBubblesBlackTextBackgroundOpacity = value;
                if (save) saveChatBubblesFloat("ChatBubblesBlackTextBackgroundOpacity", CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_DEFAULT, value, CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_COMMENT);
            }
            return "black text bar opacity = " + value;
        }
        if ("size".equals(key)) {
            float value = parseChatBubblesFloat(rawValue, CHAT_BUBBLES_TEXT_SCALE_MIN, CHAT_BUBBLES_TEXT_SCALE_MAX, "text size");
            if (updateMemory) {
                chatBubblesTextScale = value;
                if (save) saveChatBubblesFloat("ChatBubblesTextScale", CHAT_BUBBLES_TEXT_SCALE_DEFAULT, value, CHAT_BUBBLES_TEXT_SCALE_COMMENT);
            }
            return "text size = " + value;
        }
        if ("lifetime".equals(key)) {
            int value = parseChatBubblesInt(rawValue, 1, 120, "message lifetime");
            if (updateMemory) {
                chatBubblesMessageLifetimeSeconds = value;
                if (save) saveChatBubblesInt("ChatBubblesMessageLifetimeSeconds", 12, value, "How long chat bubbles remain visible, in seconds.");
            }
            return "message lifetime = " + value + " seconds";
        }
        if ("linelength".equals(key)) {
            int value = parseChatBubblesInt(rawValue, 8, 120, "max line length");
            if (updateMemory) {
                chatBubblesMaxLineLength = value;
                if (save) saveChatBubblesInt("ChatBubblesMaxLineLength", 30, value, "Maximum approximate characters per rendered chat bubble line before wrapping.");
            }
            return "max line length = " + value;
        }

        throw new IllegalArgumentException("Unknown chat bubbles config: " + setting);
    }

    public static float clampChatBubblesTextScale(float scale) {
        if (Float.isNaN(scale) || Float.isInfinite(scale)) {
            return CHAT_BUBBLES_TEXT_SCALE_DEFAULT;
        }
        if (scale < CHAT_BUBBLES_TEXT_SCALE_MIN) {
            return CHAT_BUBBLES_TEXT_SCALE_MIN;
        }
        if (scale > CHAT_BUBBLES_TEXT_SCALE_MAX) {
            return CHAT_BUBBLES_TEXT_SCALE_MAX;
        }
        return scale;
    }

    public static float clampChatBubblesBlackTextBackgroundOpacity(float opacity) {
        if (Float.isNaN(opacity) || Float.isInfinite(opacity)) {
            return CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_DEFAULT;
        }
        if (opacity < CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MIN) {
            return CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MIN;
        }
        if (opacity > CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MAX) {
            return CHAT_BUBBLES_BLACK_TEXT_BACKGROUND_OPACITY_MAX;
        }
        return opacity;
    }

    public static void saveChatBubblesTextScale(float scale) {
        applyChatBubblesConfigValue("size", Float.toString(clampChatBubblesTextScale(scale)), true);
    }

    private static boolean isAutoChatBubbleColorValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return "auto".equals(normalized) || "default".equals(normalized) || "clear".equals(normalized) || "random".equals(normalized);
    }

    private static boolean parseChatBubblesBoolean(String rawValue) {
        if (rawValue == null) {
            throw new IllegalArgumentException("Expected true or false.");
        }
        String value = rawValue.trim().toLowerCase(Locale.ROOT);
        if ("true".equals(value) || "on".equals(value) || "yes".equals(value) || "1".equals(value) || "enabled".equals(value) || "enable".equals(value)) {
            return true;
        }
        if ("false".equals(value) || "off".equals(value) || "no".equals(value) || "0".equals(value) || "disabled".equals(value) || "disable".equals(value)) {
            return false;
        }
        throw new IllegalArgumentException("Expected true or false, got: " + rawValue);
    }

    private static int parseChatBubblesInt(String rawValue, int min, int max, String label) {
        if (rawValue == null) {
            throw new IllegalArgumentException(label + " must be from " + min + " to " + max + ".");
        }
        try {
            int value = Integer.parseInt(rawValue.trim());
            if (value < min || value > max) {
                throw new IllegalArgumentException(label + " must be from " + min + " to " + max + ".");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number from " + min + " to " + max + ".");
        }
    }

    private static float parseChatBubblesFloat(String rawValue, float min, float max, String label) {
        if (rawValue == null) {
            throw new IllegalArgumentException(label + " must be from " + min + " to " + max + ".");
        }
        try {
            float value = Float.parseFloat(rawValue.trim());
            if (Float.isNaN(value) || Float.isInfinite(value) || value < min || value > max) {
                throw new IllegalArgumentException(label + " must be from " + min + " to " + max + ".");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a number from " + min + " to " + max + ".");
        }
    }

    private static String enabledDisabled(boolean value) {
        return value ? "enabled" : "disabled";
    }

    private static void saveChatBubblesBoolean(String key, boolean defaultValue, boolean value, String comment) {
        if (config == null) {
            return;
        }
        config.get("chatbubbles", key, defaultValue, comment).set(Boolean.toString(value));
        saveConfig();
    }

    private static void saveChatBubblesInt(String key, int defaultValue, int value, String comment) {
        if (config == null) {
            return;
        }
        config.get("chatbubbles", key, defaultValue, comment).set(Integer.toString(value));
        saveConfig();
    }

    private static void saveChatBubblesFloat(String key, float defaultValue, float value, String comment) {
        if (config == null) {
            return;
        }
        config.get("chatbubbles", key, defaultValue, comment).set(Float.toString(value));
        saveConfig();
    }

    private static void saveChatBubblesString(String key, String defaultValue, String value, String comment) {
        if (config == null) {
            return;
        }
        config.get("chatbubbles", key, defaultValue, comment).set(value);
        saveConfig();
    }

    // parse the string of IDs into a set
    private static void parseDisabledPotionIds(String raw) {
        disabledPotionIdsSet.clear();
        disabledPotionIdsSet.addAll(ConfigResolver.parseIntegerSet(raw));
    }

    // helper used by the mixin
    public static boolean isPotionIdDisabled(int id) {
        return disabledPotionIdsSet.contains(id);
    }

    public static boolean isBlessingEnabled(String blessing) {
        if (blessing == null) {
            return false;
        }
        return !disabledBlessingsSet.contains(blessing.trim().toLowerCase(Locale.ROOT));
    }

    private static void parseDisabledBlessings(String[] list) {
        disabledBlessingsSet.clear();
        if (list == null) {
            return;
        }
        for (String entry : list) {
            if (entry == null) {
                continue;
            }
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            disabledBlessingsSet.add(trimmed.toLowerCase(Locale.ROOT));
        }
    }

    private static int[] parsePotionIdList(String[] entries) {
        return ConfigResolver.parseIntegerList(entries);
    }

    private static int[] getIntRange(String key, String category, String defaultValue, int minAllowed, int maxAllowed, String comment) {
        String raw = config.get(category, key, defaultValue, comment).getString();
        int[] parsed = parseIntRange(raw, defaultValue, minAllowed, maxAllowed);
        if (parsed[0] > parsed[1]) {
            int swap = parsed[0];
            parsed[0] = parsed[1];
            parsed[1] = swap;
        }
        return parsed;
    }

    private static int[] parseIntRange(String raw, String defaultValue, int minAllowed, int maxAllowed) {
        String value = raw == null ? defaultValue : raw.trim();
        String[] parts = value.split("\\s*-\\s*", 2);
        if (parts.length != 2) {
            parts = defaultValue.split("\\s*-\\s*", 2);
        }
        try {
            int min = clampInt(Integer.parseInt(parts[0].trim()), minAllowed, maxAllowed);
            int max = clampInt(Integer.parseInt(parts[1].trim()), minAllowed, maxAllowed);
            return new int[]{min, max};
        } catch (NumberFormatException e) {
            String[] defaults = defaultValue.split("\\s*-\\s*", 2);
            return new int[]{
                    clampInt(Integer.parseInt(defaults[0].trim()), minAllowed, maxAllowed),
                    clampInt(Integer.parseInt(defaults[1].trim()), minAllowed, maxAllowed)
            };
        }
    }

    private static int getLegendGearPotionId(String key, int defaultId, String comment) {
        return config.getInt(key, "legendgear", defaultId, 0, ENDLESS_IDS_POTION_MAX_ID,
                comment + " Vanilla/Forge supports IDs 0-255; IDs above 255 require EndlessIDs or an equivalent ID-extension mod. EndlessIDs supports IDs 0-65535.");
    }

    private static boolean[][] getTerraArtsChestLockCompatibility() {
        String[] configured = config.getStringList(
                "ChestLockCompatibility",
                TERRA_ARTS_WORLD_CATEGORY,
                DEFAULT_TERRA_ARTS_CHEST_LOCK_COMPATIBILITY,
                "Which lock/key tiers may be assigned to each visual chest variant when chests generate naturally. "
                        + "Format: chest|lock[,lock...]. Chest and lock names are wooden/iron, gold, diamond, gemstone/gem, or darkness; numeric tiers 0-4 are also accepted. "
                        + "Example: gemstone|diamond,gemstone,darkness. Missing or invalid rows use their defaults. "
                        + "This affects natural generation only; it does not change manually placed chests. Requires restart."
        );
        boolean[][] defaults = parseTerraArtsChestLockCompatibility(DEFAULT_TERRA_ARTS_CHEST_LOCK_COMPATIBILITY);
        boolean[][] result = new boolean[5][5];
        boolean[] configuredRows = new boolean[5];
        if (configured != null) {
            for (String rawEntry : configured) {
                if (rawEntry == null) {
                    continue;
                }
                String entry = rawEntry.trim();
                int separator = entry.indexOf('|');
                if (separator <= 0 || separator >= entry.length() - 1) {
                    continue;
                }
                int chestTier = parseTerraArtsTier(entry.substring(0, separator));
                if (chestTier < 0) {
                    continue;
                }
                boolean[] row = new boolean[5];
                String[] lockTokens = entry.substring(separator + 1).split(",");
                for (String lockToken : lockTokens) {
                    int lockTier = parseTerraArtsTier(lockToken);
                    if (lockTier >= 0) {
                        row[lockTier] = true;
                    }
                }
                boolean hasAllowedTier = false;
                for (boolean allowed : row) {
                    if (allowed) {
                        hasAllowedTier = true;
                        break;
                    }
                }
                if (!hasAllowedTier) {
                    continue;
                }
                result[chestTier] = row;
                configuredRows[chestTier] = true;
            }
        }
        for (int chestTier = 0; chestTier < result.length; chestTier++) {
            if (!configuredRows[chestTier]) {
                result[chestTier] = defaults[chestTier].clone();
            }
        }
        return result;
    }

    private static boolean[][] parseTerraArtsChestLockCompatibility(String[] entries) {
        boolean[][] result = new boolean[5][5];
        if (entries == null) {
            return result;
        }
        for (String rawEntry : entries) {
            if (rawEntry == null) {
                continue;
            }
            String entry = rawEntry.trim();
            int separator = entry.indexOf('|');
            if (separator <= 0 || separator >= entry.length() - 1) {
                continue;
            }
            int chestTier = parseTerraArtsTier(entry.substring(0, separator));
            if (chestTier < 0) {
                continue;
            }
            for (String lockToken : entry.substring(separator + 1).split(",")) {
                int lockTier = parseTerraArtsTier(lockToken);
                if (lockTier >= 0) {
                    result[chestTier][lockTier] = true;
                }
            }
        }
        return result;
    }

    private static int parseTerraArtsTier(String rawTier) {
        if (rawTier == null) {
            return -1;
        }
        String value = rawTier.trim().toLowerCase(Locale.ROOT);
        if ("iron".equals(value) || "wood".equals(value) || "wooden".equals(value)) {
            return 0;
        }
        if ("gold".equals(value)) {
            return 1;
        }
        if ("diamond".equals(value)) {
            return 2;
        }
        if ("gem".equals(value) || "gemstone".equals(value)) {
            return 3;
        }
        if ("darkness".equals(value)) {
            return 4;
        }
        try {
            int numeric = Integer.parseInt(value);
            return numeric >= 0 && numeric <= 4 ? numeric : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static double[] getTerraArtsRarityWeights() {
        return getTerraArtsChestWeights(
                "ChestRarityThresholds",
                "Per-tier weighted percentage for the lock and loot tier of naturally generated chests, in iron, gold, diamond, gemstone, darkness order. "
                        + "Use five non-negative values; they are normalized by their total, so 50,30,10,7,3 gives 50%, 30%, 10%, 7%, and 3%. "
                        + "Values do not need to add to exactly 100. This controls the required key and loot tier, not the chest's visual variant."
        );
    }

    private static int[] getTerraArtsChestRows() {
        int[] defaults = {1, 2, 3, 4, 5};
        Property property = config.get(
                TERRA_ARTS_WORLD_CATEGORY,
                "ChestRows",
                defaults,
                "Number of 9-slot inventory rows by TerraArts/TerraMine chest tier, in wooden, gold, diamond, gemstone, darkness order. "
                        + "Use five values from 1 to 54. Default: 1,2,3,4,5 rows. Requires restart."
        );
        int[] configured = property.getIntList();
        if (configured.length != defaults.length) {
            property.set(defaults);
            return defaults;
        }
        for (int rows : configured) {
            if (rows < 1 || rows > 54) {
                property.set(defaults);
                return defaults;
            }
        }
        return configured;
    }

    private static int[] getTerraArtsKeyMaxStackSizes() {
        int[] defaults = DEFAULT_TERRA_ARTS_KEY_MAX_STACK_SIZES.clone();
        Property property = config.get(
                TERRA_ARTS_CATEGORY,
                "KeyMaxStackSizes",
                defaults,
                "Maximum stack size for TerraArts keys in iron, gold, diamond, gemstone, darkness order. Use five values from 1 to 64. Default: 1,1,1,1,1."
        );
        int[] configured = property.getIntList();
        if (configured.length != defaults.length) {
            property.set(defaults);
            return defaults;
        }
        for (int value : configured) {
            if (value < 1 || value > 64) {
                property.set(defaults);
                return defaults;
            }
        }
        return configured;
    }

    public static int getTerraArtsKeyMaxStackSize(int metadata) {
        int[] limits = terraArtsKeyMaxStackSizes;
        if (limits == null || limits.length == 0) {
            return 1;
        }
        int index = metadata < 0 || metadata >= limits.length ? 0 : metadata;
        int limit = limits[index];
        return limit < 1 ? 1 : Math.min(limit, 64);
    }

    public static int getTerraArtsKeyMaxStackSize() {
        int[] limits = terraArtsKeyMaxStackSizes;
        if (limits == null || limits.length == 0) {
            return 1;
        }
        int maximum = 1;
        for (int limit : limits) {
            if (limit > maximum) {
                maximum = limit;
            }
        }
        return Math.min(maximum, 64);
    }

    public static int getPotionMaxStackSize() {
        return potionMaxStackSize < 1 ? 1 : Math.min(potionMaxStackSize, 64);
    }

    public static int getTntMaxStackSize() {
        return tntMaxStackSize < 1 ? 1 : Math.min(tntMaxStackSize, 64);
    }

    public static int getEyeOfEnderMaxStackSize() {
        return eyeOfEnderMaxStackSize < 1 ? 1 : Math.min(eyeOfEnderMaxStackSize, 64);
    }

    private static double[] getTerraArtsNaturalSpawnWeights() {
        return getTerraArtsChestWeights(
                "ChestNaturalSpawnWeights",
                "Per-tier weighted percentage for the visual chest variant of naturally generated chests, in wooden, gold, diamond, gemstone, darkness order. "
                        + "Use five non-negative values; they are normalized by their total, so 66,33,11,3.3,1.1 gives the default visual weighting. "
                        + "Values do not need to add to exactly 100. This is independent from ChestRarityThresholds, which controls lock and loot tiers.",
                new double[]{66.0D, 33.0D, 11.0D, 3.3D, 1.1D}
        );
    }

    private static double[] getTerraArtsChestWeights(String propertyName, String comment) {
        return getTerraArtsChestWeights(
                propertyName,
                comment,
                new double[]{50.0D, 30.0D, 10.0D, 7.0D, 3.0D}
        );
    }

    private static double[] getTerraArtsChestWeights(
            String propertyName,
            String comment,
            double[] defaults
    ) {
        Property property = config.get(
                TERRA_ARTS_WORLD_CATEGORY,
                propertyName,
                defaults,
                comment
        );
        double[] configured = property.getDoubleList();
        if (configured.length != defaults.length) {
            property.set(defaults);
            return normalizeTerraArtsChestWeights(defaults);
        }
        double total = 0.0D;
        for (double weight : configured) {
            if (Double.isNaN(weight) || Double.isInfinite(weight) || weight < 0.0D) {
                property.set(defaults);
                return normalizeTerraArtsChestWeights(defaults);
            }
            total += weight;
        }
        if (total <= 0.0D || Double.isInfinite(total)) {
            property.set(defaults);
            return normalizeTerraArtsChestWeights(defaults);
        }
        // Store normalized weights so the generator can select a tier with a
        // single [0,1) roll, while the config remains percentage-oriented.
        for (int i = 0; i < configured.length; i++) {
            configured[i] /= total;
        }
        return configured;
    }

    private static double[] normalizeTerraArtsChestWeights(double[] values) {
        double[] normalized = values.clone();
        double total = 0.0D;
        for (double value : normalized) {
            total += value;
        }
        if (total <= 0.0D || Double.isInfinite(total) || Double.isNaN(total)) {
            return new double[]{0.5D, 0.3D, 0.1D, 0.07D, 0.03D};
        }
        for (int i = 0; i < normalized.length; i++) {
            normalized[i] /= total;
        }
        return normalized;
    }

    private static boolean getChromatiCraftNetherStructureEnabled(String structureName, boolean defaultValue) {
        return config.getBoolean(
                "NetherStructure" + structureName + "Enabled",
                "chromaticraft",
                defaultValue,
                "If false, ChromatiCraft will not generate the " + structureName + " Nether structure. Requires restart."
        );
    }

    private static int getChromatiCraftNetherStructureY(String structureName, int defaultValue) {
        return config.getInt(
                "NetherStructure" + structureName + "Y",
                "chromaticraft",
                defaultValue,
                1,
                255,
                "Y level used when ChromatiCraft generates the " + structureName + " Nether structure. Requires restart."
        );
    }

    public static boolean isChromatiCraftNetherStructureEnabled(String structureName) {
        String key = normalizeConfigName(structureName);
        if ("hut".equals(key)) return chromatiCraftNetherStructureHutEnabled;
        if ("temple".equals(key)) return chromatiCraftNetherStructureTempleEnabled;
        if ("maze".equals(key)) return chromatiCraftNetherStructureMazeEnabled;
        if ("spiral".equals(key)) return chromatiCraftNetherStructureSpiralEnabled;
        if ("diorama".equals(key)) return chromatiCraftNetherStructureDioramaEnabled;
        return true;
    }

    public static boolean isChromatiCraftCrystalDimensionAllowed(int dimensionId) {
        if (containsInt(chromatiCraftCrystalDimensionBlacklist, dimensionId)) {
            return false;
        }
        return chromatiCraftCrystalDimensionWhitelist == null
                || chromatiCraftCrystalDimensionWhitelist.length == 0
                || containsInt(chromatiCraftCrystalDimensionWhitelist, dimensionId);
    }

    public static int getChromatiCraftNetherStructureYLevel(String structureName) {
        String key = normalizeConfigName(structureName);
        if ("hut".equals(key)) return chromatiCraftNetherStructureHutY;
        if ("temple".equals(key)) return chromatiCraftNetherStructureTempleY;
        if ("maze".equals(key)) return chromatiCraftNetherStructureMazeY;
        if ("spiral".equals(key)) return chromatiCraftNetherStructureSpiralY;
        if ("diorama".equals(key)) return chromatiCraftNetherStructureDioramaY;
        return 128;
    }

    public static boolean isLegendGearMysticShrubDimensionAllowed(int dimensionId) {
        return containsInt(legendGearLegacyMysticShrubDimensionWhitelist, dimensionId);
    }

    public static boolean isLegendGearBombFlowerDimensionAllowed(int dimensionId) {
        return containsInt(legendGearLegacyBombFlowerDimensionWhitelist, dimensionId);
    }

    public static boolean isPostProcessingDimensionAllowed(int dimensionId) {
        if (containsInt(postProcessDimensionBlacklist, dimensionId)) {
            return false;
        }
        return postProcessDimensionWhitelist == null
                || postProcessDimensionWhitelist.length == 0
                || containsInt(postProcessDimensionWhitelist, dimensionId);
    }

    public static float getPostProcessWorldBloomPreblurResolutionScale() {
        return postProcessWorldBloomPreblurResolutionScale;
    }

    public static PostProcessDimensionSettings getPostProcessSettings(int dimensionId) {
        PostProcessDimensionSettings settings = postProcessDimensionOverrides == null
                ? null
                : postProcessDimensionOverrides.get(dimensionId);
        if (settings != null) {
            return settings;
        }
        if (postProcessGlobalSettings == null) {
            postProcessGlobalSettings = PostProcessDimensionSettings.fromGlobal();
        }
        return postProcessGlobalSettings;
    }

    public static boolean isPostProcessingEnabledForDimension(int dimensionId) {
        return enablePostProcessing
                && isPostProcessingDimensionAllowed(dimensionId)
                && getPostProcessSettings(dimensionId).enabled;
    }

    public static boolean isPostProcessingActiveForDimension(int dimensionId) {
        if (!isPostProcessingEnabledForDimension(dimensionId)) {
            return false;
        }
        PostProcessDimensionSettings settings = getPostProcessSettings(dimensionId);
        return Math.abs(settings.gamma - 0.5F) > 0.001F
                || Math.abs(settings.brightness) > 0.001F
                || Math.abs(settings.contrast) > 0.001F
                || Math.abs(settings.exposure) > 0.001F
                || Math.abs(settings.saturationPercent) > 0.001F
                || Math.abs(settings.vibrancyPercent) > 0.001F
                || Math.abs(settings.luminosityPercent) > 0.001F
                || Math.abs(settings.redMultiplier - 1.0F) > 0.001F
                || Math.abs(settings.greenMultiplier - 1.0F) > 0.001F
                || Math.abs(settings.blueMultiplier - 1.0F) > 0.001F
                || settings.bloomStrengthPercent > 0.0F;
    }

    public static float getPostProcessExposureForDimension(int dimensionId) {
        return getPostProcessSettings(dimensionId).exposure;
    }

    public static boolean isPostProcessCelestialBloomDimensionAllowed(int dimensionId) {
        if (containsInt(postProcessCelestialBloomDimensionBlacklist, dimensionId)) {
            return false;
        }
        return postProcessCelestialBloomDimensionWhitelist == null
                || postProcessCelestialBloomDimensionWhitelist.length == 0
                || containsInt(postProcessCelestialBloomDimensionWhitelist, dimensionId);
    }

    public static boolean isCelestialFogHorizonDimensionAllowed(int dimensionId) {
        if (containsInt(celestialFogHorizonDimensionBlacklist, dimensionId)) {
            return false;
        }
        return celestialFogHorizonDimensionWhitelist == null
                || celestialFogHorizonDimensionWhitelist.length == 0
                || containsInt(celestialFogHorizonDimensionWhitelist, dimensionId);
    }

    public static boolean isCelestialFogChanceEventDimensionAllowed(int dimensionId) {
        if (containsInt(celestialFogChanceEventDimensionBlacklist, dimensionId)) {
            return false;
        }
        return celestialFogChanceEventDimensionWhitelist == null
                || celestialFogChanceEventDimensionWhitelist.length == 0
                || containsInt(celestialFogChanceEventDimensionWhitelist, dimensionId);
    }

    public static boolean isHostileMobSpawnGracePeriodDimensionAllowed(int dimensionId) {
        if (containsInt(hostileMobSpawnGracePeriodDimensionBlacklist, dimensionId)) {
            return false;
        }
        return hostileMobSpawnGracePeriodDimensionWhitelist == null
                || hostileMobSpawnGracePeriodDimensionWhitelist.length == 0
                || containsInt(hostileMobSpawnGracePeriodDimensionWhitelist, dimensionId);
    }

    private static boolean containsInt(int[] values, int needle) {
        if (values == null) {
            return false;
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] == needle) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeConfigName(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT).replace("_", "").replace("-", "").replace(" ", "");
    }

    private static final String NEP_CATEGORY = "notenoughpets";

    /**
     * NotEnoughPets features (parrots, crows, shoulder perching, cat/dog/wolf/mooshroom variants, village strays),
     * built on the vanilla entities and RiftFlux systems instead of NotEnoughPets' replacement entities.
     */
    private static void loadNotEnoughPetsConfig(Configuration config) {
        String c = NEP_CATEGORY;
        enableNotEnoughPetsModule = config.getBoolean("EnableModule", c, true,
                "Enables the NotEnoughPets module: parrots and crows (tameable, shoulder perching, pet roster), extra random cat, dog and wolf textures on the vanilla ocelot and wolf, brown mooshrooms, village stray cats and dogs and swamp hut black cats. Remove the separate NotEnoughPets mod when using this. Requires restart.");

        nepParrots = config.getBoolean("EnableParrots", c, true, "Adds parrots. Requires restart.");
        nepCrows = config.getBoolean("EnableCrows", c, true, "Adds crows (parrot model with crow textures and sounds). Requires restart.");
        nepParrotSpawnWeight = config.getInt("ParrotSpawnWeight", c, 10, 0, 1000,
                "Natural spawn weight of parrots in every jungle-type biome (Forge JUNGLE biome tag), through the RiftFlux mob spawning system. A MobSpawning whitelist row for the parrot replaces this default. 0 disables natural spawning. Requires restart.");
        nepParrotMaxGroup = config.getInt("ParrotMaxGroup", c, 2, 1, 16, "Largest natural parrot group. Requires restart.");
        nepCrowSpawnWeight = config.getInt("CrowSpawnWeight", c, 8, 0, 1000,
                "Natural spawn weight of crows in forests and snowy coniferous biomes (never jungles), through the RiftFlux mob spawning system. A MobSpawning whitelist row for the crow replaces this default. 0 disables natural spawning. Requires restart.");
        nepCrowMaxGroup = config.getInt("CrowMaxGroup", c, 3, 1, 16, "Largest natural crow group. Requires restart.");

        String itemFormat = " Format: modid:item[@meta]|value or ore:name|value; @* matches any metadata, an ore name may use * as a wildcard.";
        String healFormat = " Value is the health restored; leave it out to use the food's own value (or the default amount for non-food items). Empty list: no healing food.";
        nepParrotTamingItems = config.getStringList("ParrotTamingItems", c,
                new String[]{"minecraft:wheat_seeds|10", "minecraft:pumpkin_seeds|10", "minecraft:melon_seeds|10",
                        "etfuturum:beetroot_seeds|10", "ore:seedBeetroot|10", "ore:listAllseed|10"},
                "Items that may tame a wild parrot, with the chance per item fed in percent (10) or as a fraction 0-1. Tamed parrots breed with the same items." + itemFormat);
        nepParrotHealingItems = config.getStringList("ParrotHealingItems", c,
                new String[]{"minecraft:wheat_seeds", "minecraft:pumpkin_seeds", "minecraft:melon_seeds",
                        "etfuturum:beetroot_seeds", "ore:seedBeetroot", "ore:listAllseed"},
                "Items that heal a tamed parrot." + healFormat + itemFormat);
        nepParrotHealDefault = config.getFloat("ParrotHealDefaultAmount", c, 1.0F, 0.0F, 100.0F,
                "Health a parrot healing item restores when its entry has no value and it is not food.");
        nepCrowTamingItems = config.getStringList("CrowTamingItems", c, new String[]{"minecraft:cookie|10"},
                "Items that may tame a wild crow, with the chance per item fed in percent (10) or as a fraction 0-1. Tamed crows breed with the same items." + itemFormat);
        nepCrowHealingItems = config.getStringList("CrowHealingItems", c, new String[]{"minecraft:cookie"},
                "Items that heal a tamed crow." + healFormat + itemFormat);
        nepCrowHealDefault = config.getFloat("CrowHealDefaultAmount", c, 1.0F, 0.0F, 100.0F,
                "Health a crow healing item restores when its entry has no value and it is not food.");
        nepParrotCookiePoison = config.getBoolean("ParrotCookiePoison", c, true,
                "Feeding a cookie to a parrot poisons it (crows eat cookies safely).");
        nepParrotCookieKills = config.getBoolean("ParrotCookieKills", c, false,
                "If true, a cookie kills a parrot outright instead of only poisoning it. Needs ParrotCookiePoison.");
        nepShoulderPerching = config.getBoolean("ShoulderPerching", c, true,
                "Tamed parrots and crows following their owner land on the owner's shoulders when they bump into them. They hop off when the owner falls, swims, rides, flies, takes damage or dies. Requires restart.");
        nepShoulderDismountFallHeight = config.getFloat("ShoulderDismountFallHeight", c, 1.1F, 0.0F, 64.0F,
                "Fall distance in blocks at which perched birds hop off.");
        nepParrotMimicry = config.getBoolean("ParrotMimicry", c, true,
                "Parrots now and then imitate a nearby mob from ParrotMimicSounds.");
        nepParrotImitatePercent = config.getInt("ParrotImitatePercent", c, 100, 0, 100,
                "How often parrots imitate, as a percentage of the 1.12 rate.");
        nepParrotAmbientPercent = config.getInt("TamedParrotAmbientPercent", c, 100, 0, 100,
                "How often tamed parrots and crows make their idle sound, as a percentage of the normal rate.");
        nepParrotMimicSounds = config.getStringList("ParrotMimicSounds", c, new String[]{
                "net.minecraft.entity.monster.EntityBlaze|mob.blaze.breathe|1.8",
                "net.minecraft.entity.monster.EntityCaveSpider|mob.spider.say|1.8",
                "net.minecraft.entity.monster.EntityCreeper|creeper.primed|1.8",
                "net.minecraft.entity.boss.EntityDragon|mob.enderdragon.growl|1.8",
                "net.minecraft.entity.monster.EntityEnderman|mob.endermen.idle|1.7",
                "net.minecraft.entity.monster.EntityGhast|mob.ghast.moan|1.8",
                "net.minecraft.entity.monster.EntityMagmaCube|mob.magmacube.big|1.8",
                "net.minecraft.entity.monster.EntityPigZombie|mob.zombiepig.zpig|1.8",
                "net.minecraft.entity.monster.EntitySilverfish|mob.silverfish.say|1.8",
                "net.minecraft.entity.monster.EntitySkeleton|mob.skeleton.say|1.7",
                "net.minecraft.entity.monster.EntitySlime|mob.slime.big|1.8",
                "net.minecraft.entity.monster.EntitySpider|mob.spider.say|1.8",
                "net.minecraft.entity.boss.EntityWither|mob.wither.idle|1.8",
                "net.minecraft.entity.monster.EntityZombie|mob.zombie.say|1.8"},
                "Mobs parrots imitate. Format: entity ID or class name|sound|pitch. Subclasses of a listed class are imitated with its sound. Unknown entities are skipped.");
        nepParrotsDance = config.getBoolean("ParrotsDance", c, true,
                "Parrots within 3.5 blocks of a playing jukebox dance. Requires restart.");
        nepDisabledParrotVariants = config.getStringList("DisabledParrotVariants", c, new String[0],
                "Parrot variants never given to new parrots: red_blue, blue, green, yellow_blue, grey, african_grey, black, dusky, galah, golden, rainbow, rosy_faced, white. Existing parrots keep theirs.");
        nepDisabledCrowVariants = config.getStringList("DisabledCrowVariants", c, new String[0],
                "Crow variants never given to new crows: red_blue, blue, green, yellow_blue, grey. Existing crows keep theirs.");

        nepCatBreeds = config.getBoolean("EnableCatBreeds", c, true,
                "Ocelots and cats use the extra cat textures (stray, swamp hut and tamed cats). Requires restart.");
        nepDogBreeds = config.getBoolean("EnableDogBreeds", c, true,
                "Wolves use the extra wolf colours and dog breed textures (village strays). Requires restart.");
        nepWildWolfColours = config.getBoolean("WildWolfColours", c, true,
                "Naturally spawned wolves get a random wolf colour (ashen, black, chestnut, rusty, snowy, spotted, striped, woods or the normal pale wolf).");
        nepWildWolfNormalChance = config.getInt("WildWolfNormalColourChance", c, 50, 0, 100,
                "Percent of naturally spawned wolves that keep the normal pale wolf colour; the rest get a random enabled colour.");
        nepTamedOcelotsBecomeRandomCat = config.getBoolean("TamedOcelotsBecomeRandomCat", c, false,
                "If true, taming a wild ocelot turns it into a random cat breed (like vanilla). If false it stays an ocelot; cat breeds come from village strays and swamp huts.");
        nepTamedWolvesBecomeRandomDog = config.getBoolean("TamedWolvesBecomeRandomDog", c, false,
                "If true, taming a wild wolf turns it into a random dog breed. If false it keeps its wolf colour.");
        nepDisabledCatBreeds = config.getStringList("DisabledCatBreeds", c, new String[0],
                "Cat breeds never given to new cats: tuxedo, red_tabby, siamese, british_shorthair, calico, persian, ragdoll, white, jellie, black, brown_tabby, gray_tabby, juno, willie, lily, boo, winslow, blitzkrieg, princess, cocoa. Existing cats keep theirs.");
        nepDisabledDogBreeds = config.getStringList("DisabledDogBreeds", c, new String[0],
                "Dog breeds never given to new dogs: blocco, white_terrier, red_shiba_inu, beagle, pug, border_collie, boston_terrier, st_bernard, golden_retriever, siberian_husky, black_mountain_feist. Existing dogs keep theirs.");
        nepDisabledWolfColours = config.getStringList("DisabledWolfColours", c, new String[0],
                "Wolf colours never given to new wolves: rusty, chestnut, ashen, black, snowy, spotted, striped, woods. Existing wolves keep theirs.");
        nepCatTamingItems = config.getStringList("CatTamingItems", c, new String[]{"minecraft:fish@*|33"},
                "Items that may tame a wild ocelot or stray cat within 3 blocks, with the chance per item fed in percent or as a fraction 0-1. Replaces the vanilla raw fish taming." + itemFormat);
        nepCatHealingItems = config.getStringList("CatHealingItems", c,
                new String[]{"minecraft:fish@0", "ore:codRaw", "ore:salmonRaw", "ore:listAllfishraw"},
                "Items that heal a tamed cat." + healFormat + itemFormat);
        nepCatHealDefault = config.getFloat("CatHealDefaultAmount", c, 2.0F, 0.0F, 100.0F,
                "Health a cat healing item restores when its entry has no value and it is not food.");
        nepDogTamingItems = config.getStringList("DogTamingItems", c, new String[]{"minecraft:bone|33"},
                "Items that may tame a wild wolf or stray dog, with the chance per item fed in percent or as a fraction 0-1. Replaces the vanilla bone taming." + itemFormat);
        nepDogHealingItems = config.getStringList("DogHealingItems", c, new String[]{"minecraft:beef", "ore:listAllmeatraw"},
                "Items that heal a tamed dog or wolf, in addition to vanilla wolf food." + healFormat + itemFormat);
        nepDogHealDefault = config.getFloat("DogHealDefaultAmount", c, 3.0F, 0.0F, 100.0F,
                "Health a dog healing item restores when its entry has no value and it is not food.");
        nepCatIdleSoundPercent = config.getInt("TamedCatIdleSoundPercent", c, 25, 0, 100,
                "How often tamed cats meow and purr, as a percentage of the vanilla rate.");
        nepDogIdleSoundPercent = config.getInt("TamedDogIdleSoundPercent", c, 50, 0, 100,
                "How often tamed dogs and wolves pant, bark and whine, as a percentage of the vanilla rate.");
        nepCatCollars = config.getBoolean("CatCollars", c, true,
                "Tamed cats wear a collar (red by default) that their owner can dye with any dye, like a wolf's. Needs EnableCatBreeds. Requires restart.");
        nepCatSounds = config.getBoolean("CatSounds", c, true,
                "Cats use NotEnoughPets sounds: strays meow, wild cats beg while following someone holding fish, ocelots have their own calls, and cats munch when fed. Needs EnableCatBreeds. Requires restart.");
        String newborn = " 0: the baby is born wild. 1: it belongs to its parent's owner (vanilla). 2: it belongs to the player who bred the parents, or the parent's owner when nobody did.";
        nepNewbornOwnerCat = config.getInt("NewbornOwnerCat", c, 2, 0, 2, "Who owns a kitten born to tamed cats." + newborn);
        nepNewbornOwnerDog = config.getInt("NewbornOwnerDog", c, 2, 0, 2, "Who owns a puppy born to tamed dogs or wolves." + newborn);
        nepNewbornOwnerBird = config.getInt("NewbornOwnerBird", c, 2, 0, 2, "Who owns a chick born to tamed parrots or crows." + newborn);

        // Ocelots are plain wild ocelots; cats are ocelots wearing a cat breed (stray cats). Tamed ones never hunt.
        nepOcelotBehaviour = config.getBoolean("OcelotBehaviour", c, true,
                "Master switch for the ocelot and stray cat options below (kittens, prey, wild breeding, fighting back). Off keeps vanilla ocelot behaviour with no added hooks. Requires restart.");
        nepOcelotJungleSpawns = config.getBoolean("OcelotJungleSpawns", c, true,
                "Ocelots spawn in every Forge JUNGLE biome (modded jungles too) instead of only vanilla jungles, through the RiftFlux spawn system. A MobSpawning whitelist row for ocelots replaces this. Requires restart.");
        nepOcelotSpawnWeight = config.getInt("OcelotSpawnWeight", c, 2, 0, 100, "Spawn weight of ocelots in jungle biomes (vanilla 2). Requires restart.");
        nepOcelotMaxGroup = config.getInt("OcelotMaxGroup", c, 1, 1, 8, "Largest group of adult ocelots spawned together (vanilla 1). Requires restart.");
        nepOcelotKittenChance = config.getInt("OcelotKittenChance", c, 11, 0, 100,
                "Percent chance a newly spawned wild ocelot comes with kittens (vanilla: 14 percent, always 2). Needs OcelotBehaviour.");
        nepOcelotKittenMin = config.getInt("OcelotKittenMin", c, 1, 1, 8, "Fewest kittens a wild ocelot spawns with. Needs OcelotBehaviour.");
        nepOcelotKittenMax = config.getInt("OcelotKittenMax", c, 3, 1, 8, "Most kittens a wild ocelot spawns with. Needs OcelotBehaviour.");
        nepCatKittenChance = config.getInt("StrayCatKittenChance", c, 11, 0, 100,
                "Percent chance a newly spawned stray cat (village stray, spawn egg) comes with kittens of its breed. Needs OcelotBehaviour.");
        nepCatKittenMin = config.getInt("StrayCatKittenMin", c, 1, 1, 8, "Fewest kittens a stray cat spawns with. Needs OcelotBehaviour.");
        nepCatKittenMax = config.getInt("StrayCatKittenMax", c, 3, 1, 8, "Most kittens a stray cat spawns with. Needs OcelotBehaviour.");
        String[] defaultPrey = new String[]{"Chicken", "com.wildmobsmod.entity.passive.mouse.EntityMouse",
                "drzhark.mocreatures.entity.animal.MoCEntityMouse"};
        String preyHelp = " Entries are entity names (Chicken), class simple names or full class names; subclasses of a listed class count. Unknown names match nothing. Empty: they hunt nothing. Needs OcelotBehaviour. Requires restart.";
        nepOcelotPrey = config.getStringList("OcelotPrey", c, defaultPrey, "Mobs wild ocelots hunt (vanilla: chickens)." + preyHelp);
        nepCatPrey = config.getStringList("StrayCatPrey", c, defaultPrey, "Mobs untamed stray cats hunt." + preyHelp);
        nepOcelotHuntChance = config.getInt("OcelotHuntChance", c, 500, 1, 10000,
                "A wild ocelot looks for prey on average once every this many ticks (vanilla 750 for chickens). Needs OcelotBehaviour.");
        nepCatHuntChance = config.getInt("StrayCatHuntChance", c, 500, 1, 10000,
                "An untamed stray cat looks for prey on average once every this many ticks. Needs OcelotBehaviour.");
        nepOcelotWildBreeding = config.getBoolean("OcelotWildBreeding", c, false,
                "Wild ocelots can breed with each other when both are in love. Off: only tamed ones breed (vanilla). Needs OcelotBehaviour.");
        nepCatWildBreeding = config.getBoolean("StrayCatWildBreeding", c, false,
                "Untamed stray cats can breed with each other when both are in love. Off: only tamed ones breed (vanilla). Needs OcelotBehaviour.");
        nepOcelotRetaliate = config.getBoolean("OcelotFightBack", c, true,
                "A wild ocelot that is attacked fights back (pouncing with Battle Cats' Pounce) instead of fleeing, until it loses track of the attacker. They never start fights with players. Needs OcelotBehaviour. Requires restart.");
        nepCatRetaliate = config.getBoolean("StrayCatFightBack", c, true,
                "An untamed stray cat that is attacked fights back the same way. Needs OcelotBehaviour. Requires restart.");
        nepDogBreedScale = config.getBoolean("DogBreedScale", c, true,
                "Dog breeds render at their breed size (pugs are small, St. Bernards large). Visual only. Requires restart.");

        nepVillageStrays = config.getBoolean("VillageStrays", c, true,
                "Villages slowly gain untamed stray cats and dogs of random breeds, which can be tamed with CatTamingItems and DogTamingItems. Requires restart.");
        nepStrayDimensions = config.get(c, "StrayDimensions", new int[]{0}, "Dimensions whose villages gain strays.").getIntList();
        nepVillageStrayCapCat = config.getInt("VillageStrayCapCat", c, 10, 0, 100,
                "Most stray cats a village holds; the village's size also limits it.");
        nepVillageStrayCapDog = config.getInt("VillageStrayCapDog", c, 10, 0, 100,
                "Most stray dogs a village holds; the village's size also limits it.");
        nepStrayCatFraction = config.getFloat("VillageStrayCatFraction", c, 0.75F, 0.0F, 1.0F,
                "Share of village strays that are cats; the rest are dogs.");
        nepVillageStrayRatePercent = config.getInt("VillageStrayRatePercent", c, 50, 0, 100,
                "Every 1.5 seconds each village below its stray limits tries to add a stray this percent of the time.");
        nepStrayCapFromVillageRadius = config.getBoolean("StrayCapFromVillageRadius", c, true,
                "Limit strays by village area (one per 500 square blocks) instead of by villagers and doors. Use true with mods that replace villagers.");
        nepSwampHutCats = config.getBoolean("SwampHutCats", c, true,
                "A black cat spawns in each newly generated swamp hut, next to the witch. Requires restart.");
        nepSwampHutCatNames = config.getStringList("SwampHutCatNames", c, new String[]{
                "Salem", "Midnight", "Shadow", "Onyx", "Jinx", "Nyx", "Hex", "Binx", "Soot", "Smudge",
                "Licorice", "Pepper", "Ebony", "Phantom", "Raven", "Spooky", "Mystic", "Cinder", "Morticia", "Grimalkin"},
                "Names given to swamp hut black cats, picked at random. Empty: unnamed.");
        nepBrownMooshrooms = config.getBoolean("BrownMooshrooms", c, true,
                "Some mooshrooms are brown: brown texture, brown mushrooms on their back and brown mushrooms when sheared. Calves take after a random parent. Requires restart.");
        nepBrownMooshroomChance = config.getInt("BrownMooshroomChance", c, 25, 0, 100,
                "Percent of newly spawned mooshrooms that are brown.");
    }

    public static boolean isPostProcessingActive() {
        return enablePostProcessing && (
                postProcessSaturationPercent != 0.0F
                        || postProcessVibrancyPercent != 0.0F
                        || postProcessLuminosityPercent != 0.0F
                        || postProcessGamma != 0.5F
                        || postProcessBrightness != 0.0F
                        || postProcessContrast != 0.0F
                        || postProcessExposure != 0.0F
                        || postProcessRedMultiplier != 1.0F
                        || postProcessGreenMultiplier != 1.0F
                        || postProcessBlueMultiplier != 1.0F
                        || postProcessBloomStrengthPercent > 0.0F
        );
    }

}

package net.nmccoy.legendgear.legacy;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraftforge.common.util.EnumHelper;
import net.nmccoy.legendgear.LegendGear2;

import java.util.Arrays;

public final class LegendGear {
    public static CommonProxy proxy;
    public static CreativeTabs creativeTab = LegendGear2.legendgearTab;
    public static boolean prismaticXP;
    public static boolean antiGrinder;
    public static boolean magicMirrorAllowed = true;
    public static int magicMirrorDurability = 0;
    public static boolean emeraldShardsAllowed = true;
    public static boolean quiverAllowed = true;
    public static boolean heartsAllowed = true;
    public static boolean shrubsAllowed = true;
    public static boolean shrubSuperPrizes = true;
    public static boolean allowPFeather = true;
    public static boolean allowCaptureEgg;
    public static boolean allowMedallions = true;
    public static boolean allowBombs = true;
    public static boolean allowCandy = true;
    public static boolean enableBombArrows = true;
    public static boolean enableCraftyLoading;
    public static boolean subtleShrubs;
    public static boolean debugShrubs;
    public static boolean enableStarfall;
    public static boolean hookshotAnyBlock;
    public static boolean amuletsUseBaublesSlot;
    public static boolean medallionEffectsAffectPlayer;
    public static boolean whirlwindBootsDashSound;
    public static boolean whirlwindBootsUseDurability;
    public static double starbeamRailLaunchStrength = 1.2D;
    public static int starbeamRailConnectionRange = 64;
    public static boolean starbeamRailNoSlowdown;
    public static boolean starbeamRailNoFallDamage = true;
    public static boolean starbeamRailConnectAcrossTypes;
    public static boolean starbeamRailRightClickAnyDirection = true;
    public static boolean starbeamRailRightClickTravel;
    public static boolean infusedStarPiecesActAsStarbeamRails = true;
    public static boolean titanBandBlockBossPickup;
    public static String[] titanBandPickupBlacklist = new String[0];
    public static boolean titanBandKeepPassengerOnCarrierHurt;
    public static int titanBandDurability = 50;
    public static boolean headbandOfValorDamageBonusWithArmor;
    public static boolean headbandOfValorHeadBaubleDamageBonus;
    public static int headbandOfValorDurability = 150;
    public static float headbandOfValorBonusDamage = 3.0F;
    public static int maxBombBagCapacity = 50;
    public static int bombMaxStackSize = 16;
    public static int maxQuiverCapacity = 999;
    public static int bombDamage = 5;
    public static int bombFuseTime = 80;
    public static float bombExplosionStrength = 4.0F;
    public static boolean bombsIgniteExplosiveBlocks = true;
    public static boolean bombFlowerPlaceAnywhere;
    public static boolean bombFlowerPlaceOnAnyBlockNearLava;
    public static boolean bombFlowerPickupWithShears;
    public static boolean bombFlowerPickupWithSilkTouch;
    public static boolean bombFlowerMobTrigger = true;
    public static int clayJarItemCapacity = 512;
    public static boolean clayJarSneakPickupEnabled = true;
    public static boolean clayJarUndergroundGenEnabled;
    public static int clayJarUndergroundSpawnChance = 2;
    public static int clayJarUndergroundMinY = 12;
    public static int clayJarUndergroundMaxY = 48;
    public static String[] clayJarNaturalLootEntries = new String[0];
    public static int[] bombableBlocks = new int[0];
    public static int[] bombableBlockMetas = new int[0];
    public static int[] bombableBlockOreIds = new int[0];
    public static int[] quiverLeakBows = new int[0];
    public static int[] alsoCountAsSwords = new int[0];
    public static int[] extraHookshotBlocks = new int[0];
    public static int hookshotDurability = 256;
    public static float geoAmuletQuakeDamageMultiplier = 1.2F;
    public static int[] shrubDisabledBiomes = new int[0];
    public static int[] shrubBiomeWhitelist = new int[0];
    public static int[] shrubBiomeBlacklist = new int[0];
    public static double mysticShrubHeartChance = 0.2D;
    public static double mysticShrubShardChance = 0.2D;
    public static double mysticShrubArrowChance = 0.2D;
    public static double shrubJackpotChance = 0.05D;
    public static double shrubGenStarChance = 0.3D;
    public static int shrubRarity = 8;
    public static int shrubcount;
    public static int starFallRarity = 20 * 60 * 7 / 2;
    public static int fallenStarLifetime = 20 * 22;
    public static int magicBoomerangDamage = 6;
    public static int emeraldShardExchangeRate = 8;
    public static double emeraldDropMinMult = 0.4D;
    public static double emeraldDropScale = 0.6D;
    public static double heartMinMult = 0.4D;
    public static double heartDropScale = 0.6D;
    public static int maxHeartDrop = 10;

    public static Item magicMirror;
    public static Item emeraldShard;
    public static Item quiver;
    public static Item heartPickup;
    public static Item phoenixFeather;
    public static Item mysticSeed;
    public static Item earthMedallion;
    public static Item geoAmulet;
    public static Item windMedallion;
    public static Item aeroAmulet;
    public static Item fireMedallion;
    public static Item pyroAmulet;
    public static Item enderMedallion;
    public static Item magicBoomerang;
    public static Item bombItem;
    public static Item bombBag;
    public static Item titanBand;
    public static Item icarusWings;
    public static Item rockCandy;
    public static Item itemHookshot;
    public static Item itemKey;
    public static Item itemStardust;
    public static Item itemMagicPowder;
    public static Item itemSlimeSword;
    public static Item itemSimplePipes;
    public static Item itemMilkChocolate;
    public static Item itemHeadband;
    public static Item itemWindBoots;
    public static int enchantmentFocusID = 246;
    public static Enchantment enchantmentFocus;
    public static int enchantmentSoulTetherID = 247;
    public static Enchantment enchantmentSoulTether;
    public static Block mysticShrub;
    public static Block bombFlower;
    public static Block sugarCube;
    public static Block jarBlock;
    public static Block blockCaltrops;
    public static Block blockPedestal;
    public static Block blockPedestalTech;
    public static Block blockChained;
    public static Block blockGrindNode;
    /** Glint Rune coloured Starbeam Rails, indexed by rune metadata; null when disabled. */
    public static final Block[] glintStarRails = new Block[16];
    public static Block blockStarstone;
    public static Block blockSkybeam;

    public static net.minecraft.item.ItemArmor.ArmorMaterial armorHeadband =
            EnumHelper.addArmorMaterial("LG_HEADBAND", 0, new int[]{0, 0, 0, 0}, 0);
    public static net.minecraft.item.ItemArmor.ArmorMaterial armorFeathers =
            EnumHelper.addArmorMaterial("LG_FEATHERS", 11, new int[]{1, 3, 2, 1}, 15);
    public static net.minecraft.item.Item.ToolMaterial toolMaterialSlimeball =
            EnumHelper.addToolMaterial("LG_SLIME", 0, 131, 1.0F, 0.0F, 18);

    private LegendGear() {
    }

    public static void normalizeCompatibilityLists() {
        Arrays.sort(bombableBlocks);
        Arrays.sort(bombableBlockMetas);
        Arrays.sort(bombableBlockOreIds);
        Arrays.sort(quiverLeakBows);
        Arrays.sort(alsoCountAsSwords);
        Arrays.sort(extraHookshotBlocks);
        Arrays.sort(shrubDisabledBiomes);
        Arrays.sort(shrubBiomeWhitelist);
        Arrays.sort(shrubBiomeBlacklist);
    }
}

package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * "mocreeps.items" options for More Creeps items and their projectiles, read once when the item classes load
 * (item registration runs after riftflux.cfg is read). Defaults are the original 1.2.5 values.
 */
public final class ItemsConfig {
    private static final String CATEGORY = MoreCreepsConfig.ITEMS_CATEGORY;

    // Durability (0 = unbreakable).
    public static final int RAYGUN_DURABILITY = MoreCreepsConfig.itemDurability("Raygun", 128);
    public static final int SHRINK_RAY_DURABILITY = MoreCreepsConfig.itemDurability("ShrinkRay", 128);
    public static final int GROW_RAY_DURABILITY = MoreCreepsConfig.itemDurability("GrowRay", 128);
    public static final int GUN_DURABILITY = MoreCreepsConfig.itemDurability("Gun", 64);
    public static final int EXTINGUISHER_DURABILITY = MoreCreepsConfig.itemDurability("Extinguisher", 1024);
    public static final int EARTH_GEM_DURABILITY = MoreCreepsConfig.itemDurability("EarthGem", 32);
    public static final int FIRE_GEM_DURABILITY = MoreCreepsConfig.itemDurability("FireGem", 64);
    public static final int HEALING_GEM_DURABILITY = MoreCreepsConfig.itemDurability("HealingGem", 16);
    public static final int MINING_GEM_DURABILITY = MoreCreepsConfig.itemDurability("MiningGem", 64);
    public static final int SKY_GEM_DURABILITY = MoreCreepsConfig.itemDurability("SkyGem", 32);
    public static final int ARM_SWORD_DURABILITY = MoreCreepsConfig.itemDurability("ArmSword", 64);
    public static final int CAVEMAN_CLUB_DURABILITY = MoreCreepsConfig.itemDurability("CavemanClub", 64);
    public static final int GEM_SWORD_DURABILITY = MoreCreepsConfig.itemDurability("GemSword", 256);
    // Zebra armor: 1.2.5 material factor 25 times the vanilla per-slot base (11, 16, 15, 13).
    public static final int ZEBRA_HELMET_DURABILITY = MoreCreepsConfig.itemDurability("ZebraHelmet", 275);
    public static final int ZEBRA_BODY_DURABILITY = MoreCreepsConfig.itemDurability("ZebraBody", 400);
    public static final int ZEBRA_LEGS_DURABILITY = MoreCreepsConfig.itemDurability("ZebraLegs", 375);
    public static final int ZEBRA_BOOTS_DURABILITY = MoreCreepsConfig.itemDurability("ZebraBoots", 325);

    // Melee damage: the total hit damage in half-hearts, as 1.2.5 getDamageVsEntity returned it.
    public static final float ARM_SWORD_DAMAGE = MoreCreepsConfig.itemDamage("ArmSword", 5.0F);
    public static final float CAVEMAN_CLUB_DAMAGE = MoreCreepsConfig.itemDamage("CavemanClub", 4.0F);
    public static final float GEM_SWORD_DAMAGE = MoreCreepsConfig.itemDamage("GemSword", 25.0F);

    // Projectile and use damage.
    public static final float RAY_DAMAGE = MoreCreepsConfig.itemDamage("Raygun", 4.0F);
    public static final float PLAYER_BULLET_DAMAGE = MoreCreepsConfig.itemDamage("Gun", 4.0F);
    public static final float ARMY_GUY_BULLET_DAMAGE = MoreCreepsConfig.floating(CATEGORY, "ArmyGuyBulletDamage", 2.0F, 0.0F, 1000.0F,
            "Damage of an Army Guy's bullet in half-hearts. 1.2.5 default: 2.");
    public static final float LOYAL_ARMY_GUY_BULLET_DAMAGE = MoreCreepsConfig.floating(CATEGORY, "LoyalArmyGuyBulletDamage", 6.0F, 0.0F, 1000.0F,
            "Damage of a loyal (Army Gem) Army Guy's bullet in half-hearts. 1.2.5 default: 6.");
    public static final float NPC_BULLET_DAMAGE = MoreCreepsConfig.floating(CATEGORY, "NpcBulletDamage", 2.0F, 0.0F, 1000.0F,
            "Damage of bullets fired by other creatures such as Sneaky Sal, in half-hearts. 1.2.5 default: 2.");
    public static final float ROCKET_DAMAGE = MoreCreepsConfig.itemDamage("Rocket", 15.0F);
    public static final float ROCKET_SPLASH_DAMAGE = MoreCreepsConfig.floating(CATEGORY, "RocketSplashDamage", 10.0F, 0.0F, 1000.0F,
            "Damage a rocket deals to every creature within 5 blocks of its blast, in half-hearts. 1.2.5 default: 10.");
    public static final float FIRE_GEM_DAMAGE = MoreCreepsConfig.itemDamage("FireGem", 2.0F);
    public static final float MONEY_DAMAGE = MoreCreepsConfig.floating(CATEGORY, "MoneyPreacherDamage", 10.0F, 0.0F, 1000.0F,
            "Damage thrown money deals to a Preacher, in half-hearts. 1.2.5 default: 10.");
    public static final float GROW_RAY_PLAYER_DAMAGE = MoreCreepsConfig.floating(CATEGORY, "GrowRayPlayerDamage", 3.0F, 0.0F, 1000.0F,
            "Damage a grow ray fired by a creature deals to a player it hits, in half-hearts. 1.2.5 default: 3.");
    public static final float BATTERY_DAMAGE = MoreCreepsConfig.itemDamage("Battery", 1.0F);
    public static final float LIMBS_DAMAGE = MoreCreepsConfig.itemDamage("Limbs", 1.0F);
    public static final float PEE_BUCKET_DAMAGE = MoreCreepsConfig.itemDamage("PeeBucket", 1.0F);

    // Explosions.
    public static final float GOO_DONUT_EXPLOSION = MoreCreepsConfig.floating(CATEGORY, "GooDonutExplosionStrength", 3.85F, 0.0F, 20.0F,
            "Explosion strength of a thrown Goo Donut. 1.2.5 default: 3.85.");
    public static final float EVIL_EGG_EXPLOSION = MoreCreepsConfig.floating(CATEGORY, "EvilEggExplosionStrength", 2.0F, 0.0F, 20.0F,
            "Explosion strength of a thrown Evil Egg. 1.2.5 default: 2.");
    public static final float ROCKET_EXPLOSION = MoreCreepsConfig.floating(CATEGORY, "RocketExplosionStrength", 1.5F, 0.0F, 20.0F,
            "Explosion strength of a rocket hitting a block or creature. 1.2.5 default: 1.5.");
    public static final float ROCKET_PROXIMITY_EXPLOSION = MoreCreepsConfig.floating(CATEGORY, "RocketProximityExplosionStrength", 1.0F, 0.0F, 20.0F,
            "Explosion strength of a rocket detonating next to a creature it did not hit directly. 1.2.5 default: 1.");

    // Behaviour.
    public static final int GUN_COOLDOWN_TICKS = MoreCreepsConfig.integer(CATEGORY, "GunCooldownTicks", 8, 0, 1200,
            "Minimum ticks between two Gun shots of one player. The Gun also fires only once per right click.");
    public static final int MEDICINE_COOLDOWN_TICKS = MoreCreepsConfig.integer(CATEGORY, "MedicineCooldownTicks", 20, 0, 1200,
            "Minimum ticks between two doses of Medicine. 1.2.5 default: 20.");
    public static final boolean RAYS_AIM_AT_CROSSHAIR = MoreCreepsConfig.bool(CATEGORY, "ShotsAimAtCrosshair", true,
            "Raygun, gun, shrink ray and grow ray shots fired by a player fly straight to the middle of the screen. False: "
                    + "the 1.2.5 aim (shots leave from below and beside the eyes parallel to the view, and shrink bolts spread "
                    + "and drop).");
    public static final boolean PLAYER_SHOT_SPREAD = MoreCreepsConfig.bool(CATEGORY, "PlayerShotSpread", false,
            "Raygun, gun, shrink ray and grow ray shots fired by a player get a small random spread (the 1.2.5 shrink ray "
                    + "wobble, doubled while moving). Off: they fly straight.");
    public static final boolean PROJECTILES_PASS_PLANTS = MoreCreepsConfig.bool(CATEGORY, "ProjectilesPassThroughPlants", true,
            "Bullets, rays and shrink/grow bolts fly through blocks without a hitbox (tall grass, flowers, torches...). "
                    + "False stops them there, as in 1.2.5.");
    public static final boolean GROW_RAY_GROWS_FALLING_STARS = MoreCreepsConfig.bool(CATEGORY, "GrowRayGrowsFallingStars", true,
            "The grow ray makes landed LegendGear falling stars bigger and restarts their fade timer; a star grown to "
                    + "FallingStarBonusSize gives FallingStarBonusItems pieces when you walk into it.");
    public static final boolean FALLING_STAR_GROWTH_STARMETAL = MoreCreepsConfig.bool(CATEGORY, "FallingStarGrowthStarmetal", true,
            "The grow ray also grows falling stars turned into Starmetal, and their bonus gives extra Starmetal. Off: Starmetal "
                    + "stars cannot be grown.");
    public static final float FALLING_STAR_MAX_GROWTH = MoreCreepsConfig.floating(CATEGORY, "FallingStarMaxGrowth", 2.0F, 1.0F, 10.0F,
            "Largest size (1 = normal) the grow ray takes a falling star to.");
    public static final float FALLING_STAR_BONUS_SIZE = MoreCreepsConfig.floating(CATEGORY, "FallingStarBonusSize", 1.5F, 1.0F, 10.0F,
            "Size (1 = normal) from which a grown falling star gives FallingStarBonusItems pieces instead of one.");
    public static final int FALLING_STAR_BONUS_ITEMS = MoreCreepsConfig.integer(CATEGORY, "FallingStarBonusItems", 2, 1, 64,
            "Pieces a falling star grown to FallingStarBonusSize gives when you walk into it.");
    public static final float FALLING_STAR_GROW_STEP = MoreCreepsConfig.floating(CATEGORY, "FallingStarGrowStep", 0.25F, 0.01F, 10.0F,
            "How much each grow ray hit adds to a falling star's size (1 = normal size).");
    public static final boolean RAYS_AFFECT_ALL_MOBS = MoreCreepsConfig.bool(CATEGORY, "RaysAffectAllMobs", true,
            "Shrink and grow rays resize every mob (vanilla and other mods included; not players or bosses), not only the More Creeps creatures 1.2.5 allowed.");
    public static final boolean RAY_ALL_MOBS_SHRINK_KILLS = MoreCreepsConfig.bool(CATEGORY, "RayAllMobsShrinkKills", false,
            "With RaysAffectAllMobs: shooting a mob that is already at RayAllMobsMinSize with the shrink ray kills it, as it does "
                    + "More Creeps creatures. Off: it just stays at the smallest size.");
    public static final float RAY_ALL_MOBS_MIN_SIZE = MoreCreepsConfig.floating(CATEGORY, "RayAllMobsMinSize", 0.3F, 0.05F, 1.0F,
            "With RaysAffectAllMobs: the smallest size (1 = normal) the shrink ray takes other mobs to.");
    public static final float RAY_ALL_MOBS_MAX_SIZE = MoreCreepsConfig.floating(CATEGORY, "RayAllMobsMaxSize", 3.0F, 1.0F, 10.0F,
            "With RaysAffectAllMobs: the largest size (1 = normal) the grow ray takes other mobs to.");
    public static final float RAY_ALL_MOBS_STEP = MoreCreepsConfig.floating(CATEGORY, "RayAllMobsStep", 0.2F, 0.01F, 5.0F,
            "With RaysAffectAllMobs: how much each shrink or grow ray hit changes another mob's size (1 = normal size).");
    public static final boolean SHRINK_RAY_SCREEN_SHAKE = MoreCreepsConfig.bool(CATEGORY, "RayScreenShake", true,
            "Gently shakes the camera of a player while their shrink or grow ray bolt is in flight, like 1.2.5 (camera only; 1.2.5 moved the player).");
    public static final boolean EXTINGUISHER_EXTRAS = MoreCreepsConfig.bool(CATEGORY, "ExtinguisherExtras", false,
            "Enables the 1.12.2 revival's extinguisher extras: jetpack lift, lava to obsidian or stone, water to ice and damage to fire-immune creatures. 1.2.5 default: false.");

    private ItemsConfig() {
    }

    /** Loads this class, which reads (and registers) all of its options; called before the module saves the config. */
    public static void load() {
    }
}

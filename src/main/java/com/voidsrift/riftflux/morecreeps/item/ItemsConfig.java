package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * "mocreeps.items" options for More Creeps items and their projectiles, read once when the item classes load
 * (item registration runs after riftflux.cfg is read). Defaults are the original 1.2.5 values.
 */
public final class ItemsConfig {
    private static final String CATEGORY = MoreCreepsConfig.ITEMS_CATEGORY;

    // Durability (0 = unbreakable).
    public static final int RAYGUN_DURABILITY = MoreCreepsConfig.itemDurability("Raygun", 64);
    public static final int SHRINK_RAY_DURABILITY = MoreCreepsConfig.itemDurability("ShrinkRay", 128);
    public static final int GROW_RAY_DURABILITY = MoreCreepsConfig.itemDurability("GrowRay", 64);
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
    public static final boolean SHRINK_RAY_SCREEN_SHAKE = MoreCreepsConfig.bool(CATEGORY, "RayScreenShake", true,
            "Shakes the view of a player while their shrink or grow ray bolt is in flight, as in 1.2.5.");
    public static final boolean EXTINGUISHER_EXTRAS = MoreCreepsConfig.bool(CATEGORY, "ExtinguisherExtras", false,
            "Enables the 1.12.2 revival's extinguisher extras: jetpack lift, lava to obsidian or stone, water to ice and damage to fire-immune creatures. 1.2.5 default: false.");

    private ItemsConfig() {
    }
}

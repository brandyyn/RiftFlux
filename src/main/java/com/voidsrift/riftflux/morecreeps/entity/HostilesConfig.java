package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * "mocreeps.hostiles" options for the hostile and neutral More Creeps creatures. Every default is the original
 * 1.2.5 behaviour; the alternatives are the 1.12.2 revival's changes. Read once on first use (after riftflux.cfg has
 * loaded) so hot paths only touch these final fields.
 */
public final class HostilesConfig {
    public static final String CATEGORY = MoreCreepsConfig.CATEGORY + ".hostiles";

    /** Evil Scientist experiments strike real lightning (1.2.5) instead of a visual-only flash (1.12.2). */
    public static final boolean evilScientistRealLightning = MoreCreepsConfig.bool(CATEGORY, "EvilScientistRealLightning", true,
            "Evil Scientist experiments strike real lightning that sets fires, as in 1.2.5 (1.2.5 default: true). False shows a harmless flash like the 1.12.2 port.");

    /** 1.12.2 only let the Evil Scientist build a tower with a player within 20 blocks. */
    public static final boolean evilScientistNeedsNearbyPlayer = MoreCreepsConfig.bool(CATEGORY, "EvilScientistNeedsNearbyPlayer", false,
            "Evil Scientists only build their tower while a player is within 20 blocks, as in 1.12.2 (1.2.5 default: false).");

    /** 1.12.2 made the Evil Creature immune to explosions. */
    public static final boolean evilCreatureExplosionImmune = MoreCreepsConfig.bool(CATEGORY, "EvilCreatureExplosionImmune", false,
            "Evil Creatures take no explosion damage, as in 1.12.2 (1.2.5 default: false).");

    /** 1.12.2 gave the Evil Light 3 contact damage on players; in 1.2.5 it only set things on fire. */
    public static final boolean evilLightContactDamage = MoreCreepsConfig.bool(CATEGORY, "EvilLightContactDamage", false,
            "Evil Lights deal 3 damage to players they touch, as in 1.12.2 (1.2.5 default: false, they only set things on fire).");

    /** 1.2.5 cavemen build huts from the ground material; 1.12.2 always used snow. */
    public static final boolean cavemanHutGroundMaterial = MoreCreepsConfig.bool(CATEGORY, "CavemanHutGroundMaterial", true,
            "Caveman huts use the surrounding ground material (dirt, stone, sandstone, snow or ice), as in 1.2.5 (1.2.5 default: true). False always builds snow huts like 1.12.2.");

    /** 1.2.5 BlorpMaxSize: the largest size a grow ray can give a Blorp. */
    public static final int blorpMaxSize = MoreCreepsConfig.integer(CATEGORY, "BlorpMaxSize", 7, 6, 99,
            "Largest size a grow ray can make a Blorp (1.2.5 default: 7).");

    /** 1.2.5 DigbugInsurance: a dying Dig Bug refills the hole it dug. */
    public static final boolean digbugInsurance = MoreCreepsConfig.bool(CATEGORY, "DigbugInsurance", false,
            "A Dig Bug killed while digging refills its hole (1.2.5 default: false).");

    /** 1.12.2 Desert Lizards only fire at their current target, and their fireball hits for 6 without a blast. */
    public static final boolean desertLizardRevivalFireball = MoreCreepsConfig.bool(CATEGORY, "DesertLizardRevivalFireball", false,
            "Desert Lizards only fire while hunting a target, and their fireball deals 6 damage without exploding, as in 1.12.2 (1.2.5 default: false: they fire at any visible player within 30 blocks and the fireball deals 2 damage plus a small fiery explosion).");

    /** 1.12.2 lit the pyramid tomb with glowstone instead of the 1.2.5 torches. */
    public static final boolean pyramidGlowstoneTomb = MoreCreepsConfig.bool(CATEGORY, "PyramidGlowstoneTomb", false,
            "Opened pyramid tombs are lit by two glowstone blocks without a bed, as in 1.12.2 (1.2.5 default: false: two jack-o-lanterns and a bed).");

    private HostilesConfig() {
    }
}

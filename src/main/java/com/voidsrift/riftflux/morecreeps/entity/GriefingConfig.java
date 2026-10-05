package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * "mocreeps.griefing" options: one switch per More Creeps creature that changes blocks on its own. Each also still
 * needs the mobGriefing gamerule where it already did. Older switches (BabyMummySandTraps, BombGriefing,
 * GooGoatGrazing, DiscoMoleDanceFloor, FloobShipExplode, PonyCloudExplosionPower) keep their places. Read once on
 * first use so hot paths only touch these final fields.
 */
public final class GriefingConfig {
    public static final String CATEGORY = MoreCreepsConfig.CATEGORY + ".griefing";

    public static final boolean atomExplosion = flag("AtomExplosionGriefing", "Atoms' gravity-well explosions destroy blocks.");
    public static final boolean blorpEatsTrees = flag("BlorpEatsTrees", false, "Hungry Blorps eat leaves and logs (1.2.5 default: true).");
    public static final boolean bumPlantsFlowers = flag("BumPlantsFlowers", "Bums leave flowers on grass where they pee.");
    public static final boolean cavemanBuildsHuts = flag("CavemanBuildsHuts", "Cavemen clear a spot and build huts.");
    public static final boolean desertLizardFireballBreaksBlocks = flag("DesertLizardFireballBreaksBlocks", false, "Desert Lizard fireballs destroy blocks (1.2.5 default: true).");
    public static final boolean desertLizardFireballFire = flag("DesertLizardFireballFire", "Desert Lizard fireballs set fires.");
    public static final boolean digBugDigs = flag("DigBugDigs", "Dig Bugs dig holes.");
    public static final boolean evilScientistBuildsTower = flag("EvilScientistBuildsTower", "Evil Scientists build their towers. Off: no tower, so no experiments and no monster waves either.");
    public static final int evilScientistTowerRange = MoreCreepsConfig.integer(CATEGORY, "EvilScientistTowerRange", 48, 0, 256,
            "An Evil Scientist's tower is removed once no player is within this many blocks of it; 0 = never (it still goes "
                    + "when he dies, despawns or finishes his waves).");
    public static final boolean gooGoatExplosion = flag("GooGoatExplosionGriefing", false, "Goo Goat explosions destroy blocks (1.2.5 default: true).");
    public static final boolean lollimanExplosion = flag("LollimanExplosionGriefing", "An overfed Lolliman's explosion destroys blocks.");
    public static final boolean preacherBreaksBlocks = flag("PreacherBreaksBlocks", false, "Preachers break (and drop) the block above themselves to climb out, or above their victim to lift them (1.2.5 default: true).");
    public static final boolean creatureShots = flag("CreatureShotsGrief", false, "Ray gun shots and bullets fired by creatures melt ice, break glass and set fires (player shots are unaffected).");

    private GriefingConfig() {
    }

    private static boolean flag(String name, String comment) {
        return flag(name, true, comment);
    }

    private static boolean flag(String name, boolean defaultValue, String comment) {
        return MoreCreepsConfig.bool(CATEGORY, name, defaultValue, comment + " The mobGriefing gamerule must also allow it.");
    }
}

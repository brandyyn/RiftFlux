package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * Options for the More Creeps pets and mounts where the 1.12.2 revival changed 1.2.5 gameplay. Every default is the
 * 1.2.5 behaviour. Read once on first use, after riftflux.cfg has loaded, so hot paths never touch the Configuration.
 */
public final class PetsConfig {
    public static final String CATEGORY = "mocreeps.pets";

    public static final boolean GUINEA_PIG_HARD_LEVEL_TABLE = MoreCreepsConfig.bool(CATEGORY, "GuineaPigHardLevelTable", false,
            "Guinea Pigs use the steeper 1.12.2 experience table (200/600/1000...) instead of the 1.2.5 one (50/200/500...) (1.2.5 default: false).");

    public static final boolean MOUNT_COOKIES_RAISE_MAX_HEALTH = MoreCreepsConfig.bool(CATEGORY, "MountCookiesRaiseMaxHealth", false,
            "Every taming cookie fed to a Camel, Zebra or Rocket Giraffe permanently adds 10 max health, as in 1.12.2; otherwise it only heals 10 (1.2.5 default: false).");

    public static final boolean FAST_MOUNT_RIDING = MoreCreepsConfig.bool(CATEGORY, "FastMountRiding", false,
            "Ridden Camels, Zebras and Rocket Giraffes run at their own movement speed (roughly 2-3 times walking speed) like the earlier port; otherwise they gallop at walking speed with the 1.2.5 leaps (1.2.5 default: false).");

    public static final boolean ROCKET_GIRAFFE_EASY_TAMING = MoreCreepsConfig.bool(CATEGORY, "RocketGiraffeEasyTaming", false,
            "Rocket Giraffes need 1-7 cookies to tame as in 1.12.2 instead of 5-12 (1.2.5 default: false).");

    public static final boolean CHANCE_TAMING = MoreCreepsConfig.bool(CATEGORY, "ChanceTaming", true,
            "Rocket Giraffes, Camels, Zebras and Man Dogs are tamed like wolves: every favourite food fed has a TamingChance "
                    + "chance, and an empty hand shows what they like. False: they need a hidden number of foods and say how "
                    + "many are left, as in 1.2.5.");
    public static final int TAMING_CHANCE = MoreCreepsConfig.integer(CATEGORY, "TamingChance", 3, 1, 100,
            "With ChanceTaming: one in this many foods tames the creature (wolves: 3).");

    public static final boolean TROPHY_AUTO_PAYOUT = MoreCreepsConfig.bool(CATEGORY, "TrophyAutoPayout", false,
            "Achievement Trophies are invulnerable and pay out money on their own as in 1.12.2; otherwise you must smash them within 4 seconds (1.2.5 default: false).");

    public static final int TROPHY_DISTANCE = MoreCreepsConfig.integer(CATEGORY, "TrophyDistance", 3, 1, 10,
            "Furthest a Trophy appears in front of you, in blocks; it comes closer when the way is blocked (1.2.5: 3).");

    public static final boolean LOLLIMAN_REQUIRES_CARRIED_KID = MoreCreepsConfig.bool(CATEGORY, "LollimanRequiresCarriedKid", true,
            "The Lolliman only launches when a player brings the Kid riding on their shoulders; otherwise any nearby Kid triggers it as in 1.12.2 (1.2.5 default: true).");

    public static final boolean LOLLIMAN_TROPHY_EVERY_TIME = MoreCreepsConfig.bool(CATEGORY, "LollimanTrophyEveryTime", false,
            "Every Kid you bring to the Lolliman spawns the confetti Trophy; otherwise only the first one does, together with the achievement (1.2.5 default: false).");

    public static final boolean GUINEA_PIG_HOTEL = MoreCreepsConfig.bool(CATEGORY, "GuineaPigHotel", false,
            "A level 20 Guinea Pig given a diamond builds its hotel next to you (1.2.5 default: true).");

    public static final boolean ROCKET_GIRAFFE_SPRINT_GALLOP = MoreCreepsConfig.bool(CATEGORY, "RocketGiraffeSprintGallop", true,
            "A ridden Rocket Giraffe gallops while you hold sprint and jumps with the jump key. False: the jump key starts the "
                    + "gallop, as in 1.2.5.");
    public static final float ROCKET_GIRAFFE_JUMP_HEIGHT = MoreCreepsConfig.floating(CATEGORY, "RocketGiraffeJumpHeight", 1.1F, 0.0F, 10.0F,
            "Blocks a ridden Rocket Giraffe jumps when not galloping (RocketGiraffeSprintGallop).");
    public static final float ROCKET_GIRAFFE_GALLOP_JUMP_HEIGHT = MoreCreepsConfig.floating(CATEGORY, "RocketGiraffeGallopJumpHeight", 2.25F, 0.0F, 10.0F,
            "Blocks a galloping Rocket Giraffe jumps (RocketGiraffeSprintGallop).");
    public static final float ROCKET_GIRAFFE_RIDE_SPEED = MoreCreepsConfig.floating(CATEGORY, "RocketGiraffeRideSpeed", 0.2F, 0.01F, 1.0F,
            "Walking speed of a ridden Rocket Giraffe (RocketGiraffeSprintGallop; galloping is faster). 0.1 = the 1.2.5 speed, "
                    + "about a walking player.");

    public static final int SNOW_DEVIL_BITE_CHANCE = MoreCreepsConfig.integer(CATEGORY, "SnowDevilBiteChance", 10, 0, 1000,
            "One in this many tamed Snow Devils stays dangerous and still bites its owner; 0 makes every Snow Devil loyal (1.2.5 default: 10).");

    public static final boolean HOTDOG_FIRE_ATTACK = MoreCreepsConfig.bool(CATEGORY, "HotdogFireAttack", true,
            "Hotdogs fed redstone set nearby enemies of their owner on fire, stronger with a higher ATTACK skill (1.2.5 default: true).");

    private PetsConfig() {
    }

    /** Loads this class, which reads (and registers) all of its options; called before the module saves the config. */
    public static void load() {
    }
}

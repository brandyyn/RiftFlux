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

    public static final boolean TROPHY_AUTO_PAYOUT = MoreCreepsConfig.bool(CATEGORY, "TrophyAutoPayout", false,
            "Achievement Trophies are invulnerable and pay out money on their own as in 1.12.2; otherwise you must smash them within 4 seconds (1.2.5 default: false).");

    public static final boolean LOLLIMAN_REQUIRES_CARRIED_KID = MoreCreepsConfig.bool(CATEGORY, "LollimanRequiresCarriedKid", true,
            "The Lolliman only launches when a player brings the Kid riding on their shoulders; otherwise any nearby Kid triggers it as in 1.12.2 (1.2.5 default: true).");

    public static final int SNOW_DEVIL_BITE_CHANCE = MoreCreepsConfig.integer(CATEGORY, "SnowDevilBiteChance", 10, 0, 1000,
            "One in this many tamed Snow Devils stays dangerous and still bites its owner; 0 makes every Snow Devil loyal (1.2.5 default: 10).");

    public static final boolean HOTDOG_FIRE_ATTACK = MoreCreepsConfig.bool(CATEGORY, "HotdogFireAttack", true,
            "Hotdogs fed redstone set nearby enemies of their owner on fire, stronger with a higher ATTACK skill (1.2.5 default: true).");

    private PetsConfig() {
    }
}

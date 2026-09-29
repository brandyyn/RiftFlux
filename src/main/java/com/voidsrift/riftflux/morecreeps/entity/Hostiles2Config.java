package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * "mocreeps.hostiles" options for the Lawyer, Sneaky Sal, Thief, Rat Man, Prisoner, Preacher, Floobs, G, castle
 * creatures, robots, Growbot Gregg, Rock Monster and Invisible Man. Read once, on first use, after riftflux.cfg has
 * loaded. Every default is the original 1.2.5 behaviour; the alternatives are the 1.12.2 revival's changes.
 */
public final class Hostiles2Config {
    public static final String CATEGORY = "mocreeps.hostiles";

    public static final int JAIL_STYLE_BUILT = 0;
    public static final int JAIL_STYLE_PRISON_TEMPLATE = 1;

    public static final int jailStyle = MoreCreepsConfig.integer(CATEGORY, "JailStyle", JAIL_STYLE_BUILT, 0, 1,
            "0 = the 1.2.5 jail built underground by the Lawyer (confiscation chest, cells, pet cell, treasure; 1.2.5 default), "
                    + "1 = the 1.12.2 prison structure pasted near the player.");

    public static final boolean salBlackFriday = MoreCreepsConfig.bool(CATEGORY, "SalBlackFriday", false,
            "Sneaky Sal sells at half price on Black Friday, as in the 1.12.2 revival (off in 1.2.5).");

    public static final int salRipOffChance = MoreCreepsConfig.integer(CATEGORY, "SalRipOffChance", 9, 1, 1000,
            "One in this many RIPOFF SAL attempts succeeds; the rest bring out his rats (1.2.5: 9).");
    public static final boolean salRipOffFromShop = MoreCreepsConfig.bool(CATEGORY, "SalRipOffFromShop", true,
            "A successful rip-off takes one of the items currently shown in his shop. False: a random item from the 1.2.5 "
                    + "rip-off list (bandaid, gems, rays, gun, frisbee, extinguisher).");

    public static final boolean rockMonsterAlwaysHostile = MoreCreepsConfig.bool(CATEGORY, "RockMonsterAlwaysHostile", false,
            "Rock Monsters hunt players on sight as in the 1.12.2 revival; off keeps the 1.2.5 peaceful-until-provoked behaviour.");

    public static final boolean invisibleManGroupAnger = MoreCreepsConfig.bool(CATEGORY, "InvisibleManGroupAnger", false,
            "Hitting an Invisible Man angers the others nearby, as in the 1.12.2 revival (off in 1.2.5).");

    public static final boolean robotRareDrops = MoreCreepsConfig.bool(CATEGORY, "RobotRareDrops", false,
            "Robot Ted and Robot Todd drop RAM or batteries only 1 time in 5, as in the 1.12.2 revival; off keeps the 1.2.5 guaranteed drop.");

    public static final boolean gMultipleDrops = MoreCreepsConfig.bool(CATEGORY, "GMultipleDrops", false,
            "G drops up to three items from the 1.12.2 list; off keeps the 1.2.5 single drop that can be a grow ray, gum or gun.");

    public static final boolean growbotShootsPlayers = MoreCreepsConfig.bool(CATEGORY, "GrowbotShootsPlayers", true,
            "Growbot Gregg targets and shoots players as in 1.2.5; off limits him to resizable creatures as in the 1.12.2 revival.");

    private Hostiles2Config() {
    }

    /** Loads this class, which reads (and registers) all of its options; called before the module saves the config. */
    public static void load() {
    }
}

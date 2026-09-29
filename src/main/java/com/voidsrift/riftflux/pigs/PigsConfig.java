package com.voidsrift.riftflux.pigs;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for the Pigs module. Read while the coremod loads the config (they decide whether the pig
 * mixins load), so this class must not touch Minecraft classes.
 */
public final class PigsConfig {
    public static final String CATEGORY = "pigs";

    public static boolean enableModule = true;
    public static String[] tameItems = {"minecraft:carrot|33", "riftflux:barley|11"};
    public static boolean allowModdedHelmets = true;
    public static boolean fightWithoutHelmet;
    public static float attackDamage = 4.0F;
    public static float carrotStickSpeed = 0.65F;

    private PigsConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Tameable pigs. Tamed pigs are pets: they join the pet roster (follow, "
                + "wander, sit), get knocked down instead of dying, and use the pet roster health settings. Right-click "
                + "your pig with a helmet to put it on (shears take it off); it protects the pig like it protects a player.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, true, "Enables the Pigs module. Requires restart.");
        tameItems = config.getStringList("TameItems", CATEGORY, new String[]{"minecraft:carrot|33", "riftflux:barley|11"},
                "Items that can tame a wild pig. Like a wolf and its bones, each item fed rolls its tame chance: hearts when it works, smoke when it does not. Format: modid:item[@meta]|chance, "
                        + "chance in percent (e.g. 33) or as a fraction 0-1. Feeding a tamed pig these items breeds it as usual.");
        allowModdedHelmets = config.getBoolean("AllowModdedHelmets", CATEGORY, true,
                "Any item that can be worn as a helmet can go on a pig. Off: only vanilla (minecraft:) helmets.");
        fightWithoutHelmet = config.getBoolean("FightWithoutHelmet", CATEGORY, false,
                "Tamed pigs fight for their owner even without a helmet. Off: only helmeted pigs fight; the rest stay out of it.");
        attackDamage = config.getFloat("AttackDamage", CATEGORY, 4.0F, 0.0F, 100.0F,
                "Damage of a tamed pig's attack, in half-hearts (a tamed wolf does 4).");
        carrotStickSpeed = config.getFloat("CarrotStickSpeed", CATEGORY, 0.65F, 0.0F, 5.0F,
                "Top speed of a pig steered with a carrot on a stick (vanilla: 0.3). The default is about a ridden Rocket Giraffe's walk.");
    }
}

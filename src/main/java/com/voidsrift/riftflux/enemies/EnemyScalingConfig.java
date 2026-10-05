package com.voidsrift.riftflux.enemies;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for making every enemy tougher. Read while the coremod loads the config, so this class must not
 * touch Minecraft classes.
 */
public final class EnemyScalingConfig {
    public static final String CATEGORY = "enemy scaling";

    public static double healthMultiplier = 2.0D;
    public static double defenseMultiplier = 2.0D;

    private EnemyScalingConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Tougher enemies: every hostile mob (anything Minecraft or a mod marks as a "
                + "monster, including modded ones), never players or pets.");
        healthMultiplier = config.getFloat("HealthMultiplier", CATEGORY, 2.0F, 0.1F, 100.0F,
                "Multiplies the max health of newly spawned enemies (mobs already in the world are left as they are). 1 = unchanged.");
        defenseMultiplier = config.getFloat("DefenseMultiplier", CATEGORY, 2.0F, 0.1F, 100.0F,
                "Multiplies every enemy's armor value (worn armor and innate armor, e.g. a zombie's 2 points), so armor protects them that much more. Capped at 24 armor (96% reduction). Mobs with no armor are unaffected. 1 = unchanged.");
    }
}

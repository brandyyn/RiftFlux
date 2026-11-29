package com.voidsrift.riftflux.enemies;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for mob health and defense multipliers. Read while the coremod loads the config, so this class
 * must not touch Minecraft classes; {@link EnemyScaling} resolves the mob groups and override lists.
 */
public final class EnemyScalingConfig {
    public static final String CATEGORY = "enemy scaling";

    public static double healthMultiplier = 2.0D;
    public static double healthMultiplierHostile = 1.0D;
    public static double healthMultiplierPassive = 1.0D;
    public static double healthMultiplierBoss = 1.0D;
    public static String[] healthMultiplierOverrides = new String[0];

    public static double defenseMultiplier = 2.0D;
    public static double defenseMultiplierHostile = 1.0D;
    public static double defenseMultiplierPassive = 1.0D;
    public static double defenseMultiplierBoss = 1.0D;
    public static String[] defenseMultiplierOverrides = new String[0];

    /** False when every health option leaves mobs unchanged, so the spawn handler does nothing. */
    public static boolean healthActive = true;
    /** False when every defense option leaves mobs unchanged, so the armor hook only applies the armor cap. */
    public static boolean defenseActive = true;
    /** Bumped on every sync so per-class results resolved under older settings are recomputed. */
    public static volatile int generation;

    private EnemyScalingConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Mob health and defense multipliers. Each mob's multiplier is the global "
                + "one times its group's one (Boss, Hostile or Passive), unless an override entry names that mob. "
                + "Boss = boss mobs (Wither, Ender Dragon, modded bosses); Hostile = anything Minecraft or a mod marks "
                + "as a monster; Passive = every other living mob (animals, villagers, golems, bats, squid). Never "
                + "players or owned pets (pets use the pets options).");

        healthMultiplier = config.getFloat("HealthMultiplier", CATEGORY, 2.0F, 0.1F, 100.0F,
                "Global max health multiplier for every living mob. Applied once per mob when it first joins the world and saved with it, so changing it later does not change mobs that already have it. 1 = unchanged.");
        healthMultiplierHostile = config.getFloat("HealthMultiplierHostile", CATEGORY, 1.0F, 0.1F, 100.0F,
                "Extra max health multiplier for hostile mobs, on top of HealthMultiplier. 1 = same as global.");
        healthMultiplierPassive = config.getFloat("HealthMultiplierPassive", CATEGORY, 1.0F, 0.1F, 100.0F,
                "Extra max health multiplier for passive mobs, on top of HealthMultiplier. 1 = same as global.");
        healthMultiplierBoss = config.getFloat("HealthMultiplierBoss", CATEGORY, 1.0F, 0.1F, 100.0F,
                "Extra max health multiplier for boss mobs, on top of HealthMultiplier. 1 = same as global.");
        healthMultiplierOverrides = config.getStringList("HealthMultiplierOverrides", CATEGORY, new String[0],
                "Exact max health multiplier per mob, replacing the global and group multipliers: mob|multiplier, for example Chicken|4 or Zombie|1. Entries are entity ids or class names.");

        defenseMultiplier = config.getFloat("DefenseMultiplier", CATEGORY, 2.0F, 0.1F, 100.0F,
                "Global armor value multiplier for every living mob (worn armor and innate armor, e.g. a zombie's 2 points or horse armor), so armor protects them that much more. Capped by MobArmorCap. Mobs with no armor are unaffected. 1 = unchanged.");
        defenseMultiplierHostile = config.getFloat("DefenseMultiplierHostile", CATEGORY, 1.0F, 0.1F, 100.0F,
                "Extra armor multiplier for hostile mobs, on top of DefenseMultiplier. 1 = same as global.");
        defenseMultiplierPassive = config.getFloat("DefenseMultiplierPassive", CATEGORY, 1.0F, 0.1F, 100.0F,
                "Extra armor multiplier for passive mobs, on top of DefenseMultiplier. 1 = same as global.");
        defenseMultiplierBoss = config.getFloat("DefenseMultiplierBoss", CATEGORY, 1.0F, 0.1F, 100.0F,
                "Extra armor multiplier for boss mobs, on top of DefenseMultiplier. 1 = same as global.");
        defenseMultiplierOverrides = config.getStringList("DefenseMultiplierOverrides", CATEGORY, new String[0],
                "Exact armor multiplier per mob, replacing the global and group multipliers: mob|multiplier, for example Horse|1 or Skeleton|3. Entries are entity ids or class names.");

        healthActive = healthMultiplier * healthMultiplierHostile != 1.0D
                || healthMultiplier * healthMultiplierPassive != 1.0D
                || healthMultiplier * healthMultiplierBoss != 1.0D
                || hasEntries(healthMultiplierOverrides);
        defenseActive = defenseMultiplier * defenseMultiplierHostile != 1.0D
                || defenseMultiplier * defenseMultiplierPassive != 1.0D
                || defenseMultiplier * defenseMultiplierBoss != 1.0D
                || hasEntries(defenseMultiplierOverrides);
        generation++;
    }

    private static boolean hasEntries(String[] entries) {
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}

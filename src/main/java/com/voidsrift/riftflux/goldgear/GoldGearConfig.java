package com.voidsrift.riftflux.goldgear;

import net.minecraftforge.common.config.Configuration;

public final class GoldGearConfig {
    public static boolean statsEnabled;
    public static final int[] armorPoints = new int[4];
    public static int miningLevel;
    public static float attackDamageBonus;
    public static float overcapChance;
    private static final int[] cumulativeBonusWeights = new int[5];
    public static int totalBonusWeight;

    private GoldGearConfig() {}

    public static void load(Configuration config) {
        String category = "Gold Gear";
        statsEnabled = config.getBoolean("EnableStatChanges", category, true,
                "Apply the configured armor, mining and attack values to gold gear. Requires restart.");
        armorPoints[0] = config.getInt("HelmetArmorPoints", category, 3, 0, 20, "Armor points for gold helmets.");
        armorPoints[1] = config.getInt("ChestplateArmorPoints", category, 8, 0, 20, "Armor points for gold chestplates.");
        armorPoints[2] = config.getInt("LeggingsArmorPoints", category, 6, 0, 20, "Armor points for gold leggings.");
        armorPoints[3] = config.getInt("BootsArmorPoints", category, 3, 0, 20, "Armor points for gold boots.");
        miningLevel = config.getInt("MiningLevel", category, 2, 0, Integer.MAX_VALUE,
                "Harvest level for gold tools. Vanilla levels are 0 for wood, 1 for stone, 2 for iron and 3 for diamond.");
        attackDamageBonus = config.getFloat("AttackDamageBonus", category, 3.0F, 0.0F, Float.MAX_VALUE,
                "Gold material's melee damage bonus in health points, added to each tool type's base damage. "
                        + "Vanilla diamond uses 3. Requires restart.");
        overcapChance = config.getFloat("OvercapChancePercent", category, 50.0F, 0.0F, 100.0F,
                "Chance per vanilla enchantment rolled at its normal maximum on vanilla gold gear at an enchanting table. "
                        + "A successful roll adds 1 to 5 levels. Set to 0 to disable. Requires restart.");
        int total = 0;
        for (int index = 0; index < cumulativeBonusWeights.length; index++) {
            int levels = index + 1;
            total += config.getInt("OvercapBonus" + levels + "Weight", category, 1, 0, 10000,
                    "Relative weight for adding " + levels + " level(s) after a successful overcap roll. "
                            + "0 excludes this result. All five weights default to equal odds.");
            cumulativeBonusWeights[index] = total;
        }
        totalBonusWeight = total;
    }

    public static boolean overcapEnabled() {
        return overcapChance > 0.0F && totalBonusWeight > 0;
    }

    static int bonusLevels(int roll) {
        int index = 0;
        while (roll >= cumulativeBonusWeights[index]) {
            index++;
        }
        return index + 1;
    }
}

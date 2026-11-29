/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLCommonHandler
 */
package de.rinonline.korinrpg;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import de.rinonline.korinrpg.Springmain;

public class ConfigurationMoD2 {
    public static double transparency;
    public static double MaxSprintime;
    public static double rechargeSprintime;
    public static double OverchargeSprintime;
    public static double DefaultTrans;
    public static boolean EnableEnchantment;
    public static int EnchantmentMaxStaminaId;
    public static int EnchantmentStaminaRegenId;
    public static int EnchantmentOverloadreductionId;
    public static double EnchantmentMaxStamina;
    public static double EnchantmentStaminaRegen;
    public static double EnchantmentOverloadreduction;
    public static boolean EnablePotionEffects;
    public static double PotionEffectregenerationspeed;
    public static String PotionEffectregenerationspeedID;
    public static double PotionEffectreduceregen;
    public static String PotionEffectreduceregenID;
    public static double PotionEffectreducemaxtime;
    public static String PotionEffectreducemaxtimeID;
    public static double PotionEffectexpandmaxtime;
    public static String PotionEffectexpandmaxtimeID;
    /** The four potion-ID lists above, parsed once at load: the stamina update read them every 2 ticks per player. */
    public static int[] regenSpeedPotionIds = new int[0];
    public static int[] reduceRegenPotionIds = new int[0];
    public static int[] reduceMaxTimePotionIds = new int[0];
    public static int[] expandMaxTimePotionIds = new int[0];
    public static int BarX;
    public static int BarY;
    public static int BarType;

    public static void loadConfig() {
        FMLCommonHandler.instance().bus().register((Object)Springmain.instance);
        MaxSprintime = ModConfig.dssMaxSprintingTimeSeconds;
        OverchargeSprintime = ModConfig.dssOverchargeRegenTimeSeconds;
        EnableEnchantment = ModConfig.dssEnableEnchantments;
        EnchantmentMaxStaminaId = ModConfig.dssEnchantmentMaxStaminaId;
        EnchantmentStaminaRegenId = ModConfig.dssEnchantmentStaminaRegenId;
        EnchantmentOverloadreductionId = ModConfig.dssEnchantmentOverloadReductionId;
        EnchantmentMaxStamina = ModConfig.dssEnchantmentMaxStaminaSeconds;
        EnchantmentStaminaRegen = ModConfig.dssEnchantmentStaminaRegenSeconds;
        EnchantmentOverloadreduction = ModConfig.dssEnchantmentOverloadReductionSeconds;
        EnablePotionEffects = ModConfig.dssEnablePotionEffects;
        PotionEffectregenerationspeedID = ModConfig.dssPotionRegenSpeedIds;
        PotionEffectregenerationspeed = ModConfig.dssPotionRegenSpeedMultiplier;
        PotionEffectreduceregenID = ModConfig.dssPotionReduceRegenIds;
        PotionEffectreduceregen = ModConfig.dssPotionReduceRegenMultiplier;
        PotionEffectreducemaxtimeID = ModConfig.dssPotionReduceMaxStaminaIds;
        PotionEffectreducemaxtime = ModConfig.dssPotionReduceMaxStaminaMultiplier;
        PotionEffectexpandmaxtimeID = ModConfig.dssPotionExpandMaxStaminaIds;
        regenSpeedPotionIds = parsePotionIds(PotionEffectregenerationspeedID);
        reduceRegenPotionIds = parsePotionIds(PotionEffectreduceregenID);
        reduceMaxTimePotionIds = parsePotionIds(PotionEffectreducemaxtimeID);
        expandMaxTimePotionIds = parsePotionIds(PotionEffectexpandmaxtimeID);
        PotionEffectexpandmaxtime = ModConfig.dssPotionExpandMaxStaminaMultiplier;
        BarType = ModConfig.dssBarSize;
        BarX = ModConfig.dssBarOffsetX;
        BarY = ModConfig.dssBarOffsetY;
        transparency = ModConfig.dssBarTransparencyPercent;
    }

    /** Comma-separated potion IDs; blank or non-numeric entries are skipped instead of throwing every tick. */
    private static int[] parsePotionIds(String list) {
        if (list == null || list.trim().isEmpty()) {
            return new int[0];
        }
        String[] parts = list.split(",");
        int[] ids = new int[parts.length];
        int count = 0;
        for (String part : parts) {
            try {
                ids[count] = Integer.parseInt(part.trim());
                count++;
            } catch (NumberFormatException ignored) {
                // Invalid entry: it never matched a potion, so skipping it keeps the rule set unchanged.
            }
        }
        return java.util.Arrays.copyOf(ids, count);
    }
}

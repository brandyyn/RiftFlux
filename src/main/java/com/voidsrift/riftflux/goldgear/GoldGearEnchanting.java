package com.voidsrift.riftflux.goldgear;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class GoldGearEnchanting {
    private static final Enchantment[] VANILLA_ENCHANTMENTS = {
            Enchantment.protection, Enchantment.fireProtection, Enchantment.featherFalling,
            Enchantment.blastProtection, Enchantment.projectileProtection, Enchantment.respiration,
            Enchantment.aquaAffinity, Enchantment.thorns, Enchantment.sharpness, Enchantment.smite,
            Enchantment.baneOfArthropods, Enchantment.knockback, Enchantment.fireAspect, Enchantment.looting,
            Enchantment.efficiency, Enchantment.silkTouch, Enchantment.unbreaking, Enchantment.fortune,
            Enchantment.power, Enchantment.punch, Enchantment.flame, Enchantment.infinity,
            Enchantment.field_151370_z, Enchantment.field_151369_A
    };

    private GoldGearEnchanting() {}

    public static int rollLevel(ItemStack stack, Enchantment enchantment, int level) {
        if (!GoldGearConfig.overcapEnabled() || !isGoldGear(stack.getItem()) || level != enchantment.getMaxLevel()) {
            return level;
        }
        for (Enchantment vanilla : VANILLA_ENCHANTMENTS) {
            if (enchantment == vanilla) {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                if (random.nextDouble(100.0) < GoldGearConfig.overcapChance) {
                    return level + GoldGearConfig.bonusLevels(random.nextInt(GoldGearConfig.totalBonusWeight));
                }
                break;
            }
        }
        return level;
    }

    private static boolean isGoldGear(Item item) {
        return item == Items.golden_helmet || item == Items.golden_chestplate || item == Items.golden_leggings
                || item == Items.golden_boots || item == Items.golden_sword || item == Items.golden_pickaxe
                || item == Items.golden_axe || item == Items.golden_shovel || item == Items.golden_hoe;
    }
}

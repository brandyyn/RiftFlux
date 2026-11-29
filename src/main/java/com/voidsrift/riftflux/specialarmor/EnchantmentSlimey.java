package com.voidsrift.riftflux.specialarmor;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public final class EnchantmentSlimey extends Enchantment {
    public EnchantmentSlimey(int id) {
        super(id, 2, EnumEnchantmentType.armor);
        setName("riftflux.slimey");
    }

    @Override
    public int getMinEnchantability(int level) {
        return 15;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return 40;
    }

    @Override
    public boolean canApply(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
            return false;
        }
        int armorType = ((ItemArmor) stack.getItem()).armorType;
        return armorType == 0 || armorType == 3;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return canApply(stack);
    }

    public static boolean isActiveOn(ItemStack stack) {
        return ModConfig.slimeyEnchantmentEnabled
                && EnchantmentHelper.getEnchantmentLevel(ModConfig.slimeyEnchantmentId, stack) > 0;
    }
}

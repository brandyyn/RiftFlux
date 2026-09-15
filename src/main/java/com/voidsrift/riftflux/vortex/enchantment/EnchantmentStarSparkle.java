package com.voidsrift.riftflux.vortex.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

/** Star Sparkle marks an item for Starmetal effects. */
public final class EnchantmentStarSparkle extends Enchantment {
    public EnchantmentStarSparkle(int id) {
        super(id, 1, EnumEnchantmentType.all);
        setName("riftflux.star_sparkle");
    }

    @Override
    public int getMinEnchantability(int level) {
        return 1;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return 50;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public String getTranslatedName(int level) {
        return EnumChatFormatting.WHITE + super.getTranslatedName(level);
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return stack != null;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return canApply(stack);
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true;
    }
}

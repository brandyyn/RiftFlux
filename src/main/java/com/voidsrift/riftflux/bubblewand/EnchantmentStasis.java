package com.voidsrift.riftflux.bubblewand;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

public final class EnchantmentStasis extends Enchantment {
    public EnchantmentStasis(int id) {
        super(id, 1, EnumEnchantmentType.all);
        this.setName("riftflux.stasis");
    }

    @Override
    public int getMinEnchantability(int level) {
        return 10 + level * 5;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return 40;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemBubbleBlower;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return canApply(stack);
    }

    @Override
    public boolean canApplyTogether(Enchantment other) {
        return super.canApplyTogether(other) && other != Enchantment.infinity;
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true;
    }
}

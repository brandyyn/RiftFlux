package net.nmccoy.legendgear.legacy.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

/** Death handling lives in com.voidsrift.riftflux.legendgear.SoulTether. */
public class EnchantmentSoulTether extends Enchantment {
    public EnchantmentSoulTether(int id, int rarity) {
        super(id, rarity, EnumEnchantmentType.weapon);
        this.setName("soulTether");
    }

    @Override
    public int getMinEnchantability(int level) {
        return 20;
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
    public boolean canApply(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        return stack.isItemStackDamageable() || super.canApply(stack);
    }
}

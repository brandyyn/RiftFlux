package com.voidsrift.riftflux.vortex.item;

import com.voidsrift.riftflux.vortex.enchantment.StarSparkleContent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;

/** Shared Star Sparkle initialization for Starmetal tools. */
public final class StarmetalToolHelper {
    private StarmetalToolHelper() {
    }

    /**
     * Stores Star Sparkle in the normal ItemStack enchantment list.  The check
     * uses the stored level directly because StarSparkleContent.has also
     * recognizes the innate tool identity for compatibility with old stacks.
     */
    public static void ensureStarSparkle(ItemStack stack) {
        if (stack == null || StarSparkleContent.starSparkle == null
                || EnchantmentHelper.getEnchantmentLevel(
                StarSparkleContent.starSparkle.effectId, stack) > 0) {
            return;
        }
        stack.addEnchantment(StarSparkleContent.starSparkle, 1);
    }
}

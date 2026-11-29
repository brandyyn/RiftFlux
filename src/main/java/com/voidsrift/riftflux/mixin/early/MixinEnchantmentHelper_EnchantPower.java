package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.voidsrift.riftflux.enchanting.AreaEnchantPower;
import com.voidsrift.riftflux.enchanting.EnchantingPowerConfig;
import net.minecraft.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;


/**
 * Enchanting power (enchanting power config). Every table, vanilla, RiftFlux or Et Futurum, passes its power through
 * calcItemStackEnchantability, so the area power, the power cap and the level scale are applied here.
 */
@Mixin(EnchantmentHelper.class)
public abstract class MixinEnchantmentHelper_EnchantPower {
    @ModifyVariable(method = "calcItemStackEnchantability", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static int riftflux$areaPower(int power) {
        return AreaEnchantPower.adjust(power);
    }

    @ModifyConstant(method = "calcItemStackEnchantability", constant = @Constant(intValue = 15))
    private static int riftflux$powerCap(int vanillaCap) {
        return EnchantingPowerConfig.maxPower;
    }

    /** The raw top level reaches twice the capped power; scale it so MaxPower gives MaxLevel. */
    @ModifyReturnValue(method = "calcItemStackEnchantability", at = @At("RETURN"))
    private static int riftflux$levelScale(int level) {
        float scale = EnchantingPowerConfig.levelScale();
        return level <= 0 || scale == 1.0F ? level : Math.max(1, Math.round(level * scale));
    }
}

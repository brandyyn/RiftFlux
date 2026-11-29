package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.goldgear.GoldGearEnchanting;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ContainerEnchantment.class)
public abstract class MixinContainerEnchantment_GoldGear {
    @WrapOperation(method = "enchantItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;addEnchantment(Lnet/minecraft/enchantment/Enchantment;I)V"),
            require = 1)
    private void riftflux$rollGoldOvercap(ItemStack stack, Enchantment enchantment, int level,
            Operation<Void> original) {
        original.call(stack, enchantment, GoldGearEnchanting.rollLevel(stack, enchantment, level));
    }
}

package com.voidsrift.riftflux.mixin.late.etfuturum;

import com.voidsrift.riftflux.goldgear.GoldGearEnchanting;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.inventory.ContainerEnchantment", remap = false)
public abstract class MixinEtFuturumContainerEnchantment_GoldGear {
    @WrapOperation(method = {"enchantItem", "func_75140_a"}, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/item/ItemStack;addEnchantment(Lnet/minecraft/enchantment/Enchantment;I)V"),
            remap = false, require = 1)
    private void riftflux$rollGoldOvercap(ItemStack stack, Enchantment enchantment, int level,
            Operation<Void> original) {
        original.call(stack, enchantment, GoldGearEnchanting.rollLevel(stack, enchantment, level));
    }
}

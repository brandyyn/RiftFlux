package com.voidsrift.riftflux.mixin.early.baubles;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import baubles.common.container.ContainerPlayerExpanded;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Mixin(value = ContainerPlayerExpanded.class, remap = false)
public abstract class MixinContainerPlayerExpanded_RucksackShiftClick {

    @Redirect(
            method = {"transferStackInSlot", "func_82846_b"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;",
                    ordinal = 0
            )
    )
    private Item rf$treatConfiguredBaubleAsBauble(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        Item item = stack.getItem();
        if (item == ModItems.rucksack && !ModConfig.rucksackBaubleEnabled) {
            return item;
        }
        // ContainerPlayerExpanded decides shift-click destinations from the
        // item's native BaubleType before it asks SlotBauble.isItemValid.
        // Replace that local type provider for every explicitly mapped item,
        // including external legacy baubles and ItemArmor-based rucksacks.
        return ConfiguredBaubleShiftClickItem.forStack(stack, item);
    }
}

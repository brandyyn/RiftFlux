package com.voidsrift.riftflux.mixin.early.baubles;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.IBaubleExpanded;
import baubles.common.container.ContainerPlayerExpanded;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import makamys.satchels.compat.BaublesCompat;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Mixin(value = ContainerPlayerExpanded.class, remap = false)
public abstract class MixinContainerPlayerExpanded_RucksackShiftClick {

    @Unique
    private static final Item rf$rucksackProxy = new ItemRucksackBaubleProxy();

    @Redirect(
            method = {"transferStackInSlot", "func_82846_b"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;",
                    ordinal = 0
            )
    )
    private Item rf$treatRucksackAsBauble(ItemStack stack) {
        Item item = stack.getItem();
        return ModConfig.rucksackBaubleEnabled && item instanceof ItemRucksack ? rf$rucksackProxy : item;
    }

    private static final class ItemRucksackBaubleProxy extends Item implements IBaubleExpanded {
        @Override
        public String[] getBaubleTypes(ItemStack stack) {
            return BaublesCompat.getTypes(BaublesCompat.ITEM_RUCKSACK, BaublesCompat.TYPE_RUCKSACK);
        }

        @Override
        public BaubleType getBaubleType(ItemStack stack) {
            return BaubleType.UNIVERSAL;
        }

        @Override
        public void onWornTick(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        }

        @Override
        public void onEquipped(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        }

        @Override
        public void onUnequipped(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        }

        @Override
        public boolean canEquip(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
            return ModConfig.rucksackBaubleEnabled;
        }

        @Override
        public boolean canUnequip(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
            return true;
        }

        @Override
        public void onPlayerLoad(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        }
    }
}

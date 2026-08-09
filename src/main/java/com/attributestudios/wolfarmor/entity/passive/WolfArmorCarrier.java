package com.attributestudios.wolfarmor.entity.passive;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public interface WolfArmorCarrier {
    IInventory wolfarmor$getInventory();

    boolean wolfarmor$hasChest();

    ItemStack wolfarmor$getArmor();

    boolean wolfarmor$equipArmor(ItemStack armor);

    void wolfarmor$damageArmor(float damage);

    static boolean isValidArmor(Item item) {
        return item == null || item instanceof com.attributestudios.wolfarmor.item.ItemWolfArmor;
    }

    static boolean isValidArmor(ItemStack stack) {
        return stack == null || isValidArmor(stack.getItem());
    }
}

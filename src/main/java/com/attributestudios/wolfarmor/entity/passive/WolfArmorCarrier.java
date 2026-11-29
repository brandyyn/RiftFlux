package com.attributestudios.wolfarmor.entity.passive;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public interface WolfArmorCarrier {
    IInventory wolfarmor$getInventory();

    IInventory wolfarmor$getInventoryIfPresent();

    boolean wolfarmor$hasChest();

    boolean wolfarmor$hasPouch(int index);

    int wolfarmor$getArmorColor();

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

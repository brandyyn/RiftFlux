/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package rpgInventory.utils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public interface ISpecialAbility {
    public static final List<Item> abilityMap = new ArrayList<Item>();

    public void specialAbility(ItemStack var1);
}


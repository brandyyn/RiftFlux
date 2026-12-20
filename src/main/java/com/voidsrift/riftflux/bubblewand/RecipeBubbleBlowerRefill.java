package com.voidsrift.riftflux.bubblewand;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public final class RecipeBubbleBlowerRefill implements IRecipe {
    // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
    static {
        net.minecraftforge.oredict.RecipeSorter.register("riftflux:recipe_bubble_blower_refill", RecipeBubbleBlowerRefill.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        ItemStack blower = null;
        ItemStack soap = null;
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack == null) {
                continue;
            }
            if (stack.getItem() == BubbleWandContent.bubbleBlower && stack.getItemDamage() > 0) {
                if (blower != null) {
                    return false;
                }
                blower = stack;
            } else if (stack.getItem() == BubbleWandContent.soap) {
                if (soap != null) {
                    return false;
                }
                soap = stack;
            } else {
                return false;
            }
        }
        return blower != null && soap != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == BubbleWandContent.bubbleBlower) {
                ItemStack repaired = stack.copy();
                repaired.stackSize = 1;
                repaired.setItemDamage(0);
                return repaired;
            }
        }
        return null;
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(BubbleWandContent.bubbleBlower);
    }
}

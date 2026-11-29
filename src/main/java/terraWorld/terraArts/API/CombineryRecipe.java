/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.InventoryCrafting
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.world.World
 */
package terraWorld.terraArts.API;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import terraWorld.terraArts.API.TAApi;

public class CombineryRecipe
implements IRecipe {
    public ItemStack[] recipeItems = new ItemStack[2];
    public ItemStack result;
    public int recCost;

    public CombineryRecipe(ItemStack slot0, ItemStack slot1, ItemStack result, int requiredExperience) {
        this.recipeItems[0] = slot0.copy();
        this.recipeItems[1] = slot1.copy();
        this.result = result.copy();
        TAApi.combineryRecipes.add(this);
        this.recCost = requiredExperience;
    }

    public boolean matches(InventoryCrafting p_77569_1_, World p_77569_2_) {
        return p_77569_1_.getSizeInventory() >= 2 && this.matches(p_77569_1_.getStackInSlot(0), p_77569_1_.getStackInSlot(1));
    }

    public boolean matches(ItemStack ... is) {
        return is.length >= 2 && matches(is[0], is[1]);
    }

    public boolean matches(ItemStack first, ItemStack second) {
        return this.recipeItems.length >= 2 && matchesInput(first, this.recipeItems[0])
                && matchesInput(second, this.recipeItems[1]);
    }

    private static boolean matchesInput(ItemStack input, ItemStack required) {
        return input != null && required != null && required.stackSize > 0
                && input.stackSize >= required.stackSize && input.isItemEqual(required)
                && (!required.hasTagCompound() || ItemStack.areItemStackTagsEqual(input, required));
    }

    public ItemStack getCraftingResult(InventoryCrafting p_77572_1_) {
        return this.result.copy();
    }

    public int getRecipeSize() {
        return 2;
    }

    public ItemStack getRecipeOutput() {
        return this.result;
    }
}


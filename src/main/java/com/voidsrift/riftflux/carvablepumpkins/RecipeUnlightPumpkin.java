package com.voidsrift.riftflux.carvablepumpkins;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Single lit pumpkin in a crafting grid: keep the drawing and remove its light. */
public final class RecipeUnlightPumpkin implements IRecipe {
    private ItemStack input(InventoryCrafting grid) {
        ItemStack found = null;
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack == null) continue;
            if (found != null || stack.getItem() != Item.getItemFromBlock(CarvablePumpkinsContent.pumpkin)
                    || !stack.hasTagCompound() || !stack.getTagCompound().hasKey("CarvablePumpkin", 10)
                    || !stack.getTagCompound().getCompoundTag("CarvablePumpkin").getBoolean("Lit")) return null;
            found = stack;
        }
        return found;
    }
    @Override public boolean matches(InventoryCrafting grid, World world) { return input(grid) != null; }
    @Override public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack source = input(grid);
        if (source == null) return null;
        return unlight(source);
    }
    public static ItemStack unlight(ItemStack source) {
        ItemStack result = source.copy();
        result.stackSize = 1;
        PumpkinFaceData data = new PumpkinFaceData();
        data.readFromItem(result);
        data.lit = false;
        data.writeToItem(result);
        return result;
    }
    @Override public int getRecipeSize() { return 1; }
    @Override public ItemStack getRecipeOutput() { return new ItemStack(CarvablePumpkinsContent.pumpkin); }
}

package com.voidsrift.riftflux.minecart.pattern;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/**
 * Dyes a sticker: in one column of the grid, the paint dye above the sticker and the pattern dye below it, with
 * everything else empty.
 */
public class RecipeDyePatternSticker implements IRecipe {
    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return findColumn(grid) >= 0;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        int column = findColumn(grid);
        if (column < 0) {
            return null;
        }
        ItemStack sticker = grid.getStackInRowAndColumn(column, 1);
        return ItemPatternSticker.create(PatternContent.sticker, ItemPatternSticker.getPattern(sticker),
                PatternColors.dyeIndex(grid.getStackInRowAndColumn(column, 0)),
                PatternColors.dyeIndex(grid.getStackInRowAndColumn(column, 2)));
    }

    /** The column holding dye, sticker, dye with every other slot empty, or -1. */
    private static int findColumn(InventoryCrafting grid) {
        int width = (int) Math.sqrt(grid.getSizeInventory());
        if (width < 3) {
            return -1;
        }
        int found = -1;
        for (int column = 0; column < width; column++) {
            boolean empty = true;
            for (int row = 0; row < width; row++) {
                if (grid.getStackInRowAndColumn(column, row) != null) {
                    empty = false;
                    break;
                }
            }
            if (empty) {
                continue;
            }
            if (found >= 0 || !isStickerColumn(grid, column)) {
                return -1;
            }
            found = column;
        }
        return found;
    }

    private static boolean isStickerColumn(InventoryCrafting grid, int column) {
        ItemStack sticker = grid.getStackInRowAndColumn(column, 1);
        return PatternColors.dyeIndex(grid.getStackInRowAndColumn(column, 0)) >= 0
                && sticker != null && sticker.getItem() instanceof ItemPatternSticker
                && !ItemPatternSticker.getPattern(sticker).isEmpty()
                && PatternColors.dyeIndex(grid.getStackInRowAndColumn(column, 2)) >= 0;
    }

    @Override
    public int getRecipeSize() {
        return 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}

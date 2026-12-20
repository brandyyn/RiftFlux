package com.voidsrift.riftflux.fairylights.item.crafting;

import com.voidsrift.riftflux.fairylights.util.DyeOreDictHelper;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;

public class RecipeDyeColorNBT implements IRecipe {
    private final int recipeWidth;

    private final int recipeHeight;

    private final Object[] recipeItems;

    private final boolean[] genericDyeSlot;

    private final ItemStack recipeOutput;

    private final int defaultColor;

    private ItemStack result;

    public RecipeDyeColorNBT(ItemStack recipeOutput, Object[] recipeObjects) {
        this.recipeOutput = recipeOutput;

        StringBuilder craftingRows = new StringBuilder();
        int i = 0;
        int width = 0;
        int height = 0;

        if (recipeObjects[i] instanceof String[]) {
            String[] craftingLines = (String[]) recipeObjects[i++];
            for (int l = 0; l < craftingLines.length; l++) {
                String row = craftingLines[l];
                height++;
                width = row.length();
                craftingRows.append(row);
            }
        } else {
            while (recipeObjects[i] instanceof String) {
                String row = (String) recipeObjects[i++];
                height++;
                width = row.length();
                craftingRows.append(row);
            }
        }
        this.recipeWidth = width;
        this.recipeHeight = height;

        Char2ObjectOpenHashMap<Object> charMap = new Char2ObjectOpenHashMap<Object>();
        CharOpenHashSet genericDyeChars = new CharOpenHashSet();

        for (; i < recipeObjects.length; i += 2) {
            char recipeSymbol = ((Character) recipeObjects[i]).charValue();
            Object recipeItem = null;

            Object ingredient = recipeObjects[i + 1];
            if (ingredient instanceof Item) {
                recipeItem = new ItemStack((Item) ingredient);
            } else if (ingredient instanceof Block) {
                recipeItem = new ItemStack((Block) ingredient, 1, OreDictionary.WILDCARD_VALUE);
            } else if (ingredient instanceof ItemStack) {
                recipeItem = ((ItemStack) ingredient).copy();
            } else if (ingredient instanceof String) {
                String oreName = (String) ingredient;
                recipeItem = OreDictionary.getOres(oreName);
                if ("dye".equals(oreName)) {
                    genericDyeChars.add(recipeSymbol);
                }
            }

            charMap.put(recipeSymbol, recipeItem);
        }

        int size = width * height;
        this.recipeItems = new Object[size];
        this.genericDyeSlot = new boolean[size];

        for (int idx = 0; idx < size; idx++) {
            char recipeSymbol = craftingRows.charAt(idx);
            this.recipeItems[idx] = charMap.get(recipeSymbol);
            this.genericDyeSlot[idx] = genericDyeChars.contains(recipeSymbol);
        }
        this.defaultColor = 11;
    }

    public int getRecipeWidth() {
        return recipeWidth;
    }

    public int getRecipeHeight() {
        return recipeHeight;
    }

    public Object[] getRecipeItems() {
        return recipeItems;
    }

    public boolean isGenericDyeSlot(int index) {
        return index >= 0 && index < genericDyeSlot.length && genericDyeSlot[index];
    }

    public boolean hasGenericDyeSlot() {
        for (int i = 0; i < genericDyeSlot.length; i++) {
            if (genericDyeSlot[i]) {
                return true;
            }
        }
        return false;
    }

    public ItemStack getBaseOutput() {
        return recipeOutput;
    }

    public int getDefaultColor() {
        return defaultColor;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return result;
    }

    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world) {
        int matchedColor = findMatchingColor(inventoryCrafting);
        if (matchedColor >= 0) {
            ItemStack out = recipeOutput.copy();
            out.setTagInfo("color", new NBTTagInt(matchedColor));
            result = out;
            return true;
        }
        result = null;
        return false;
    }

    private int findMatchingColor(InventoryCrafting inventoryCrafting) {
        for (int i = 0; i <= 3 - recipeWidth; i++) {
            for (int j = 0; j <= 3 - recipeHeight; j++) {
                int color = checkMatch(inventoryCrafting, i, j, true);
                if (color >= 0) {
                    return color;
                }
                color = checkMatch(inventoryCrafting, i, j, false);
                if (color >= 0) {
                    return color;
                }
            }
        }
        return -1;
    }

    @SuppressWarnings("unchecked")
    private int checkMatch(InventoryCrafting inventoryCrafting, int offsetX, int offsetY, boolean mirrored) {
        int color = defaultColor;
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                int ax = x - offsetX;
                int ay = y - offsetY;
                Object target = null;

                if (ax >= 0 && ay >= 0 && ax < recipeWidth && ay < recipeHeight) {
                    if (mirrored) {
                        target = recipeItems[recipeWidth - ax - 1 + ay * recipeWidth];
                    } else {
                        target = recipeItems[ax + ay * recipeWidth];
                    }
                }

                ItemStack stackInCraftingTable = inventoryCrafting.getStackInRowAndColumn(x, y);

                if (stackInCraftingTable != null || target != null) {
                    if (stackInCraftingTable == null || target == null) {
                        return -1;
                    }

                    if (target instanceof ItemStack) {
                        if (!OreDictionary.itemMatches((ItemStack) target, stackInCraftingTable, false)) {
                            return -1;
                        }
                    } else if (target instanceof List) {
                        List<ItemStack> ores = (List<ItemStack>) target;
                        boolean matched = false;
                        for (int k = 0; k < ores.size(); k++) {
                            if (OreDictionary.itemMatches(ores.get(k), stackInCraftingTable, false)) {
                                matched = true;
                                int dyeMeta = DyeOreDictHelper.getDyeMetadata(stackInCraftingTable);
                                if (dyeMeta >= 0) {
                                    color = dyeMeta;
                                }
                                break;
                            }
                        }
                        if (!matched) {
                            return -1;
                        }
                    }
                }
            }
        }

        return color;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
        if (result == null) {
            if (!matches(inventoryCrafting, null)) {
                return null;
            }
        }
        return result.copy();
    }

    @Override
    public int getRecipeSize() {
        return recipeWidth * recipeHeight;
    }
}

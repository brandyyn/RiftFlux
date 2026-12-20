package com.voidsrift.riftflux.legendgear;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.nmccoy.legendgear.LegendGear2;

public final class RecipeStarryBlock implements IRecipe {
    // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
    static {
        net.minecraftforge.oredict.RecipeSorter.register("riftflux:recipe_starry_block", RecipeStarryBlock.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        return this.getCraftingResult(inventory) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        ItemStack blockStack = null;
        boolean foundStardust = false;

        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            if (isStardust(stack)) {
                if (foundStardust) {
                    return null;
                }
                foundStardust = true;
                continue;
            }
            Block block = Block.getBlockFromItem(stack.getItem());
            if (blockStack != null || block == null || block == Blocks.air
                    || StarryBlockHelper.isLegacyStarryBlock(block)
                    || StarryBlockHelper.isStarryStack(stack)) {
                return null;
            }
            blockStack = stack;
        }

        if (!foundStardust || blockStack == null) {
            return null;
        }
        Block block = Block.getBlockFromItem(blockStack.getItem());
        if (block == Blocks.sand) {
            return blockStack.getItemDamage() == 1
                    ? new ItemStack(LegendGearAdditionsContent.redStarrySand)
                    : new ItemStack(LegendGear2.starSandBlock);
        }
        return StarryBlockHelper.makeStarry(blockStack);
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(LegendGear2.starSandBlock);
    }

    private static boolean isStardust(ItemStack stack) {
        Item item = stack.getItem();
        int metadata = stack.getItemDamage();
        return item == LegendGear2.starDust && (metadata == 0 || metadata == 3);
    }
}

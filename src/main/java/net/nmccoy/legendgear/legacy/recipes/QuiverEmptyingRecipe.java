package net.nmccoy.legendgear.legacy.recipes;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.items.Quiver;

public class QuiverEmptyingRecipe implements IRecipe {
    private final Item container;
    private final Item ammunition;

    public QuiverEmptyingRecipe(Item container, Item ammunition) {
        this.container = container;
        this.ammunition = ammunition;
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        int numContainers = 0;
        boolean hasNothingElse = true;
        ItemStack quiver = null;

        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack == null) {
                continue;
            }

            if (stack.getItem() == this.container) {
                numContainers++;
                quiver = stack;
            } else {
                hasNothingElse = false;
            }
        }

        boolean hasContents = quiver != null && (this.container instanceof Quiver
                ? Quiver.getStoredArrow(quiver) != null
                : quiver.getItemDamage() > 0);
        return numContainers == 1 && hasContents && hasNothingElse;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        int fullness = 0;
        ItemStack storedArrow = null;

        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == this.container) {
                fullness = stack.getItemDamage();
                if (this.container instanceof Quiver) {
                    storedArrow = Quiver.getStoredArrow(stack);
                }
            }
        }

        if (storedArrow != null) {
            storedArrow.stackSize = Math.min(fullness, storedArrow.getItem().getItemStackLimit());
            return storedArrow;
        }
        return new ItemStack(this.ammunition, Math.min(fullness, this.ammunition.getItemStackLimit()));
    }

    @Override
    public int getRecipeSize() {
        return 1;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(this.ammunition);
    }
}

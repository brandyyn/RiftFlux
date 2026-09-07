package tk.nukeduck.hearts.registry;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import tk.nukeduck.hearts.HeartColorData;

public final class RecipeHeartLantern implements IRecipe {
    private final boolean stainedCore;

    public RecipeHeartLantern(boolean stainedCore) {
        this.stainedCore = stainedCore;
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        // InventoryCrafting exposes no dimensions in 1.7.10.  The lantern recipe
        // is a 3x3 table recipe, so a nine-slot inventory is the only valid grid.
        return inventory != null && inventory.getSizeInventory() == 9 && this.matchesAt(inventory);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        for (int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
            ItemStack input = inventory.getStackInSlot(slot);
            if (this.isHeartCrystal(input)) {
                ItemStack output = new ItemStack(HeartsBlocks.lantern);
                HeartColorData.copyColor(input, output);
                return output;
            }
        }
        return null;
    }

    @Override
    public int getRecipeSize() {
        return 9;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(HeartsBlocks.lantern);
    }

    private boolean matchesAt(InventoryCrafting inventory) {
        int heartCount = 0;
        for (int y = 0; y < 3; ++y) {
            for (int x = 0; x < 3; ++x) {
                ItemStack stack = inventory.getStackInRowAndColumn(x, y);
                if (x == 1 && y == 1) {
                    if (!this.isHeartCrystal(stack)) {
                        return false;
                    }
                    ++heartCount;
                } else if (x == 1 && y == 0) {
                    if (!this.isCore(stack)) {
                        return false;
                    }
                } else if (!this.isGlass(stack)) {
                    return false;
                }
            }
        }
        return heartCount == 1;
    }

    private boolean isHeartCrystal(ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(HeartsBlocks.crystal);
    }

    private boolean isGlass(ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.glass);
    }

    private boolean isCore(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Item expected = Item.getItemFromBlock(
                this.stainedCore ? Blocks.stained_hardened_clay : Blocks.hardened_clay
        );
        return stack.getItem() == expected;
    }
}

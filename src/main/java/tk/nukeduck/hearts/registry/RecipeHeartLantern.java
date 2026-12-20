package tk.nukeduck.hearts.registry;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.world.World;
import tk.nukeduck.hearts.HeartColorData;

public final class RecipeHeartLantern extends ShapedRecipes {
    // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
    static {
        net.minecraftforge.oredict.RecipeSorter.register("riftflux:recipe_heart_lantern", RecipeHeartLantern.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPED, "after:minecraft:shaped before:minecraft:shapeless");
    }

    private final int expectedColor;
    private final ItemStack recipeOutput;

    public RecipeHeartLantern() {
        this(HeartColorData.NO_TINT);
    }

    public RecipeHeartLantern(int expectedColor) {
        super(3, 3, createIngredients(expectedColor), createOutput(expectedColor));
        this.expectedColor = expectedColor;
        this.recipeOutput = createOutput(expectedColor);
    }

    @Override
    public ItemStack getRecipeOutput() {
        return this.recipeOutput;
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

    private boolean matchesAt(InventoryCrafting inventory) {
        int heartCount = 0;
        for (int y = 0; y < 3; ++y) {
            for (int x = 0; x < 3; ++x) {
                ItemStack stack = inventory.getStackInRowAndColumn(x, y);
                if (x == 1 && y == 1) {
                    if (!this.isHeartCrystal(stack) || !this.matchesColor(stack)) {
                        return false;
                    }
                    ++heartCount;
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

    private boolean matchesColor(ItemStack stack) {
        return this.expectedColor == HeartColorData.NO_TINT
                || HeartColorData.getColor(stack) == this.expectedColor;
    }

    private static ItemStack[] createIngredients(int color) {
        ItemStack[] ingredients = new ItemStack[9];
        Item glass = Item.getItemFromBlock(Blocks.glass);
        Item crystal = Item.getItemFromBlock(HeartsBlocks.crystal);
        for (int slot = 0; slot < ingredients.length; ++slot) {
            ingredients[slot] = new ItemStack(glass);
        }
        ingredients[4] = new ItemStack(crystal);
        if (color != HeartColorData.NO_TINT) {
            HeartColorData.setColor(ingredients[4], color);
        }
        return ingredients;
    }

    private static ItemStack createOutput(int color) {
        ItemStack output = new ItemStack(HeartsBlocks.lantern);
        if (color != HeartColorData.NO_TINT) {
            HeartColorData.setColor(output, color);
        }
        return output;
    }
}

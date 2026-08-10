package rpgInventory.block.te;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public final class MoldRecipes {
    public static final class Recipe {
        private final ItemStack mold;
        private final ItemStack ingredient;
        private final ItemStack catalyst;
        private final ItemStack output;

        private Recipe(ItemStack mold, ItemStack ingredient, ItemStack catalyst, ItemStack output) {
            this.mold = mold.copy();
            this.ingredient = ingredient.copy();
            this.catalyst = catalyst.copy();
            this.output = output.copy();
        }

        public ItemStack getMold() { return mold.copy(); }
        public ItemStack getIngredient() { return ingredient.copy(); }
        public ItemStack getCatalyst() { return catalyst.copy(); }
        public ItemStack getOutput() { return output.copy(); }
    }

    private static final List<Recipe> RECIPES = new ArrayList<Recipe>();
    private static final List<ItemStack> CATALYST_ITEMS = new ArrayList<ItemStack>();

    private MoldRecipes() {
    }

    public static void clear() {
        RECIPES.clear();
        CATALYST_ITEMS.clear();
    }

    public static void addCatalystItem(ItemStack stack) {
        if (stack != null) {
            CATALYST_ITEMS.add(stack.copy());
        }
    }

    public static void addRecipe(ItemStack mold, ItemStack ingredient, ItemStack catalyst, ItemStack output) {
        RECIPES.add(new Recipe(mold, ingredient, catalyst, output));
    }

    public static Recipe find(ItemStack ingredient, ItemStack mold, ItemStack catalyst) {
        for (Recipe recipe : RECIPES) {
            if (matches(recipe.ingredient, ingredient)
                    && matches(recipe.mold, mold)
                    && matches(recipe.catalyst, catalyst)) {
                return recipe;
            }
        }
        return null;
    }

    public static ItemStack getSmeltingResult(ItemStack ingredient, ItemStack mold, ItemStack catalyst) {
        Recipe recipe = find(ingredient, mold, catalyst);
        return recipe == null ? null : recipe.getOutput();
    }

    public static boolean isIngredient(ItemStack stack) {
        return matchesAny(stack, 0);
    }

    public static boolean isMold(ItemStack stack) {
        return matchesAny(stack, 1);
    }

    public static boolean isCatalyst(ItemStack stack) {
        if (!CATALYST_ITEMS.isEmpty()) {
            for (ItemStack expected : CATALYST_ITEMS) {
                if (matches(expected, stack)) {
                    return true;
                }
            }
            return false;
        }
        return matchesAny(stack, 2);
    }

    public static List<Recipe> getRecipes() {
        return Collections.unmodifiableList(RECIPES);
    }

    private static boolean matchesAny(ItemStack stack, int component) {
        if (stack == null) {
            return false;
        }
        for (Recipe recipe : RECIPES) {
            ItemStack expected = component == 0 ? recipe.ingredient : component == 1 ? recipe.mold : recipe.catalyst;
            if (matches(expected, stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matches(ItemStack expected, ItemStack actual) {
        return expected != null
                && actual != null
                && expected.getItem() == actual.getItem()
                && (expected.getItemDamage() == OreDictionary.WILDCARD_VALUE
                        || expected.getItemDamage() == actual.getItemDamage());
    }
}

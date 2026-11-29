package com.voidsrift.riftflux.amethyst;

import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * RiftFlux amethyst shards of every colour work wherever Et Futurum amethyst shards do, without converting one into the
 * other. Et Futurum registers its shard as ore "gemAmethyst" and uses that name in its own recipes, so RiftFlux shards
 * join the ore name; crafting recipes from any mod that name the Et Futurum shard item directly are rebuilt to accept
 * "gemAmethyst". Et Futurum's 2x2 amethyst block recipe is removed: its ore input would also take RiftFlux shards and
 * clash with the coloured RiftFlux block recipes, so four Et Futurum shards make a purple RiftFlux block instead.
 */
public final class AmethystEtFuturumRecipes {
    public static final String ORE = "gemAmethyst";
    private static final Logger LOG = LogManager.getLogger("RiftFluxAmethyst");

    private AmethystEtFuturumRecipes() {
    }

    /** Init: ore registration, so ore recipes built later see RiftFlux shards too. */
    public static void registerOre() {
        OreDictionary.registerOre(ORE, new ItemStack(AmethystContent.shard, 1, OreDictionary.WILDCARD_VALUE));
    }

    /** Load complete: every mod has added its crafting recipes. */
    @SuppressWarnings("unchecked")
    public static void rewriteRecipes() {
        Item efrShard = GameRegistry.findItem("etfuturum", "amethyst_shard");
        if (efrShard == null) {
            return;
        }
        net.minecraft.block.Block efrBlockBlock = GameRegistry.findBlock("etfuturum", "amethyst_block");
        Item efrBlock = efrBlockBlock == null ? null : Item.getItemFromBlock(efrBlockBlock);
        ArrayList<ItemStack> ores = OreDictionary.getOres(ORE);
        List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
        List<IRecipe> rebuilt = new ArrayList<IRecipe>();
        int changed = 0;
        int removed = 0;
        for (Iterator<IRecipe> it = recipes.iterator(); it.hasNext(); ) {
            IRecipe recipe = it.next();
            ItemStack output = recipe.getRecipeOutput();
            if (efrBlock != null && output != null && output.getItem() == efrBlock && usesShard(recipe, efrShard)) {
                it.remove();
                removed++;
            } else if (recipe instanceof ShapedOreRecipe) {
                Object[] input = ((ShapedOreRecipe) recipe).getInput();
                for (int i = 0; i < input.length; i++) {
                    if (isShard(input[i], efrShard)) {
                        input[i] = ores;
                        changed++;
                    }
                }
            } else if (recipe instanceof ShapelessOreRecipe) {
                ArrayList<Object> input = ((ShapelessOreRecipe) recipe).getInput();
                for (int i = 0; i < input.size(); i++) {
                    if (isShard(input.get(i), efrShard)) {
                        input.set(i, ores);
                        changed++;
                    }
                }
            } else if (recipe instanceof ShapedRecipes && usesShard(recipe, efrShard)) {
                it.remove();
                rebuilt.add(shapedOre((ShapedRecipes) recipe, efrShard));
                changed++;
            } else if (recipe instanceof ShapelessRecipes && usesShard(recipe, efrShard)) {
                it.remove();
                rebuilt.add(shapelessOre((ShapelessRecipes) recipe, efrShard));
                changed++;
            }
        }
        recipes.addAll(rebuilt);
        GameRegistry.addRecipe(new ItemStack(AmethystContent.amethystBlock, 1, AmethystColor.NATURAL),
                "##", "##", '#', new ItemStack(efrShard));
        LOG.info("Et Futurum amethyst shard recipes: {} inputs now accept RiftFlux shards, {} block recipes replaced",
                changed, removed);
    }

    private static boolean isShard(Object input, Item efrShard) {
        return input instanceof ItemStack && ((ItemStack) input).getItem() == efrShard;
    }

    private static boolean usesShard(IRecipe recipe, Item efrShard) {
        if (recipe instanceof ShapedRecipes) {
            for (ItemStack stack : ((ShapedRecipes) recipe).recipeItems) {
                if (isShard(stack, efrShard)) {
                    return true;
                }
            }
        } else if (recipe instanceof ShapelessRecipes) {
            for (Object stack : ((ShapelessRecipes) recipe).recipeItems) {
                if (isShard(stack, efrShard)) {
                    return true;
                }
            }
        } else if (recipe instanceof ShapedOreRecipe) {
            for (Object input : ((ShapedOreRecipe) recipe).getInput()) {
                if (isShard(input, efrShard) || input == OreDictionary.getOres(ORE)) {
                    return true;
                }
            }
        } else if (recipe instanceof ShapelessOreRecipe) {
            for (Object input : ((ShapelessOreRecipe) recipe).getInput()) {
                if (isShard(input, efrShard) || input == OreDictionary.getOres(ORE)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The same grid as a shaped ore recipe, with the Et Futurum shard replaced by the ore name. */
    private static IRecipe shapedOre(ShapedRecipes recipe, Item efrShard) {
        List<Object> args = new ArrayList<Object>();
        char next = 'a';
        char[][] rows = new char[recipe.recipeHeight][recipe.recipeWidth];
        List<Object> keys = new ArrayList<Object>();
        for (int row = 0; row < recipe.recipeHeight; row++) {
            for (int col = 0; col < recipe.recipeWidth; col++) {
                ItemStack stack = recipe.recipeItems[col + row * recipe.recipeWidth];
                if (stack == null) {
                    rows[row][col] = ' ';
                    continue;
                }
                rows[row][col] = next;
                keys.add(Character.valueOf(next));
                keys.add(isShard(stack, efrShard) ? ORE : stack.copy());
                next++;
            }
        }
        for (char[] row : rows) {
            args.add(new String(row));
        }
        args.addAll(keys);
        return new ShapedOreRecipe(recipe.getRecipeOutput().copy(), args.toArray());
    }

    private static IRecipe shapelessOre(ShapelessRecipes recipe, Item efrShard) {
        List<Object> args = new ArrayList<Object>();
        for (Object stack : recipe.recipeItems) {
            args.add(isShard(stack, efrShard) ? ORE : ((ItemStack) stack).copy());
        }
        return new ShapelessOreRecipe(recipe.getRecipeOutput().copy(), args.toArray());
    }
}

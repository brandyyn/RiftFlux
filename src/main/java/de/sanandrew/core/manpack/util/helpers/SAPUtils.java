package de.sanandrew.core.manpack.util.helpers;

import cpw.mods.fml.common.registry.GameRegistry;
import de.sanandrew.core.manpack.util.SAPReflectionHelper;
import de.sanandrew.core.manpack.util.javatuples.Quartet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.RecipeSorter;

/**
 * Small Clay Soldiers-facing subset of the original SAP Manager Pack helpers.
 */
public final class SAPUtils {
    public static final Random RNG = new Random();

    private SAPUtils() {
    }

    public static void registerBlocks(Block ... blocks) {
        for (Block block : blocks) {
            String blockName = block.getUnlocalizedName();
            blockName = blockName.substring(blockName.lastIndexOf(':') + 1);
            GameRegistry.registerBlock(block, blockName.toLowerCase());
        }
    }

    public static void registerItems(Item ... items) {
        for (Item item : items) {
            String itemName = item.getUnlocalizedName();
            itemName = itemName.substring(itemName.lastIndexOf(':') + 1);
            GameRegistry.registerItem(item, itemName.toLowerCase());
        }
    }

    public static RGBAValues getRgbaFromColorInt(int rgba) {
        return new RGBAValues(rgba >> 16 & 0xFF, rgba >> 8 & 0xFF, rgba & 0xFF, rgba >> 24 & 0xFF);
    }

    public static boolean isIndexInRange(Object[] array, int index) {
        return index >= 0 && index < array.length;
    }

    public static void registerSortedRecipe(IRecipe recipe, String name, RecipeSorter.Category category, String dependencies) {
        RecipeSorter.register(name, recipe.getClass(), category, dependencies);
        CraftingManager.getInstance().getRecipeList().add(recipe);
    }

    public static String translate(String key) {
        return StatCollector.translateToLocal(key);
    }

    /** Used by the reflection helper to avoid a second unchecked-cast utility. */
    public static <T> T getCasted(Object obj) {
        return (T)obj;
    }

    public static boolean areStacksEqualWithWCV(ItemStack stack1, ItemStack stack2) {
        return ItemUtils.areStacksEqual(stack1, stack2, false);
    }

    public static boolean isItemInStackArray(ItemStack base, ItemStack ... stackArray) {
        return ItemUtils.isItemStackInArray(base, false, stackArray);
    }

    public static boolean isItemInStackArray(ItemStack base, List<ItemStack> stackArray) {
        return ItemUtils.isItemStackInArray(base, false, stackArray.toArray(new ItemStack[stackArray.size()]));
    }

    public static class RGBAValues {
        private final Quartet<Integer, Integer, Integer, Integer> value;

        public RGBAValues(int r, int g, int b, int a) {
            this.value = Quartet.with(r, g, b, a);
        }

        public RGBAValues(int color) {
            this(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >> 24 & 0xFF);
        }

        public int getRed() {
            return this.value.getValue0();
        }

        public int getGreen() {
            return this.value.getValue1();
        }

        public int getBlue() {
            return this.value.getValue2();
        }

        public int getAlpha() {
            return this.value.getValue3();
        }

        public float[] getColorFloatArray() {
            return new float[]{(float)this.getRed() / 255.0f, (float)this.getGreen() / 255.0f, (float)this.getBlue() / 255.0f, (float)this.getAlpha() / 255.0f};
        }

        public int getColorInt() {
            return (this.value.getValue3() & 0xFF) << 24 | (this.value.getValue0() & 0xFF) << 16 | (this.value.getValue1() & 0xFF) << 8 | this.value.getValue2() & 0xFF;
        }
    }
}

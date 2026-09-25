package com.voidsrift.riftflux.battlegear;

import cpw.mods.fml.common.registry.GameRegistry;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import java.util.Iterator;
import java.util.List;

/** Replaces Battlegear's explosive-arrow gunpowder recipe without editing its jar. */
public final class BattlegearExplosiveArrowRecipe {
    private static final int EXPLOSIVE_ARROW_META = 2;

    private BattlegearExplosiveArrowRecipe() {
    }

    public static void replaceNativeRecipe() {
        if (BattlegearConfig.MbArrows == null) {
            return;
        }

        List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
        boolean removed = false;
        for (Iterator<IRecipe> iterator = recipes.iterator(); iterator.hasNext();) {
            IRecipe recipe = iterator.next();
            ItemStack output = recipe == null ? null : recipe.getRecipeOutput();
            if (output != null
                    && output.getItem() == BattlegearConfig.MbArrows
                    && output.getItemDamage() == EXPLOSIVE_ARROW_META) {
                iterator.remove();
                removed = true;
            }
        }

        // Respect Battlegear's own disabled-recipe setting: only replace a
        // recipe that Battlegear actually registered.
        if (removed) {
            GameRegistry.addRecipe(
                    new ItemStack(BattlegearConfig.MbArrows, 1, EXPLOSIVE_ARROW_META),
                    "G",
                    "A",
                    'G', Blocks.tnt,
                    'A', Items.arrow
            );
        }
    }
}

package com.voidsrift.riftflux.nei;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.IRecipeHandler;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Identifies only the presser catalyst stacks that need the downward piston render. */
public final class SmallPlatePresserNeiCatalystState {
    /* Weak keys follow NEI's catalyst widget lifetime without retaining old recipe screens. */
    private static final Set<PositionedStack> PRESSER_CATALYSTS =
            Collections.newSetFromMap(new WeakHashMap<PositionedStack, Boolean>());
    private static final Item PISTON_ITEM = Item.getItemFromBlock(Blocks.piston);

    private SmallPlatePresserNeiCatalystState() {
    }

    public static void track(IRecipeHandler handler, List<PositionedStack> catalysts) {
        if (!(handler instanceof SmallPlatePresserRecipeHandler) || catalysts == null) {
            return;
        }
        for (PositionedStack catalyst : catalysts) {
            if (catalyst != null && isPiston(catalyst.item)) {
                PRESSER_CATALYSTS.add(catalyst);
            }
        }
    }

    public static boolean isPresserCatalyst(PositionedStack catalyst) {
        return PRESSER_CATALYSTS.contains(catalyst);
    }

    private static boolean isPiston(ItemStack stack) {
        return stack != null && stack.getItem() == PISTON_ITEM;
    }
}

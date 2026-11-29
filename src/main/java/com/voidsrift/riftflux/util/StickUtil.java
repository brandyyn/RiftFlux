package com.voidsrift.riftflux.util;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class StickUtil {

    private static final String ORE_STICK_WOOD = "stickWood";

    public static boolean isStick(ItemStack stack) {
        if (stack == null) return false;

        // Most robust: match against the actual registered ore entries (handles wildcard/meta registrations)
        List<ItemStack> ores = OreDictionary.getOres(ORE_STICK_WOOD);
        for (int i = 0; i < ores.size(); i++) {
            ItemStack oreStack = ores.get(i);
            if (oreStack != null && OreDictionary.itemMatches(oreStack, stack, false)) {
                return true;
            }
        }

        // Fallback: direct ore ID lookup
        int[] ids = OreDictionary.getOreIDs(stack);
        for (int id : ids) {
            String name = OreDictionary.getOreName(id);
            if (ORE_STICK_WOOD.equals(name)) {
                return true;
            }
        }
        return false;
    }
}

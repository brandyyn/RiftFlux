package com.voidsrift.riftflux.minecart.pattern;

import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Locale;

/** Dye colours used by liveries, indexed like vanilla dye metadata (0 = black ... 15 = white). */
public final class PatternColors {
    private static final int[] RGB = {
            0x2D2D2D, 0xA33835, 0x394C1E, 0x5C3A24, 0x3441A2, 0x843FBF, 0x36809E, 0x888888,
            0x444444, 0xE585A0, 0x3FAA36, 0xFFC700, 0x7F9AD1, 0xFF64FF, 0xFF6A00, 0xFFFFFF
    };
    /** Ore names per dye index, lower case: dyeBlack ... dyeWhite. */
    private static final String[] ORE_NAMES = new String[16];

    static {
        for (int i = 0; i < 16; i++) {
            String name = ItemDye.field_150923_a[i];
            ORE_NAMES[i] = ("dye" + ("silver".equals(name) ? "lightgray" : name)).toLowerCase(Locale.ROOT);
        }
    }

    private PatternColors() {
    }

    public static int rgb(int dye) {
        return RGB[dye & 15];
    }

    /** Dye index of a stack through the ore dictionary, so modded dyes work; -1 if it is not a dye. */
    public static int dyeIndex(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return -1;
        }
        for (int oreId : OreDictionary.getOreIDs(stack)) {
            String ore = OreDictionary.getOreName(oreId);
            for (int i = 0; i < 16; i++) {
                if (ore.equalsIgnoreCase(ORE_NAMES[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static String colorName(int dye) {
        return dye < 0 || dye > 15 ? "?" : StatCollector.translateToLocal("item.fireworksCharge." + ItemDye.field_150923_a[dye]);
    }
}

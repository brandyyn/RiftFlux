package com.voidsrift.riftflux.amethyst;

import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.util.StatCollector;

/**
 * Amethyst colours are Glint Rune metadata (0 white to 15 black). Purple is natural amethyst: it uses the original
 * textures untinted; every other colour tints the greyscale textures with the rune's colour.
 */
public final class AmethystColor {
    public static final int COUNT = GlintRuneColors.BLANK_RUNE_METADATA;
    public static final int NATURAL = 10;

    private static final int[] TINTS = new int[COUNT];

    static {
        for (int color = 0; color < COUNT; color++) {
            TINTS[color] = color == NATURAL ? 0xFFFFFF : GlintRuneColors.getRgb(color);
        }
    }

    private AmethystColor() {
    }

    public static int clamp(int color) {
        return color >= 0 && color < COUNT ? color : NATURAL;
    }

    public static boolean isNatural(int color) {
        return color == NATURAL;
    }

    /** Render tint for a colour; white (no tint) for natural purple. */
    public static int tint(int color) {
        return TINTS[clamp(color)];
    }

    public static String localizedName(int color) {
        return StatCollector.translateToLocal("riftflux.amethyst.color." + AmethystConfig.COLOR_NAMES[clamp(color)]);
    }

    /** Formats a "%s Amethyst ..." name key with the colour name. */
    public static String displayName(String unlocalizedName, int color) {
        return StatCollector.translateToLocalFormatted(unlocalizedName + ".name", localizedName(color));
    }

    /** Colour index for a configured colour name, or -1. */
    public static int byName(String name) {
        for (int color = 0; color < COUNT; color++) {
            if (AmethystConfig.COLOR_NAMES[color].equalsIgnoreCase(name)) {
                return color;
            }
        }
        return -1;
    }
}

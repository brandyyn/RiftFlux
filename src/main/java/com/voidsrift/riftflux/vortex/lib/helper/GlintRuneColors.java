package com.voidsrift.riftflux.vortex.lib.helper;

import net.minecraft.item.ItemDye;
import net.minecraft.util.EnumChatFormatting;

public final class GlintRuneColors {
    public static final int BLANK_RUNE_METADATA = 16;
    private static final int RUNE_COUNT = BLANK_RUNE_METADATA;

    /** The colour users see on the rune item and on compatibility targets. */
    private static final int[] SEMANTIC_RGB = createSemanticColors();

    /** Closest vanilla chat colour for each rune's actual dye colour. */
    private static final EnumChatFormatting[] NAME_COLORS = {
            EnumChatFormatting.WHITE,       // white
            EnumChatFormatting.GOLD,        // orange
            EnumChatFormatting.LIGHT_PURPLE,// magenta
            EnumChatFormatting.BLUE,        // light blue
            EnumChatFormatting.YELLOW,      // yellow
            EnumChatFormatting.GREEN,       // lime
            EnumChatFormatting.LIGHT_PURPLE,// pink
            EnumChatFormatting.DARK_GRAY,   // gray
            EnumChatFormatting.GRAY,        // light gray
            EnumChatFormatting.DARK_AQUA,   // cyan
            EnumChatFormatting.DARK_PURPLE, // purple
            EnumChatFormatting.DARK_BLUE,   // blue
            EnumChatFormatting.DARK_RED,    // brown
            EnumChatFormatting.DARK_GREEN,  // green
            EnumChatFormatting.RED,         // red
            EnumChatFormatting.AQUA         // black (bright contrast for readability)
    };

    /**
     * Input colours for the custom enchanted-item glint renderer. All are additive
     * tints (see the dark-rune note below). They must never be used as a compatibility tint.
     */
    private static final float[][] GLINT_COLORS = createGlintColors();

    /**
     * Bright, saturated version of each rune colour for glowing things (torch flames, crystals, beams). The dye
     * colours above are muted and read as dark on emissive surfaces; black is a deep void violet so it still glows.
     */
    private static final int[] VIVID_RGB = {
            0xFFFFFF, // white
            0xFF8A1F, // orange
            0xFF4FE8, // magenta
            0x5FD3FF, // light blue
            0xFFEB3B, // yellow
            0x7DFF3A, // lime
            0xFF8FC8, // pink
            0x9AA0A8, // gray
            0xD8DCE0, // light gray
            0x1FE6E0, // cyan
            0xA64BFF, // purple
            0x3D6BFF, // blue
            0xC07A3A, // brown
            0x2FD94A, // green
            0xFF2A2A, // red
            0x6A3AB0  // black (void violet)
    };

    private GlintRuneColors() {
    }

    /** Bright colour for glowing uses; -1 for the blank rune. */
    public static int getVividRgb(int metadata) {
        return isColoredRune(metadata) ? VIVID_RGB[metadata] : -1;
    }

    public static boolean isColoredRune(int metadata) {
        return metadata >= 0 && metadata < BLANK_RUNE_METADATA;
    }

    /** Returns the vanilla chat colour used for the rune's display name. */
    public static EnumChatFormatting getNameColor(int metadata) {
        return isColoredRune(metadata) ? NAME_COLORS[metadata] : null;
    }

    public static float getRed(int metadata) {
        return ((getRgb(metadata) >> 16) & 255) / 255.0F;
    }

    public static float getGreen(int metadata) {
        return ((getRgb(metadata) >> 8) & 255) / 255.0F;
    }

    public static float getBlue(int metadata) {
        return (getRgb(metadata) & 255) / 255.0F;
    }

    /** Returns the literal rune hue, never a glint renderer compensation. */
    public static int getRgb(int metadata) {
        return isColoredRune(metadata) ? SEMANTIC_RGB[metadata] : -1;
    }

    /**
     * Backwards-compatible name for integrations that tint flame/particle
     * colours. Compatibility effects always use the semantic hue.
     */
    public static int getFlameRgb(int metadata) {
        return getRgb(metadata);
    }

    /** Returns the renderer-only colour input for an enchanted-item glint. */
    public static float getGlintRed(int metadata) {
        return GLINT_COLORS[metadata][0];
    }

    public static float getGlintGreen(int metadata) {
        return GLINT_COLORS[metadata][1];
    }

    public static float getGlintBlue(int metadata) {
        return GLINT_COLORS[metadata][2];
    }

    public static int getGlintRgb(int metadata) {
        if (!isColoredRune(metadata)) {
            return -1;
        }
        return Math.round(getGlintRed(metadata) * 255.0F) << 16
                | Math.round(getGlintGreen(metadata) * 255.0F) << 8
                | Math.round(getGlintBlue(metadata) * 255.0F);
    }


    private static int[] createSemanticColors() {
        int[] colors = new int[RUNE_COUNT];
        for (int metadata = 0; metadata < colors.length; metadata++) {
            // Glint Rune metadata follows the user-facing white -> black
            // order, while ItemDye stores the vanilla black -> white order.
            colors[metadata] = ItemDye.field_150922_c[15 - metadata] & 0xFFFFFF;
        }
        return colors;
    }

    private static float[][] createGlintColors() {
        float[][] colors = new float[RUNE_COUNT][3];
        for (int metadata = 0; metadata < colors.length; metadata++) {
            int dyeColor = SEMANTIC_RGB[metadata];
            int red = dyeColor >> 16 & 255;
            int green = dyeColor >> 8 & 255;
            int blue = dyeColor & 255;
            int total = red + green + blue;
            if (total > 396) {
                float multiplier = 396.0F / total;
                red = (int) (red * multiplier);
                green = (int) (green * multiplier);
                blue = (int) (blue * multiplier);
            }
            colors[metadata][0] = red / 255.0F;
            colors[metadata][1] = green / 255.0F;
            colors[metadata][2] = blue / 255.0F;
        }
        // Dark runes follow Quark: every glint is additive, and dark colours are dim
        // tints rather than a reverse-subtract blend. Values are Quark's per-rune glint
        // texture averages relative to its white glint. One blend state for every rune
        // keeps glints inside Angelica's model batch. Kept out of getRgb()/getFlameRgb().
        set(colors, 7, 0.34F, 0.40F, 0.42F);
        set(colors, 8, 0.52F, 0.55F, 0.59F);
        set(colors, 11, 0.14F, 0.11F, 1.00F);
        set(colors, 12, 0.39F, 0.25F, 0.00F);
        set(colors, 13, 0.00F, 0.46F, 0.00F);
        set(colors, 15, 0.18F, 0.15F, 0.22F);
        return colors;
    }

    private static void set(float[][] colors, int metadata, float red, float green, float blue) {
        colors[metadata][0] = red;
        colors[metadata][1] = green;
        colors[metadata][2] = blue;
    }
}

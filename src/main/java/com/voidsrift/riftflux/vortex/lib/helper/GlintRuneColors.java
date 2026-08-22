package com.voidsrift.riftflux.vortex.lib.helper;

import net.minecraft.item.ItemDye;

public final class GlintRuneColors {
    public static final int BLANK_RUNE_METADATA = 16;
    private static final float[][] COLORS = createColors();

    private GlintRuneColors() {
    }

    public static boolean isColoredRune(int metadata) {
        return metadata >= 0 && metadata < BLANK_RUNE_METADATA;
    }

    public static float getRed(int metadata) {
        return COLORS[metadata][0];
    }

    public static float getGreen(int metadata) {
        return COLORS[metadata][1];
    }

    public static float getBlue(int metadata) {
        return COLORS[metadata][2];
    }

    public static int getRgb(int metadata) {
        return Math.round(getRed(metadata) * 255.0F) << 16
                | Math.round(getGreen(metadata) * 255.0F) << 8
                | Math.round(getBlue(metadata) * 255.0F);
    }

    private static float[][] createColors() {
        float[][] colors = new float[BLANK_RUNE_METADATA][3];
        for (int metadata = 0; metadata < colors.length; metadata++) {
            int dyeColor = ItemDye.field_150922_c[15 - metadata];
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
        set(colors, 7, 0.36F, 0.36F, 0.36F);
        set(colors, 8, 0.36F, 0.36F, 0.36F);
        set(colors, 11, 0.72F, 0.39F, 0.02F);
        set(colors, 12, 0.35F, 0.48F, 0.57F);
        set(colors, 13, 0.54F, 0.22F, 0.57F);
        set(colors, 15, 0.52F, 0.52F, 0.52F);
        return colors;
    }

    private static void set(float[][] colors, int metadata, float red, float green, float blue) {
        colors[metadata][0] = red;
        colors[metadata][1] = green;
        colors[metadata][2] = blue;
    }
}

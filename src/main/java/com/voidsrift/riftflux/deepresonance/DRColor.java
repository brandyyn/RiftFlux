package com.voidsrift.riftflux.deepresonance;

import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.util.StatCollector;

/**
 * Crystal colours: 0..15 are the Glint Rune colours (white to black), tinting a brightened greyscale crystal texture;
 * {@link #NATURAL} (16, the blank rune's metadata) is the original Deep Resonance crystal, untinted. Stored on the
 * crystal tile and as the crystal item's damage.
 */
public final class DRColor {
    public static final int RUNE_COLORS = GlintRuneColors.BLANK_RUNE_METADATA;
    public static final int NATURAL = GlintRuneColors.BLANK_RUNE_METADATA;
    /** Every colour including natural. */
    public static final int COUNT = RUNE_COLORS + 1;
    /** Beam/halo colour of the natural crystal. */
    private static final int NATURAL_BEAM = 0xFF5A6E;

    private static final int[] TINTS = new int[COUNT];
    private static final int[] BEAMS = new int[COUNT];

    static {
        for (int color = 0; color < RUNE_COLORS; color++) {
            TINTS[color] = GlintRuneColors.getVividRgb(color);
            BEAMS[color] = brighten(TINTS[color]);
        }
        TINTS[NATURAL] = 0xFFFFFF;
        BEAMS[NATURAL] = NATURAL_BEAM;
    }

    private DRColor() {
    }

    /** Additive beams vanish when dark; lift every channel towards the colour's own maximum. */
    private static int brighten(int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        int max = Math.max(48, Math.max(r, Math.max(g, b)));
        float scale = 255.0F / max;
        return Math.min(255, (int) (r * scale)) << 16 | Math.min(255, (int) (g * scale)) << 8 | Math.min(255, (int) (b * scale));
    }

    public static int clamp(int color) {
        return color >= 0 && color < COUNT ? color : NATURAL;
    }

    public static boolean isNatural(int color) {
        return clamp(color) == NATURAL;
    }

    /** Model tint; white (untinted original texture) for the natural crystal. */
    public static int tint(int color) {
        return TINTS[clamp(color)];
    }

    /** Additive beam, halo and sparkle colour. */
    public static int beam(int color) {
        return BEAMS[clamp(color)];
    }

    public static String localizedName(int color) {
        return StatCollector.translateToLocal("riftflux.deepresonance.color." + DeepResonanceConfig.COLOR_NAMES[clamp(color)]);
    }

    /** Colour index for a configured colour name, or -1. */
    public static int byName(String name) {
        for (int color = 0; color < COUNT; color++) {
            if (DeepResonanceConfig.COLOR_NAMES[color].equalsIgnoreCase(name)) {
                return color;
            }
        }
        return -1;
    }
}

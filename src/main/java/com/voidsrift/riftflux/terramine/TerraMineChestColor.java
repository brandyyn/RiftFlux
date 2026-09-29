package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Shared persisted Glint Rune colour handling for TerraMine chest variants. */
public final class TerraMineChestColor {
    public static final int NO_TINT = -1;
    public static final String NBT_GLINT_RUNE_TINT = "RiftFluxChestGlintRuneTint";

    /* Hue-shift the native palette instead of linearly averaging RGB values.
     * RGB averaging muddies complementary colours and destroys chest shading.
     * The rune hue is used directly; only saturation and value retain a small
     * amount of the source texture's shading. */
    private static final float HIGHLIGHT_MIN_VALUE = 0.80F;
    private static final float HIGHLIGHT_MAX_SATURATION = 0.12F;
    private static final float RUNE_SATURATION_BLEND = 0.72F;
    private static final float RUNE_VALUE_BLEND = 0.08F;

    private TerraMineChestColor() {
    }

    public static boolean isRune(ItemStack stack) {
        return stack != null
                && com.voidsrift.riftflux.vortex.item.ModItems.glintRune != null
                && stack.getItem() == com.voidsrift.riftflux.vortex.item.ModItems.glintRune
                && stack.getItemDamage() >= 0
                && stack.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA;
    }

    public static int getStackTint(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return NO_TINT;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (!tag.hasKey(NBT_GLINT_RUNE_TINT, 3)) {
            return NO_TINT;
        }
        int tint = tag.getInteger(NBT_GLINT_RUNE_TINT);
        return tint < 0 ? NO_TINT : tint & 0xFFFFFF;
    }

    public static int getGuiTintRgb(int visualTier, int runeTint) {
        return mixRgb(TerraMineChestLockInfo.getChestTintRgb(visualTier), runeTint);
    }

    /** Hue-shifts a source pixel with a persisted rune colour, preserving alpha. */
    public static int tintPixel(int argb, int runeTint) {
        if (runeTint < 0 || (argb >>> 24) == 0) {
            return argb;
        }
        return (argb & 0xFF000000) | mixRgb(argb & 0xFFFFFF, runeTint);
    }

    /**
     * Hue-shifts a Sparklestone glow pixel while retaining its brightness
     * steps. Glow sprites use pale pixels for their sharp highlights; those
     * highlights still need a small amount of rune colour instead of staying
     * completely white like the chest palette's specular pixels.
     */
    public static int tintSparklePixel(int argb, int runeTint) {
        if (runeTint < 0 || (argb >>> 24) == 0) {
            return argb;
        }
        return (argb & 0xFF000000) | mixRgb(argb & 0xFFFFFF, runeTint, true);
    }

    private static int mixRgb(int base, int rune) {
        return mixRgb(base, rune, false);
    }

    private static int mixRgb(int base, int rune, boolean tintHighlights) {
        if (rune < 0) {
            return base & 0xFFFFFF;
        }

        float baseRed = ((base >> 16) & 255) / 255.0F;
        float baseGreen = ((base >> 8) & 255) / 255.0F;
        float baseBlue = (base & 255) / 255.0F;
        float runeRed = ((rune >> 16) & 255) / 255.0F;
        float runeGreen = ((rune >> 8) & 255) / 255.0F;
        float runeBlue = (rune & 255) / 255.0F;

        float baseMax = Math.max(baseRed, Math.max(baseGreen, baseBlue));
        float baseMin = Math.min(baseRed, Math.min(baseGreen, baseBlue));
        float baseDelta = baseMax - baseMin;
        float runeMax = Math.max(runeRed, Math.max(runeGreen, runeBlue));
        float runeMin = Math.min(runeRed, Math.min(runeGreen, runeBlue));
        float runeDelta = runeMax - runeMin;
        float baseHue = rgbHue(baseRed, baseGreen, baseBlue, baseMax, baseDelta);
        float runeHue = rgbHue(runeRed, runeGreen, runeBlue, runeMax, runeDelta);
        float baseSaturation = baseMax <= 0.0F ? 0.0F : baseDelta / baseMax;
        float runeSaturation = runeMax <= 0.0F ? 0.0F : runeDelta / runeMax;

        // Keep white and lightly coloured highlights as highlights. Applying
        // the rune hue to a white pixel turns every specular glint into a
        // solid rune-coloured pixel instead of preserving the source detail.
        if (baseMax >= HIGHLIGHT_MIN_VALUE
                && baseSaturation <= HIGHLIGHT_MAX_SATURATION) {
            if (!tintHighlights) {
                return base & 0xFFFFFF;
            }
            // Keep these pixels nearly white and at their original value,
            // but give them enough of the rune hue to read as part of the
            // same glint. This preserves the highlight/detail separation
            // without leaving the brightest sparkle pixels uncoloured.
            float highlightSaturation = baseSaturation * 0.60F
                    + runeSaturation * 0.40F;
            return hsvRgb(
                    runeSaturation <= 0.0001F ? baseHue : runeHue,
                    clamp01(highlightSaturation),
                    clamp01(baseMax * (1.0F - RUNE_VALUE_BLEND) + runeMax * RUNE_VALUE_BLEND)
            );
        }

        // White/gray runes are intentionally desaturating, not an undefined
        // hue. Colourful runes use their actual hue so blue stays blue and
        // red stays red regardless of the source texture's hue.
        float hue;
        float saturation;
        if (runeSaturation <= 0.0001F) {
            hue = baseHue;
            saturation = baseSaturation * (1.0F - RUNE_SATURATION_BLEND);
        } else if (baseDelta <= 0.0001F) {
            hue = runeHue;
            saturation = runeSaturation;
        } else {
            hue = runeHue;
            saturation = baseSaturation * (1.0F - RUNE_SATURATION_BLEND)
                    + runeSaturation * RUNE_SATURATION_BLEND;
        }
        float value = baseMax * (1.0F - RUNE_VALUE_BLEND) + runeMax * RUNE_VALUE_BLEND;
        return hsvRgb(hue, clamp01(saturation), clamp01(value));
    }

    private static float rgbHue(float red, float green, float blue, float max, float delta) {
        if (delta <= 0.0001F) {
            return 0.0F;
        }
        float hue;
        if (max == red) {
            hue = (green - blue) / delta;
        } else if (max == green) {
            hue = 2.0F + (blue - red) / delta;
        } else {
            hue = 4.0F + (red - green) / delta;
        }
        return wrapHue(hue / 6.0F);
    }

    private static int hsvRgb(float hue, float saturation, float value) {
        if (saturation <= 0.0001F) {
            int gray = Math.round(value * 255.0F);
            return gray << 16 | gray << 8 | gray;
        }

        float scaledHue = wrapHue(hue) * 6.0F;
        int sector = (int) Math.floor(scaledHue);
        float fraction = scaledHue - sector;
        float p = value * (1.0F - saturation);
        float q = value * (1.0F - saturation * fraction);
        float t = value * (1.0F - saturation * (1.0F - fraction));
        float red;
        float green;
        float blue;
        switch (sector % 6) {
            case 0:
                red = value;
                green = t;
                blue = p;
                break;
            case 1:
                red = q;
                green = value;
                blue = p;
                break;
            case 2:
                red = p;
                green = value;
                blue = t;
                break;
            case 3:
                red = p;
                green = q;
                blue = value;
                break;
            case 4:
                red = t;
                green = p;
                blue = value;
                break;
            default:
                red = value;
                green = p;
                blue = q;
                break;
        }
        int redByte = Math.round(clamp01(red) * 255.0F);
        int greenByte = Math.round(clamp01(green) * 255.0F);
        int blueByte = Math.round(clamp01(blue) * 255.0F);
        return redByte << 16 | greenByte << 8 | blueByte;
    }

    private static float wrapHue(float hue) {
        float wrapped = hue % 1.0F;
        return wrapped < 0.0F ? wrapped + 1.0F : wrapped;
    }

    private static float clamp01(float value) {
        return value < 0.0F ? 0.0F : value > 1.0F ? 1.0F : value;
    }
}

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
     * These values keep the rune recognisable while retaining each chest's
     * own hue, saturation, and light/dark detail. */
    private static final float RUNE_HUE_BIAS = 0.16F;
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

    private static int mixRgb(int base, int rune) {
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

        // White/gray runes are intentionally desaturating, not an undefined
        // hue. For a colourful rune, retain a small base-hue bias so wood,
        // gold, diamond, gemstone, and darkness variants remain distinct.
        float hue;
        float saturation;
        if (runeSaturation <= 0.0001F) {
            hue = baseHue;
            saturation = baseSaturation * (1.0F - RUNE_SATURATION_BLEND);
        } else if (baseDelta <= 0.0001F) {
            hue = runeHue;
            saturation = runeSaturation;
        } else {
            hue = wrapHue(runeHue + baseHue * RUNE_HUE_BIAS);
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

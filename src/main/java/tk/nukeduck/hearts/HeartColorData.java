package tk.nukeduck.hearts;

import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import tk.nukeduck.hearts.item.ItemHeartCrystal;
import tk.nukeduck.hearts.item.ItemHeartLantern;

public final class HeartColorData {
    public static final String COLOR_TAG = "HeartColor";
    public static final int NO_TINT = -1;
    public static final int DEFAULT_ITEM_METADATA = 0;
    private static final int FIRST_COLORED_ITEM_METADATA = 1;
    private static final int BLUE_RUNE_METADATA = 11;
    private static final int ORANGE_RUNE_METADATA = 1;
    private static final int BLUE_RUNE_ICON_COLOR = 0x2A3BE5;
    private static final int HEART_ORANGE_COLOR = 0xB86305;

    private HeartColorData() {
    }

    public static int getColor(ItemStack stack) {
        if (stack == null) {
            return NO_TINT;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey(COLOR_TAG, 3)) {
            return tag.getInteger(COLOR_TAG) & 0xFFFFFF;
        }
        if (usesMetadataColor(stack)) {
            int metadata = stack.getItemDamage() - FIRST_COLORED_ITEM_METADATA;
            if (GlintRuneColors.isColoredRune(metadata)) {
                return getHeartColorForRuneMetadata(metadata);
            }
        }
        return NO_TINT;
    }

    public static void setColor(ItemStack stack, int color) {
        if (stack == null) {
            return;
        }
        if (usesMetadataColor(stack)) {
            int metadata = getItemMetadataForColor(color);
            stack.setItemDamage(metadata);
            removeTag(stack);
            if (metadata != DEFAULT_ITEM_METADATA || color == NO_TINT) {
                return;
            }
        }
        if (color == NO_TINT) {
            removeTag(stack);
            return;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setInteger(COLOR_TAG, color & 0xFFFFFF);
    }

    public static int getItemMetadataForColor(int color) {
        if (color == NO_TINT) {
            return DEFAULT_ITEM_METADATA;
        }
        for (int runeMetadata = 0; runeMetadata < GlintRuneColors.BLANK_RUNE_METADATA; ++runeMetadata) {
            if (getHeartColorForRuneMetadata(runeMetadata) == (color & 0xFFFFFF)) {
                return FIRST_COLORED_ITEM_METADATA + runeMetadata;
            }
        }
        return DEFAULT_ITEM_METADATA;
    }

    private static void removeTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            return;
        }
        tag.removeTag(COLOR_TAG);
        if (tag.hasNoTags()) {
            stack.setTagCompound(null);
        }
    }

    private static boolean usesMetadataColor(ItemStack stack) {
        return stack.getItem() instanceof ItemHeartCrystal
                || stack.getItem() instanceof ItemHeartLantern;
    }

    public static int getRenderColor(int color) {
        return color == NO_TINT ? 0xFFFFFF : color & 0xFFFFFF;
    }

    public static int getParticleColor(int color) {
        return color == NO_TINT ? 0xFF0000 : color & 0xFFFFFF;
    }

    public static int getRuneColor(ItemStack stack) {
        if (stack == null || stack.getItem() != ModItems.glintRune) {
            return NO_TINT;
        }
        int metadata = stack.getItemDamage();
        if (metadata == GlintRuneColors.BLANK_RUNE_METADATA) {
            return NO_TINT;
        }
        return GlintRuneColors.isColoredRune(metadata)
                ? getHeartColorForRuneMetadata(metadata)
                : NO_TINT;
    }

    public static int getHeartColorForRuneMetadata(int metadata) {
        if (metadata == BLUE_RUNE_METADATA) {
            return BLUE_RUNE_ICON_COLOR;
        }
        if (metadata == ORANGE_RUNE_METADATA) {
            return HEART_ORANGE_COLOR;
        }
        return GlintRuneColors.getRgb(metadata);
    }

    public static void copyColor(ItemStack source, ItemStack target) {
        setColor(target, getColor(source));
    }
}

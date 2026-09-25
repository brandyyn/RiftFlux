package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/**
 * Shared names and text colours for TerraArts/TerraMine's five lock tiers.
 * Keeping this mapping in common code makes item names, chest tooltips, and
     * the locked-chest message agree without making server code depend on the
 * client-only latch renderer.
 */
public final class TerraMineChestLockInfo {
    private TerraMineChestLockInfo() {
    }

    public static int clampTier(int tier) {
        return tier < 0 || tier > 4 ? 0 : tier;
    }

    public static String getTierName(int tier) {
        switch (clampTier(tier)) {
            case 1:
                return StatCollector.translateToLocal("tooltip.terraarts.chestLockTier.gold");
            case 2:
                return StatCollector.translateToLocal("tooltip.terraarts.chestLockTier.diamond");
            case 3:
                return StatCollector.translateToLocal("tooltip.terraarts.chestLockTier.gemstone");
            case 4:
                return StatCollector.translateToLocal("tooltip.terraarts.chestLockTier.darkness");
            default:
                return StatCollector.translateToLocal("tooltip.terraarts.chestLockTier.iron");
        }
    }

    public static EnumChatFormatting getTierColor(int tier) {
        switch (clampTier(tier)) {
            case 1:
                return EnumChatFormatting.GOLD;
            case 2:
                return EnumChatFormatting.AQUA;
            case 3:
                return EnumChatFormatting.RED;
            case 4:
                return EnumChatFormatting.DARK_PURPLE;
            default:
                return EnumChatFormatting.GRAY;
        }
    }

    /**
     * Returns the packed RGB value used by Minecraft's GUI font renderer for
     * the same colour as {@link #getTierColor(int)}.  Keeping the GUI colour
     * here prevents chest screens and item tooltips from drifting apart.
     */
    public static int getTierRgb(int tier) {
        switch (clampTier(tier)) {
            case 1:
                return 0xFFAA00; // EnumChatFormatting.GOLD
            case 2:
                return 0x55FFFF; // EnumChatFormatting.AQUA
            case 3:
                return 0xFF5555; // EnumChatFormatting.RED
            case 4:
                return 0xAA00AA; // EnumChatFormatting.DARK_PURPLE
            default:
                return 0xAAAAAA; // EnumChatFormatting.GRAY
        }
    }

    /**
     * Body colours used to tint the generic chest GUI. These are intentionally
     * separate from the lock/title colours: the GUI texture is multiplied by
     * this value, so using the title palette makes the whole screen look
     * washed out. Wooden and gold retain the original Rift Flux custom
     * palette; darkness follows Shadow Chester so that variant stays visually
     * consistent with its counterpart.
     */
    public static int getChestTintRgb(int tier) {
        switch (clampTier(tier)) {
            case 1:
                return 0xFFD447; // original Rift Flux sunflower-gold tint
            case 2:
                return 0x6DDCF8; // slightly lighter, vivid diamond blue
            case 3:
                return 0x7A0A0A; // GemChest.png
            case 4:
                return getConfiguredChestTint(ModConfig.shadowChesterInventoryColor, 0x51485C);
            default:
                return 0x614739; // original pre-Chester Rift Flux wooden tint
        }
    }

    private static int getConfiguredChestTint(String configuredColor, int fallback) {
        Integer parsed = ModConfig.parseRgbColorOrNull(configuredColor);
        return parsed == null ? fallback : parsed;
    }

    public static String getColoredTierName(int tier) {
        return getTierColor(tier) + getTierName(tier) + EnumChatFormatting.RESET;
    }

    public static String getLockedTooltip(int tier) {
        return StatCollector.translateToLocalFormatted(
                "tooltip.terraarts.chestLocked", getColoredTierName(tier));
    }

    public static String getLockedChatMessage(int tier) {
        return StatCollector.translateToLocalFormatted(
                "chat.terraarts.chestLocked", getColoredTierName(tier));
    }
}

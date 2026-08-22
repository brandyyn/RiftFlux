package com.voidsrift.riftflux.baubles;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.Locale;

/** Resolves the user-facing name for a canonical Baubles slot type. */
public final class BaubleSlotDisplayNames {
    private BaubleSlotDisplayNames() {
    }

    public static String getLocalizedName(String slotType) {
        if (slotType == null || slotType.isEmpty()) {
            return "";
        }

        String localized = translate(slotType);
        if (!localized.isEmpty()) {
            return localized;
        }

        String fallback = slotType.replace('_', ' ');
        return fallback.substring(0, 1).toUpperCase(Locale.ROOT) + fallback.substring(1);
    }

    public static String getPublicType(String slotType) {
        return slotType == null ? "" : slotType;
    }

    private static String translate(String slotType) {
        String key = "slot." + slotType;
        String localized = EnumChatFormatting.getTextWithoutFormattingCodes(
                StatCollector.translateToLocal(key));
        return localized == null || localized.isEmpty() || key.equals(localized)
                ? "" : localized;
    }
}

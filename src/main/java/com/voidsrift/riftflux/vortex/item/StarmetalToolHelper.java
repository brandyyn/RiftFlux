package com.voidsrift.riftflux.vortex.item;

import com.voidsrift.riftflux.vortex.enchantment.StarSparkleContent;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;

/** Shared tooltip text for Starmetal tools. */
public final class StarmetalToolHelper {
    private StarmetalToolHelper() {
    }

    @SuppressWarnings("rawtypes")
    public static void addInformation(List list) {
        if (StarSparkleContent.starSparkle != null) {
            list.add(EnumChatFormatting.GRAY + StarSparkleContent.starSparkle.getTranslatedName(1));
        }
    }
}

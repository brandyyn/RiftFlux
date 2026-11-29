package com.voidsrift.riftflux.legendgear;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.List;

public final class WhirlwindBootsTooltipHandler {
    private static final String AIR_SKIMMING_TOOLTIP_KEY = "tooltip.legendgear.legacy.air_skimming_with_the_power_of";

    @SubscribeEvent
    public void colorWhirlwindBootsTooltip(ItemTooltipEvent event) {
        if (event.itemStack == null || event.itemStack.getItem() != LegendGear.itemWindBoots) {
            return;
        }

        List tooltip = event.toolTip;
        String airSkimming = net.minecraft.util.StatCollector.translateToLocal(AIR_SKIMMING_TOOLTIP_KEY);
        if (!tooltip.isEmpty()) {
            String displayName = EnumChatFormatting.getTextWithoutFormattingCodes(tooltip.get(0).toString());
            tooltip.set(0, EnumChatFormatting.YELLOW + displayName);
        }
        for (int i = 1; i < tooltip.size(); i++) {
            if (airSkimming.equals(EnumChatFormatting.getTextWithoutFormattingCodes(tooltip.get(i).toString()))) {
                tooltip.set(i, EnumChatFormatting.WHITE + airSkimming);
            }
        }
    }
}

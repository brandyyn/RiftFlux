package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.terramine.ItemIceRod;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StringUtils;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

public class IceRodDurabilityTooltipHandler {

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        if (event == null) {
            return;
        }

        ItemStack stack = event.itemStack;
        if (stack == null || stack.getItem() == null) {
            return;
        }
        if (!(stack.getItem() instanceof ItemIceRod)) {
            return;
        }

        int max = stack.getMaxDamage();
        if (max <= 0) {
            return;
        }

        List toolTip = event.toolTip;
        if (toolTip != null) {
            for (int i = 0; i < toolTip.size(); i++) {
                Object lineObj = toolTip.get(i);
                if (!(lineObj instanceof String)) {
                    continue;
                }
                if (UniversalDurabilityTooltipHandler.isDurabilityLine((String) lineObj)) {
                    return;
                }
            }
        }

        int remaining = Math.max(0, max - stack.getItemDamage());
        event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sdurability_s_s", EnumChatFormatting.GRAY, remaining, max));
    }

}

package com.voidsrift.riftflux.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StringUtils;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

public class RiftExplorerDurabilityTooltipHandler {

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        if (event == null) {
            return;
        }

        ItemStack stack = event.itemStack;
        if (stack == null || stack.getItem() == null) {
            return;
        }

        if (!isRiftExplorerItem(stack) || isTConstructItem(stack)) {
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

    private static boolean isRiftExplorerItem(ItemStack stack) {
        String className = stack.getItem().getClass().getName();
        return className.startsWith("zairus.worldexplorer.");
    }

    private static boolean isTConstructItem(ItemStack stack) {
        Item item = stack.getItem();
        if (item == null) {
            return false;
        }

        for (Class<?> cls = item.getClass(); cls != null; cls = cls.getSuperclass()) {
            String className = cls.getName();
            if (className != null && className.startsWith("tconstruct.")) {
                return true;
            }
        }

        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey("InfiTool");
    }

}

package com.voidsrift.riftflux.baubles;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import makamys.satchels.compat.BaublesCompat;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adds a compact, consistently colored Baubles slot line to item tooltips. */
public final class BaubleTooltipHandler {
    private static final String TOOLTIP_PREFIX = "Bauble:";

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void onItemTooltip(ItemTooltipEvent event) {
        if (event == null || event.itemStack == null || event.itemStack.getItem() == null
                || event.toolTip == null) {
            return;
        }

        String[] types = getBaubleTypes(event.itemStack);
        if (types == null || types.length == 0) {
            return;
        }

        List<String> slotNames = new ArrayList<String>(types.length);
        for (String type : types) {
            if (type == null || type.isEmpty()) {
                continue;
            }
            String displayName = getSlotDisplayName(type);
            if (!displayName.isEmpty() && !slotNames.contains(displayName)) {
                slotNames.add(displayName);
            }
        }
        if (slotNames.isEmpty()) {
            return;
        }

        StringBuilder line = new StringBuilder(EnumChatFormatting.AQUA.toString())
                .append(TOOLTIP_PREFIX)
                .append(" ")
                .append(EnumChatFormatting.DARK_AQUA);
        for (int i = 0; i < slotNames.size(); ++i) {
            if (i > 0) {
                line.append(", ");
            }
            line.append(slotNames.get(i));
        }
        event.toolTip.add(line.toString());
    }

    private static String[] getBaubleTypes(ItemStack stack) {
        Item item = stack.getItem();
        String[] defaults;
        if (item instanceof IBaubleExpanded) {
            defaults = ((IBaubleExpanded) item).getBaubleTypes(stack);
        } else if (item instanceof IBauble) {
            BaubleType legacyType = ((IBauble) item).getBaubleType(stack);
            String type = BaubleExpandedSlots.getTypeFromBaubleType(legacyType);
            defaults = type == null || type.isEmpty() ? new String[0] : new String[]{type};
        } else {
            return null;
        }

        String itemId = String.valueOf(Item.itemRegistry.getNameForObject(item));
        return BaubleSlotCompatibility.getCompatibleTypes(
                stack,
                BaublesCompat.getTypes(itemId, defaults)
        );
    }

    private static String getSlotDisplayName(String type) {
        return BaubleSlotDisplayNames.getLocalizedName(type);
    }

}

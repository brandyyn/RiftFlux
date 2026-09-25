package com.voidsrift.riftflux.bookpile.client;

import com.voidsrift.riftflux.bookpile.BookPilePlacement;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

public final class BookPileTooltipHandler {
    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        if (BookPilePlacement.isPlaceableBook(stack)) {
            event.toolTip.add(
                    EnumChatFormatting.GRAY + StatCollector.translateToLocal("tooltip.riftflux.bookpile.placeable")
            );
        }
    }
}

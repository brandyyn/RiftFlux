package com.voidsrift.riftflux.hopper;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/** Adds the pulse-lock hint to hopper item tooltips when the feature is active. */
@EventBusSubscriber(side = cpw.mods.fml.relauncher.Side.CLIENT)
public final class PulseLockedHopperTooltipHandler {
    private static final Item HOPPER_ITEM = Item.getItemFromBlock(Blocks.hopper);

    private PulseLockedHopperTooltipHandler() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!ModConfig.pulseLockedHoppers || event == null || event.toolTip == null) {
            return;
        }

        ItemStack stack = event.itemStack;
        if (stack == null || stack.getItem() != HOPPER_ITEM) {
            return;
        }

        event.toolTip.add(EnumChatFormatting.RED + StatCollector.translateToLocal("tooltip.riftflux.hopper.requires_pulse"));
    }
}
